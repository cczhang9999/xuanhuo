package com.yabo.process.listener.domain.buyAndConfigurate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.exception.BusinessException;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.*;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
public class CertificateBuyResultTask {

    public static Logger logger = LoggerFactory.getLogger(CertificateBuyResultTask.class);

    public final static String certificateAutoBuyConfigResultTask = "process:task:certificate_auto_buy_config_result_task";
    private final static String certificateAutoBuyConfigResultTaskLock = "process:task:certificate_auto_buy_config_result_task:lock";
    private static Map<String, List<String>> certBuySuccessListMap = new HashMap<>(); //证书购买成功
    private static Map<String, List<String>> certBuyFailListMap = new HashMap<>(); //证书购买失败
    private static Map<String, List<String>> certBuyProcessListMap = new HashMap<>(); //证书购买进行中
    private static Map<String, String> firstTimeMap = new HashMap<>();
    private static Map<String, String> secondTimeMap = new HashMap<>();
    private static Map<String, String> thirdTimeMap = new HashMap<>();
    private static Map<String, List<Map<String, String>>> certIdListMap = new HashMap<>(); //证书id列表
    private static Map<String, List<String>> orderNoSuccessListMap = new HashMap<>(); //成功订单号列表
    private static Map<String, List<String>> orderNoFailListMap = new HashMap<>(); //失败订单号列表
    private static Map<String, Integer> runtimesMap = new HashMap<>(); //
    private static Map<String, List<String>> buyOrderListMap = new HashMap<>(); //证书下单id

    /**
     * 获取任务锁的key
     *
     * @return
     */
    public static String getCertificateAutoBuyResultTaskLock(String taskId) {
        return certificateAutoBuyConfigResultTaskLock.concat(":").concat(taskId);
    }

