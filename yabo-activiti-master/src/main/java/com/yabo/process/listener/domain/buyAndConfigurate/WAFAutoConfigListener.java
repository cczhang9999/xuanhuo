package com.yabo.process.listener.domain.buyAndConfigurate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.FailedDomainCallbackUtil;
import com.yabo.util.ProcessUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;


/**
 * 自动配置CDN
 */
public class WAFAutoConfigListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());
    private Map<String, String> hostMap = new HashMap<>();
    private Map<String, String> cnameMap = new HashMap<>();

    @Override
    public void notify(DelegateTask delegateTask) {
        logger.info("======================自动配置WAF开始======================");
        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();

        String taskId = delegateTask.getId();
        String userName = "流程系统";
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskName = delegateTask.getName();
        List<String> resultList = new ArrayList<>();

        Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);

        String wafVendorId = "";//waf账号
        String wafHttpsRedirect = ""; //http强跳
        String wafHttpToUserIp = ""; //http回源
        List<List<String>> originIP = new ArrayList<>(); //回源地址
        String wafNodeType = "";//waf防护资源
        List<String> wafRoutingRules = new ArrayList<>(); //waf路由规则
        List<String> wafHttpPort = new ArrayList<>();//http端口
        List<String> wafHttpsPort = new ArrayList<>();//https端口

        List<String> http2PortList = new ArrayList<>();//https端口
        String wafIsAccessProduct = "";//waf前是否有七层代理（高防/CDN等）
        String wafLoadBalancing = ""; //负载均衡算法
        String wafLogHeadersV = ""; //流量标记key
        String wafLogHeadersK = ""; //流量标记value
        String wafAcScantools = ""; //waf扫描工具封禁
        String wafAcCollaborative = "";//waf协同防御
        List<String> wafType = new ArrayList<>();//协议类型
        List<String> locationId = new ArrayList<>(); //locationId
        boolean http2Port = false;
        List<String> SourceIps = new ArrayList<>();

        Object domainList = mapParam.get("domainList");
        logger.info("******************domainList" + domainList);

        JSONArray resultArray = JSON.parseArray(domainList.toString());
        for (Object result : resultArray) {
            JSONArray objArray = JSON.parseArray(result.toString());
            for (Object obj : objArray) {
                Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                //waf账号
                if (StringUtils.equals("wafVendorId", paramForm.get("id").toString())) {
                    wafVendorId = paramForm.get("vid").toString();
                }
                //http强跳
                if (StringUtils.equals("wafHttpsRedirect", paramForm.get("id").toString())) {
                    if (StringUtils.equals("是", paramForm.get("value").toString())) {
                        wafHttpsRedirect = "1";
                    } else {
                        wafHttpsRedirect = "0";
                    }
                }
                //http回源
                if (StringUtils.equals("wafHttpToUserIp", paramForm.get("id").toString())) {
                    if (StringUtils.equals("是", paramForm.get("value").toString())) {
                        wafHttpToUserIp = "1";
                    } else {
                        wafHttpToUserIp = "0";
                    }
                }
                //originIP 回源地址(主)
                if (paramForm.get("id").toString().indexOf("originIP_") != -1 && paramForm.get("name").toString().indexOf("waf服务器地址") != -1) {
                    List<String> tmpIp = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split("\\n").clone());
                    originIP.add(tmpIp);
                    for (String ip : tmpIp) {

                        //SourceIps去重
                        if (!SourceIps.contains(ip)) {

                            SourceIps.add(ip);

                        }
                    }
                }
                //waf防护资源
                if (StringUtils.equals("wafNodeType", paramForm.get("id").toString())) {
                    wafNodeType = paramForm.get("vid").toString();
                }
                //路由规则
                if (StringUtils.equals("wafRoutingRules", paramForm.get("id").toString())) { //paramForm.get("id").toString().indexOf("wafRoutingRules_") != -1
                    wafRoutingRules.add(paramForm.get("value").toString());
                    locationId.add(paramForm.get("vid").toString());
                    logger.info("---------locationId:{}", locationId, wafRoutingRules);
                }
                //http端口
                if (StringUtils.equals("wafHttpPort", paramForm.get("id").toString())) {
                    wafHttpPort.add(paramForm.get("value").toString());
                }
                //https端口
                if (StringUtils.equals("wafHttpsPort", paramForm.get("id").toString())) {
                    wafHttpsPort.add(paramForm.get("value").toString());
                }
                //waf前是否有七层代理（高防/CDN等)
                if (StringUtils.equals("wafIsAccessProduct", paramForm.get("id").toString())) {
                    if (StringUtils.equals("是", paramForm.get("value").toString())) {
                        wafIsAccessProduct = "1";
                    } else {
                        wafIsAccessProduct = "0";
                    }
                }
                //waf负载均衡算法
                if (StringUtils.equals("wafLoadBalancing", paramForm.get("id").toString())) {
                    wafLoadBalancing = paramForm.get("vid").toString();
                }
                //流量标记value
                if (StringUtils.equals("wafLogHeadersK", paramForm.get("id").toString())) {
                    wafLogHeadersK = paramForm.get("value").toString();
                }
                //流量标记key
                if (StringUtils.equals("wafLogHeadersV", paramForm.get("id").toString())) {
                    wafLogHeadersV = paramForm.get("value").toString();
                }
                //wafAcScantools
                if (StringUtils.equals("wafAcScantools", paramForm.get("id").toString())) {
                    if (StringUtils.equals("是", paramForm.get("value").toString())) {
                        wafAcScantools = "1";
                    } else {
                        wafAcScantools = "0";
                    }
                }
                //wafAcCollaborative
                if (StringUtils.equals("wafAcCollaborative", paramForm.get("id").toString())) {
                    if (StringUtils.equals("是", paramForm.get("value").toString())) {
                        wafAcCollaborative = "1";
                    } else {
                        wafAcCollaborative = "0";
                    }
                }
                //waf协议类型
                if (StringUtils.equals("wafType", paramForm.get("id").toString())) {
                    if (paramForm.get("value").toString().indexOf("HTTP2") != -1) {
                        http2Port = true;
                    }
                }
            }
        }

        logger.info("-----waf originIP：{}", originIP);
        logger.info("------------locationId:{}", locationId);
        boolean wafResult = false;
        StringBuilder remark = new StringBuilder();

        List<String> listDomain = new ArrayList<>();
        JSONArray certIdList = new JSONArray();
        //获取证书购买成功的域名
        ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
        // 获取自动查询购买证书结果节点的返回值
        List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node10");
        ActLogEntity initActLog = initActLogList.get(0);

        List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
        logger.info("---------------waf detailArr:{}", detailArr);

        for (Object detail : detailArr) {
            //购买成功的域名列表
            Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
            if (StringUtils.equals("certBuySuccessList", (String) paramForm.get("id"))) {
                listDomain = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
            }
            //证书id列表
            if (StringUtils.equals("certIdList", (String) paramForm.get("id"))) {
                logger.info("------certIdList；{}", paramForm.get("value"));
                certIdList = JSON.parseArray(paramForm.get("value").toString());
                logger.info("------证书id列表certIdList2；{}", certIdList);
            }
        }
