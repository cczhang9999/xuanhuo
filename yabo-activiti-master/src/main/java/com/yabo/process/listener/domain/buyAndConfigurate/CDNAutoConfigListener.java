package com.yabo.process.listener.domain.buyAndConfigurate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.*;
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
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 自动配置CDN
 */
public class CDNAutoConfigListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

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
        List<String> planTextList = new ArrayList<>();
        List<String> dnsTextList = new ArrayList<>();
        List<String> planDomainList = new ArrayList<>();
        List<String> dnsDomainList = new ArrayList<>();

        List<Map<String, Object>> planDataList = new ArrayList<>();//预备信息
        List<Map<String, Object>> dnsDataList = new ArrayList<>();//DNS信息
        boolean needPlan = false; //是否需要预案

        try {

            resultList = cdnConfig(task, domainIdMap, hostMap, cnameMap, planTextList, dnsTextList, planDomainList, dnsDomainList, planDataList, dnsDataList);

            logger.info("******************resultList:" + resultList);

        } catch (Exception e) {
            logger.info("---------------" + "自动配置CDN异常");
        }
        logger.info("--------------hostMap:{}", hostMap);
        logger.info("--------------cnameMap:{}", cnameMap);

        boolean cdnResult = false;

        String uploadCertIdUrl = "/v2/cdn_vendor_domains/";

        JSONArray certIdList = new JSONArray();

        ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
        List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node10");
        ActLogEntity initActLog = initActLogList.get(0);

        List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
        logger.info("---------------cdn detailArr:{}", detailArr);
        for (Object detail : detailArr) {
            Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
            if (StringUtils.equals("certIdList", (String) paramForm.get("id"))) {
                logger.info("------certIdList；{}", paramForm.get("value"));
                certIdList = JSON.parseArray(paramForm.get("value").toString());
                logger.info("------certIdList2；{}", certIdList);
            }
        }

        ArrayList<String> failDomainsList = new ArrayList<>();

        StringBuffer remark = new StringBuffer();

        ArrayList<String> successDomainsList = new ArrayList<>();

        try {
            //主 与 备都存在
            for (String result : resultList) {
                JSONObject jsonObject = JSON.parseObject(result);
                //返回值为0的时候   还可能返回异常
                if (jsonObject.getIntValue("code") == 0) {
                    logger.info("-------cdn div_needPlan:{}", jsonObject.getString("div_needPlan"));
                    if (StringUtils.equals("1", jsonObject.getString("div_needPlan"))) {
                        needPlan = true;
                    }

                    //上传证书
                    Map<String, Object> paramMap = new HashedMap<>();
                    paramMap.put("resource", "create_cert");

                    JSONObject jsonObject2 = JSON.parseObject(jsonObject.getString("data"));

                    //配置cdn的id
                    String domainId = jsonObject2.getString("id");  //比如：1831401
                    logger.info("------上传证书domainID：{}", domainId);

                    //证书ID集合
                    certIdList.stream().parallel().forEach(obj -> {
                        Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                        logger.info("------------obj:{}", obj);
                        //获取域名名称
                        String domainName = jsonObject2.getString("name");
                        //取出对应的证书id
                        String certId = (String) paramForm.get(domainName);
                        logger.info("------------certId:{}", certId);
                        if (certId == null) {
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
                            }
                            logger.info("------------上传证书：{}", result2); //{"code":0,"msg":"\u8bc1\u4e66\u4e0a\u4f20\u6210\u529f"}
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
//									httpsMap.put("http2",jsonObject.getString("div_http2"));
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
                                                successDomainsList.add(domainName);
                                            } else {
                                                //设置强跳失败
                                                remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书成功 | 设置强跳失败）");
                                                failDomainsList.add(domainName);
                                            }
                                        }
                                        if (dataObject.size() == 0) {
                                            //设置强跳失败
                                            remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书成功 | 设置强跳失败）");
                                            failDomainsList.add(domainName);
                                        }

                                    } else {
                                        //设置强跳失败
                                        remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书成功 | 设置强跳失败）");
                                        failDomainsList.add(domainName);
                                    }
                                } else {
                                    remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书成功）");
                                }

                            } else {
                                //上传证书失败
                                remark.append(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书失败）");
//                                remark.add(jsonObject2.getString("name") + ":" + jsonObject.getString("div_name") + ":" + "（CDN配置成功 | CDN接入证书失败）") ;
                                failDomainsList.add(domainName);
                            }
                        }

                    });

                } else {

                    remark.append(jsonObject.getString("msg") + "|");

                }
            }
        } catch (Exception e) {
            logger.info("---------------------上传证书或者强跳报错：{}", e.getMessage());
            e.printStackTrace();
        }

        if (resultList.size() == 0) {
            cdnResult = false;
            remark.append("CDN配置失败");
        }

        logger.info("----------------needPlan:{}", needPlan);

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

        logger.info("-----cdn配置detail:" + detail);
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
        params.put("needPlan", needPlan);
        taskServcie.complete(taskId, params);
        logger.info("======================自动配置CDN结束======================");
    }

    /**
     * cdn接入
     */
    public List<String> cdnConfig(TaskEntity task, Map<String, String> domainIdMap, Map<String, String> hostMap, Map<String, String> cnameMap, List<String> planTextList,
                                  List<String> dnsTextList, List<String> planDomainList, List<String> dnsDomainList, List<Map<String, Object>> planDataList, List<Map<String, Object>> dnsDataList) {
        List<String> resultList = new ArrayList<>();
        try {

            String processInstanceId = task.getProcessInstanceId();
            Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
            List<String> listDomain = new ArrayList<String>();

            //获取所有的域名
            Object domainList = mapParam.get("domainList");
            logger.info("----------domainList:" + domainList);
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
            String cdnName = "";
            String cdnId = "";
            ;
            List<List<String>> planOriginIP = new ArrayList<>();
            List<String> cdnLinkList = new ArrayList<>();
            List<String> cdnLinkIdList = new ArrayList<>();
            String http2Https = "";
            String http2 = "";
            String needPlan = "0";
            List<String> planHttp2Https = new ArrayList<>();
            List<String> planHttp2 = new ArrayList<>();

            //遍历域名集合
            for (Object result : resultArray) {
                JSONArray objArray = JSON.parseArray(result.toString());
                for (Object obj : objArray) {
                    Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                    //预备cdn厂家id
                    if (StringUtils.equals("planCDNFactory", paramForm.get("id").toString())) {
                        planCdnIdArr.add(paramForm.get("vid").toString());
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

                    //cdn厂家
                    if (StringUtils.equals("CDNFactory", paramForm.get("id").toString()) && StringUtils.equals("解析CDN厂商", paramForm.get("name").toString())) {
                        cdnName = paramForm.get("value").toString();
                        cdnId = paramForm.get("vid").toString();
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

            if (planCdnIdArr.size() > 0) { //用户选择了预案cdn
                needPlan = "1";
            }

            logger.info("----------------needPlan:{}", needPlan);
            logger.info("------------------------CDN subIdArr	:{}", subIdArr);
            logger.info("------------------------CDN originIP	:{},{}", originIP, StringUtils.join(originIP, ","));  //主回源地址
            logger.info("------------------------CDN planOriginIP	:{}", planOriginIP);
            logger.info("------------------------CDN plan	:{},{},{},{},{}", planCdnIdArr, planCdnName, planContractItemList, planSiteList, planSubIdArr);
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
            //获取域名证书购买内容
            ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
            List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node10");
            ActLogEntity initActLog = initActLogList.get(0);

            List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
            logger.info("---------------调试CDN detailArr:{}", detailArr);
            for (Object detail : detailArr) {
                Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
                //证书购买成功的域名
                if (StringUtils.equals("certBuySuccessList", (String) paramForm.get("id"))) {
                    listDomain = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
                }
            }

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

                } else if (StringUtils.equals("云盾", cdnName)) { //云盾
                    List<Map<String, Object>> portsList = new ArrayList<>();
                    for (int i = 0; i < 2; i++) {
                        Map<String, Object> portsMap = new HashMap<>();
//						List<Map<String,Object>> recordsList = new ArrayList<>();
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
//						portsMap.put("records_list",recordsList);

                        portsMap.put("get_source_protocol", "0");
                        portsMap.put("load_balance", "0");
                        portsMap.put("back_source_type", "1");
//						portsMap.put("action","create");
                        portsMap.put("source_ips", sourceIpList);
                        portsList.add(portsMap);
                    }

                    paramMap.put("domain", domain);
                    paramMap.put("vendor_id", cdnId);
                    paramMap.put("ports", portsList);
                    logger.info("----------------------------解析CDN paramMap:{},{}", JSON.toJSONString(paramMap), cdnName);
                    result2 = CMDBUtil.executeApiRequest("domain2", cdnVendorUrl, "POST", paramMap);
//					result2 ="{\"msg\":\"域名接入成功！\",\"div_http2_https\":\"all\",\"code\":0,\"data\":{\"cname\":\"6cfaa5df.u87sjt9dj.live.cname.scname.com.\",\"name\":\"yyoik.u87sjt9dj.live\",\"id\":59948,\"check_status\":\"手动审核成功\"}}";

                    logger.info("------------------------result2:" + result2);
                    //保存cname
                    JSONObject result2Object = JSON.parseObject(result2);
                    result2Object.put("div_name", cdnName);
                    result2Object.put("div_vendor_id", cdnId);
                    result2Object.put("div_http2_https", http2Https);
                    result2Object.put("div_http2", http2);
                    result2Object.put("div_needPlan", needPlan);

                    resultList.add(JSON.toJSONString(result2Object));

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
                    result2 = CMDBUtil.executeApiRequest("domain2", cdnVendorUrl, "POST", paramMap);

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
                    dnsDomainList.add(domain);
                    JSONObject jsonObject2 = JSON.parseObject(jsonObject.getString("data"));
                    logger.info("-----------cname:{}", jsonObject2.getString("cname"));
                    cnameMap.put(domain, jsonObject2.getString("cname"));
                    domainIdMap.put(domain, jsonObject2.getString("id"));
                    if (StringUtils.isNotEmpty(jsonObject2.getString("cname"))) {
                        //去掉主机头
                        dnsTextList.add(domain.substring(domain.indexOf(".") + 1) + " " + host + " CNAME " + jsonObject2.getString("cname"));
                    } else {
                        logger.info("---------CDN接口没有返回cname:{}", result2);
                        throw new Exception("CDN接口没有返回cname" + result2);
                    }
                    //记录dns信息
                    Map<String, Object> dnsMap = new HashMap<>();
                    dnsMap.put("cdn_name", cdnName);
                    dnsMap.put("domain", domain);
                    dnsMap.put("extKey", extKey);
                    dnsMap.put("extKVal", extVal);
                    dnsMap.put("host", host);
                    dnsMap.put("vendor_list", cdnLinkList);
                    dnsMap.put("vendor_id", cdnLinkIdList.get(0));
                    dnsDataList.add(dnsMap);
                }
            }

            /** 配置预备cdn **/
            //预备CDN
            if (StringUtils.equals("1", needPlan)) {
                listDomain.parallelStream().forEach(domain -> {
                    StringBuilder result3 = new StringBuilder();
//                for (String domain : listDomain) {
                    int subIndex = 0;
                    int siteIndex = 0;
                    int contractIndex = 0;
                    int planHttp2Index = 0;
                    //预案厂商id
                    for (int i = 0; i < planCdnIdArr.size(); i++) {
                        Map<String, Object> paramMap = new HashedMap<>();
                        //生成主机头
                        String host = domain.substring(0, domain.indexOf("."));
                        logger.info("--------------i:{},{}", i, planCdnName.get(i));

                        Map<String, String> dataMap = new HashMap<>();

                        String planOriginIpStr = "";  //预案CDN 回源地址(主)
                        List<String> planOriginIpSpareList = new ArrayList<>();  //预案CDN 回源地址备
                        //预案CDN 回源地址(主)
                        for (int j = 0; j < planOriginIP.get(i).size(); j++) {
                            if (j == 0) {
                                planOriginIpStr = planOriginIP.get(i).get(j);
                            } else {
                                logger.info("---------planOriginIP.get{i}.get{j}:" + planOriginIP.get(i).get(j), i, j);
                                planOriginIpSpareList.add(planOriginIP.get(i).get(j));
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
//							portsMap.put("records_list",recordsList);

                                portsMap.put("get_source_protocol", "0");
                                portsMap.put("load_balance", "0");
                                portsMap.put("back_source_type", "1");
//							portsMap.put("action","create");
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

                            logger.info("------------------------plan result2:" + JSON.toJSONString(result2Object));

                            resultList.add(JSON.toJSONString(result2Object));
                            planHttp2Index++;

                        } else {
                            String divHttp2 = "";
                            if (planCdnName.size() > 0 && StringUtils.equals("灰域", planCdnName.get(i))) {
                                logger.info("-------planSiteList:{},siteIndex:{}", planSiteList, siteIndex);
                                dataMap.put("site", planSiteList.get(siteIndex));
                                extKey = "site";
                                extVal = planSiteList.get(siteIndex);
                                siteIndex++;

                            } else if (planCdnName.size() > 0 && StringUtils.equals("cdnetworks", planCdnName.get(i))) {
                                dataMap.put("contract-item", planContractItemList.get(contractIndex));

                                extKey = "contract-item";
                                extVal = planContractItemList.get(contractIndex);
                                contractIndex++;
                                if (planHttp2.size() > 0) {
                                    divHttp2 = planHttp2.get(planHttp2Index);
                                }

                            }
                            paramMap.put("vendor_id", planCdnIdArr.get(i));
                            paramMap.put("domain", domain);
                            paramMap.put("account_id", "");
                            paramMap.put("data", dataMap);
                            logger.info("----------------------------CDN paramMap:{}", paramMap, planCdnName.get(i));
                            result3.append(CMDBUtil.executeApiRequest("domain2", cdnVendorUrl, "POST", paramMap));

//						result2 = "{\"code\":0,\"msg\":\"\\u57df\\u540d\\u63a5\\u5165\\u6210\\u529f\\uff01\",\"data\":{\"name\":\"yyoik.u87sjt9dj.live\",\"domain_id\":1123484,\"cname\":\"2b7f8f5afc9g.u87sjt9dj.live.greycdn.net\",\"real_servers\":null,\"data_centers\":\"newwaf.gcp.pay.aiwaf.com:80 newwaf.gcp.pay.aiwaf.net:80 \",\"id\":59949}";
//						result2 = "{\"code\":0,\"msg\":\"\\u57df\\u540d\\u63a5\\u5165\\u6210\\u529f\\uff01\",\"data\":{\"name\":\"okiuyr.hu9o0ikx.live\",\"domain_id\":1122312,\"cname\":\"2b7f8f5afc9g.hu9o0ikx.live.greycdn.net\",\"real_servers\":null,\"data_centers\":\"newwaf.gcp.pay.aiwaf.com:80 newwaf.gcp.pay.aiwaf.net:80 \",\"id\":59919}}";

//						result2 = "{\"code\":0,\"msg\":\"\\u57df\\u540d\\u63a5\\u5165\\u6210\\u529f\\uff01\",\"data\":{\"name\":\"" + domain +"\",\"domain_id\":1119439,\"cname\":\"2b7f8f5afc9g.td76p80x.com.greycdn.net\",\"real_servers\":null,\"data_centers\":\"newwaf.gcp.pay.aiwaf.com:80 newwaf.gcp.pay.aiwaf.net:80 \",\"id\":59881}}";
                            logger.info("------------------------result2:" + result3);
                            JSONObject result2Object = JSON.parseObject(result3.toString());
                            result2Object.put("div_name", planCdnName.get(i));
                            result2Object.put("div_vendor_id", planCdnIdArr.get(i));
                            result2Object.put("div_http2_https", planHttp2Https.get(i));
                            result2Object.put("div_http2", divHttp2);

                            logger.info("------------------------plan result2:" + JSON.toJSONString(result2Object));
                            //保存cname

                            resultList.add(JSON.toJSONString(result2Object));
                        }
                        //解析result2,获得cname
                        JSONObject jsonObject = JSON.parseObject(result3.toString());
                        if (jsonObject.getIntValue("code") == 0) {
                            if (!planDomainList.contains(domain)) {
                                planDomainList.add(domain);
                            }

                            JSONObject jsonObject2 = JSON.parseObject(jsonObject.getString("data"));
                            logger.info("-----------cname:{}", jsonObject2.getString("cname"));
                            //cnameMap.put(domain, jsonObject2.getString("cname"));
                            domainIdMap.put(domain, jsonObject2.getString("id"));
                            if (StringUtils.isNotEmpty(jsonObject2.getString("cname"))) {
                                planTextList.add(domain.substring(domain.indexOf(".") + 1) + " " + host + " CNAME " + jsonObject2.getString("cname"));
                            } else {
                                logger.info("---------CDN接口没有返回cname:{}", result3);
//                                throw new Exception("CDN接口没有返回cname" + result2);
                            }

                            //记录预案信息
                            Map<String, Object> planMap = new HashMap<>();
                            planMap.put("cdn_name", planCdnName.get(i));
                            planMap.put("domain", domain);
                            planMap.put("extKey", extKey);
                            planMap.put("extKVal", extVal);
                            planMap.put("host", host);
                            planMap.put("vendor_list", cdnLinkList);
                            planMap.put("vendor_id", cdnLinkIdList.get(0));
                            logger.info("--------------cdn planMap:{}", planMap);
                            planDataList.add(planMap);
                        }
                    }
                });
            }

            logger.info("------------------------resultList:" + resultList);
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

}