    /**
     * 执行自动购买域名查询结果任务
     *
     * @param
     * @return 1查询完毕，0查询等待，-1查询异常
     */
    public static int executeTask(String taskId) {
        try {
            logger.info("===============证书自动购买结果查询taskId:" + taskId + "=================");

            ProcessEngine processEngine = ApplicationContextUtil.getObject(ProcessEngine.class);
            System.out.println("--------------1");
            Task task = processEngine.getTaskService().createTaskQuery().taskId(taskId).singleResult();
            System.out.println("--------------task: " + task);

            if (ObjectUtils.isEmpty(task)) {
                return 1;
            }

            List<String> certBuySuccessList = certBuySuccessListMap.get(taskId) != null ? certBuySuccessListMap.get(taskId) : new ArrayList<>();
            List<String> certBuyFailList = certBuyFailListMap.get(taskId) != null ? certBuyFailListMap.get(taskId) : new ArrayList<>();
            List<String> certBuyProcessList = certBuyProcessListMap.get(taskId) != null ? certBuyProcessListMap.get(taskId) : new ArrayList<>();
            List<Map<String, String>> certIdList = certIdListMap.get(taskId) != null ? certIdListMap.get(taskId) : new ArrayList<>();
            List<String> orderNoSuccessList = orderNoSuccessListMap.get(taskId) != null ? orderNoSuccessListMap.get(taskId) : new ArrayList<>();
            List<String> orderNoFailList = orderNoFailListMap.get(taskId) != null ? orderNoFailListMap.get(taskId) : new ArrayList<>();
            List<String> buyOrderList = buyOrderListMap.get(taskId) != null ? buyOrderListMap.get(taskId) : new ArrayList<>();
            String firstTime = firstTimeMap.get(taskId);
            String secondTime = secondTimeMap.get(taskId);
            String thirdTime = thirdTimeMap.get(taskId);
            int runtimes = runtimesMap.get(taskId) != null ? runtimesMap.get(taskId) : 1;

            logger.info("----------------runtimes:{}", runtimes);

            logger.info("------------------certBuySuccessList:{}", certBuySuccessList);

            logger.info("------------------certBuyFailList:{}", certBuyFailList);

            logger.info("------------------certBuyProcessList:{}", certBuyProcessList);

            String processInstanceId = task.getProcessInstanceId();
            String taskDefinitionKey = task.getTaskDefinitionKey();

            String modelKey = task.getProcessDefinitionId().split(":")[0];
            String taskName = task.getName();
            String userName = "流程系统";
            AtomicBoolean certificateResult = new AtomicBoolean(false);
            if (runtimes > 3) {
                certificateResult.set(false);
                logger.info("----runtimes >3 , 结束。 certificateResult:{}", certificateResult);
            }

            String remark = "成功";

            Object buyOrderNo = "";

            //获取全局变量
            Map<String, Object> certParam = ProcessUtil.getProcessParams(processInstanceId);

            String certAccount = ""; //证书账号
            String certPid = ""; //证书产品
            String certPeriod = "";//证书时期
            String certGroupId = ""; //证书分组
            String certSelect = ""; //证书是否收费
            Object domainList = certParam.get("domainList");

            JSONArray result3Array = JSON.parseArray(domainList.toString());

            for (Object result3 : result3Array) {
                JSONArray objArray = JSON.parseArray(result3.toString());
                for (Object obj : objArray) {
                    Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                    //证书账号
                    if (StringUtils.equals("certAccount", paramForm.get("id").toString())) {
                        certAccount = paramForm.get("vid").toString();
                    }
                    //证书产品
                    if (StringUtils.equals("certPid", paramForm.get("id").toString())) {
                        certPid = paramForm.get("vid").toString();
                    }
                    //证书时期
                    if (StringUtils.equals("certPeriod", paramForm.get("id").toString())) {
                        certPeriod = paramForm.get("vid").toString();
                    }
                    //证书分组
                    if (StringUtils.equals("certGroupId", paramForm.get("id").toString())) {
                        certGroupId = paramForm.get("vid").toString();
                    }
                    //证书是否收费 -- 0免费 1收费
                    if (StringUtils.equals("certSelect", paramForm.get("id").toString())) {
                        certSelect = paramForm.get("value").toString();
                    }

                }
            }

            //获取证书购买内容
            ActLogService actLogService3 = ApplicationContextUtil.getObject(ActLogService.class);
            List<ActLogEntity> initActLogList3 = actLogService3.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node9");
            ActLogEntity initActLog3 = initActLogList3.get(0);

            List<Object> detailArr3 = JSONObject.parseArray(initActLog3.getDetail());
            logger.info("---------------证书查询 detailArr:{}", detailArr3);
            for (Object detail : detailArr3) {
                Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
                if (StringUtils.equals("buyOrderNo", (String) paramForm.get("id"))) {
                    buyOrderNo = paramForm.get("value");
                }
            }

            logger.info("-----------------buyOrderNo：{}", buyOrderNo);

            List<String> listDomain = new ArrayList<String>();

            //获取域名购买内容
            ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
            List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "sid-F2CE48C5-28AD-4864-B811-28C5976F03E4");
            ActLogEntity initActLog = initActLogList.get(0);

            List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
            logger.info("---------------域名购买 detailArr:{}", detailArr);
            for (Object detail : detailArr) {
                Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
                if (StringUtils.equals("hostDomainList", (String) paramForm.get("id"))) {
                    listDomain = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
                }
            }

            logger.info("-------------------listDomain:{}", listDomain);

            if (ObjectUtils.isEmpty(buyOrderNo) && buyOrderList.size() == 0) {
                remark = "购买证书下单失败，订单号为空";
                logger.info("***************" + remark);
            } else {
                logger.info("-----buyOrderList:{}", buyOrderList);

                List<String> buyOrderNoList = new ArrayList<>();        //存放证书订单号
                //调用接口去查询证书购买结果
                if (buyOrderList.size() == 0) {

                    buyOrderNoList = Arrays.asList(buyOrderNo.toString().split(","));

                } else {
                    for (String buyOrder : buyOrderList) {
                        buyOrderNoList.add(buyOrder);
                    }
                }

                logger.info("-----buyOrderNoList:{}", buyOrderNoList);

                String finalCertSelect = certSelect;

                int finalRuntimes = runtimes;

                List<String> finalListDomain = listDomain;

                logger.info("并行处理订单查询流程开始");
                buyOrderNoList.parallelStream().forEach(no -> {

                    String newMark = "";

                    String url = "";
                    //免费
                    if (StringUtils.equals("0", finalCertSelect)) {
                        url = "/v1/encrypt_order/?id=" + no;
                    }
                    //付费
                    if (StringUtils.equals("1", finalCertSelect)) {
                        url = "/v1/to_order/?id=" + no;

                    }
                    String result = CMDBUtil.getApiValue("cert", url);
                    logger.info("---------------------查询证书购买结果 result:{}", result);

                    logger.info("----runtimes2:{}", finalRuntimes);
                    JSONObject jsonObject = JSON.parseObject(result);

                    logger.info("---------------------jsonObject:{}", jsonObject);

                    if (jsonObject.getIntValue("code") == 0) {
                        JSONArray objArray = JSON.parseArray(jsonObject.getString("data"));

                        if (objArray.size() == 0) {

                            newMark = "订单号不存在";

                            logger.info("*************订单号：{},{}", no, newMark);
                        }

                        for (Object obj : objArray) {
                            Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);

                            logger.info("----------------paramForm:{}", paramForm);
                            if (StringUtils.equals("成功", paramForm.get("status").toString())) {
                                certificateResult.set(true);
                                //记录订单号
                                logger.info("---------------tasks:{}", paramForm.get("tasks").toString());
                                //记录订单号
                                JSONArray taskArr = JSON.parseArray(paramForm.get("tasks").toString());
                                for (Object taskObject : taskArr) {
                                    logger.info("---------------taskObject:{}", taskObject);
                                    Map<String, Object> paramForm2 = JSON.parseObject(taskObject.toString(), Map.class);
                                    if (StringUtils.equals("0", finalCertSelect)) {
                                        if (!orderNoSuccessList.contains(paramForm2.get("id").toString())) {
                                            orderNoSuccessList.add(paramForm2.get("id").toString());
                                        }
                                    }
                                    if (StringUtils.equals("1", finalCertSelect)) {
                                        if (!orderNoSuccessList.contains(paramForm2.get("unique_id"))) {
                                            orderNoSuccessList.add(paramForm2.get("unique_id").toString());
                                        }
                                    }
                                }

                                //判断哪个域名购买证书成功
                                Object domainObject = paramForm.get("domains");
                                logger.info("---------------domainObject:{}", domainObject);
                                JSONArray a = JSON.parseArray(domainObject.toString());
                                for (Object aa : a) {
                                    if (finalListDomain.contains(aa) && !certBuySuccessList.contains(aa)) {
                                        certBuySuccessList.add(aa.toString());
                                        certBuySuccessListMap.put(taskId, certBuySuccessList);

                                        String url2 = "";

                                        //免费证书
                                        if (StringUtils.equals("0", finalCertSelect)) {
                                            url2 = "/v1/ssl_cert/?order_id=" + no;
                                        }
                                        //收费证书
                                        if (StringUtils.equals("1", finalCertSelect)) {
                                            url2 = "/v1/ssl_cert/?to_order_id=" + no;
                                        }

                                        String result2 = CMDBUtil.getApiValue("cert", url2);

                                        JSONObject jsonObject2 = JSON.parseObject(result2);
                                        if (jsonObject2.getIntValue("code") == 0) {

                                            JSONArray jsonArray2 = JSON.parseArray(jsonObject2.getString("data"));

                                            logger.info("----------------证书ID查询成功 -jsonArray2:{}", jsonArray2);
                                            for (Object obj2 : jsonArray2) {
                                                Map<String, Object> paramForm2 = JSON.parseObject(obj2.toString(), Map.class);
                                                Map<String, String> certIdMap = new HashMap<>();
                                                certIdMap.put(aa.toString(), paramForm2.get("id").toString());
                                                certIdList.add(certIdMap);
                                                certIdListMap.put(taskId, certIdList);
                                            }
                                        }

                                        logger.info("----------------证书购买成功 存在 aa:{},certIdList:{}", aa, certIdList);
                                    } else {
                                        logger.info("----------------证书购买成功  不存在 aa:{}", aa);
                                    }
                                    //从失败的证书列表中剔除成功的域名
                                    if (certBuyFailList.contains(aa)) {
                                        logger.info("----------------从失败的证书列表中剔除成功的域名 aa:{}", aa);
                                        certBuyFailList.remove(aa);
                                        certBuyFailListMap.put(taskId, certBuyFailList);
                                    }
                                    //从处理中的证书列表中剔除成功的域名
                                    if (certBuyProcessList.contains(aa)) {
                                        logger.info("----------------从处理中的证书列表中剔除成功的域名 aa:{}", aa);
                                        certBuyProcessList.remove(aa);
                                        certBuyProcessListMap.put(taskId, certBuyProcessList);
                                    }
                                }

                            } else if (StringUtils.equals("失败", paramForm.get("status").toString())) {

                                logger.info("-失败--------------tasks:{}", paramForm.get("tasks").toString());
                                //记录订单号
                                JSONArray taskArr = JSON.parseArray(paramForm.get("tasks").toString());
                                for (Object taskObject : taskArr) {
                                    logger.info("---------------taskObject:{}", taskObject);
                                    Map<String, Object> paramForm2 = JSON.parseObject(taskObject.toString(), Map.class);
                                    if (!orderNoFailList.contains(paramForm2.get("unique_id"))) {
                                        orderNoFailList.add(paramForm2.get("unique_id").toString());
                                    }
                                }

                                if (finalRuntimes > 3) { //如果重试了3次，直接失败
                                    certificateResult.set(false);
                                } else {
                                    //判断哪个域名购买证书失败
                                    Object domainObject = paramForm.get("domains");

                                    logger.info("购买证书失败域名---------------domainObject:{}", domainObject);

                                    JSONArray a = JSON.parseArray(domainObject.toString());

                                    for (Object aa : a) {
                                        if (finalListDomain.contains(aa) && !certBuyFailList.contains(aa)) {
                                            certBuyFailList.add(aa.toString());
                                            certBuyFailListMap.put(taskId, certBuyFailList);
                                            logger.info("----------------存在 aa:{}", aa);
                                        } else {
                                            logger.info("----------------不存在 aa:{}", aa);
                                        }

                                        //从处理中的证书列表中剔除失败的域名
                                        if (certBuyProcessList.contains(aa)) {
                                            logger.info("----------------从处理中的证书列表中剔除失败的域名 aa:{}", aa);
                                            certBuyProcessList.remove(aa);
                                            certBuyProcessListMap.put(taskId, certBuyProcessList);
                                        }
                                    }
                                    logger.info("----------------再次发起购买：{}", finalRuntimes);
//                                  return 0;
                                }
                            } else if (StringUtils.equals("进行中", paramForm.get("status").toString())) {
                                if (!buyOrderList.contains(no)) {
                                    buyOrderList.add(no);
                                }

                                //判断哪个域名购买证书失败
                                Object domainObject = paramForm.get("domains");

                                logger.info("进行中---------------domainObject:{}", domainObject);
                                JSONArray a = JSON.parseArray(domainObject.toString());
                                for (Object aa : a) {
                                    if (finalListDomain.contains(aa) && !certBuyProcessList.contains(aa)) {

                                        certBuyProcessList.add(aa.toString());

                                        certBuyProcessListMap.put(taskId, certBuyProcessList);

                                        logger.info("----------------存在 aa:{}", aa);
                                    } else {
                                        logger.info("----------------不存在 aa:{}", aa);
                                    }
                                }

                            }
                            newMark = paramForm.get("status").toString();

                            logger.info("***************status:" + newMark);
                        }

                    } else {

                        newMark = jsonObject.getString("msg");

                        logger.info("***************msg:" + newMark);
                    }

                });
       // 订单结果处理结束
                logger.info("并行处理订单查询流程结束");

                if (remark != "订单号不存在") {
                    switch (runtimes) {
                        case 1:
                            firstTime = "证书购买成功的域名：" + certBuySuccessList.toString() + " | " + "证书购买失败的域名：" + certBuyFailList.toString() + " | "
                                    + "证书购买进行中的域名：" + certBuyProcessList.toString() + "成功订单号：" + orderNoSuccessList.toString() + "|" + "失败订单号: " + orderNoFailList.toString();
                            firstTimeMap.put(taskId, firstTime);
                            break;
                        case 2:
                            secondTime = "证书购买成功的域名：" + certBuySuccessList.toString() + " | " + "证书购买失败的域名：" + certBuyFailList.toString() + " | "
                                    + "证书购买进行中的域名：" + certBuyProcessList.toString() + "成功订单号：" + orderNoSuccessList.toString() + "|" + "失败订单号: " + orderNoFailList.toString();
                            secondTimeMap.put(taskId, secondTime);
                            break;
                        default:
                            thirdTime = "证书购买成功的域名：" + certBuySuccessList.toString() + " | " + "证书购买失败的域名：" + certBuyFailList.toString() + " | "
                                    + "证书购买进行中的域名：" + certBuyProcessList.toString() + "成功订单号：" + orderNoSuccessList.toString() + "|" + "失败订单号: " + orderNoFailList.toString();
                            thirdTimeMap.put(taskId, thirdTime);


                    }

                    logger.info("-----firstTime:{},{}", firstTime, runtimes);
                    logger.info("-----secondTime:{},{}", secondTime, runtimes);
                    logger.info("-----thirdTime:{},{}", thirdTime, runtimes);

                    //没有进行中和失败的域名，全是成功的，流程成功
                    if (certBuyProcessList.size() == 0 && certBuyFailList.size() == 0 && certBuySuccessList.size() == listDomain.size()) {
                        certificateResult.set(true);

                    }
                    //没有进行中，但是有失败的
                    if (certBuyProcessList.size() == 0 && certBuyFailList.size() > 0) {
                        //重试次数不够3次，重新购买失败的域名证书
                     /*   if (runtimes <= 3) {

                            logger.info("----------------证书再次发起购买：{}", runtimes);
                            Map<String, Object> paramMap = new HashMap<>();
                            //收费证书传入参数
                            if (StringUtils.equals("1", certSelect)) {
                                paramMap.put("domains", certBuyFailList);
                                paramMap.put("vendor_id", certAccount);
                                paramMap.put("pid", certPid);
                                paramMap.put("period", certPeriod);
                                paramMap.put("group_id", certGroupId);
                                paramMap.put("retry", 1);
                                paramMap.put("interval", 10);
                            }
                            //免费证书传入参数
                            if (StringUtils.equals("0", certSelect)) {
                                paramMap.put("domains", certBuyFailList);
                                paramMap.put("group_id", certGroupId);
                                paramMap.put("retry", 1);
                                paramMap.put("interval", 10);
                            }

                            logger.info("----------------------证书再次购买参数：{}", paramMap);
                            String result2 = "";
                            if (StringUtils.equals("1", certSelect)) {
                                result2 = CMDBUtil.executeApiRequest("cert", "/v1/to_order/", "POST", paramMap);
                            }
                            if (StringUtils.equals("0", certSelect)) {
                                result2 = CMDBUtil.executeApiRequest("cert", "/v1/encrypt_order/", "POST", paramMap);
                            }
//                            String result2 ="{\"code\":0,\"msg\":\"\\u521b\\u5efa\\u6210\\u529f\",\"data\":{\"id\":49}}";
                            logger.info("---------------------失败后购买结果result2:{}", result2);
                            //记录新购买id
                            JSONObject result2Object = JSON.parseObject(result2);
                            if (result2Object.getIntValue("code") == 0) {
                                JSONObject result2DataObject = JSON.parseObject(result2Object.getString("data"));
                                if (!buyOrderList.contains(result2DataObject.getString("id"))) {
                                    buyOrderList.add(result2DataObject.getString("id"));
                                }

                                logger.info("------------------buyOrderList - 再次购买:{}", buyOrderList);
                            }
                            runtimes++;
                            runtimesMap.put(taskId, runtimes);
                            buyOrderListMap.put(taskId, buyOrderList);
                            logger.info("--------buyOrderListmap;{}", buyOrderListMap);
                            return 0;
                        } else { //超过3次，直接失败
                            certificateResult.set(false);
                            logger.info("---------------------超过3次，直接失败:{}", runtimes);
                        }
                   */
                        runtimes++;
                        certificateResult.set(false);
                        runtimesMap.put(taskId, runtimes);
                    }
                    //有进行中的且重试次数小于3，直接查询
                    if (certBuyProcessList.size() > 0 && runtimes < 3) {
                        buyOrderListMap.put(taskId, buyOrderList);
                        return 0;
                    }
                }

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
                    break;
                }
                Map<String, Object> param = new HashMap<String, Object>();
                param.put("id", idField.toString());
                if (("certificateResult").equals(String.valueOf(idField))) {
                    // 为了使流程可以顺利进行，即使有失败的证书也让流程可以正常执行
                    param.put("value", true);
                } else if (("remark").equals(String.valueOf(idField))) {
                    param.put("value", remark);
                } else if (("firstTime").equals(String.valueOf(idField))) {
                    param.put("value", firstTime);
                } else if (("secondTime").equals(String.valueOf(idField))) {
                    param.put("value", secondTime);
                } else if (("thirdTime").equals(String.valueOf(idField))) {
                    param.put("value", thirdTime);
                } else if (("certBuySuccessList").equals(String.valueOf(idField))) {
                    param.put("value", String.join(",", certBuySuccessList));
                } else if (("certIdList").equals(String.valueOf(idField))) {
                    param.put("value", JSON.toJSONString(certIdList));
                } else {
                    param.put("value", null);
                }
                param.put("id", idField.toString());
                param.put("name", paramForm.get("name"));
                detail.add(param);
            }
            logger.info("---------------------certBuySuccessListMap:{}", certBuySuccessListMap);

            certBuySuccessListMap.remove(taskId);
            certBuyFailListMap.remove(taskId);
            certBuyProcessListMap.remove(taskId);
            certIdListMap.remove(taskId);
            orderNoSuccessListMap.remove(taskId);
            orderNoFailListMap.remove(taskId);

            firstTimeMap.remove(taskId);
            secondTimeMap.remove(taskId);
            thirdTimeMap.remove(taskId);
            runtimesMap.remove(taskId);
            buyOrderListMap.remove(taskId);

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
            logger.info("**************remark:" + remark);

            // 为了使流程可以顺利进行，即使有失败的证书也让流程可以正常执行
            params.put("certificateResult", true);
            taskServcie.complete(taskId, params);

            return 1;
        } catch (BusinessException e) {
            e.printStackTrace();
        }
        logger.info("-----------------------------------return 0");
        return 0;
    }

}