//		if(originIP.size() >= wafRoutingRules.size()) {//回源地址个数少于防护节点个数，报错

        //调用接口，配置waf
        Map<String, Object> paramMap = new HashMap<>();
        Map<String, Object> param2Map = new HashMap<>();
        param2Map.put("ac_scantools", wafAcScantools);
        param2Map.put("ac_collaborative", wafAcCollaborative);
        paramMap.put("vendor_id", wafVendorId); //厂商
        paramMap.put("HttpsRedirect", wafHttpsRedirect); //http强跳
        paramMap.put("HttpToUserIp", wafHttpToUserIp);  //http回源
        paramMap.put("SourceIps", SourceIps); //回源地址列表
        paramMap.put("ClusterType", wafNodeType); //防护资源

        logger.info("----SourceIps:{}", SourceIps);
        List<Map<String, Object>> routingRulesList = new ArrayList<>();
        for (int i = 0; i < wafRoutingRules.size(); i++) {
            Map<String, Object> routingRulesMap = new HashMap<>();
            routingRulesMap.put("location", wafRoutingRules.get(i));
            routingRulesMap.put("rs", originIP.get(i));
            routingRulesMap.put("locationId", locationId.get(i));
            routingRulesMap.put("key", i);
            routingRulesList.add(routingRulesMap);
            logger.info("-----------routingRulesMap:{}，i: {}", routingRulesMap, i);
        }
        logger.info("-----------routingRulesList:{}", routingRulesList);

        paramMap.put("RoutingRules", routingRulesList); //路由规则
        paramMap.put("HttpPort", wafHttpPort);//协议端口
        paramMap.put("HttpsPort", wafHttpsPort);//协议端口
        paramMap.put("IsAccessProduct", wafIsAccessProduct); //域名在WAF前是否配置有七层代理（例如高防、CDN等）
        paramMap.put("LoadBalancing", wafLoadBalancing); //负载均衡
        paramMap.put("LogHeaders", "[{\"v\":\"" + wafLogHeadersV + "\",\"k\":\"" + wafLogHeadersK + "\"}]"); //流量标记
