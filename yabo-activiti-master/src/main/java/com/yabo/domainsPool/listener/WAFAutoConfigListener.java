package com.yabo.domainsPool.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.domainsPool.entity.CertificateEntity;
import com.yabo.domainsPool.service.CertificatePoolService;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.ProcessUtil;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;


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

        logger.info("*********************delegateTask:" + delegateTask);
        String taskId = delegateTask.getId();
        String userName = "流程系统";
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskName = delegateTask.getName();
        List<String> resultList = new ArrayList<>();

        Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);


        Integer accountId = null;
        Integer xffHeaderMode = null; //获取IP方式
        List<String> xffHeaders = new ArrayList<>();
        String wafKey = ""; //域名的流量标记key
        String wafValue = ""; //域名的流量标记value
        Integer wafLoadBalance = null; //节点设置


        Integer wafCertId = null; //证书id
        String certIdentifier = ""; //证书所在地
        String certName = ""; //名称
        List<Integer> httpsPort = new ArrayList<>();

        List<Integer> httpPort = new ArrayList<>();
        boolean http2Enable = false;
        boolean cnameEnabled = false;
        boolean enableTlsv3 = false;
        boolean exclusiveIP = false;
        boolean focusHttpBackend = false;
        boolean focusHttps = false;
        boolean ipv6Enabled = false;
        boolean keepalive = false;
        List<Map<String, Object>> routingRules = new ArrayList<>();


        Object domainList = mapParam.get("domainList");
        logger.info("***************独角兽--domainList：" + domainList);

        JSONArray resultArray = JSON.parseArray(domainList.toString());
        for (Object result : resultArray) {
            JSONArray objArray = JSON.parseArray(result.toString());
            for (Object obj : objArray) {
                Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                //waf账号
                if (StringUtils.equals("accountId", paramForm.get("id").toString())) {
                    if(paramForm.get("value") != null){
                        accountId = Integer.parseInt(String.valueOf(paramForm.get("value")));
                    }
                }
                //获取ip方式
                if (StringUtils.equals("xffHeaderMode", paramForm.get("id").toString())) {
                    if(paramForm.get("value") != null){
                        xffHeaderMode = Integer.parseInt(String.valueOf(paramForm.get("value")));
                    }
                }
                //获取ip方式
                if (StringUtils.equals("xffHeaders", paramForm.get("id").toString())) {
                    xffHeaders = (List<String>)paramForm.get("value");
                }
                //域名的流量标记key
                if (StringUtils.equals("key", paramForm.get("id").toString())) {
                    wafKey = String.valueOf(paramForm.get("value"));
                }
                //域名的流量标记value
                if (StringUtils.equals("value", paramForm.get("id").toString())) {
                    wafValue = String.valueOf(paramForm.get("value"));
                }
                //  节点设置
                if (StringUtils.equals("loadbalance", paramForm.get("id").toString())) {
                    wafLoadBalance = Integer.parseInt(String.valueOf(paramForm.get("value")));
                }


                //  证书id
                if (StringUtils.equals("certId", paramForm.get("id").toString())) {
                    if(paramForm.get("value") != null){
                        wafCertId = Integer.parseInt(String.valueOf(paramForm.get("value")));
                    }
                }
                //  证书所在地区
                if (StringUtils.equals("certIdentifier", paramForm.get("id").toString())) {
                    certIdentifier = String.valueOf(paramForm.get("value"));
                }
                //  证书名称
                if (StringUtils.equals("certName", paramForm.get("id").toString())) {
                    certName = String.valueOf(paramForm.get("value"));
                }
                //  https端口列表
                if (StringUtils.equals("httpsPort", paramForm.get("id").toString())) {
                    httpsPort = (List<Integer>)paramForm.get("value");
                }


                //  http端口列表
                if (StringUtils.equals("httpPort", paramForm.get("id").toString())) {
                    httpPort = (List<Integer>)paramForm.get("value");
                }

                //  是否支持https2
                if (StringUtils.equals("http2Enable", paramForm.get("id").toString())) {
                    http2Enable = Boolean.parseBoolean(String.valueOf(paramForm.get("value")));
                }
                //  是否开启公共云容灾
                if (StringUtils.equals("cnameEnabled", paramForm.get("id").toString())) {
                    cnameEnabled = Boolean.parseBoolean(String.valueOf(paramForm.get("value")));
                }
                //  是否支持 TLS1.3 版本
                if (StringUtils.equals("enableTlsv3", paramForm.get("id").toString())) {
                    enableTlsv3 = Boolean.parseBoolean(String.valueOf(paramForm.get("value")));
                }
                //  是否独享IP
                if (StringUtils.equals("exclusiveIP", paramForm.get("id").toString())) {
                    exclusiveIP = Boolean.parseBoolean(String.valueOf(paramForm.get("value")));
                }
                //  是否开启强制 HTTP 回源
                if (StringUtils.equals("focusHttpBackend", paramForm.get("id").toString())) {
                    focusHttpBackend = Boolean.parseBoolean(String.valueOf(paramForm.get("value")));
                }
                //  是否开启 HTTPS 的强制跳转
                if (StringUtils.equals("focusHttps", paramForm.get("id").toString())) {
                    focusHttps = Boolean.parseBoolean(String.valueOf(paramForm.get("value")));
                }
                //  是否开启 ipv6
                if (StringUtils.equals("ipv6Enabled", paramForm.get("id").toString())) {
                    ipv6Enabled = Boolean.parseBoolean(String.valueOf(paramForm.get("value")));
                }
                //  是否保持长连接
                if (StringUtils.equals("keepalive", paramForm.get("id").toString())) {
                    keepalive = Boolean.parseBoolean(String.valueOf(paramForm.get("value")));
                }

                //  防护节点
                if (StringUtils.equals("routingRules", paramForm.get("id").toString())) {
                    routingRules = (List<Map<String, Object>>) paramForm.get("value");
                }
            }
        }
        boolean wafResult = false;
        StringBuilder remark = new StringBuilder();


        //从证书池中获取
        CertificatePoolService certificatePoolService = ApplicationContextUtil.getObject(CertificatePoolService.class);
        List<CertificateEntity> certificateEntityList = certificatePoolService.findListByStatusAndProcessInstanceId(1, processInstanceId);
        if (certificateEntityList.size() > 0) {
//            List<String> certIdList = certificateEntityList.stream().map(CertificateEntity::getCertificateName).collect(Collectors.toList());
            List<String> hostDomainList = certificateEntityList.stream().map(CertificateEntity::getHostDomain).collect(Collectors.toList());


            // 构造参数
            HashMap<String, Object> newParam = new HashMap<>();
            newParam.put("account_id",accountId);
            newParam.put("cert_id",wafCertId);
            newParam.put("cert_identifier",certIdentifier);
            newParam.put("cert_name",certName);
            newParam.put("cname_enabled",cnameEnabled);
            newParam.put("domains",hostDomainList);
            newParam.put("enable_tlsv3",enableTlsv3);
            newParam.put("exclusive_ip",exclusiveIP);
            newParam.put("focus_http_backend",focusHttpBackend);
            newParam.put("focus_https",focusHttps);
            newParam.put("http2_enable",http2Enable);
            newParam.put("http_port",httpPort);
            newParam.put("http2_port",httpsPort);
            newParam.put("ipv6_enable",ipv6Enabled);
            newParam.put("keepalive",keepalive);
            newParam.put("loadbalance",wafLoadBalance);
            List<Map<String,String>> requestHeaders = new ArrayList<>();
            Map<String, String> map = new HashMap<>();
            map.put("key",wafKey);
            map.put("value",wafValue);
            requestHeaders.add(map);
            newParam.put("request_headers",requestHeaders);
            newParam.put("routing_rules",routingRules);
            newParam.put("xff_header_mode", xffHeaderMode);
            newParam.put("xff_headers", xffHeaders);
            newParam.put("retry", true);


            String result = CMDBUtil.executeApiRequest("new-waf.url", "/v1/domain", "POST", newParam);
            logger.info("返回值：" + result);
            JSONObject jsonObject = JSON.parseObject(result);
            if (jsonObject.getIntValue("code") == 200) {

                remark.append(hostDomainList + " waf配置成功" + "\n");
                logger.info("waf配置成功！");
                wafResult = true;

            } else {
                if (jsonObject.getString("message").contains("Access resource already exists")){
                    remark.append(hostDomainList + " 注意： waf配置已存在！！请人工核对！！" + "\n");
                    wafResult = true;
                    logger.info("waf已经存在该配置！！");
                }else {
                    remark.append(hostDomainList + " waf配置失败！" + "\n" + result);
                    logger.info("waf配置失败！");
                    wafResult = false;
                    /** ----修改证书池状态 0：可使用----- **/
                    for (String domain : hostDomainList) {
                        updateCertStatus(certificatePoolService, domain, 0);
                        logger.info("-----waf配置失败，修改证书池状态为 0 ：" + domain);
                    }
                }
            }


            //获取流程任务节点表单
            FormService formServcie = ApplicationContextUtil.getObject(FormService.class);

            FormEntity formEntity = formServcie.findByModelKeyAndNodeId(modelKey, taskDefinitionKey);

            logger.info("waf任务节点信息：{},{}", modelKey, taskDefinitionKey);

            String formEntityLog = JSON.toJSONString(formEntity);

            logger.info("************formEntityLog" + formEntityLog);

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


    /**
     * 配置失败修改证书池状态
     *
     * @param certificatePoolService
     * @param domain
     */
    private void updateCertStatus(CertificatePoolService certificatePoolService, String domain, int status) {
        CertificateEntity cert = certificatePoolService.findByHostDomain(domain);
        cert.setStatus(status);
        cert.setProcessInstanceId("0");
        certificatePoolService.save(cert);
    }
}