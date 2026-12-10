package com.yabo.domainsPool.tklistener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.DomainPoolStatusEnum;
import com.yabo.domainsPool.forest.TencentClient;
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

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.*;

public class DNSAutoConfigListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());
    private boolean dnsResult = false;
    private boolean isOk = true;
    private boolean isDnsOk = true;
    String remark = "";
    Integer domainType = 0;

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

        try {
            //查询域名的方法
            result = CMDBUtil.executeApiRequest("domain2", url, "GET", parmMap);

            JSONObject jsonObject = JSON.parseObject(result);

            logger.info("---------------域名查询result:{}", result);

            JSONArray resultArray2 = JSON.parseArray(jsonObject.getString("data"));
            for (int i = 0; i < resultArray2.size(); i++) {
                Map<String, Object> paramForm = JSON.parseObject(resultArray2.get(i).toString(), Map.class);
                domainIdList.add(paramForm.get("id").toString());
                domainIdMap.put(paramForm.get("name").toString(), paramForm.get("id").toString());
                idDomainMap.put(paramForm.get("id").toString(), paramForm.get("name").toString());
            }

            logger.info("------------------domainIdList:{},domainIdMap:{}", domainIdList, domainIdMap);

        } catch (Exception e) {
            logger.info("------" + "查询自动创建机器调用混合云结果异常");
        }

        if (StringUtils.isNotEmpty(domain)) {
            List<Integer> idList = new ArrayList<>();
            logger.info("**************主解析结果dnsDataList:" + dnsDataList);

            for (Object dnsData : dnsDataList) {
                Map<String, Object> paramForm = JSON.parseObject(dnsData.toString(), Map.class);
                logger.info("--------------paramForm:{}", paramForm);

                Map<String, Object> cnameData = new HashMap<>();
                cnameData.put("domain_name", paramForm.get("domain").toString());
                cnameData.put("record", "*");
                cnameData.put("vendor_list", paramForm.get("vendor_list")); //线路
                cnameList.add(cnameData);

                int vendorId = Integer.parseInt(paramForm.get("vendor_id").toString()); //102
                if (!idList.contains(vendorId)) {
                    idList.add(vendorId);
                }
                cdnNameList.add(paramForm.get("cdn_name").toString());

            }

            // 拆分cname
            if (cnameList.size() > 0) {
                cname(idList, cnameList, domainList, domainIdMap);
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


    private void cname(List<Integer> idList, List<Map<String, Object>> cnameList, List<String> domainList, Map<String, String> domainIdMap) {
        //批量生产cname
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

                            //并行流去优化时间问题
                            domainList.parallelStream().forEach(domainStr -> {

                                String domain = domainStr;
                                logger.info("------------------dns domain:{}", domain);

                                JSONObject domainObject = JSON.parseObject(successObject.getString(domain));
                                logger.info("------------domainObject:{},domain:{}", domainObject, domainStr);

                                if (domainObject == null) {
                                    isOk = false;
                                    if (StringUtils.isEmpty(remark)) {
                                        remark = "拆分cname失败，返回数据为空";
                                    } else {
                                        remark += "拆分cname失败，返回数据为空";
                                    }
                                } else {

                                    JSONArray successArray = JSON.parseArray(domainObject.getString("success"));
                                    logger.info("**************************succes:" + successArray);

                                    JSONArray failArray = JSON.parseArray(domainObject.getString("fail"));
                                    logger.info("**************************fail:" + failArray);

                                    if (failArray.size() == 0 && successArray.size() > 0) {
                                        String domainId = domainIdMap.get(domain);


                                        /**  主  **/
                                        //获取cname
                                        String cameUrl = "/v2/cdn_prepares/?domain_id=" + domainId + "&vid=" + 121; //TK-JP
                                        String cname = getCname(cameUrl);
                                        //开启 配置
                                        String url = "/v2/records/";
                                        Map<String, Object> param = new HashMap<>();
                                        param.put("domain_id", domainId);
                                        param.put("typ", "CNAME");
                                        param.put("value", cname);
                                        param.put("record", "*");
                                        logger.info("-----------TK - param:" + param);

                                        String tkResult = CMDBUtil.executeApiRequest("domain2", url, "POST", param);
                                        JSONObject jsonObject = JSON.parseObject(tkResult);

                                        logger.info("---------------TK-------配置CNAME结果 :" + jsonObject);
                                        if (jsonObject.getIntValue("code") == 0) {
                                            dnsResult = true;
                                            remark += "| " + jsonObject.get("msg");

                                        } else {
                                            dnsResult = false;
                                            remark += "| " + jsonObject.getString("msg");
                                            isDnsOk = false;
                                        }
                                        //----------------------配置IP--------------------------
                                        //获取ip记录值
                                        InetAddress ipAddress = null;
                                        try {
                                            ipAddress = InetAddress.getByName(cname);
                                        } catch (UnknownHostException e) {
                                            e.printStackTrace();
                                        }
                                        String ip = ipAddress.getHostAddress();
                                        Map<String, Object> ipParam = new HashMap<>();
                                        ipParam.put("domain_id", domainId);
                                        ipParam.put("typ", "A");
                                        ipParam.put("value", ip);
                                        ipParam.put("record", "@");
                                        logger.info("-----------TK-IP param:" + ipParam);
                                        String tkIpResult = CMDBUtil.executeApiRequest("domain2", url, "POST", ipParam);
                                        JSONObject ipObject = JSON.parseObject(tkIpResult);

                                        logger.info("---------------s3Cdn-------解析CNAME结果 :" + ipObject);
                                        if (ipObject.getIntValue("code") == 0) {
                                            dnsResult = true;
                                            remark += "| " + ipObject.get("msg");

                                        } else {
                                            dnsResult = false;
                                            remark += "| " + ipObject.getString("msg");
                                            isDnsOk = false;
                                        }


//                                        /**  备  **/
//                                        //获取cname
//                                        String planUrl = "/v2/cdn_prepares/?domain_id=" + domainId + "&vid=" + 11;
//                                        String planCname = getCname(planUrl);
//                                        //补全cname参数
//                                        param.put("value", planCname);
//                                        //预案 配置
//                                        String yunDunPlanUrl = "/v2/cdn_prepares/";
//                                        logger.info("-----------TK云盾预案参数paramMap2:" + param);
//                                        String res = CMDBUtil.executeApiRequest("domain2", yunDunPlanUrl, "POST", param);
//                                        JSONObject jb = JSON.parseObject(res);
//                                        if (jb.getIntValue("code") == 0) {
//                                            remark += "| " + jb.getString("msg");
//                                            logger.info("域名" + domainStr + ":" + jb.getString("msg"));
//                                        }
//                                        //----------------------配置IP--------------------------
//                                        //获取ip记录值
//                                        InetAddress planIpAddress = null;
//                                        try {
//                                            planIpAddress = InetAddress.getByName(planCname);
//                                        } catch (UnknownHostException e) {
//                                            e.printStackTrace();
//                                        }
//                                        String planIp = planIpAddress.getHostAddress();
//
//                                        ipParam.put("value", planIp);
//
//                                        logger.info("-----------TK-IP param:" + ipParam);
//                                        String planTkIpResult = CMDBUtil.executeApiRequest("domain2", url, "POST", ipParam);
//                                        JSONObject planIpObject = JSON.parseObject(planTkIpResult);
//
//                                        logger.info("---------------s3Cdn-------解析CNAME结果 :" + planIpObject);
//                                        if (planIpObject.getIntValue("code") == 0) {
//                                            dnsResult = true;
//                                            remark += "| " + planIpObject.get("msg");
//
//                                        } else {
//                                            dnsResult = false;
//                                            remark += "| " + planIpObject.getString("msg");
//                                            isDnsOk = false;
//                                        }


                                    } else {
                                        dnsResult = true;
                                        isOk = true;
                                        logger.info("-------------  进入失败处理  -----------");

                                        List<Map<String, Object>> failList = (List<Map<String, Object>>) domainObject.get("fail");

                                        logger.info("***************domainType:{}**************failList：{}", domainType, failList);


                                        for (Map<String, Object> map : failList) {

                                            String vendor_name = map.get("vendor_name").toString();
                                            String msg = map.get("msg").toString();
                                            if (StringUtils.isEmpty(remark)) {
                                                remark = " " + vendor_name + "：" + msg;
                                            } else {
                                                remark += " " + vendor_name + "：" + msg;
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
                    }
                }
            } catch (Exception e) {
                dnsResult = false;
                remark = e.getMessage();
                isOk = false;
            }
        }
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
}
