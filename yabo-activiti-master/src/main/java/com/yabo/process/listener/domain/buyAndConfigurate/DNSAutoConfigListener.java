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

        //获取域名购买内容:CDN节点
        ActLogService actLogService3 = ApplicationContextUtil.getObject(ActLogService.class);
        List<ActLogEntity> initActLogList3 = actLogService3.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node4");
        ActLogEntity initActLog3 = initActLogList3.get(0);

        List<Object> detailArr3 = JSONObject.parseArray(initActLog3.getDetail());
        logger.info("------- dns:" + detailArr3);

        Map<String, String> cnameMap = new HashMap<>();
        Map<String, String> hostMap = new HashMap<>();
        JSONArray dnsDataList = new JSONArray();

        List<Map<String, Object>> cnameList = new ArrayList<>();
        List<String> domainList = new ArrayList<>();

        String domain = "";
        List<String> record = new ArrayList<>();
        List<String> host = new ArrayList<>();

        List<String> domainIdList = new ArrayList<String>();
        Map<String, String> domainIdMap = new HashMap<>();

        for (Object detail : detailArr3) {
            Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
            if (StringUtils.equals("dnsDomainList", (String) paramForm.get("id"))) {
                domain = paramForm.get("value").toString();
                domainList = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
            }

            if (StringUtils.equals("cname", (String) paramForm.get("id"))) {
                cnameMap = JSON.parseObject(paramForm.get("value").toString(), Map.class);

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

        logger.info("------------------domain:" + domain);
        logger.info("------------------record:" + record);
        logger.info("------------------host:" + host);

        Map<String, Object> parmMap = new HashedMap<>();
        parmMap.put("search", domain);
        String url = "/v2/domains/";
        String result = "";

        try {
            result = CMDBUtil.executeApiRequest("domain2", url, "GET", parmMap);
            JSONObject jsonObject = JSON.parseObject(result);
            logger.info("---------------dns result:{}", result);
            JSONArray resultArray2 = JSON.parseArray(jsonObject.getString("data"));
            for (int i = 0; i < resultArray2.size(); i++) {
                Map<String, Object> paramForm = JSON.parseObject(resultArray2.get(i).toString(), Map.class);
                domainIdList.add(paramForm.get("id").toString());
                domainIdMap.put(paramForm.get("name").toString(), paramForm.get("id").toString());
            }

            logger.info("------------------domainId:{},domainIdMap:{}", domainIdList, domainIdMap);

        } catch (Exception e) {
            logger.info("------" + "查询自动创建机器调用混合云结果异常3");
        }

        if (StringUtils.isNotEmpty(domain)) {
            boolean needDns = false;
            List<Integer> idList = new ArrayList<>();
            for (Object dnsData : dnsDataList) {
                Map<String, Object> paramForm = JSON.parseObject(dnsData.toString(), Map.class);
                logger.info("--------------paramForm:{}", paramForm);
                //云盾需要拆分cname
                if (StringUtils.equals("云盾", paramForm.get("cdn_name").toString())) {
                    Map<String, Object> cnameData = new HashMap<>();
                    cnameData.put("domain_name", paramForm.get("domain").toString().substring(paramForm.get("domain").toString().indexOf(".") + 1));
                    cnameData.put("record", paramForm.get("host"));
                    cnameData.put("vendor_list", paramForm.get("vendor_list"));
                    logger.info("--------cnameData:{}", cnameData);
                    cnameList.add(cnameData);
                    int vendorId = Integer.parseInt(paramForm.get("vendor_id").toString());
                    if (!idList.contains(vendorId)) {
                        idList.add(vendorId);
                    }
                } else {//走预案流程
                    logger.info("-------------------paramForm.get(\"cdn_name\").toString():{}", paramForm.get("cdn_name").toString());
                    needDns = true;
                }
            }

            // 拆分cname
            if (cnameList.size() > 0) {
                cname(idList, cnameList, domainList, domainIdMap);
            }

            logger.info("----------------needDns:{}", needDns);
            if (needDns) {
                dns(domainIdList, record, host);
            }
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
//		params.put("buyOrderNo", buyOrderNo);
        params.put("remark", remark);
        params.put("dnsResult", dnsResult);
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
                int searchTime = 1;
                //查询拆分情况
                while (searchFlag) {
                    if (searchTime > 30) {

                        logger.info("-------------超过最大查询次数，结束查询：{}", searchTime);

                        remark = "超过最大查询次数";

                        searchFlag = false;
                    }
                    Thread.sleep(5000);
                    String searchResult = CMDBUtil.getApiValue("domain2", "/v2/hy_waf/batch_cname/?task_id=" + cnameId);
                    logger.info("---------searchResult:{}", searchResult);
                    searchTime++;

                    logger.info("*************重试第{}次" + searchTime);

                    JSONObject searchObject = JSON.parseObject(searchResult);
                    JSONObject dataObject = JSON.parseObject(searchObject.getString("data"));
                    if (searchObject.getIntValue("code") == 0) {
                        if (dataObject.getIntValue("status") == 0) {//未完成，继续查询
                            continue;
                        }

                        if (dataObject.getIntValue("status") == 1) {//已完成
                            searchFlag = false;
                            JSONObject successObject = JSON.parseObject(dataObject.getString("success"));

                            //并行流去优化时间问题
                            domainList.parallelStream().forEach(domainStr -> {
//                            for (String domainStr : domainList) {
                                String domain = domainStr.substring(domainStr.indexOf(".") + 1);
                                logger.info("------------------dns domain:{}", domain);
                                JSONObject domainObject = JSON.parseObject(successObject.getString(domain));
                                logger.info("------domainObject:{},domain:{}", domainObject, domainStr);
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

                                    if (failArray.size() == 0 && successArray.size() > 0) {//没有失败的
                                        //获取预案信息
                                        String domainId = domainIdMap.get(domain);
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

                                            //开启预备解析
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
                                                //查询开启状态
                                                String openSearchUrl = "/v2/cdn_operate_by_record/?r_id=" + openObject.getIntValue("r_id");
                                                String openSearchResult = CMDBUtil.getApiValue("domain2", openSearchUrl);
                                                JSONObject openSearchObject = JSON.parseObject(openSearchResult);

                                                logger.info("------------------openSearchObject:{}", openSearchObject);

                                                if (openSearchObject.getIntValue("code") == 0) {
                                                    Map<String, Object> openSearchMap = JSON.parseObject(openSearchObject.getString("data"), Map.class);
                                                    if (StringUtils.equals("完成", openSearchMap.get("state").toString()) && (int) openSearchMap.get("fail_count") == 0) {
                                                        if (StringUtils.isEmpty(remark)) {
                                                            remark = "(拆分cname成功) | (开启预备解析成功)";
                                                        } else {
                                                            remark += "| (拆分cname成功) | (开启预备解析成功)";
                                                        }
                                                    } else {
                                                        if (StringUtils.isEmpty(remark)) {
                                                            remark = "(拆分cname成功) | (开启预备解析失败)";
                                                        } else {
                                                            remark += "| (拆分cname成功) | (开启预备解析失败)";
                                                        }
                                                        isOk = false;
                                                    }

                                                } else {
                                                    if (StringUtils.isEmpty(remark)) {
                                                        remark = "(拆分cname成功) | (开启预备解析失败)";
                                                    } else {
                                                        remark += "| (拆分cname成功) | (开启预备解析失败)";
                                                    }
                                                    isOk = false;
                                                }

                                            } else {
                                                dnsResult = false;
                                                if (StringUtils.isEmpty(remark)) {
                                                    remark = "(拆分cname成功) | (开启预备解析失败)";
                                                } else {
                                                    remark += "(拆分cname成功) | (开启预备解析失败)";
                                                }
                                                isOk = false;
                                            }
                                        }
//										dnsResult = true;
//										remark = "拆分cname成功";
                                    } else {
                                        dnsResult = false;
                                        if (StringUtils.isEmpty(remark)) {
                                            remark = "拆分cname失败";
                                        } else {
                                            remark += "拆分cname失败";
                                        }
                                        isOk = false;
                                        //remark = "拆分cname失败 ";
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

    private void dns(List<String> domainIdList, List<String> record, List<String> host) {

        String questMethod = "POST";
        String url = "/v2/records/";
        String result = "";
        try {
            for (int i = 0; i < domainIdList.size(); i++) {
                Map<String, Object> paramMap2 = new HashedMap<>();
                paramMap2.put("typ", "CNAME");
                paramMap2.put("record", record.get(i));
                paramMap2.put("value", host.get(i));
                paramMap2.put("domain_id", domainIdList.get(i));
                //paramMap2.put("ttl",600);
                logger.info("------DNS paramMap2:" + paramMap2);
                result = CMDBUtil.executeApiRequest("domain2", url, questMethod, paramMap2);
                JSONObject jsonObject = JSON.parseObject(result);
                if (jsonObject.getIntValue("code") == 0) {
                    dnsResult = true;
                    remark += "| " + jsonObject.get("msg");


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

}