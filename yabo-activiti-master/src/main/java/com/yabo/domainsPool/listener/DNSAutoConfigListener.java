package com.yabo.domainsPool.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.DomainPoolStatusEnum;
import com.yabo.domainsPool.entity.CertificateEntity;
import com.yabo.domainsPool.forest.TencentClient;
import com.yabo.domainsPool.service.CdnetworkService;
import com.yabo.domainsPool.service.CertificatePoolService;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.ProcessUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;

/**
 * 自动配置DNS
 */
public class DNSAutoConfigListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());
    private boolean dnsResult = false;
    private boolean isOk = true;
    private boolean isDnsOk = true;
    String remark = "";
    Integer domainType = 0;

    String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
    String domain2Url = ConfigurationPrestrain.configurations.get("domain.pool.domain2");

    TencentClient tencentClient = ApplicationContextUtil.getObject(TencentClient.class);

    @Override
    public void notify(DelegateTask delegateTask) {
        logger.info("======================自动配置DNS开始======================");

        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();

        String taskId = delegateTask.getId();
        String userName = "流程系统";
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskName = delegateTask.getName();
        TaskEntity task = (TaskEntity) delegateTask;

        Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);

        Object domainLists = mapParam.get("domainList");
        logger.info("******************domainList" + domainLists);

        JSONArray resultArray = JSON.parseArray(domainLists.toString());
        for (Object result : resultArray) {
            JSONArray objArray = JSON.parseArray(result.toString());
            for (Object obj : objArray) {
                Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                if (paramForm.size() == 0) {
                    continue;
                }

                //域名池类型
                if (StringUtils.equals("cdnType", paramForm.get("id").toString())) {
                    String type = paramForm.get("value").toString();

                    domainType = Integer.valueOf(type);
                }
            }
        }

        //获取域名购买内容:CDN节点
        ActLogService actLogService3 = ApplicationContextUtil.getObject(ActLogService.class);
        List<ActLogEntity> initActLogList3 = actLogService3.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node4");
        ActLogEntity initActLog3 = initActLogList3.get(0);

        List<Object> detailArr3 = JSONObject.parseArray(initActLog3.getDetail());
        logger.info("***************************cdn节点数据:" + detailArr3);

        Map<String, String> cnameMap = new HashMap<>();
        Map<String, String> inlandCnameMap = new HashMap<>();
        Map<String, String> hostMap = new HashMap<>();
        JSONArray dnsDataList = new JSONArray();
        List<String> cdnNameList = new ArrayList();
        List<Map<String, Object>> inlandParamList = new ArrayList();

        List<Map<String, Object>> cnameList = new ArrayList<>();
        List<String> domainList = new ArrayList<>();

        String domain = "";
        List<String> record = new ArrayList<>();
        List<String> host = new ArrayList<>();

        List<String> domainIdList = new ArrayList<String>();
        Map<String, String> domainIdMap = new HashMap<>();
        Map<String, String> idDomainMap = new HashMap<>();

        for (Object detail : detailArr3) {
            Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
            if (StringUtils.equals("dnsDomainList", (String) paramForm.get("id"))) {
                domain = paramForm.get("value").toString();
                domainList = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
            }

            if (StringUtils.equals("cname", (String) paramForm.get("id"))) {
                cnameMap = JSON.parseObject(paramForm.get("value").toString(), Map.class);

            }
            if (StringUtils.equals("inlandCname", (String) paramForm.get("id"))) {
                logger.info("inlandCname:" + paramForm.get("value").toString());
                inlandCnameMap = JSON.parseObject(paramForm.get("value").toString(), Map.class);
                logger.info("inlandCnameMap:" + inlandCnameMap);

            }
            if (StringUtils.equals("host", (String) paramForm.get("id"))) {
                hostMap = JSON.parseObject(paramForm.get("value").toString(), Map.class);
            }
            //dns数据
            if (StringUtils.equals("dnsDataList", (String) paramForm.get("id"))) {
                dnsDataList = JSON.parseArray(paramForm.get("value").toString());
            }
        }

        for (Map.Entry<String, String> entry : cnameMap.entrySet()) {
            record.add(hostMap.get(entry.getKey()));
            host.add(entry.getValue());
        }

        logger.info("------------------域名集合-domain:" + domain);
        logger.info("------------------record:" + record); //主机头
        logger.info("------------------host:" + host);      //主机加cname

        Map<String, Object> parmMap = new HashedMap<>();
        parmMap.put("search", domain);
        String url = "/v2/domains/";
        String result = "";

        logger.info("域名查询id开始------");
        for (String s : domainList) {

            Map<String, Object> domainIdMaps = tencentClient.getDomainId(s, token, domain2Url);
            List<Map> data = (List<Map>) domainIdMaps.get("data");
            Map<String, Object> domainMap = data.get(0);
            String domainId = domainMap.get("id").toString();
            domainIdMap.put(s, domainId);
            logger.info("*************域名:" + s + "：" + domainId);
        }
        try {

            result = CMDBUtil.executeApiRequest("domain2", url, "GET", parmMap);

            JSONObject jsonObject = JSON.parseObject(result);

            logger.info("---------------域名查询result:{}", result);

            JSONArray resultArray2 = JSON.parseArray(jsonObject.getString("data"));
            for (int i = 0; i < resultArray2.size(); i++) {
                Map<String, Object> paramForm = JSON.parseObject(resultArray2.get(i).toString(), Map.class);
                logger.info("paramForm数据集 : " + paramForm);
                domainIdList.add(paramForm.get("id").toString());
                domainIdMap.put(paramForm.get("name").toString(), paramForm.get("id").toString());
                idDomainMap.put(paramForm.get("id").toString(), paramForm.get("name").toString());
            }

            logger.info("------------------domainIdList:{},domainIdMap:{}", domainIdList, domainIdMap);

        } catch (Exception e) {
            logger.info("------" + "查询自动创建机器调用混合云结果异常3");
        }

        if (StringUtils.isNotEmpty(domain)) {
            boolean needDns = false;
            List<Integer> idList = new ArrayList<>();
            logger.info("**************主解析结果dnsDataList:" + dnsDataList);

            for (Object dnsData : dnsDataList) {
                Map<String, Object> paramForm = JSON.parseObject(dnsData.toString(), Map.class);
                logger.info("--------------paramForm:{}", paramForm);
                //云盾需要拆分cname
                if (StringUtils.equals("云盾", paramForm.get("cdn_name").toString())) {

                    logger.info("******************云盾：" + paramForm);

                    Map<String, Object> cnameData = new HashMap<>();
                    cnameData.put("domain_name", paramForm.get("domain").toString().substring(paramForm.get("domain").toString().indexOf(".") + 1));
                    cnameData.put("record", paramForm.get("host"));     //主机头
                    cnameData.put("vendor_list", paramForm.get("vendor_list")); //线路

                    if (DomainPoolStatusEnum.DOMAIN_TYPE_S3.getCode().equals(domainType)) {

                        cnameData.put("ISPViewID", 325); //线路
                    }

                    logger.info("-------云盾-cnameData:{}", cnameData);

                    cnameList.add(cnameData);
                    int vendorId = Integer.parseInt(paramForm.get("vendor_id").toString()); //102
                    if (!idList.contains(vendorId)) {
                        idList.add(vendorId);
                    }
                    cdnNameList.add(paramForm.get("cdn_name").toString());

                } else {//走预案流程
                    logger.info("-------------------非云盾paramForm-cdn_name:{}", paramForm.get("cdn_name").toString());

                    if (!cdnNameList.contains(paramForm.get("cdn_name").toString())) {

                        logger.info("*******************厂商名称:{}", paramForm.get("cdn_name"));

                        cdnNameList.add(paramForm.get("cdn_name").toString());
                    }
                    needDns = true;
                }
            }

            logger.info("--------------{}--needDns:{}", domainType, needDns);
            //S3流程
            if (DomainPoolStatusEnum.DOMAIN_TYPE_S3.getCode().equals(domainType)) {
                logger.info("---------开始执行S3流程--------");
                //全域名
                for (String d : domainList) {
                    Map<String, Object> inlandParamMap = new HashMap<>();
                    String dm = d.substring(d.indexOf(".") + 1);
                    String domainId = domainIdMap.get(dm);
                    //主域名
                    logger.info("---------------inlandCnameMap--------:" + inlandCnameMap);
                    String inlandCname = inlandCnameMap.get(d);
                    if (StringUtils.isBlank(inlandCname)) {
                        logger.info("当前域名" + d + "的CNAME为空");
                        continue;
                    }
                    logger.info("---------------inlandCname--------:" + inlandCname);
                    String domainHost = d.substring(0, domain.indexOf("."));
                    inlandParamMap.put("typ", "CNAME");
                    inlandParamMap.put("record", domainHost);
                    inlandParamMap.put("value", inlandCname);
                    inlandParamMap.put("domain_id", domainId);
                    inlandParamMap.put("ISPViewID", 326);
                    inlandParamList.add(inlandParamMap);
                }

                if (needDns) {
                    logger.info("----------执行S3dns--------");
                    s3Dns(cdnNameList, inlandParamList, idDomainMap, domainIdList, record, host);
                }
                if (cnameList.size() > 0) {
                    logger.info("----------执行S3cname--------");
                    cname(idList, cnameList, domainList, domainIdMap);
                }

            } else {
                // 拆分cname
                if (cnameList.size() > 0) {
                    logger.info("----------执行cname--------");
                    cname(idList, cnameList, domainList, domainIdMap);
                }
                if (needDns) {
                    logger.info("----------执行dns--------");
                    dns(domainIdList, record, host);
                }
            }

            logger.info("----dnsResult2：{},----isOk2:{},-----isDnsOk:{}", dnsResult, isOk, isDnsOk);
        } else {
            remark = "没有成功购买的域名，无需解析dns";
        }

        if (isOk && isDnsOk) {
            dnsResult = true;
        } else {
            dnsResult = false;
        }

        //获取流程任务节点表单
        FormService formServcie = ApplicationContextUtil.getObject(FormService.class);
        FormEntity formEntity = formServcie.findByModelKeyAndNodeId(modelKey, taskDefinitionKey);
        String configuration = formEntity.getConfiguration();
        JSONArray jsonArray = JSON.parseArray(configuration);

        //拼凑act_log详情内容
        List<Map<String, Object>> detail = new ArrayList<Map<String, Object>>();
        Map<String, Object> status = new HashMap<String, Object>();
        status.put("status", taskName);
        detail.add(status);

        for (Object obj : jsonArray) {
            Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
            Object idField = paramForm.get("idField");
            if (ObjectUtils.isEmpty(idField)) {
                return;
            }
            Map<String, Object> param = new HashMap<String, Object>();
            param.put("id", idField.toString());
            param.put("name", paramForm.get("name"));
            if (("dnsResult").equals(String.valueOf(idField))) {
                param.put("value", dnsResult);
            } else if (("remark").equals(String.valueOf(idField))) {
                param.put("value", remark);
            } else {
                param.put("value", null);
            }
            detail.add(param);
        }

        //提交任务日志
        ActLogEntity actLogEntity = new ActLogEntity();
        actLogEntity.setUserName(userName);
        actLogEntity.setProcessInstanceId(processInstanceId);
        actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
        actLogEntity.setDetail(JSON.toJSONString(detail));
        actLogEntity.setOperateTime(new Date());
        ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
        actLogService.save(actLogEntity);

        //提交任务节点
        TaskService taskServcie = ApplicationContextUtil.getObject(TaskService.class);
        taskServcie.claim(taskId, userName);
        Map<String, Object> params = new HashMap<String, Object>();

        params.put("remark", remark);
        params.put("dnsResult", dnsResult);

        params.put("cdnType", domainType);
        taskServcie.complete(taskId, params);
        logger.info("======================自动配置DNS结束======================");
    }

    //拆分cname
    private void cname(List<Integer> idList, List<Map<String, Object>> cnameList, List<String> domainList, Map<String, String> domainIdMap) {

        String cnameUrl = "/v2/hy_waf/batch_cname/";
        Map<String, Object> cnameMap = new HashMap<>();

        cnameMap.put("batch_cname_data", cnameList);
        logger.info("------------------cname拆分参数:{}", cnameMap);

        String result = CMDBUtil.executeApiRequest("domain2", cnameUrl, "POST", cnameMap);
        logger.info("------------------cname拆分result:{}", result);

        JSONObject resultObject = JSON.parseObject(result);
        String cnameId = "";

        if (resultObject.getIntValue("code") == 0) {
            cnameId = resultObject.getString("data");
            try {
                boolean searchFlag = true;
                int searchTime = 0;
                //查询拆分情况
                while (searchFlag) {
                    if (searchTime > 30) {

                        logger.info("-------------超过最大查询次数，结束查询：{}", searchTime);

                        remark = "超过最大查询次数";

                        searchFlag = false;
                    }
                    Thread.sleep(5000);
                    //查询批量申请cname的结果
                    String searchResult = CMDBUtil.getApiValue("domain2", "/v2/hy_waf/batch_cname/?task_id=" + cnameId);
                    logger.info("---------searchResult:{}", searchResult);
                    searchTime++;

                    logger.info("*************重试第{}次", searchTime);

                    JSONObject searchObject = JSON.parseObject(searchResult);

                    JSONObject dataObject = JSON.parseObject(searchObject.getString("data"));

                    logger.info("***************************重试结果：" + searchResult);
                    if (searchObject.getIntValue("code") == 0) {
                        if (dataObject.getIntValue("status") == 0) {//未完成，继续查询
                            continue;
                        }

                        if (dataObject.getIntValue("status") == 1) {//已完成
                            searchFlag = false;
                            JSONObject successObject = JSON.parseObject(dataObject.getString("success"));
                            //证书池服务层
                            CertificatePoolService certificatePoolService = ApplicationContextUtil.getObject(CertificatePoolService.class);

                            //并行流去优化时间问题
                            domainList.parallelStream().forEach(domainStr -> {

                                String domain = domainStr.substring(domainStr.indexOf(".") + 1);
                                logger.info("------------------dns domain:{}", domain);

                                JSONObject domainObject = JSON.parseObject(successObject.getString(domain));
                                logger.info("------------domainObject:{},domain:{}", domainObject, domainStr);

                                if (domainObject == null) {
//                                    isOk = false;
                                    if (StringUtils.isEmpty(remark)) {
                                        remark = " " + domainStr + "拆分cname失败，返回数据为空";
                                    } else {
                                        remark += " " + domainStr + "拆分cname失败，返回数据为空";
                                    }
                                    
                                    this.updateCertStatus(certificatePoolService,domainStr);

                                } else {

                                    JSONArray successArray = JSON.parseArray(domainObject.getString("success"));
                                    logger.info("**************************succes:" + successArray);

                                    JSONArray failArray = JSON.parseArray(domainObject.getString("fail"));
                                    logger.info("**************************fail:" + failArray);

                                    if (failArray.size() == 0 && successArray.size() > 0) {
                                        String domainId = domainIdMap.get(domain);
                                        //获取cname
                                        String planUrl = "/v2/cdn_prepares/?domain_id=" + domainId + "&vid=" + idList.get(0);

                                        try {
                                            Thread.sleep(3000);
                                        } catch (InterruptedException e) {
                                            e.printStackTrace();
                                        }

                                        String planResult = CMDBUtil.getApiValue("domain2", planUrl);
                                        logger.info("--------------------planResult:{}", planResult);

                                        JSONObject planObject = JSON.parseObject(planResult);
                                        if (planObject.getIntValue("code") == 0) {

                                            String vid = "";
                                            JSONArray planArray = JSON.parseArray(planObject.getString("data"));
                                            for (Object plan : planArray) {
                                                Map<String, Object> planMap = JSON.parseObject(plan.toString(), Map.class);
                                                vid = planMap.get("id").toString();
                                            }
                                            List<String> vidList = new ArrayList<>();
                                            vidList.add(vid);

                                            try {
                                                Thread.sleep(3000);
                                            } catch (InterruptedException e) {
                                                e.printStackTrace();
                                            }

                                            //开启预备解析 -- 切换功能
                                            String openUrl = "/v2/cdn_operate_by_record/";
                                            Map<String, Object> openMap = new HashMap<>();
                                            openMap.put("new_state", 0);
                                            openMap.put("old_state", 4);
                                            openMap.put("r_id_list", vidList);
                                            logger.info("------------------开启预备解析参数:{}", openMap);
                                            String openResult = CMDBUtil.executeApiRequest("domain2", openUrl, "POST", openMap);
                                            logger.info("------------------openResult:{}", openResult);
                                            JSONObject openObject = JSON.parseObject(openResult);
                                            if (openObject.getIntValue("code") == 0) {
                                                dnsResult = true;

                                                try {
                                                    Thread.sleep(5000);
                                                } catch (InterruptedException e) {
                                                    e.printStackTrace();
                                                }
                                                /** 查询开启状态 **/
                                                this.checkOpenResult(openObject, domainStr);
                                                logger.info("----------isOk:" + isOk);
                                            } else {
                                                dnsResult = false;
                                                if (StringUtils.isEmpty(remark)) {
                                                    remark = domainStr + "(拆分cname成功) | (开启预备解析失败)";
                                                } else {
                                                    remark += " " + domainStr + "(拆分cname成功) | (开启预备解析失败)";
                                                }
//                                                isOk = false;
                                            }
                                        }

                                    } else {
                                        dnsResult = true;
                                        isOk = true;
                                        logger.info("-------------  进入失败处理  -----------");

                                        List<Map<String, Object>> failList = (List<Map<String, Object>>) domainObject.get("fail");

                                        logger.info("***************domainType:{}**************failList：{}", domainType, failList);

                                        if (DomainPoolStatusEnum.DOMAIN_TYPE_S3.getCode().equals(domainType)) {

                                            logger.info("*************S3国际开启失败，Cname重复情况处理");

                                            Map<String, Object> domainMap = failList.get(0);

                                            String record = domainMap.get("record").toString();
                                            String domainId = domainMap.get("domain_id").toString();

                                            remark = s3Cdn(domainId, record, remark, cnameList, domainStr);

                                        } else {

                                            for (Map<String, Object> map : failList) {

                                                String vendor_name = map.get("vendor_name").toString();
                                                String msg = map.get("msg").toString();
                                                if (StringUtils.isEmpty(remark)) {
                                                    remark = " " + vendor_name + "：" + msg;
                                                } else {
                                                    remark += " " + vendor_name + "：" + msg;
                                                }
                                            }
                                        }
                                        logger.info("----dnsResult：{},----isOk:{}", dnsResult, isOk);
                                    }
                                }
//                            }
                            });

                            break;
                        }
                    } else {
                        dnsResult = false;
                        isOk = false;
                        logger.info("------ 查询批量申请cname的结果 异常 ------");
                    }
                }
            } catch (Exception e) {
                dnsResult = false;
                remark = e.getMessage();
                isOk = false;
                logger.info("-----拆分cname出现异常!!!!!------");
            }
        }
    }

    /**
     *   查询开启状态
     * @param openObject
     */
    public void checkOpenResult(JSONObject openObject, String domainStr){
        boolean flag = true;
        int time = 0;
        while (flag){
            if (time >= 3){
                flag = false;
                logger.info("查询次数过多结束------------");
            }
            //查询开启状态
            String openSearchUrl = "/v2/cdn_operate_by_record/?r_id=" + openObject.getIntValue("r_id");
            String openSearchResult = CMDBUtil.getApiValue("domain2", openSearchUrl);
            JSONObject openSearchObject = JSON.parseObject(openSearchResult);

            logger.info("------------------openSearchObject:{}", openSearchObject);
            time++;
            Map<String, Object> openSearchMap = new HashMap<>();
            if (openSearchObject.getIntValue("code") == 0) {
                openSearchMap = JSON.parseObject(openSearchObject.getString("data"), Map.class);
                if (StringUtils.equals("完成", openSearchMap.get("state").toString()) && (int) openSearchMap.get("fail_count") == 0) {
                    flag = false;
                    remark += " " + domainStr + "| (拆分cname成功) | (开启预备解析成功)";
                    logger.info("--------- " + domainStr + "| (拆分cname成功) | (开启预备解析成功)");
                }else if (StringUtils.equals("进行中", openSearchMap.get("state").toString())){
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    continue;
                }else {
                    //  失败的情况
                    remark += " " + domainStr + "该域名开启DNS状态为：" + openSearchMap.get("state").toString();
                    logger.info(" " + domainStr + "该域名开启DNS状态为：" + openSearchMap.get("state").toString());
                }
            } else {
                if (StringUtils.isEmpty(remark)) {
                    remark =  domainStr + "(拆分cname成功) | (开启预备解析失败)";
                } else {
                    remark += " " + domainStr + "| (拆分cname成功) | (开启预备解析失败)";
                }
//                isOk = false;
            }
        }
    }



    private void dns(List<String> domainIdList, List<String> record, List<String> cname) {
        String questMethod = "POST";
        String url = "/v2/records/";
        String result = "";
        try {
            for (int i = 0; i < domainIdList.size(); i++) {
                Map<String, Object> paramMap2 = new HashedMap<>();
                paramMap2.put("typ", "CNAME");
                paramMap2.put("record", record.get(i));
                paramMap2.put("value", cname.get(i));
                paramMap2.put("domain_id", domainIdList.get(i));
                paramMap2.put("ISPViewID", 327); //线路
                //paramMap2.put("ttl",600);
                logger.info("----------------------解析CNAME paramMap2:" + paramMap2);

                result = CMDBUtil.executeApiRequest("domain2", url, questMethod, paramMap2);

                JSONObject jsonObject = JSON.parseObject(result);

                logger.info("----------------------解析CNAME结果 :" + paramMap2);
                if (jsonObject.getIntValue("code") == 0) {
                    dnsResult = true;
                    remark += "| " + jsonObject.get("msg");

//    /**
//     * 配置失败修改证书池状态
//     *
//     * @param certificatePoolService
//     * @param domain
//     */
//    //TODO 对于开启dns来说，如果失败了那么只需要手动开启即可，而且该域名也是处于可使用状态，而且最终是否可用取决于最后的域名检测节点
//    private void updateCertStatus(CertificatePoolService certificatePoolService, String domain) {
//        CertificateEntity cert = certificatePoolService.findByHostDomain(domain);
//        cert.setStatus(3);
//        certificatePoolService.save(cert);
//    }


                } else {
                    dnsResult = false;
                    remark += "| " + jsonObject.getString("msg");
                    isDnsOk = false;
                }
            }

        } catch (Exception e) {
            dnsResult = false;
            remark += "| 接口数据返回格式异常";
            logger.info("------" + e.getStackTrace());
            isDnsOk = false;
        }

        logger.info("======================result======================" + result);
    }

    private void s3Dns(List<String> cdnNameList, List<Map<String, Object>> inlandParamList, Map<String, String> idDomainMap, List<String> domainIdList, List<String> record, List<String> host) {
        CdnetworkService cdnetworkService = ApplicationContextUtil.getObject(CdnetworkService.class);

        String questMethod = "POST";
        String url = "/v2/records/";
        String result = "";

        try {
            //适用于金山和腾讯只存在其中一个
            for (String cdnName : cdnNameList) {
                logger.info("*************************s3Dns开始:" + cdnName);

                if (cdnName.equals("txCloud") || cdnName.equals("ksCloud")) {
                    //有金山云与腾讯云时
                    if (inlandParamList.size() > 0) {
                        for (Map<String, Object> paramMap2 : inlandParamList) {
                            logger.info("*********************{}:DNS inlandParamMap2:{}", cdnName, paramMap2);

                            result = CMDBUtil.executeApiRequest("domain2", url, questMethod, paramMap2);
                            JSONObject jsonObject = JSON.parseObject(result);
                            logger.info("**************{},dns结果：{}", cdnName, jsonObject);

                            if (jsonObject.getIntValue("code") == 0) {
                                dnsResult = true;
                                remark += "|S3 " + cdnName + jsonObject.get("msg");

                            } else {
                                dnsResult = false;
                                remark += "|S3 " + cdnName + jsonObject.getString("msg");
                                isDnsOk = false;
                            }
                        }
                    }
                }
            }
            for (String cdnName : cdnNameList) {
                logger.info("****************s3cdn厂商:" + cdnName);
                if (cdnName.equals("cdnetworks")) {

                    for (int i = 0; i < domainIdList.size(); i++) {
                        Map<String, Object> paramMap2 = new HashedMap<>();
                        paramMap2.put("typ", "CNAME");
                        paramMap2.put("record", record.get(i));
                        paramMap2.put("value", host.get(i));
                        paramMap2.put("domain_id", domainIdList.get(i));
                        paramMap2.put("ISPViewID", 325);
                        //paramMap2.put("ttl",600);
                        logger.info("------DNS paramMap2:" + paramMap2);
                        result = CMDBUtil.executeApiRequest("domain2", url, questMethod, paramMap2);
                        JSONObject jsonObject = JSON.parseObject(result);
                        if (jsonObject.getIntValue("code") == 0) {
                            String result2 = cdnetworkService.getBack2OriginReWrite(idDomainMap.get(domainIdList.get(i)));
                            JSONObject jb = JSON.parseObject(result2);
                            Map<String, Object> response = (Map<String, Object>) jb.get("response");
                            String code = response.get("code").toString();
                            if (!"0".equals(code)) {
                                logger.info("cdnetworks的回源协议更改失败！！");
                                remark += " " + idDomainMap.get(domainIdList.get(i)) + "cdnetworks的回源协议更改失败！！";
                            }
                            dnsResult = true;
                            remark += "| " + jsonObject.get("msg");


                        } else {
                            dnsResult = false;
                            remark += "| " + jsonObject.getString("msg");
                            isDnsOk = false;
                        }
                    }
                } else if (!cdnName.equals("txCloud") && !cdnName.equals("ksCloud") && !cdnName.equals("云盾")) {
                    logger.info("------------非国内与cdnetworks----------");
                    for (int i = 0; i < domainIdList.size(); i++) {

                        Map<String, Object> paramMap2 = new HashedMap<>();

                        paramMap2.put("typ", "CNAME");
                        paramMap2.put("record", record.get(i));
                        paramMap2.put("value", host.get(i));
                        paramMap2.put("domain_id", domainIdList.get(i));
                        paramMap2.put("ISPViewID", 325);
                        //paramMap2.put("ttl",600);
                        logger.info("------DNS paramMap2:" + paramMap2);

                        result = CMDBUtil.executeApiRequest("domain2", url, questMethod, paramMap2);

                        JSONObject jsonObject = JSON.parseObject(result);

                        logger.info("*********************DNS执行结果：" + jsonObject);

                        if (jsonObject.getIntValue("code") == 0) {

                            dnsResult = true;

                            remark += "| " + cdnName + jsonObject.get("msg");

                        } else {
                            dnsResult = false;

                            remark += "| " + cdnName + jsonObject.getString("msg");

                            isDnsOk = false;
                        }
                    }
                }

            }
        } catch (Exception e) {
            dnsResult = false;
            remark += "| 接口数据返回格式异常";
            logger.info("------" + e.getStackTrace());
            isDnsOk = false;
        }

        logger.info("======================result======================" + result);
    }

    private String s3Cdn(String domainId, String record, String remark, List<Map<String, Object>> cnameList, String domainStr) {
        String url = "/v2/records/";

        try {
            Map<String, Object> paramMap2 = new HashedMap<>();

            logger.info("**************domainId:" + domainId);
            //todo  vid
            List<String> vendorList = (List<String>) cnameList.get(0).get("vendor_list");
            String vidName = vendorList.get(0);
            String vid = "";
            List<String> vidList = new ArrayList<>();
            vidList.add("102");
            vidList.add("108");
            vidList.add("86");
            if (vidName.equals("DC-hk")) {
                vid = "102";
            }
            if (vidName.equals("DC-jp")) {
                vid = "108";
            }
            if (vidName.equals("支付-us")) {
                vid = "86";
            }
            //去除主
            vidList.remove(vid);


            String planUrl = "/v2/cdn_prepares/?domain_id=" + domainId + "&vid=" + vid;
            String cnamePlan = getCname(planUrl);

            logger.info("************S3国际cnamePlan：" + cnamePlan);
            paramMap2.put("value", cnamePlan);
            paramMap2.put("typ", "CNAME");
            paramMap2.put("record", record);
            paramMap2.put("domain_id", domainId);
            paramMap2.put("ISPViewID", 325); //线路
            logger.info("-----------s3Cdn-----------解析CNAME paramMap2:" + paramMap2);

            String result = CMDBUtil.executeApiRequest("domain2", url, "POST", paramMap2);

            JSONObject jsonObject = JSON.parseObject(result);

            logger.info("---------------s3Cdn-------解析CNAME结果 :" + jsonObject);
            if (jsonObject.getIntValue("code") == 0) {
                dnsResult = true;
                remark += "| " + jsonObject.get("msg");

            } else {
                dnsResult = false;
                remark += "| " + jsonObject.getString("msg");
                isDnsOk = false;
            }


            /**配置云盾预案**/
            //构建配置预案参数
            for (String v : vidList) {
                //查询cname
                String pUrl = "/v2/cdn_prepares/?domain_id=" + domainId + "&vid=" + v;
                String planCname = getCname(pUrl);
                //补全cname参数
                paramMap2.put("value", planCname);
                //
                String yunDunPlanUrl = "/v2/cdn_prepares/";
                logger.info("-----------云盾预案参数paramMap2:" + paramMap2);
                String re = CMDBUtil.executeApiRequest("domain2", yunDunPlanUrl, "POST", paramMap2);

                JSONObject jb = JSON.parseObject(re);
                if (jb.getIntValue("code") == 0) {
                    remark += "| " + jb.getString("msg");
                    logger.info("域名" + domainStr + ":" + jb.getString("msg"));
                }
            }


        } catch (Exception e) {
            dnsResult = false;
            remark += "| 接口数据返回格式异常";
            logger.info("------" + e.getStackTrace());
            isDnsOk = false;
        }
        return remark;
    }

    public String getCname(String url) {
//{"data":[{"id":2025910,"record":"8ex2sx","typ":"CNAME","value":"f5j87v4.com.passddos.com.",
// "state":4,"ttl":60,"mx":1,"ISPViewID":327,"update_user":"oa_token","created_at":"2024-05-27 15:30:25",
// "updated_at":"2024-05-27 15:30:25","description":null,"vid":102,"ISPView":"aws-\u7b80\u5355\u8def\u7531"}],"count":1,"code":0}
        String planResult = CMDBUtil.getApiValue("domain2", url);

        logger.info("------------url:{}--------planResult:{}", url, planResult);

        String cname = "";

        JSONObject planObject = JSON.parseObject(planResult);

        if (planObject.getIntValue("code") == 0) {

            JSONArray planArray = JSON.parseArray(planObject.getString("data"));
            logger.info("*******************解析planArray:" + planArray);

            for (Object plan : planArray) {
                Map<String, Object> planMap = JSON.parseObject(plan.toString(), Map.class);
                cname = planMap.get("value").toString();
            }

        }

        logger.info("**************s3***真正解析的cname：{}" + cname);

        return cname;
    }

    /**
     * 配置失败修改证书池状态
     *
     * @param certificatePoolService
     * @param domain
     */
    private void updateCertStatus(CertificatePoolService certificatePoolService, String domain) {
        CertificateEntity cert = certificatePoolService.findByHostDomain(domain);
        cert.setStatus(3);
        certificatePoolService.save(cert);
    }
}