//			paramMap.put("cert_id", "123"); //证书id
        if (http2Port) {
            http2PortList.add("443");
            paramMap.put("Http2Port", http2PortList);//协议端口
        }

        paramMap.put("protection_module_status", param2Map);

        List<String> failDomains = new ArrayList<>();   //waf失败的域名

        List<String> successDomains = new ArrayList<>();   //waf成功的域名

        //购买成功的域名
        certIdList.parallelStream().forEach(obj -> {
            Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);

            Set<String> keys = paramForm.keySet();

            String certId = "";

            String domain = "";

            for (String key : keys) {

                domain = key;

                certId = (String) paramForm.get(domain);

                paramMap.put("cert_id", certId); //证书id

                paramMap.put("domain", domain);//域名

                logger.info("------------waf接入参数:{},domain:{}", paramMap, domain);

                String result = CMDBUtil.executeApiRequest("domain2", "/v2/waf_domain/", "POST", paramMap);

                logger.info("---------------------waf结果result:{}", result);

                JSONObject jsonObject = JSON.parseObject(result);

                logger.info("---------------------域名：{},jsonObject:{}", domain, jsonObject);

                if (jsonObject.getIntValue("code") == 0) {

                    remark.append("waf配置成功 |");

                    successDomains.add(domain);

                } else {
                    logger.info("************进入重试的域名：" + domain);
                    // 防止执行过快导致重试异常
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    // 重试机制：每次调用waf会有一条失败的情况，失败的重试一次
                    result = CMDBUtil.executeApiRequest("domain2", "/v2/waf_domain/", "POST", paramMap);

                    jsonObject = JSON.parseObject(result);

                    logger.info("---------------------重试jsonObject:{}", jsonObject);

                    if (jsonObject.getIntValue("code") == 0) {

                        remark.append("waf配置成功 |");

                        successDomains.add(domain);

                    } else {

                        // 处理重试后已经成功的情况
                        if (jsonObject.getString("msg").contains("已完成域的配置")) {

                            remark.append("waf配置成功 |");

                        } else {
                            remark.append(domain + ":" + jsonObject.getString("msg") + "|");

                            failDomains.add(domain);
                        }
                    }
                }
            }

        });

        logger.info("****************ramark:" + remark);

        if (!successDomains.isEmpty()) {

            wafResult = true;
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
            if (("wafResult").equals(String.valueOf(idField))) {
                // 为了使流程可以顺利进行，即使有失败的证书也让流程可以正常执行
                param.put("value", wafResult);
            } else if (("remark").equals(String.valueOf(idField))) {
                param.put("value", remark);
            } else {
                param.put("value", null);
            }
            param.put("id", idField.toString());
            param.put("name", paramForm.get("name"));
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

        // 为了使流程可以顺利进行，即使有失败的证书也让流程可以正常执行
        params.put("wafResult", wafResult);

        taskServcie.complete(taskId, params);

        logger.info("======================自动配置WAF结束======================");
    }


}