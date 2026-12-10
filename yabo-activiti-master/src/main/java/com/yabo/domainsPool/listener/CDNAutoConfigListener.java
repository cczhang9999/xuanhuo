package com.yabo.domainsPool.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.DomainPoolStatusEnum;
import com.yabo.domainsPool.apeirocdn.entity.AddDomainRequestBean;
import com.yabo.domainsPool.apeirocdn.service.A8CdnService;
import com.yabo.domainsPool.entity.CertificateEntity;
import com.yabo.domainsPool.forest.TencentClient;
import com.yabo.domainsPool.kscloud.KsAPIEntrance;
import com.yabo.domainsPool.kscloud.createdomain.GetDomainBaseResult;
import com.yabo.domainsPool.kscloud.entity.DomainSummary;
import com.yabo.domainsPool.service.CertificatePoolService;
import com.yabo.domainsPool.service.TencentCloudService;
import com.yabo.domainsPool.util.ApiUtils;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.ProcessUtil;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 自动配置CDN
 */
@Slf4j
public class CDNAutoConfigListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
    String domain2Url = ConfigurationPrestrain.configurations.get("domain.pool.domain2");
    String certUrl = ConfigurationPrestrain.configurations.get("cert");

    TencentClient tencentClient = ApplicationContextUtil.getObject(TencentClient.class);

    String cdnType = "";
    boolean needPlanResult = false;

    @Override
    public void notify(DelegateTask delegateTask) {

        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        String taskId = delegateTask.getId();
        logger.info("======================自动配置CDN开始======================taskId；{}", taskId);
        String userName = "流程系统";
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskName = delegateTask.getName();
        List<String> resultList = new ArrayList<>();
        TaskEntity task = (TaskEntity) delegateTask;
        Map<String, String> domainIdMap = new HashMap<>();
        Map<String, String> hostMap = new HashMap<>();
        Map<String, String> cnameMap = new HashMap<>();
        Map<String, String> inlandCnameMap = new HashMap<>();
        List<String> planTextList = new ArrayList<>();

        List<String> dnsTextList = new ArrayList<>();
        List<String> planDomainList = new ArrayList<>();
        List<String> dnsDomainList = new ArrayList<>();

        List<Map<String, Object>> planDataList = new ArrayList<>();//预备信息
        List<Map<String, Object>> dnsDataList = new ArrayList<>();//DNS信息
//        boolean needPlan = false; //是否需要预案

        StringBuffer remark = new StringBuffer();

        try {

            resultList = cdnConfig(task, domainIdMap, hostMap, cnameMap, inlandCnameMap, planTextList, dnsTextList, planDomainList, dnsDomainList, planDataList, dnsDataList, remark);

            logger.info("***********cdnConfig结束*******resultList:" + resultList);

        } catch (Exception e) {
            logger.info("---------------" + "自动配置CDN异常");
        }
        logger.info("--------------hostMap:{}", hostMap);
        logger.info("--------------cnameMap:{}", cnameMap);

        boolean cdnResult = false;

        String uploadCertIdUrl = "/v2/cdn_vendor_domains/";

        //从证书池中获取
        CertificatePoolService certificatePoolService = ApplicationContextUtil.getObject(CertificatePoolService.class);
        List<CertificateEntity> certificateEntityList = certificatePoolService.findListByStatusAndProcessInstanceId(1, processInstanceId);
        List<String> certIdList = certificateEntityList.stream().map(CertificateEntity::getCertificateName).collect(Collectors.toList());

        ArrayList<String> failDomainsList = new ArrayList<>();

        ArrayList<String> successDomainsList = new ArrayList<>();

        try {
            //主 与 备都存在
            for (String result : resultList) {
                JSONObject jsonObject = JSON.parseObject(result);
                //返回值为0的时候   还可能返回异常
                if (jsonObject.getIntValue("code") == 0) {
                    logger.info("-------cdn div_needPlan:{}", jsonObject.getString("div_needPlan"));
                    if (StringUtils.equals("1", jsonObject.getString("div_needPlan"))) {
                        needPlanResult = true;
                    }

                    //上传证书
                    Map<String, Object> paramMap = new HashedMap<>();
                    paramMap.put("resource", "create_cert");

                    JSONObject jsonObject2 = JSON.parseObject(jsonObject.getString("data"));

                    //配置cdn的id
                    String domainId = jsonObject2.getString("id");  //比如：1831401
                    logger.info("-----------------domainID：{}", domainId);

                    //证书ID集合
                    certIdList.stream().forEach(obj -> {

                        String[] split = obj.split(":");

                        //获取域名名称
                        String domainName = jsonObject2.getString("name");
                        //取出对应的证书id
                        String certId = split[1];
                        String certDomainName = split[0];
                        if (StringUtils.equals(domainName, certDomainName)) {
                            logger.info("------------certId:{}", certId);

                            if (certId == null) {
                                log.info("*************{}证书为空", domainName);

                                failDomainsList.add(domainName);

                            } else {

                                paramMap.put("cert_id", certId);
                                logger.info("------------上传证书参数：{}", paramMap);
                                String result2 = "";

                                //上传证书
                                try {
                                    result2 = CMDBUtil.executeApiRequest("domain2", uploadCertIdUrl + "/" + domainId, "PATCH", paramMap);
                                } catch (Exception e) {
                                    logger.info(domainName + "上传证书失败：" + e);
                                    failDomainsList.add(domainName);
                                    /** ----修改证书池状态 3：异常----- **/
                                    updateCertStatus(certificatePoolService, domainName);
                                    logger.info("上传证书失败，修改证书池状态为 3 ：" + domainName);
                                }
                                logger.info("------------上传证书结果：{}", result2); //{"code":0,"msg":"\u8bc1\u4e66\u4e0a\u4f20\u6210\u529f"}
                                JSONObject jsonObject3 = JSON.parseObject(result2);

                                logger.info("---------------------jsonObject3:{}", jsonObject3);
                                if (jsonObject3.getIntValue("code") == 0) {
                                    //如果是云盾，还要开启https强跳(暂时，后续全部厂商都要做)
                                    logger.info("-------div_name:{}", jsonObject.getString("div_name"));
                                    if (StringUtils.equals("云盾", jsonObject.getString("div_name")) || StringUtils.equals("灰域", jsonObject.getString("div_name")) || StringUtils.equals("cdnetworks", jsonObject.getString("div_name"))) {
                                        String bulkEditHttps2Url = "/v2/bulk_edit_https2";
                                        Map<String, Object> https2Map = new HashMap<>();
                                        Map<String, String> httpsMap = new HashMap<>();
                                        httpsMap.put("http2https", jsonObject.getString("div_http2_https"));

                                        // 默认都开启 http2
                                        httpsMap.put("http2", "on");
//
                                        List<String> domainsList = new ArrayList<>();
                                        //强跳的传入参数  --- 域名集合名称 这里只有一个
                                        domainsList.add(jsonObject2.getString("name"));

                                        https2Map.put("vendor_id", jsonObject.getIntValue("div_vendor_id"));
                                        https2Map.put("https", httpsMap);
                                        https2Map.put("domains", domainsList);
                                        logger.info("------------http强跳参数 https2Map：{}", JSON.toJSONString(https2Map));
                                        //设置域名强跳
                                        String result4 = "";
                                        try {
                                            result4 = CMDBUtil.executeApiRequest("domain2", bulkEditHttps2Url, "POST", https2Map);
                                        } catch (Exception e) {
                                            logger.info(domainName + "设置域名强跳失败：" + e);
                                            failDomainsList.add(domainName);
                                            /** ----修改证书池状态 3：异常----- **/
                                            updateCertStatus(certificatePoolService, domainName);
                                            logger.info("cdn强跳失败，修改证书池状态为 3 ：" + domainName);
                                            remark.append(jsonObject2.getString("name") + ":设置强跳失败     ");
                                            return;
                                        }
                                        logger.info("------------http强跳 result：{}", result4);
                                        JSONObject jsonObject4 = JSON.parseObject(result4);  //{"code":0,"data":[{"domain":"www.txlmweb.com","msg":"\u6210\u529f","code":0}]}
                                        if (jsonObject4.getIntValue("code") == 0) {
                                            JSONArray dataObject = JSON.parseArray(jsonObject4.getString("data"));
                                            for (Object data : dataObject) {
                                                JSONObject dataObject2 = JSON.parseObject(data.toString());
                                                logger.info("------daaObject2:{}", dataObject);
                                                if (dataObject2.getIntValue("code") == 0) {
                                                    remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书成功 | 设置强跳成功）");
                                                    if (!successDomainsList.contains(domainName)) {
                                                        successDomainsList.add(domainName);
                                                    }
                                                } else {
                                                    //设置强跳失败
                                                    remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书成功 | 设置强跳失败）");
                                                    failDomainsList.add(domainName);
                                                    /** ----修改证书池状态 3：异常----- **/
                                                    updateCertStatus(certificatePoolService, jsonObject2.getString("name"));
                                                    logger.info("cdn强跳失败，修改证书池状态为 3 ：" + jsonObject2.getString("name"));
                                                }
                                            }
                                            if (dataObject.size() == 0) {
                                                //设置强跳失败
                                                remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书成功 | 设置强跳失败）");
                                                failDomainsList.add(domainName);
                                                /** ----修改证书池状态 3：异常----- **/
                                                updateCertStatus(certificatePoolService, jsonObject2.getString("name"));
                                                logger.info("cdn强跳失败，修改证书池状态为 3 ：" + jsonObject2.getString("name"));
                                            }

                                        } else {
                                            //设置强跳失败
                                            remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书成功 | 设置强跳失败）");
                                            failDomainsList.add(domainName);
                                            /** ----修改证书池状态 3：异常----- **/
                                            updateCertStatus(certificatePoolService, jsonObject2.getString("name"));
                                            logger.info("cdn强跳失败，修改证书池状态为 3 ：" + jsonObject2.getString("name"));
                                        }
                                    } else {
                                        remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书成功）");
                                    }

                                } else {
                                    //S3流程跳过 cname重复校验
                                    if (cdnType.equals(DomainPoolStatusEnum.DOMAIN_TYPE_S3.getCode())) {
                                        if (jsonObject.getString("div_name").equals("cdnetworks")) {
                                            //上传证书失败
                                            String msg = jsonObject3.getString("msg");
                                            log.info("cdnetworks:" + msg);
                                            remark.append(jsonObject.getString("div_name") + ": 证书已配置");

                                        }

                                        log.info("*****************S3 流程证书已经配置的情况：" + jsonObject.getString("div_name"));

                                        String msg = jsonObject3.getString("msg");

                                        if (msg.contains("already")) {

                                            remark.append(jsonObject2.getString("name") + ": 已经配置证书");
                                        }

                                    } else {
                                        //上传证书失败
                                        remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书失败）");
//                                remark.add(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书失败）") ;
                                        failDomainsList.add(domainName);
                                        /** ----修改证书池状态 3：异常----- **/
                                        updateCertStatus(certificatePoolService, jsonObject2.getString("name"));
                                        logger.info("cdn强跳失败，修改证书池状态为 3 ：" + jsonObject2.getString("name"));
                                    }
                                }
                            }
                        }
                    });

                } else {

                    remark.append(jsonObject.getString("msg") + "|");
                }
            }
        } catch (
                Exception e) {
            logger.info("---------------------上传证书或者强跳报错：{}", e.getMessage());
            e.printStackTrace();
        }

        logger.info("----------------needPlanResult:{}", needPlanResult);

        if (successDomainsList.size() > 0) {
            cdnResult = true;
            logger.info("--------存在配置成功的域名数量：" + successDomainsList.size());
            logger.info("--------存在配置成功的域名：" + successDomainsList);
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
            if (("cdnResult").equals(String.valueOf(idField))) {
                param.put("value", cdnResult);
            } else if (("remark").equals(String.valueOf(idField))) {
                param.put("value", remark);
            } else if (("host").equals(String.valueOf(idField))) {
                param.put("value", JSON.toJSONString(hostMap));
            } else if (("cname").equals(String.valueOf(idField))) {
                param.put("value", JSON.toJSONString(cnameMap));
            } else if (("inlandCname").equals(String.valueOf(idField))) {
                param.put("value", JSON.toJSONString(inlandCnameMap));
            } else if (("planTextList").equals(String.valueOf(idField))) {
                param.put("value", String.join(",", planTextList));
            } else if (("dnsTextList").equals(String.valueOf(idField))) {
                param.put("value", String.join(",", dnsTextList));
            } else if (("dnsDomainList").equals(String.valueOf(idField))) {
                param.put("value", String.join(",", dnsDomainList));
            } else if (("planDomainList").equals(String.valueOf(idField))) {
                param.put("value", String.join(",", planDomainList));
            } else if (("domainIdMap").equals(String.valueOf(idField))) {
                param.put("value", JSON.toJSONString(domainIdMap));
            } else if (("planDataList").equals(String.valueOf(idField))) {
                param.put("value", JSON.toJSONString(planDataList));
            } else if (("dnsDataList").equals(String.valueOf(idField))) {
                param.put("value", JSON.toJSONString(dnsDataList));
            } else {
                param.put("value", null);
            }

            param.put("id", idField.toString());
            param.put("name", paramForm.get("name"));
            detail.add(param);
        }

        //将cdn配置成功的域名集合放入detail字段中
        HashMap<String, Object> successMap = new HashMap<>();
        successMap.put("successDomainsList", successDomainsList);
        detail.add(successMap);

        logger.info("----------------cdn配置detail:" + detail);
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
        params.put("cdnResult", cdnResult);
        params.put("needPlan", needPlanResult);
        taskServcie.complete(taskId, params);
        logger.info("======================自动配置CDN结束======================");
    }

    /**
     * cdn接入
     */
    public List<String> cdnConfig(TaskEntity task, Map<String, String> domainIdMap, Map<String, String> hostMap, Map<String, String> cnameMap, Map<String, String> inlandCnameMap, List<String> planTextList,
                                  List<String> dnsTextList, List<String> planDomainList, List<String> dnsDomainList, List<Map<String, Object>> planDataList, List<Map<String, Object>> dnsDataList, StringBuffer remark) {

        List<String> resultList = new ArrayList<>();

        try {

            String processInstanceId = task.getProcessInstanceId();
            Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);

            //获取所有的域名
            Object domainList = mapParam.get("domainList");
            logger.info("------cdn接入开始----domainList:" + domainList);
            JSONArray resultArray = JSON.parseArray(domainList.toString());

            //接入cdn
            String cdnVendorUrl = "/v2/cdn_vendor_domains/";

            String result2 = "";

            List<String> subIdArr = new ArrayList<>();

            List<String> originIP = new ArrayList<>();

            String site = "";
            String contractItem = "";

            List<String> planCdnIdArr = new ArrayList<>();
            List<List<String>> planSubIdArr = new ArrayList<>();
            List<String> planCdnName = new ArrayList<>();
            List<String> planSiteList = new ArrayList<>();
            List<String> planContractItemList = new ArrayList<>();

            String cdnId = "";

            List<List<String>> planOriginIP = new ArrayList<>();
            List<String> cdnLinkList = new ArrayList<>();
            List<String> cdnLinkIdList = new ArrayList<>();
            String http2Https = "";
            String http2 = "";
            String needPlan = "0";
            List<String> planHttp2Https = new ArrayList<>();
            List<String> planHttp2 = new ArrayList<>();

            List<String> cdnNameList = new ArrayList<>();

            //遍历域名集合
            for (Object result : resultArray) {
                JSONArray objArray = JSON.parseArray(result.toString());
                for (Object obj : objArray) {
                    Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);

                    //证书类型
                    if (StringUtils.equals("cdnType", paramForm.get("id").toString())) {
                        cdnType = paramForm.get("value").toString();
                        log.info("**************备用域名类型：" + cdnType);
                    }
                    //cdn厂家
                    if (StringUtils.equals("CDNFactory", paramForm.get("id").toString()) && StringUtils.equals("解析CDN厂商", paramForm.get("name").toString())) {
                        String cdnName = paramForm.get("value").toString();
                        cdnNameList.add(cdnName);
                        cdnId = paramForm.get("vid").toString();
                    }
                    //S3cdn厂家
                    if (StringUtils.equals("S3CDNFactory", paramForm.get("id").toString()) && StringUtils.equals("解析CDN厂商", paramForm.get("name").toString())) {
                        if (paramForm.get("value") != null) {
                            String cdnName = paramForm.get("value").toString();
                            cdnNameList.add(cdnName);
                        }
                    }
                    //预备cdn厂家id
                    if (StringUtils.equals("planCDNFactory", paramForm.get("id").toString())) {
                        planCdnIdArr.add(paramForm.get("vid").toString());
                        planCdnName.add(paramForm.get("value").toString());
                    }
                    //预备s3cdn厂家id
                    if (StringUtils.equals("planS3CDNFactory", paramForm.get("id").toString())) {
                        planCdnIdArr.add("0"); //没有实用
                        planCdnName.add(paramForm.get("value").toString());
                    }
                    //预备cdn子账号
                    if (paramForm.get("id").toString().indexOf("subAccount_") != -1) {
                        planSubIdArr.add(Arrays.asList(String.valueOf(paramForm.get("value")).trim().split("\\n").clone()));
                    }
                    //预案CDN 回源地址(主)
                    if (paramForm.get("id").toString().indexOf("plan_cdn_originIP") != -1) {
                        planOriginIP.add(Arrays.asList(String.valueOf(paramForm.get("value")).trim().split("\\n").clone()));
                    }
                    //CDN 回源地址(主)
                    if (StringUtils.equals("cdn_originIP", paramForm.get("id").toString())) {
                        originIP = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split("\\n").clone());
                    }
                    //预备cdn site
                    if (paramForm.get("id").toString().indexOf("site_") != -1) {
                        planSiteList.add(paramForm.get("vid").toString());
                    }
                    //预备cdn 合同号
                    if (paramForm.get("id").toString().indexOf("contract-item_") != -1) {
                        planContractItemList.add(paramForm.get("value").toString());
                    }

                    //cdn子账号
                    if (StringUtils.equals("subAccount", paramForm.get("id").toString())) {
                        subIdArr = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split("\\n").clone());
                    }

                    //site
                    if (StringUtils.equals("site", paramForm.get("id").toString())) {
                        site = paramForm.get("vid").toString();
                    }
                    //合同号
                    if (StringUtils.equals("contract-item", paramForm.get("id").toString())) {
                        contractItem = paramForm.get("value").toString();
                    }
                    //链接
                    if (paramForm.get("id").toString().indexOf("cdn_link") != -1) {
                        cdnLinkList.add(paramForm.get("value").toString());
                        cdnLinkIdList.add(paramForm.get("vid").toString());
                    }

                    //http2https
                    if (StringUtils.equals("http2https", paramForm.get("id").toString())) {

                        if (StringUtils.equals("all", paramForm.get("vid").toString())) {
                            http2Https = "all";
                        } else {
                            http2Https = "off";
                        }
                    }
                    //http2
                    if (StringUtils.equals("http2", paramForm.get("id").toString())) {
                        if (StringUtils.equals("是", paramForm.get("value").toString())) {
                            http2 = "on";
                        } else {
                            http2 = "off";
                        }

                    }
                    //预备解析强跳
                    if (paramForm.get("id").toString().indexOf("plan_http2https") != -1) {
                        if (StringUtils.equals("all", paramForm.get("vid").toString())) {
                            planHttp2Https.add("all");
                        } else {
                            planHttp2Https.add("off");
                        }
                    }
                    //预备解析http2
                    if (paramForm.get("id").toString().indexOf("http2_") != -1) {
                        if (StringUtils.equals("是", paramForm.get("value").toString())) {
                            planHttp2.add("on");
                        } else {
                            planHttp2.add("off");
                        }
                    }
                }
            }

            if (planCdnName.size() > 0) { //用户选择了预案cdn
                needPlan = "1";
                needPlanResult = true;
            }

            logger.info("----------------needPlan:{}", needPlan);
            logger.info("------------------------CDN subIdArr	:{}", subIdArr);
            logger.info("------------------------CDN originIP	:{},{}", originIP, StringUtils.join(originIP, ","));  //主回源地址
            logger.info("------------------------CDN planOriginIP	:{}", planOriginIP);
            logger.info("------------------------CDN plan	:{},预案厂商：{},{},{},{}", planCdnIdArr, planCdnName, planContractItemList, planSiteList, planSubIdArr);
            logger.info("------------------------CDN cdnLinkList	:{},cdnLinkIdList{}", cdnLinkList, cdnLinkIdList);
            logger.info("------------------------CDN planHttp2Https	:{}", planHttp2Https);
            logger.info("------------------------CDN planHttp2	:{}", planHttp2);
            if (planCdnName.contains("incapsula") && planSubIdArr.size() == 0) {
                planSubIdArr.add(subIdArr);
            }
            logger.info("------------------------CDN site	:{}", site);
            if (planCdnName.contains("灰域") && planSiteList.size() == 0) {
                planSiteList.add(site);
            }
            //如果是cdnetworks，则放入合同号
            if (planCdnName.contains("cdnetworks") && planContractItemList.size() == 0) {
                planContractItemList.add(contractItem);
            }
            logger.info("------------------------CDN plan2	:{},{},{},{},{}", planCdnIdArr, planCdnName, planContractItemList, planSiteList, planSubIdArr);

            TencentCloudService tencentCloudService = ApplicationContextUtil.getObject(TencentCloudService.class);

