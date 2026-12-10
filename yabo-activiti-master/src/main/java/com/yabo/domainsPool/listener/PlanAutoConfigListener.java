package com.yabo.domainsPool.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.DomainPoolStatusEnum;
import com.yabo.domainsPool.forest.TencentClient;
import com.yabo.domainsPool.service.CdnetworkService;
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
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;

/**
 * 自动配置预案
 */
public class PlanAutoConfigListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());
    private boolean isOk = true;
    private boolean isDnsOk = true;
    boolean planResult = false;
    String remark = "";
    Integer domainType = 0;
    String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
    String domain2Url = ConfigurationPrestrain.configurations.get("domain.pool.domain2");

    TencentClient tencentClient = ApplicationContextUtil.getObject(TencentClient.class);
    CdnetworkService cdnetworkService = ApplicationContextUtil.getObject(CdnetworkService.class);

    @Override
    public void notify(DelegateTask delegateTask) {
        logger.info("======================自动配置预案开始======================");

        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();

        String taskId = delegateTask.getId();
        String userName = "流程系统";
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskName = delegateTask.getName();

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

        //获取域名购买内容：CDN节点
        ActLogService actLogService3 = ApplicationContextUtil.getObject(ActLogService.class);
        List<ActLogEntity> initActLogList3 = actLogService3.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node4");
        ActLogEntity initActLog3 = initActLogList3.get(0);

        List<Object> detailArr3 = JSONObject.parseArray(initActLog3.getDetail());
        logger.info("------------- 预案 detailArr:" + detailArr3);

        JSONArray planDataList = new JSONArray();

        String domain = "";
        List<String> prepareTextList = new ArrayList<String>();

        List<String> domainList = new ArrayList<>();
        List<Map<String, Object>> cnameList = new ArrayList<>();

        for (Object detail : detailArr3) {
            Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
            if (StringUtils.equals("planDomainList", (String) paramForm.get("id"))) {
                domain = paramForm.get("value").toString();
                domainList = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
            }
            if (StringUtils.equals("planTextList", (String) paramForm.get("id"))) { //cnameList
                prepareTextList = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
            }
            //预案数据
            if (StringUtils.equals("planDataList", (String) paramForm.get("id"))) {
                planDataList = JSON.parseArray(paramForm.get("value").toString());
            }
        }

        logger.info("-------------planDomainList-----domain:" + domain);
        ArrayList<String> failDomainList = new ArrayList<>();
        if (StringUtils.isNotEmpty(domain)) {
            boolean needPlan = false;

            boolean isS3 = false;
            for (Object planData : planDataList) {
                Map<String, Object> paramForm = JSON.parseObject(planData.toString(), Map.class);
                //云盾需要拆分cname
                if (StringUtils.equals("云盾", paramForm.get("cdn_name").toString())) {

                    Map<String, Object> cnameData = new HashMap<>();
                    cnameData.put("domain_name", paramForm.get("domain").toString().substring(paramForm.get("domain").toString().indexOf(".") + 1));
                    cnameData.put("record", paramForm.get("host"));
                    cnameData.put("vendor_list", paramForm.get("vendor_list"));

                    logger.info("--------云盾预案cnameData:{}", cnameData);
                    cnameList.add(cnameData);
                } else {//走预案流程
                    needPlan = true;
                }

                if (DomainPoolStatusEnum.DOMAIN_S3_TX.getMsg().equals(paramForm.get("cdn_name").toString()) || DomainPoolStatusEnum.DOMAIN_S3_KS.getMsg().equals(paramForm.get("cdn_name").toString())) {
                    isS3 = true;
                }
            }
            if (cnameList.size() > 0) {

                cname(cnameList, domainList, failDomainList);
            }

            logger.info("----------------needPlan:{}", needPlan);

            if (needPlan) {

                if (isS3) {
                    s3Plan(domain, prepareTextList, failDomainList);
                } else {
                    plan(domain, prepareTextList, failDomainList);
                }
            }

        } else {
            remark = "没有成功购买的域名，无需预案";
            isDnsOk = false;
            isOk = false;
        }

        logger.info("-----isok:{},isdnsOk:{}", isOk, isDnsOk);

        if (isOk && isDnsOk) {
            planResult = true;
        } else {
            planResult = false;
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
            if (("planResult").equals(String.valueOf(idField))) {
                param.put("value", planResult);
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
//		params.put("buyOrderNo", buyOrderNo);
        params.put("remark", remark);
        //就算预案不成功，如果有 主配置存在也算成功
        params.put("planResult", true);
        logger.info("-----------------预案cdn配置结果为：" + planResult);
        taskServcie.complete(taskId, params);
        logger.info("======================自动配置预案结束======================");
    }

    private void plan(String domain, List<String> prepareTextList, List<String> failDomainList) {

        logger.info("***************进入Plan，domain：{}", domain);

        Map<String, Object> parmMap = new HashedMap<>();
        parmMap.put("search", domain);
        String url = "/v2/domains/";
        String result = "";
        List<String> domainIdList = new ArrayList<String>();
        try {
            result = CMDBUtil.executeApiRequest("domain2", url, "GET", parmMap);
            JSONObject jsonObject = JSON.parseObject(result);
            JSONArray resultArray2 = JSON.parseArray(jsonObject.getString("data"));
            String[] domainId = new String[resultArray2.size()];
            for (int i = 0; i < resultArray2.size(); i++) {
                Map<String, Object> paramForm = JSON.parseObject(resultArray2.get(i).toString(), Map.class);
                domainIdList.add(paramForm.get("id").toString());
                domainId[i] = paramForm.get("id").toString();
            }
            logger.info("------------------plan domainIdList" + domainIdList);
        } catch (Exception e) {
            logger.info("------" + "查询自动创建机器调用混合云结果异常3");
        }
        String questMethod = "POST";
        url = "/v2/cdn_prepares_batch/";

        Map<String, Object> paramMap2 = new HashedMap<>();
        paramMap2.put("lines", prepareTextList);
        paramMap2.put("cover", "1");
        paramMap2.put("domain_id_list", domainIdList);
        logger.info("------预案参数 paramMap:" + paramMap2);
        try {
            result = CMDBUtil.executeApiRequest("domain2", url, questMethod, paramMap2);
        } catch (Exception e) {
            isDnsOk = false;
            logger.info("------" + "查询自动创建机器调用混合云结果异常3");
        }
        logger.info("======================plan result======================" + result);
        JSONObject jsonObject = JSON.parseObject(result);
        if (jsonObject.getIntValue("code") == 0) {
            JSONObject resultObject = JSON.parseObject(jsonObject.getString("data"));
            JSONArray objArray = JSON.parseArray(resultObject.getString("succsess"));
            for (Object obj : objArray) {
                Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                if (StringUtils.equals("添加成功", paramForm.get("message").toString())) {
                    planResult = true;
                    remark += "| " + paramForm.get("message");
                }
            }
            if (objArray.size() == 0) {
                JSONArray objArray2 = JSON.parseArray(resultObject.getString("failed"));
                for (Object obj : objArray2) {
                    Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                    remark += "| " + paramForm.get("message");
                }
                isDnsOk = false;
                failDomainList.addAll(domainIdList);
            }
            logger.info("------行服务器自动部署查询结果任务，resultObject：" + resultObject);
        } else {
            isDnsOk = false;
            failDomainList.addAll(domainIdList);
            remark += "| " + jsonObject.getString("msg");
        }
    }

    private void s3Plan(String domain, List<String> prepareTextList, List<String> failDomainList) {

        logger.info("***************s3Plan-----domain：{} ", domain);

        String s3Url = "/v2/cdn_prepares";

        for (String prepareText : prepareTextList) {

            logger.info("********************prepareText:" + prepareText);

            String[] domains = domain.split(",");

            String domainID = "";

            String result = "";

            String domainName = "";

            for (String str : domains) {

                logger.info("****************domain:" + str);

                if (prepareText.contains(str)) {

                    logger.info("***************s3Plan域名：" + str);
                    Map<String, Object> resultDoumain = tencentClient.getDomainId(str, token, domain2Url);

                    List<Map> data = (List<Map>) resultDoumain.get("data");

                    Map<String, Object> domainMap = data.get(0);

                    domainID = domainMap.get("id").toString();

                    domainName = str;

                }
            }
            logger.info("***************domianID:" + domainID);

            String[] pts = prepareText.split(" "); //hoyenlacity.com f7s327 CNAME f7s327.hoyenlacity.com.cdn.dnsv1.com 60 326 cdnName

            String host = pts[1];

            String valueCname = pts[3];

            Integer ISPViewID = Integer.parseInt(pts[5]);

            String cdnName = pts[6];

            Map<String, Object> map = new HashMap<>();

            map.put("domain_id", domainID);

            map.put("record", host);

            map.put("ISPViewID", ISPViewID);     //325 326

            map.put("value", valueCname);

            map.put("typ", "CNAME");

            try {

                logger.info("****************************S3{}预案调用接口：{},参数：{}", cdnName, s3Url, map);

                result = CMDBUtil.executeApiRequest("domain2", s3Url, "POST", map);

            } catch (Exception e) {
                isDnsOk = false;
                logger.info("-----**********S3预案调用接口失败！");

                isDnsOk = false;
                failDomainList.add(domainName);
                remark += "|exception ";
                continue;
            }

            logger.info("======================S3plan result======================" + result);

            JSONObject jsonObject = JSON.parseObject(result);
            if (jsonObject.getIntValue("code") == 0) {

                if (StringUtils.isEmpty(jsonObject.getString("data"))) {
                    planResult = true;

                    remark += "| " + cdnName + jsonObject.get("msg");

                } else {
                    JSONObject resultObject = JSON.parseObject(jsonObject.getString("data"));

                    JSONArray objArray = JSON.parseArray(resultObject.getString("succsess"));
                    for (Object obj : objArray) {
                        Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                        if (StringUtils.equals("添加成功", paramForm.get("message").toString())) {
                            planResult = true;
                        }
                        remark += "| " + cdnName + paramForm.get("message");
                    }
                    if (objArray.size() == 0) {
                        JSONArray objArray2 = JSON.parseArray(resultObject.getString("failed"));
                        for (Object obj : objArray2) {
                            Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                            remark += "| " + cdnName + paramForm.get("message");
                        }
                        isDnsOk = false;
                        failDomainList.add(domainName);
                    }
                    logger.info("------s3预案进入解析完成，resultObject：" + resultObject);

                    if (cdnName.equals("cdnetworks")){
                        String result2 = cdnetworkService.getBack2OriginReWrite(domainName);
                        logger.info("cdnetworks回源协议结果：" + result2);
                        JSONObject jb = JSON.parseObject(result2);
                        Map<String,Object> response = (Map<String,Object>) jb.get("response");
                        String code = response.get("code").toString();
                        if (!"0".equals(code)){
                            logger.info("cdnetworks的回源协议更改失败！！");
                            remark +=" " + domainName + "cdnetworks的回源协议更改失败！！";
                        }
                    }
                }

            } else {
                isDnsOk = false;
                failDomainList.add(domainName);
                remark += "| " + cdnName + jsonObject.getString("msg");
            }
        }

    }

    //拆分cname
    private void cname(List<Map<String, Object>> cnameList, List<String> domainList, ArrayList<String> failDomainList) {

        String cnameUrl = "/v2/hy_waf/batch_cname/";
        Map<String, Object> cnameMap = new HashMap<>();
        cnameMap.put("batch_cname_data", cnameList);
        logger.info("------------------cname拆分参数:{}", cnameMap);
        String result = CMDBUtil.executeApiRequest("domain2", cnameUrl, "POST", cnameMap);
        logger.info("------------------cname拆分参数 result:{}", result);
        JSONObject resultObject = JSON.parseObject(result);
        String cnameId = "";
        if (resultObject.getIntValue("code") == 0) {
            cnameId = resultObject.getString("data");
            try {
                boolean searchFlag = true;
                int searchTime = 1;
                //查询拆分情况
                while (searchFlag) {
                    if (searchTime > 10) {
                        logger.info("-------------超过最大查询次数，结束查询：{}", searchTime);
                        searchFlag = false;
                    }
                    Thread.sleep(5000);
                    String searchResult = CMDBUtil.getApiValue("domain2", "/v2/hy_waf/batch_cname/?task_id=" + cnameId);
                    logger.info("---------searchResult:{}", searchResult);
                    searchTime++;
                    JSONObject searchObject = JSON.parseObject(searchResult);
                    JSONObject dataObject = JSON.parseObject(searchObject.getString("data"));
                    if (searchObject.getIntValue("code") == 0) {
                        if (dataObject.getIntValue("status") == 0) {//未完成，继续查询
                            continue;
                        }
                        if (dataObject.getIntValue("status") == 1) {//已完成
                            JSONObject successObject = JSON.parseObject(dataObject.getString("success"));
                            for (String domainStr : domainList) {
                                String domain = domainStr.substring(domainStr.indexOf(".") + 1);
                                logger.info("------------------plan domain:{}", domain);
                                JSONObject domainObject = JSON.parseObject(successObject.getString(domain));
                                logger.info("------domainObject:{},domain:{}", domainObject, domainStr);
                                if (domainObject == null) {
                                    remark = "拆分cname失败,返回数据为空";
                                    logger.info("-------------------拆分cname失败,返回数据为空");
                                    planResult = false;
                                    isOk = false;
                                    failDomainList.add(domain);
                                    if (StringUtils.isEmpty(remark)) {
                                        remark = "拆分cname失败,返回数据为空";
                                    } else {
                                        remark += "拆分cname失败,返回数据为空";
                                    }
                                } else {
                                    JSONArray successArray = JSON.parseArray(domainObject.getString("success"));
                                    JSONArray failArray = JSON.parseArray(domainObject.getString("fail"));
                                    if (failArray.size() == 0 && successArray.size() > 0) {//没有失败的
                                        planResult = true;
                                        remark = "拆分cname成功";
                                        if (StringUtils.isEmpty(remark)) {
                                            remark = "拆分cname成功";
                                        } else {
                                            remark += "拆分cname成功";
                                        }
                                    } else {
                                        planResult = true;
                                        isOk = true;

                                        logger.info("-------------  进入失败处理  -----------");

                                        List<Map<String, Object>> failList = (List<Map<String, Object>>) domainObject.get("fail");

                                        logger.info("***************domainType:{}**************failList：{}", domainType, failList);

                                        if (DomainPoolStatusEnum.DOMAIN_TYPE_S3.getCode().equals(domainType)) {

                                            logger.info("*************S3国际开启失败，Cname重复情况处理");

                                            Map<String, Object> domainMap = failList.get(0);

                                            String record = domainMap.get("record").toString();
                                            String domainId = domainMap.get("domain_id").toString();

                                            remark = s3CdnPlan(domainId, record, remark, cnameList, domainStr);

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
                                        logger.info("----dnsResult：{},----isOk:{}", planResult, isOk);
//
//
//                                        failDomainList.add(domain);
//                                        //remark = "拆分cname失败 ";
//                                        if (StringUtils.isEmpty(remark)) {
//                                            remark = "拆分cname失败";
//                                        } else {
//                                            remark += "拆分cname失败";
//                                        }
                                    }
                                }
                            }
                            break;
                        }
                    } else {
                        planResult = false;
                        isOk = false;
                    }
                }
            } catch (Exception e) {
                planResult = false;
                isOk = false;
//				remark = e.getMessage();
                if (StringUtils.isEmpty(remark)) {
                    remark = e.getMessage();
                } else {
                    remark += e.getMessage();
                }
            }
        }
    }

    private String s3CdnPlan(String domainId, String record, String remark, List<Map<String, Object>> cnameList, String domainStr) {

        try {
            Map<String, Object> paramMap2 = new HashedMap<>();
            paramMap2.put("typ", "CNAME");
            paramMap2.put("record", record);
            paramMap2.put("domain_id", domainId);
            paramMap2.put("ISPViewID", 325); //线路
            logger.info("**************domainId:" + domainId);
            List<String> vidList = new ArrayList<>();
            vidList.add("102"); //DC-hk
            vidList.add("108"); //DC-jp
            vidList.add("86");  //支付-us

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
            planResult = false;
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

}