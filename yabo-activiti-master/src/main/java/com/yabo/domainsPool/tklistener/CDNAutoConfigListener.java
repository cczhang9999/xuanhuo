package com.yabo.domainsPool.tklistener;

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
//                String host = domain.substring(0, domain.indexOf("."));
//                hostMap.put(domain, host);
//
                String extKey = "";
                String extVal = "";
                Map<String, String> dataMap = new HashMap<>();
                dataMap.put("origin_ip", originIpStr);  //回源地址主
                dataMap.put("origin_ip_spare", StringUtils.join(originIpSpareList, ","));  //回源地址子集合
                Map<String, Object> paramMap = new HashedMap<>();

                log.info("******************cdn主厂商：" + cdnNameList);
                for (String cdnName : cdnNameList) {
                    if (StringUtils.equals("云盾", cdnName)) { //云盾
                        log.info("***********************cdn 云盾解析入口");

                        List<Map<String, Object>> portsList = new ArrayList<>();
                        for (int i = 0; i < 2; i++) {
                            Map<String, Object> portsMap = new HashMap<>();

                            //回源地址集合
                            List<Map<String, Object>> sourceIpList = new ArrayList<>();

                            //回源地址 相关数据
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
                        //参数信息
                        paramMap.put("domain", domain);
                        paramMap.put("vendor_id", cdnId);  //cdn厂商
                        paramMap.put("ports", portsList);  //回源信息
                        logger.info("----------------------------解析TKCDN paramMap:{}", JSON.toJSONString(paramMap));

                        try {

                            result2 = CMDBUtil.executeApiRequest("domain2", cdnVendorUrl, "POST", paramMap);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        JSONObject result2Object = JSON.parseObject(result2);

                        logger.info("-----------------------TK-result2:" + result2Object);

                        //保存cname
                        result2Object.put("div_name", cdnName);
                        result2Object.put("div_vendor_id", cdnId);
                        result2Object.put("div_http2_https", http2Https);
                        result2Object.put("div_http2", http2);
                        result2Object.put("div_needPlan", needPlan);

                        logger.info("-----------------------TKcdnVendor解析结束-:" + result2Object);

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
                        /**  S3  **/
                        if (DomainPoolStatusEnum.DOMAIN_S3_KS.getMsg().equals(cdnName) || DomainPoolStatusEnum.DOMAIN_S3_TX.getMsg().equals(cdnName)) {

                            inlandCnameMap.put(domain, jsonObject2.getString("cname"));

                            log.info("***********************inlandCnameMap:" + inlandCnameMap);

                        }else {
                            cnameMap.put(domain, jsonObject2.getString("cname"));
                            domainIdMap.put(domain, jsonObject2.getString("id"));
                            if (StringUtils.isNotEmpty(jsonObject2.getString("cname"))) {
                                /**  TK  **/
                                // 如果是 TK 类型
                                dnsTextList.add(domain + " " + " CNAME " + jsonObject2.getString("cname")); //无具体效用  做数据库信息使用

                                log.info("*********************dnsTextList:" + dnsTextList);
                            } else {
                                logger.info("---------CDN接口没有返回cname:{}", result2);
                                throw new Exception("CDN接口没有返回cname" + result2);
                            }
                        }
                        //记录dns-息
                        Map<String, Object> dnsMap = new HashMap<>();
                        dnsMap.put("cdn_name", cdnName);
                        dnsMap.put("domain", domain);
                        dnsMap.put("extKey", extKey);
                        dnsMap.put("extKVal", extVal);
                        dnsMap.put("host", null);
                        dnsMap.put("vendor_list", cdnLinkList);
                        if (cdnLinkIdList.size() > 0){
                            dnsMap.put("vendor_id", cdnLinkIdList.get(0));
                        }
                        dnsDataList.add(dnsMap);

                        log.info("*********************解析主cdn结果结束：" + dnsMap);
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