//            String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");


            CertificatePoolService certificatePoolService = ApplicationContextUtil.getObject(CertificatePoolService.class);
            List<CertificateEntity> certificateEntityList = certificatePoolService.findListByStatusAndProcessInstanceId(1, processInstanceId);
            List<String> listDomain = certificateEntityList.stream().map(CertificateEntity::getHostDomain).collect(Collectors.toList());


            String originIpStr = "";
            List<String> originIpSpareList = new ArrayList<>();
            //回源地址主
            for (int i = 0; i < originIP.size(); i++) {
                if (i == 0) {
                    //把第一个地址当作主地址
                    originIpStr = originIP.get(i);
                } else {
                    //剩下的全为子地址
                    originIpSpareList.add(originIP.get(i));
                }
            }
            /** 配置主cdn **/
            //解析CDN  购买证书成功的域名
            for (String domain : listDomain) {
                //生成主机头  如：newwaf.gcp.pay.aiwaf.com  主机头：newwaf
                String host = domain.substring(0, domain.indexOf("."));
                hostMap.put(domain, host);
//
                String extKey = "";
                String extVal = "";
                Map<String, String> dataMap = new HashMap<>();
                dataMap.put("origin_ip", originIpStr);  //回源地址主
                dataMap.put("origin_ip_spare", StringUtils.join(originIpSpareList, ","));  //回源地址子集合
                Map<String, Object> paramMap = new HashedMap<>();

                log.info("******************cdn主厂商：" + cdnNameList);
                for (String cdnName : cdnNameList) {
                    try {

                        if (StringUtils.equals("incapsula", cdnName)) {
                            //cdn子账号
                            for (String subId : subIdArr) {
                                if (StringUtils.isNoneEmpty(subId)) {
                                    logger.info("------------------------subId:{}", subId);
                                    String[] c = subId.split("\\(");
                                    logger.info("------------------------c:{}", c);
                                    paramMap.put("account_id", c[1].substring(0, c[1].length() - 1));
                                } else {
                                    paramMap.put("account_id", "");
                                }

                                paramMap.put("vendor_id", cdnId);  //cdn厂家id
                                paramMap.put("domain", domain);  //购买成功的域名
                                logger.info("----------------------------解析CDN paramMap:{}", paramMap, cdnName);
                                //远程调用
                                result2 = CMDBUtil.executeApiRequest("domain2", cdnVendorUrl, "POST", paramMap);
                                JSONObject result2Object = JSON.parseObject(result2);
                                result2Object.put("div_name", cdnName);
                                result2Object.put("div_vendor_id", cdnId);
                                result2Object.put("div_http2_https", http2Https);
                                result2Object.put("div_http2", http2);
                                result2Object.put("div_needPlan", needPlan);

                                resultList.add(JSON.toJSONString(result2Object));
//						resultList.add(result2);
                                extKey = "account_id";
                                extVal = paramMap.get("account_id").toString();

                            }
                        } else if (StringUtils.equals(DomainPoolStatusEnum.DOMAIN_S3_TX.getMsg(), cdnName)) {   //腾讯云
                            try {
                                StringBuilder result = new StringBuilder();
                                boolean cnameResponce = getTencentCname(tencentCloudService, tencentClient, token, domain, result);

                                if (cnameResponce != true) {
                                    log.info("腾讯云接入失败-------");
                                    continue;
                                }
                                //5.查询cname  DescribeDomains
                                String cnameResult = tencentCloudService.getCname();
                                JSONObject cnameObject = JSONObject.parseObject(cnameResult);
                                Map<String, Object> cnameResponse = (Map<String, Object>) cnameObject.get("Response");
                                List<Map<String, Object>> domainResult = (List<Map<String, Object>>) cnameResponse.get("Domains");
                                if (domainResult.isEmpty()) {
                                    logger.info("腾讯云cdn获取cname失败-----------------------");
                                    remark.append("腾讯云cname获取失败|");
                                    continue;
                                }
                                //过滤出获取到当前域名的配置信息 并取出cname
                                List<Map<String, Object>> domainCnameList = domainResult.stream().filter(m -> StringUtils.equals(m.get("Domain").toString(), domain)).collect(Collectors.toList());
                                String cname = domainCnameList.get(0).get("Cname").toString();

                                Map<String, Object> result4 = new HashMap<>();
                                result4.put("code", 0);
                                Map<String, Object> dataParam = new HashMap<>();
                                dataParam.put("cname", cname);
                                result4.put("data", dataParam);
                                result2 = JSONObject.toJSONString(result4);

                                remark.append("腾讯云cname获取成功|");
                                logger.info("----------------腾讯云接入结束--------result2:" + result2);
                            } catch (Exception e) {
                                remark.append("腾讯云cname获取失败|");
                                log.info("腾讯云主cdn配置失败：" + e);
                                continue;
                            }
                        } else if (StringUtils.equals(DomainPoolStatusEnum.DOMAIN_S3_KS.getMsg(), cdnName)) {   //金山云

                            log.info("************************CDN 解析金山云");

                            String cname = null;
                            try {

                                cname = getKsCname(domain);

                            } catch (Exception e) {
                                e.printStackTrace();
                                throw new RuntimeException("金山云cdn流程执行问题！");
                            }

                            log.info("************金山云cname：" + cname);

                            if (StringUtils.isEmpty(cname)) {

                                remark.append("金山云cname获取失败|");

                                continue;
                            } else {
                                remark.append("金山云cname获取成功|");

                                Map<String, Object> cdnMap = new HashMap<>();
                                cdnMap.put("code", 0);
                                Map<String, Object> dataParam = new HashMap<>();
                                dataParam.put("cname", cname);
                                cdnMap.put("data", dataParam);
                                result2 = JSONObject.toJSONString(cdnMap);

                                logger.info("-------------------金山云-----result2:" + result2);
                            }

                        } else if (StringUtils.equals("云盾", cdnName)) { //云盾
                            log.info("***********************cdn 云盾解析入口");

                            List<Map<String, Object>> portsList = new ArrayList<>();
                            for (int i = 0; i < 2; i++) {
                                Map<String, Object> portsMap = new HashMap<>();

                                //回源地址集合
                                List<Map<String, Object>> sourceIpList = new ArrayList<>();


                                for (int j = 0; j < originIP.size(); j++) {
                                    Map<String, Object> recordsMap = new HashMap<>();
                                    recordsMap.put("type", "CNAME");
                                    recordsMap.put("value", originIP.get(j));

                                    if (j == 0) {
                                        recordsMap.put("view", "primary");
                                    } else {
                                        recordsMap.put("view", "backup");
                                    }
                                    recordsMap.put("port", "80");
                                    recordsMap.put("priority", 1);
                                    sourceIpList.add(recordsMap);
                                }

                                String protocol = "";
                                String listenPor = "";
                                if (i == 0) {
                                    protocol = "0";
                                    listenPor = "80";
                                } else {
                                    protocol = "1";
                                    listenPor = "443";
                                }

                                portsMap.put("protocol", protocol);
                                portsMap.put("listen_port", listenPor);
                                portsMap.put("get_source_protocol", "0");
                                portsMap.put("load_balance", "0");
                                portsMap.put("back_source_type", "1");
                                portsMap.put("source_ips", sourceIpList);

                                portsList.add(portsMap);
                            }

                            paramMap.put("domain", domain);
                            paramMap.put("vendor_id", cdnId);
                            paramMap.put("ports", portsList);
                            logger.info("----------------------------解析云盾CDN paramMap:{}", JSON.toJSONString(paramMap));

                            try {

                                result2 = CMDBUtil.executeApiRequest("domain2", cdnVendorUrl, "POST", paramMap);

                            } catch (Exception e) {
                                logger.info("云盾cdn解析失败：" + e.getMessage());
                                e.printStackTrace();
                            }

                            JSONObject result2Object = JSON.parseObject(result2);

                            logger.info("-----------------------云盾-result2:" + result2Object);

                            //保存cname
                            result2Object.put("div_name", cdnName);
                            result2Object.put("div_vendor_id", cdnId);
                            result2Object.put("div_http2_https", http2Https);
                            result2Object.put("div_http2", http2);
                            result2Object.put("div_needPlan", needPlan);

                            logger.info("-----------------------云盾cdnVendor解析结束-:" + result2Object);

                            resultList.add(JSON.toJSONString(result2Object));

                        } else if (StringUtils.equals(DomainPoolStatusEnum.DOMAIN_CDN_A8.getMsg(), cdnName)) {

                            try {

                                String cname = getA8Cname(domain, cdnId);

                                if (StringUtils.isEmpty(cname)) {

                                    remark.append("A8cname获取失败|");

                                    continue;
                                } else {
                                    remark.append("A8cname获取成功|");

                                    Map<String, Object> cdnMap = new HashMap<>();
                                    cdnMap.put("code", 0);
                                    Map<String, Object> dataParam = new HashMap<>();
                                    dataParam.put("cname", cname);
                                    cdnMap.put("data", dataParam);
                                    result2 = JSONObject.toJSONString(cdnMap);

                                    logger.info("-------------------A8-----result2:" + result2);
                                }

                            } catch (Exception e) {
                                e.printStackTrace();
                                throw new RuntimeException("A8流程执行问题！");
                            }

                        } else {
                            if (StringUtils.equals("灰域", cdnName)) {
                                dataMap.put("site", site);
                                extKey = "site";
                                extVal = site;
                            } else if (StringUtils.equals("cdnetworks", cdnName)) {
                                dataMap.put("contract-item", contractItem);
                                extKey = "contract-item";
                                extVal = contractItem;
                            }
                            paramMap.put("vendor_id", cdnId);
                            paramMap.put("domain", domain);
                            paramMap.put("account_id", "");
                            paramMap.put("data", dataMap);
                            logger.info("----------------------------解析CDN paramMap:{},{}", paramMap, cdnName);
                            try {
                                result2 = CMDBUtil.executeApiRequest("domain2", cdnVendorUrl, "POST", paramMap);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            logger.info("------------------------result2:" + result2);

                            JSONObject result2Object = JSON.parseObject(result2);
                            result2Object.put("div_name", cdnName);
                            result2Object.put("div_vendor_id", cdnId);
                            result2Object.put("div_http2_https", http2Https);
                            result2Object.put("div_http2", http2);
                            result2Object.put("div_needPlan", needPlan);

                            resultList.add(JSON.toJSONString(result2Object));

                        }
                        /** 解析主cdn结果 **/
                        //解析result2,获得cname
                        JSONObject jsonObject = JSON.parseObject(result2);
                        if (jsonObject.getIntValue("code") == 0) {
                            //domain_id
                            if (!dnsDomainList.contains(domain)) {
                                dnsDomainList.add(domain);
                            }
                            JSONObject jsonObject2 = JSON.parseObject(jsonObject.getString("data"));

                            logger.info("-------{}主解析----cname:{}", cdnName, jsonObject2.getString("cname"));

                            if (DomainPoolStatusEnum.DOMAIN_S3_KS.getMsg().equals(cdnName) || DomainPoolStatusEnum.DOMAIN_S3_TX.getMsg().equals(cdnName)) {

                                inlandCnameMap.put(domain, jsonObject2.getString("cname"));

                                log.info("***********************inlandCnameMap:" + inlandCnameMap);

                            } else {
                                cnameMap.put(domain, jsonObject2.getString("cname"));
                                domainIdMap.put(domain, jsonObject2.getString("id"));
                                if (StringUtils.isNotEmpty(jsonObject2.getString("cname"))) {
                                    //去掉主机头
                                    dnsTextList.add(domain.substring(domain.indexOf(".") + 1) + " " + host + " CNAME " + jsonObject2.getString("cname"));

                                    log.info("*********************dnsTextList:" + dnsTextList);
                                } else {
                                    logger.info("---------CDN接口没有返回cname:{}", result2);
                                    throw new Exception("CDN接口没有返回cname" + result2);
                                }
                            }
                            //记录dns信息
                            Map<String, Object> dnsMap = new HashMap<>();
                            dnsMap.put("cdn_name", cdnName);
                            dnsMap.put("domain", domain);
                            dnsMap.put("extKey", extKey);
                            dnsMap.put("extKVal", extVal);
                            dnsMap.put("host", host);
                            dnsMap.put("vendor_list", cdnLinkList);
                            if (cdnLinkIdList.size() > 0) {
                                dnsMap.put("vendor_id", cdnLinkIdList.get(0));
                            }
                            dnsDataList.add(dnsMap);

                            log.info("*********************解析主cdn结果结束：" + dnsMap);
                        }
                    } catch (Exception e) {
                        e.getStackTrace();
                        logger.info(domain + " : " + cdnName + " :" + e.getMessage());
                    }
                }
            }

            /** 配置预备cdn **/

            log.info("*********************是否需要配置预备cdn:" + needPlan);
            if (StringUtils.equals("1", needPlan)) {
                for (String domain : listDomain) {

                    int subIndex = 0;
                    int siteIndex = 0;
                    int contractIndex = 0;
                    int planHttp2Index = 0;
                    //预案厂商id
                    log.info("******************{}-planCdnName:{}", domain, planCdnName);
                    for (int i = 0; i < planCdnName.size(); i++) {
                        StringBuilder result3 = new StringBuilder();

                        Map<String, Object> paramMap = new HashedMap<>();
                        //生成主机头
                        String host = domain.substring(0, domain.indexOf("."));
                        logger.info("--------------i:{},厂商：{}", i, planCdnName.get(i));

                        Map<String, String> dataMap = new HashMap<>();

                        String planOriginIpStr = "";  //预案CDN 回源地址(主)
                        List<String> planOriginIpSpareList = new ArrayList<>();  //预案CDN 回源地址备
                        //预案CDN 回源地址(主)
//                        log.info("******************预案CDN 回源地址:" + planOriginIP);
                        if (cdnType.equals("2")) {
                            String pCdnName = planCdnName.get(i);
                            log.info("***************" + pCdnName);

                            if (!DomainPoolStatusEnum.DOMAIN_S3_TX.getMsg().equals(pCdnName) && !DomainPoolStatusEnum.DOMAIN_S3_KS.getMsg().equals(pCdnName)) {
                                for (int j = 0; j < planOriginIP.get(0).size(); j++) { //3
                                    if (j == 0) {
                                        planOriginIpStr = planOriginIP.get(0).get(j);
                                    } else {
                                        logger.info("---------planOriginIP.get{0}.get{j}:" + planOriginIP.get(0).get(j), 0, j);
                                        planOriginIpSpareList.add(planOriginIP.get(0).get(j));
                                    }
                                }
                            }
                        } else {
                            for (int j = 0; j < planOriginIP.get(i).size(); j++) { //3
                                if (j == 0) {
                                    planOriginIpStr = planOriginIP.get(i).get(j);
                                } else {
                                    logger.info("---------planOriginIP.get{i}.get{j}:" + planOriginIP.get(i).get(j), i, j);
                                    planOriginIpSpareList.add(planOriginIP.get(i).get(j));
                                }
                            }
                        }

                        //回源地址
                        logger.info("---------planOriginIpStr:{},planOriginIpSpareList:{}", planOriginIpStr, planOriginIpSpareList);
                        dataMap.put("origin_ip", planOriginIpStr);
                        dataMap.put("origin_ip_spare", StringUtils.join(planOriginIpSpareList, ","));
                        String extKey = "";
                        String extVal = "";

                        if (StringUtils.equals("incapsula", planCdnName.get(i))) {
                            for (String subId : planSubIdArr.get(subIndex)) {
                                if (StringUtils.isNoneEmpty(subId)) {
                                    logger.info("------------------------subId:{}", subId);
                                    String[] c = subId.split("\\(");
                                    logger.info("------------------------c:{}", c);
                                    paramMap.put("account_id", c[1].substring(0, c[1].length() - 1));
                                } else {
                                    paramMap.put("account_id", "");
                                }

                                paramMap.put("vendor_id", planCdnIdArr.get(i));
                                paramMap.put("domain", domain);
                                logger.info("----------------------------incapsula CDN paramMap:{}", paramMap);
                                result3.append(CMDBUtil.executeApiRequest("domain2", cdnVendorUrl, "POST", paramMap));
                                logger.info("********************result结果：" + result3);
                                resultList.add(result3.toString());
                            }
                            extKey = "account_id";
                            extVal = paramMap.get("account_id").toString();
                            subIndex++;
                        } else if (StringUtils.equals("云盾", planCdnName.get(i))) { //云盾
                            List<Map<String, Object>> portsList = new ArrayList<>();

                            String divHttp2 = "";

                            for (int j = 0; j < 2; j++) {
                                Map<String, Object> portsMap = new HashMap<>();
                                List<Map<String, Object>> sourceIpList = new ArrayList<>();

                                for (int k = 0; k < planOriginIP.get(i).size(); k++) {
                                    Map<String, Object> recordsMap = new HashMap<>();
                                    recordsMap.put("type", "CNAME");
                                    recordsMap.put("value", planOriginIP.get(i).get(k));

                                    if (k == 0) {
                                        recordsMap.put("view", "primary");
                                    } else {
                                        recordsMap.put("view", "backup");
                                    }
                                    recordsMap.put("port", "80");
                                    recordsMap.put("priority", 1);
                                    sourceIpList.add(recordsMap);
                                }

                                String protocol = "";
                                String listenPor = "";
                                if (i == 0) {
                                    protocol = "0";
                                    listenPor = "80";
                                } else {
                                    protocol = "1";
                                    listenPor = "443";
                                }

                                portsMap.put("protocol", protocol);
                                portsMap.put("listen_port", listenPor);
                                portsMap.put("get_source_protocol", "0");
                                portsMap.put("load_balance", "0");
                                portsMap.put("back_source_type", "1");
                                portsMap.put("source_ips", sourceIpList);

                                portsList.add(portsMap);
                            }

                            paramMap.put("domain", domain);
                            paramMap.put("vendor_id", planCdnIdArr.get(i));
                            paramMap.put("ports", portsList);

                            logger.info("-----------------------c:{},{}", JSON.toJSONString(paramMap), planCdnName.get(i));

                            result3.append(CMDBUtil.executeApiRequest("domain2", cdnVendorUrl, "POST", paramMap));

                            logger.info("------------------------result2:" + result3);
                            JSONObject result2Object = JSON.parseObject(result3.toString());
                            result2Object.put("div_name", planCdnName.get(i));
                            result2Object.put("div_vendor_id", planCdnIdArr.get(i));
                            result2Object.put("div_http2_https", planHttp2Https.get(i));
                            if (planHttp2.size() > 0) {
                                divHttp2 = planHttp2.get(planHttp2Index);
                            }

                            result2Object.put("div_http2", divHttp2);

                            logger.info("------------------------云盾plan result2:" + JSON.toJSONString(result2Object));

                            resultList.add(JSON.toJSONString(result2Object));
                            planHttp2Index++;

                        } else if (StringUtils.equals(DomainPoolStatusEnum.DOMAIN_S3_TX.getMsg(), planCdnName.get(i))) {   //腾讯云
                            try {
                                log.info("预案腾讯云cdn接入开始-----------");
                                StringBuilder res = new StringBuilder();
                                boolean result = getTencentCname(tencentCloudService, tencentClient, token, domain, res);
                                if (result != true) {

                                    remark.append("腾讯云cdn添加解析失败|");
                                    continue;
                                }
                                //5.查询cname  DescribeDomains
                                String cnameResult = tencentCloudService.getCname();
                                JSONObject cnameObject = JSONObject.parseObject(cnameResult);
                                Map<String, Object> cnameResponse = (Map<String, Object>) cnameObject.get("Response");
                                List<Map<String, Object>> domainResult = (List<Map<String, Object>>) cnameResponse.get("Domains");
                                if (domainResult.isEmpty()) {
                                    logger.info("腾讯云cdn获取cname失败-----------------------");

                                    remark.append("腾讯云预案cname接入失败|");
                                    continue;
                                }
                                //过滤出获取到当前域名的配置信息 并取出cname
                                List<Map<String, Object>> domainCnameList = domainResult.stream().filter(m -> StringUtils.equals(m.get("Domain").toString(), domain)).collect(Collectors.toList());
                                String cname = domainCnameList.get(0).get("Cname").toString();
                                Map<String, Object> result4 = new HashMap<>();
                                result4.put("code", 0);
                                Map<String, Object> dataParam = new HashMap<>();
                                dataParam.put("cname", cname);
                                result4.put("data", dataParam);
                                result3.append(JSONObject.toJSONString(result4));

                                remark.append("腾讯云预案cname接入成功|");
                                logger.info("------------------------plan result3:" + result3);
                            } catch (Exception e) {
                                remark.append("腾讯云预案cname接入失败|");
                                log.info("预案腾讯云cdn错误" + e);
                                continue;
                            }

                        } else if (StringUtils.equals(DomainPoolStatusEnum.DOMAIN_S3_KS.getMsg(), planCdnName.get(i))) {
                            log.info("************************CDN预案----解析金山云");

                            try {

                                String cname = getKsCname(domain);

                                if (StringUtils.isEmpty(cname)) {
                                    logger.info("------------------------金山预案cname获取失败");
                                    remark.append("金山云预案cname获取失败|");

                                    continue;
                                } else {

                                    log.info("**********金山云预案cname：" + cname);
                                    remark.append("金山云预案cname接入成功|");

                                    Map<String, Object> result4 = new HashMap<>();
                                    result4.put("code", 0);
                                    Map<String, Object> dataParam = new HashMap<>();
                                    dataParam.put("cname", cname);
                                    result4.put("data", dataParam);
                                    result3.append(JSONObject.toJSONString(result4));

                                    logger.info("----------------------金山云--plan result3:" + result3);
                                }
                            } catch (Exception e) {
                                remark.append("金山云预案cname获取失败|");
                                logger.info("-----------------------getKsCname-CDN报错:{}", e.getStackTrace());
                                e.printStackTrace();
                            }
                        } else if (StringUtils.equals(DomainPoolStatusEnum.DOMAIN_CDN_A8.getMsg(), planCdnName.get(i))) {

                            try {
                                String cname = getA8Cname(domain, cdnId);

                                if (StringUtils.isEmpty(cname)) {

                                    remark.append("A8预案cname获取失败|");

                                    continue;
                                } else {
                                    remark.append("A8预案cname获取成功|");

                                    log.info("**********A8预案cname：" + cname);
                                    remark.append("A8预案cname接入成功|");

                                    Map<String, Object> result4 = new HashMap<>();
                                    result4.put("code", 0);
                                    Map<String, Object> dataParam = new HashMap<>();
                                    dataParam.put("cname", cname);
                                    result4.put("data", dataParam);
                                    result3.append(JSONObject.toJSONString(result4));

                                    logger.info("-------------------A8-----result3:" + result3);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                                throw new RuntimeException("A8流程执行问题！");
                            }

                        } else {
                            String divHttp2 = "";
                            if (planCdnName.size() > 0 && StringUtils.equals("灰域", planCdnName.get(i))) {
                                logger.info("-------灰域planSiteList:{},siteIndex:{}", planSiteList, siteIndex);
                                dataMap.put("site", planSiteList.get(siteIndex));
                                extKey = "site";
                                extVal = planSiteList.get(siteIndex);
                                siteIndex++;

                            } else if (planCdnName.size() > 0 && StringUtils.equals("cdnetworks", planCdnName.get(i))) {
                                logger.info("-------cdnnetworks :planContractItemList:{},contractIndex:{}", planContractItemList, contractIndex);

                                dataMap.put("contract-item", planContractItemList.get(contractIndex));

                                extKey = "contract-item";
                                extVal = planContractItemList.get(contractIndex);
                                contractIndex++;
                                if (planHttp2.size() > 0) {
                                    divHttp2 = planHttp2.get(planHttp2Index);
                                }

                                log.info("****************cdnnetwork预案解析");
                            }
                            paramMap.put("vendor_id", planCdnIdArr.get(i));
                            paramMap.put("domain", domain);
                            paramMap.put("account_id", "");
                            paramMap.put("data", dataMap);
                            logger.info("----------------------------CDN paramMap:{}", paramMap, planCdnName.get(i));
                            try {
                                String networkResult = CMDBUtil.executeApiRequest("domain2", cdnVendorUrl, "POST", paramMap);

                                result3.append(networkResult);
                            } catch (Exception e) {
                                log.info("******************cdnetworks调用失败：" + result3.toString());

                                remark.append("cdnetworks预案解析失败|");
                                continue;
                            }

                            logger.info("------------------------result3:" + result3);
                            JSONObject result2Object = JSON.parseObject(result3.toString());
                            result2Object.put("div_name", planCdnName.get(i));
                            result2Object.put("div_vendor_id", planCdnIdArr.get(i));
                            result2Object.put("div_http2_https", planHttp2Https.get(i));
                            result2Object.put("div_http2", divHttp2);

                            logger.info("------------------------plan result3:" + JSON.toJSONString(result2Object));
                            //保存cname

                            resultList.add(JSON.toJSONString(result2Object));
                        }
                        //解析result2,获得cname
                        JSONObject jsonObject = JSON.parseObject(result3.toString());
                        if (jsonObject.getIntValue("code") == 0) {

                            if (!planDomainList.contains(domain)) {
                                planDomainList.add(domain);
                            }
                            log.info("---------预案planDomainList：" + planDomainList);

                            JSONObject jsonObject2 = JSON.parseObject(jsonObject.getString("data"));
                            logger.info("-----------cname:{}", jsonObject2.getString("cname"));
                            //cnameMap.put(domain, jsonObject2.getString("cname"));
                            String cdnName = planCdnName.get(i);

                            domainIdMap.put(domain, jsonObject2.getString("id"));
                            if (StringUtils.isNotEmpty(jsonObject2.getString("cname"))) {
                                //类型是s3
//                                String cdnType = cdnTypeList.get(0);
                                if (cdnType.equals("2")) {
                                    log.info("****************cdnType:" + cdnType);
                                    //如果是国内cdn的话
                                    if (DomainPoolStatusEnum.DOMAIN_S3_TX.getMsg().equals(cdnName) || DomainPoolStatusEnum.DOMAIN_S3_KS.getMsg().equals(cdnName)) {

                                        planTextList.add(domain.substring(domain.indexOf(".") + 1) + " " + host + " CNAME " + jsonObject2.getString("cname") + " " + 60 + " " + 326 + " " + cdnName);
                                    } else {
                                        planTextList.add(domain.substring(domain.indexOf(".") + 1) + " " + host + " CNAME " + jsonObject2.getString("cname") + " " + 60 + " " + 325 + " " + cdnName);
                                    }
                                } else {
                                    planTextList.add(domain.substring(domain.indexOf(".") + 1) + " " + host + " CNAME " + jsonObject2.getString("cname") + " " + 60 + " " + 327 + " " + cdnName);
                                }
                            } else {
                                logger.info("---------CDN接口没有返回cname:{}", result3);
                            }

                            //记录预案信息
                            Map<String, Object> planMap = new HashMap<>();
                            planMap.put("cdn_name", planCdnName.get(i));
                            planMap.put("domain", domain);
                            planMap.put("extKey", extKey);
                            planMap.put("extKVal", extVal);
                            planMap.put("host", host);
                            planMap.put("vendor_list", cdnLinkList);
                            if (cdnLinkIdList.size() > 0) {
                                planMap.put("vendor_id", cdnLinkIdList.get(0));
                            }
                            logger.info("--------------cdn planMap:{}", planMap);
                            planDataList.add(planMap);
                        }
                    }
                }
            }

            logger.info("-------------cdn所有解析结束--resultList:" + resultList);
            logger.info("-----------planTextList:{}", planTextList);
            logger.info("-----------dnsTextList:{}", dnsTextList);
            logger.info("-----------planDomainList:{}", planDomainList);
            logger.info("-----------dnsDomainList:{}", dnsDomainList);
            return resultList;

        } catch (Exception e) {
            logger.info("------------------------CDN报错:{}", e.getStackTrace());
            e.printStackTrace();
            return resultList;
        }
    }

    /**
     * 腾讯云cdn
     *
     * @param tencentCloudService
     * @param tencentClient
     * @param token
     * @param domain
     * @param res
     * @return
     */
    private boolean getTencentCname(TencentCloudService tencentCloudService, TencentClient tencentClient, String token, String domain, StringBuilder res) {
        String createVerifyRecordResult = tencentCloudService.getCreateVerifyRecord(domain);
//        {"Response":{"RequestId":"0bc9d9c2-b7b0-4abf-9274-ab37e4912693","SubDomain":"_cdnauth","Record":"20240511140602a449098ad78dc970536156a9c89dc217","RecordType":"TXT","FileVerifyUrl":"http:\/\/npjjbd.com\/verification.html","FileVerifyDomains":["npjjbd.com","dsdsa.npjjbd.com"],"FileVerifyName":"verification.html"}}
//        log.info("生产解析记录值：" + createVerifyRecordResult);
        //解析数据
        JSONObject createVerifyRecord = JSONObject.parseObject(createVerifyRecordResult);
        Map<String, String> createVerifyRecordResponse = (Map<String, String>) createVerifyRecord.get("Response");
        String subDomain = createVerifyRecordResponse.get("SubDomain");
        String record = createVerifyRecordResponse.get("Record");
        String recordType = createVerifyRecordResponse.get("RecordType");

        //先查域名系统对应的域名id
        Map<String, Object> result = tencentClient.getDomainId(domain, token, domain2Url);
//        log.info("域名数据值：" + result);
        List<Map> data = (List<Map>) result.get("data");
        Map<String, Object> domainMap = data.get(0);
        String domainId = domainMap.get("id").toString();
        //查询是否有TXT配置
        String txtId = getTxt(domainId, token, subDomain, recordType);
//        log.info("是否存在txt：" + txtId);

        Map<String, Object> map = new HashMap<>();
        map.put("domain_id", domainId);
        map.put("record", subDomain);
        map.put("typ", recordType);
        map.put("value", record);
//        log.info("腾讯云参数：" + map);
        if (!"".equals(txtId)) {
            Map<String, Object> resultTxt = tencentClient.updateTxt(txtId, map, token, domain2Url);
            String code = resultTxt.get("code").toString();
            if (!"0".equals(code)) {
                String msg = resultTxt.get("msg").toString();
                log.info(msg);
                return false;
            }
        } else {
            //2.去cdn系统去解析
            Map<String, Object> records = tencentClient.getRecords(map, token, domain2Url);
            log.info("解析结果：" + records);
            String code = records.get("code").toString();
            if (!"0".equals(code)) {
                log.info("腾讯云cdn添加解析失败---------------------");
                return false;
            }
        }

        //3.验证域名解析
        //循环查询校验结果
        boolean checkResult = getCheckResult(domain, 1, tencentCloudService);
        if (checkResult != true) {
            log.info("腾讯云cdn域名验证失败-----------------------");
            return false;
        }

        //4.添加域名  POST
        HashMap<String, Object> param = new HashMap<>();
        HashMap<String, Object> origin = new HashMap<>();
        HashMap<String, String> sc = new HashMap<>(); //switch 开关
        HashMap<String, String> s = new HashMap<>(); //switch 开关
        //根据域名查出证书id
        String certId = getCertId(domain);
        if (certId == null) return false;
        //根据证书id获取证书
        Map<String, Object> certKeyAndCer = tencentClient.getCertMessage(certId, token, certUrl);
//        Map<String, Object> certKeyAndCer = tencentClient.getCertMessage(certId, token);
        log.info("获取证书密钥与内容完成！！！！");
        Map<String, String> certMap = (Map<String, String>) certKeyAndCer.get("data");
        if (certMap.isEmpty()) {
            log.info("腾讯云cdn域名获取证书内容与秘钥失败-----------------------");
            return false;
        }
        String key = certMap.get("key");
        String cert = certMap.get("cert");
        //TODO 添加域名参数
        origin.put("OriginType", "ip");   //主源站类型 cos：对象存储源站 third_party: 第三方存储源站 igtm: IGTM多活源 ip：IP 列表作为源站
        origin.put("OriginPullProtocol", "http");   //回源协议配置  http：强制http回源  follow：协议跟随回源  https：强制https回源，https回源时仅支持源站443端口
        origin.put("OriginCompany", "aws_s3");   //对象存储回源厂商  aws_s3: AWS S3   ali_oss: 阿里云 OSS   hw_obs: 华为 OBS  qiniu_kodo: 七牛云 kodo
        origin.put("ServerName", domain);   //回主源站时 Host 头部   当源站类型为cos或者第三方存储加速时,ServerName字段必填
        String ip1 = "16.163.136.60:80:1";
        String ip2 = "34.92.113.130:80:1";
        List<String> ipList = new ArrayList<>();
        ipList.add(ip1);
        ipList.add(ip2);
        origin.put("Origins", ipList);   //主源站列表
        param.put("Origin", origin);
        param.put("Domain", domain);  //域名dsdsa.npjjbd.com
        param.put("ServiceType", "download");    //加速域名业务类型
        param.put("Area", "mainland");  //地区  国内
        sc.put("Switch", "on");
        s.put("Switch", "on");
        param.put("Ipv6Access", sc);  //ipv6开启
        //cache配置
        HashMap<String, Object> map1 = new HashMap<>();
        HashMap<String, Object> map2 = new HashMap<>();
        HashMap<String, Object> cacheConfig1 = new HashMap<>();
        HashMap<String, Object> cacheConfig2 = new HashMap<>();
        HashMap<String, String> noCache2 = new HashMap<>();
        List<String> rulePaths1 = new ArrayList<>();
        List<String> rulePaths2 = new ArrayList<>();
        HashMap<String, Object> cache1 = new HashMap<>();
        //第一组缓存参数
        cache1.put("Switch", "on");
        cache1.put("CacheTime", 172800);
        cacheConfig1.put("Cache", cache1);
        rulePaths1.add("mp4");
        map1.put("CacheConfig", cacheConfig1);
        map1.put("RulePaths", rulePaths1);
        map1.put("RuleType", "file");
        //第二组缓存参数
        noCache2.put("Switch", "on");
        noCache2.put("Revalidate", "off");
        cacheConfig2.put("NoCache", noCache2);
        rulePaths2.add("php");
        rulePaths2.add("jsp");
        rulePaths2.add("asp");
        rulePaths2.add("aspx");
        map2.put("CacheConfig", cacheConfig2);
        map2.put("RulePaths", rulePaths2);
        map2.put("RuleType", "file");
        ArrayList<Map> ruleCacheList = new ArrayList<>();
        ruleCacheList.add(map1);
        ruleCacheList.add(map2);
        Map<String, Object> cache = new HashMap<>();
        cache.put("RuleCache", ruleCacheList);
        param.put("Cache", cache);
        //cacheKey配置
        Map<String, Object> cacheKeyMap = new HashMap<>();
        cacheKeyMap.put("IgnoreCase", "on");
        param.put("CacheKey", cacheKeyMap);

        param.put("HttpsBilling", s);  //开启https
        //添加证书信息
        HashMap<String, Object> httpsParam = new HashMap<>();
        HashMap<String, Object> certInfo = new HashMap<>();
        certInfo.put("Certificate", cert);
        certInfo.put("PrivateKey", key);
        httpsParam.put("CertInfo", certInfo);
        httpsParam.put("Switch", "on");
        param.put("Https", httpsParam);  //开启https
        res.append(tencentCloudService.getAddCdnDomain(param));
        log.info("添加域名结果：" + res);
        //判断返回值是否包含Error  如果有则失败
        if (res.toString().contains("Error")) {
            log.info("腾讯云cdn添加域名失败-----------------------");
            return false;
        }
        return true;
    }

    /**
     * 根据域名查询证书id
     *
     * @param
     * @param
     * @param domain
     * @return
     */
    private String getCertId(String domain) {
        Map<String, Object> certResult = tencentClient.getCertIdByDomain(domain, token, certUrl);
        log.info("证书基本信息：" + certResult);
        List<Map<String, Object>> certMessage = (List<Map<String, Object>>) certResult.get("data");
        List<Map<String, Object>> common = certMessage.stream().filter(x -> x.get("common").equals(domain)).collect(Collectors.toList());
        //再获取最新的证书（过期时效最长的）
        if (common.size() == 0) {
            log.info("腾讯云没有有效证书，请重新配置！！！");
        }
        //获取未过期的证书集合
        List<Map<String, Object>> endDateList = common.stream().filter(x -> compareTo(x.get("end_date").toString()) == true).collect(Collectors.toList());
        if (common.size() == 0) {
            log.info("腾讯云没有有效证书，请重新配置！！！!!!!");
        }
        Map<String, Object> certMess = null;
        if (endDateList.size() == 1) {
            certMess = endDateList.get(0);
        } else {
            //按有效期降序排列
            List<Map<String, Object>> list = sortByEndDate(endDateList);
            certMess = list.get(0);
        }
        log.info("最新证书信息：" + certMess);
        if (certMess.isEmpty()) {
            log.info("腾讯云cdn域名获取证书失败-----------------------");
            return null;
        }
        String certId = certMess.get("id").toString();
        return certId;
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

    /**
     * 判断是否过期
     *
     * @param dateParam
     */
    private Boolean compareTo(String dateParam) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = null;
        try {
            date = sdf.parse(dateParam);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        if (date.compareTo(new Date()) < 0) {
            return false;
        }
        return true;
    }

    private List<Map<String, Object>> sortByEndDate(List<Map<String, Object>> list) {
        List<Map<String, Object>> list1 = list.stream().sorted((o1, o2) -> {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            try {
                Date date1 = format.parse(o1.get("end_date").toString());
                Date date2 = format.parse(o2.get("end_date").toString());
                return Long.compare(date2.getTime(), date1.getTime());
            } catch (ParseException e) {
                e.printStackTrace();
            }
            return 0;
        }).collect(Collectors.toList());
        return list1;
    }


    private boolean getCheckResult(String domain, int times, TencentCloudService tencentCloudService) {
        if (times > 10) {
            return false;
        }
        String verifyDomainRecordResult = tencentCloudService.getVerifyDomainRecord(domain);
        log.info("验证域名解析结果：" + verifyDomainRecordResult);
        JSONObject verifyDomainRecord = JSONObject.parseObject(verifyDomainRecordResult);
        Map<String, Object> verifyDomainRecordResponse = (Map<String, Object>) verifyDomainRecord.get("Response");
        //判断返回值是否有Result字段
        // 验证域名解析结果：{"Response":{"Error":{"Code":"UnauthorizedOperation.CdnTxtRecordValueNotMatch","Message":"TXT\u89e3\u6790\u8bb0\u5f55\u9a8c\u8bc1\u4e0d\u5339\u914d"},"RequestId":"557de781-988b-4b86-bf5d-3a854adfa1e7"}}
        if (StringUtils.isBlank(String.valueOf(verifyDomainRecordResponse.get("Result"))) || StringUtils.equals(String.valueOf(verifyDomainRecordResponse.get("Result")), "null")) {
            log.info("腾讯云cdn域名解析未生效");
            try {
                Thread.sleep(1000 * 2);
                boolean result = getCheckResult(domain, times + 1, tencentCloudService);
                return result;
            } catch (InterruptedException e) {
                return false;
            }
        } else {
            String result = String.valueOf(verifyDomainRecordResponse.get("Result"));
            if (result != "true") {
                return false;
            }
            return true;
        }
    }

    /**
     * 判断是否存在TXT解析
     *
     * @param domain
     * @param token
     * @param record
     * @param typ
     * @return
     */
    public String getTxt(String domain, String token, String record, String typ) {
        Map<String, Object> txt = tencentClient.getTxt(domain, token, 1, domain2Url);
        List<Map<String, Object>> data = (List<Map<String, Object>>) txt.get("data");
        if (txt.size() == 0) {
            log.info("该域名没有解析！！");
            return "";
        }
        List<Map<String, Object>> collect = data.stream().filter(x -> String.valueOf(x.get("typ")).equals(typ))
                .filter(x -> String.valueOf(x.get("record")).equals(record))
                .collect(Collectors.toList());
        if (collect.size() == 0) {
            log.info("域名不存在该解析！！");
            return "";
        }
        Map<String, Object> txtMap = collect.get(0);
        String txtId = String.valueOf(txtMap.get("id"));
        return txtId;
    }


    private String getKsCname(String domain) {

        KsAPIEntrance ks = ApplicationContextUtil.getObject(KsAPIEntrance.class);

        String cname = null;

        try {
            // 1.域名认领
            String authContent = null;

            authContent = ks.GetDomainAuthContent(domain);

            if (StringUtils.isEmpty(authContent)) {

                log.info("*****************金山云认领失败");

                return null;

            }

            log.info("*******************认领完成：" + authContent);
            // 2. 从域名系统查询ID

            //先查域名系统对应的域名id
            Map<String, Object> resultDoumain = tencentClient.getDomainId(domain, token, domain2Url);
            log.info("域名数据值：" + resultDoumain);
            List<Map> data = (List<Map>) resultDoumain.get("data");
            Map<String, Object> domainMap = data.get(0);
            String domainID = domainMap.get("id").toString();

            if (StringUtils.isEmpty(domainID)) {

                log.info("*****************根据域名查询ID失败：" + domain);

                return null;
            }

            // 3. 去cdn系统去解析设置TXT

            //查询是否有TXT配置
            String txtId = getTxt(domainID, token, "ksy-cdnauth", "TXT");
            log.info("是否存在txt：" + txtId);

            String result = null;

            if (!"".equals(txtId)) {
                Map<String, Object> map = new HashMap<>();

                map.put("domain_id", domainID);

                map.put("record", "ksy-cdnauth");

                map.put("typ", "TXT");

                map.put("value", authContent);

                Map<String, Object> resultTxt = tencentClient.updateTxt(txtId, map, token, domain2Url);

                log.info("***************************金山云resultTxt：" + resultTxt);

                String code = resultTxt.get("code").toString();
                if (!"0".equals(code)) {
                    String msg = resultTxt.get("msg").toString();
                    log.info(msg);
                    return null;
                }
            } else {

                result = ApiUtils.parseCDNTXT(authContent, domainID);

                JSONObject jsonObject = JSON.parseObject(result);

                if (jsonObject.getIntValue("code") != 0) {

                    if (jsonObject.getString("msg").contains("存在")) {

                        log.info("**************金山云解析TXT:" + jsonObject.getString("msg"));
                    } else {

                        log.info("*****************金山云解析TXT失败");

                        return null;
                    }

                }
            }

            //4. 域名归属校验 -一分钟内只能调用一次，所以对于两个以上域名的情况肯定会失败
            String authDomainOwner = ks.authDomainOwner(domain);

            if (!authDomainOwner.equals("pass")) {

                log.info("*****************金山云域名归属校验失败--接口问题可不处理");
            }

            Thread.sleep(5000);
            log.info("****************域名加速前等待");

            //5. 域名加速
            Boolean addStatus = ks.addDomainBase(domain);

            int tryCount = 0;
            while (!addStatus && tryCount < 15) {

                tryCount++;

                log.info("***********域名加速重试第{}次", tryCount);

                Thread.sleep(1000 * 4);

                addStatus = ks.addDomainBase(domain);

                if (addStatus) {
                    break;
                }
            }

            if (!addStatus) {

                log.info("*****************金山云域名加速失败");

                return null;
            }

            //6.配置证书

//            String domainSub = domain.substring(domain.indexOf(".") + 1);
            //根据域名查出证书id
            String certId = getCertId(domain);

            if (StringUtils.isEmpty(certId)) {
                log.info("*****************金山云查询证书id失败");
            }
            //根据证书id获取证书
            Map<String, Object> certKeyAndCer = tencentClient.getCertMessage(certId, token, certUrl);

            log.info("**************金山云证书密钥与内容：" + certKeyAndCer);

            Map<String, String> certMap = (Map<String, String>) certKeyAndCer.get("data");

            if (certMap.isEmpty()) {
                log.info("金山云cdn域名获取证书内容与秘钥失败-----------------------");

                return null;
            }

            //获取金山去ID
            String ksDomainId = "";

            DomainSummary cdnDomains = ks.getCdnDomains(domain);

            ksDomainId = cdnDomains.getDomainId();

            if (StringUtils.isEmpty(ksDomainId)) {

                log.info("*****************金山云域名加速失败-域名ID获取失败");

                return null;
            }

            Boolean cerStatus = ks.configCertificate(domain, certMap, ksDomainId);

            if (!cerStatus) {
                log.info("金山云cdn配置证书内容与秘钥失败-----------------------");

                return null;
            }

            //7.查询cname
            GetDomainBaseResult cdnDomainBasic = ks.getCdnDomainBasic(ksDomainId);

            cname = cdnDomainBasic.getCname();

            log.info("*************金山云获取cname：" + cname);

            //8.设置墙跳
            ks.setForceRedirectConfig(ksDomainId);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("***************ksCname 异常！");
        }

        return cname;
    }

    private String getA8Cname(String domain, String cdnId) {

        log.info("****************A8CDN配置入口：domian :{} --{}", domain, cdnId);
        A8CdnService service = ApplicationContextUtil.getObject(A8CdnService.class);

        AddDomainRequestBean domainRequestBean = new AddDomainRequestBean();

        domainRequestBean.setDomain(domain);

        domainRequestBean.setProfileId(Integer.valueOf(cdnId));

        String cname = null;

        try {
            //1.设置证书
            Integer a8CertId = service.setCert(domain);
            if (a8CertId == null) {

                log.info("*****************A8添加证书失败");

                return null;
            }
            //2.获取加速后的域名ID
            Integer domainId = service.addDomain(domainRequestBean);
            if (domainId == null) {

                log.info("*****************A8获取加速后的域名ID失败");

                return null;
            }
            //3.获取cname
            cname = service.getCnameStatus(domainId);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("*******************A8获取Cname 异常！");
        }

        return cname;
    }
}