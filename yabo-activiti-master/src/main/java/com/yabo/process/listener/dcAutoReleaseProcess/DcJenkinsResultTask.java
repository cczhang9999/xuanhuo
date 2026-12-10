package com.yabo.process.listener.dcAutoReleaseProcess;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.domainsPool.listener.JenkinsBuildResultTask;
import com.yabo.exception.BusinessException;
import com.yabo.process.listener.dcEbPayOnline.DcEbpayAlertSupport;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.DcAutoPublishResultEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.PublishHistoryEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.DcAutoPublishService;
import com.yabo.process.service.FormService;
import com.yabo.process.service.PublishHistoryService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.ProcessUtil;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.sql.Array;
import java.util.*;

public class DcJenkinsResultTask {
    public static Logger logger = LoggerFactory.getLogger(JenkinsBuildResultTask.class);

    public final static String dcJenkinsResultTask = "process:task:dc_auto_jenkins_result_task";
    private final static String dcJenkinsResultTaskLock = "process:task:dc_auto_jenkins_result_task:lock";

    /**
     * 获取任务锁的key
     *
     * @return
     */
    public static String getJenkinsBuildResultTaskLock(String taskId) {
        return dcJenkinsResultTaskLock.concat(":").concat(taskId);
    }

    /**
     * 执行自动购买域名查询结果任务
     *
     * @param taskId 任务id
     * @return 1查询完毕，0查询等待，-1查询异常
     */
    public static int executeTask(String taskId) {

        try {
            logger.info("===============Dcjenkins发布结果查询taskId:" + taskId + "=================");

            ProcessEngine processEngine = ApplicationContextUtil.getObject(ProcessEngine.class);
            Task task = processEngine.getTaskService().createTaskQuery().taskId(taskId).singleResult();
            if (ObjectUtils.isEmpty(task)) {
                return 1;
            }
            String processInstanceId = task.getProcessInstanceId();
            String taskDefinitionKey = task.getTaskDefinitionKey();

            String modelKey = task.getProcessDefinitionId().split(":")[0];
            String taskName = task.getName();
            String userName = "流程系统";


            String historyId = "";
            boolean jobBuildResult = false;
            boolean waitingForJobs = false;
            String remark = "";
            //获取historyId
            ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
            List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node1");

            ActLogEntity initActLog = initActLogList.get(0);
            List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
            logger.info("---------------【jenkins发布结果查询】 detailArr:{}", detailArr);

            for (Object detail2 : detailArr) {
                Map<String, Object> paramForm = JSON.parseObject(detail2.toString(), Map.class);
                if (StringUtils.equals("historyId", (String) paramForm.get("id"))) {
                    historyId = paramForm.get("value").toString();
                }
            }

            logger.info("---------------【jenkins发布结果查询】 historyId:{}", historyId);

            // 去掉前后的方括号并分割字符串

            List<String> message = Arrays.asList(historyId.split(","));


//            historyId = historyId.substring(1, historyId.length() - 1);  // 去掉 "[" 和 "]"
//            List<String> hisIdList = Arrays.asList(historyId.split(","));

//            DcAutoPublishService dcAutoPublishService = ApplicationContextUtil.getObject(DcAutoPublishService.class);
//            List<DcAutoPublishResultEntity> dcAutoPublishResultEntityList = new ArrayList<>();

            for (String mes : message) {
                String jobName = mes.split(":")[0].trim();
                String hisId = mes.split(":")[1].trim();
                if (StringUtils.isNotEmpty(hisId)) {
                    //  查询发布情况
                    String resultMsg = CMDBUtil
                            .getApiValue("publish-new-java", "/publish/history/log/" + hisId);
//                    logger.info("---------------------【jenkins发布结果查询】  resultMsg:{}", resultMsg);
                    //  解析返回值
                    try {
                        JSONObject jsonObject = JSON.parseObject(resultMsg);
                        int code = (Integer) jsonObject.get("code");
                        logger.info("-----------【jenkins发布结果查询】  codeMsg:{}", code);
                        if (code == 0) {

                            JSONObject jsonObject2 = JSON.parseObject(jsonObject.getString("data"));

                            if (jsonObject2.getBoolean("hasMoreData")) { //数据还没接收完

//                                logger.info("---------------------【jenkins发布结果查询】 hasMoreData:{}", jsonObject2.getBoolean("hasMoreData"));
                                // 继续检查其他服务，避免前面的运行中服务延迟后续失败告警。
                                waitingForJobs = true;
                                continue;
                            }
                            String consoleLog = jsonObject2.getString("consoleLog");
                            String[] logArr = consoleLog.split("PLAY RECAP");
                            if (logArr.length >= 2) {
//                                remark = logArr[1];
                            }
                            logger.info("---------------------【jenkins发布结果查询】 consoleLog:{}", consoleLog);
                            if (consoleLog.indexOf("Finished: SUCCESS") != -1) {
                                jobBuildResult = true;
                                remark = remark + jobName + ":" + hisId + " : 发布成功!" + "\n";

//                                saveDcAutoResult(processInstanceId,"SUCCESS", hisId, dcAutoPublishService);

                                logger.info(remark + jobName + ":" + hisId + " : 发布成功!");
                            }else if (consoleLog.indexOf("Finished: FAILURE") != -1){
                                DcEbpayAlertSupport.notifyFailure(processEngine.getTaskService(), task, jobName, hisId, consoleLog);
                                jobBuildResult = true;
                                remark = remark + jobName + ":" + hisId + " : 发布失败!" + "\n";

//                                saveDcAutoResult(processInstanceId,"FAILURE", hisId, dcAutoPublishService);

                                logger.info(remark + jobName + ":" + hisId + " : 发布失败!");
                            }else {
                                jobBuildResult = true;
                                if (consoleLog.contains("Finished: ABORTED") || consoleLog.contains("Finished: UNSTABLE")
                                        || consoleLog.contains("Finished: NOT_BUILT")) {
                                    DcEbpayAlertSupport.notifyFailure(processEngine.getTaskService(), task, jobName, hisId, consoleLog);
                                }
                                remark = remark + jobName + ":" + hisId + " : 发布异常!" + "\n";
                                logger.info(remark + jobName + ":" + hisId + " : 发布异常!");
                            }
                            logger.info(remark);
                        } else if (code == 3003){
                            jobBuildResult = true;
                            remark = remark + jobName + ":" + hisId + " : 发布异常，时间过短，无法获取日志!" + "\n";
                            logger.info("---------------------【jenkins发布结果查询】 发布异常，时间过短，无法获取日志");
                        }
                        else {
                            logger.info("---------------------【jenkins发布结果查询】 重试");
                            // 查询异常时等待下轮，保留对其他服务的检查。
                            waitingForJobs = true;
                        }

                    } catch (Exception e) {
                        waitingForJobs = true;
                        e.printStackTrace();
                    }
                }
            }

            logger.info("---------------------【jenkins发布结果查询】 jobBuildResult:{}", jobBuildResult);
            //  如果jobBuildResult为false  那么进行重试
            if (waitingForJobs || jobBuildResult == false){
                return 0;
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
                    continue;
                }
                Map<String, Object> param = new HashMap<String, Object>();
                param.put("id", idField.toString());
                param.put("name", paramForm.get("name"));
                if (("jobBuildResult").equals(String.valueOf(idField))) {
                    param.put("value", jobBuildResult);
                } else if (("remark").equals(String.valueOf(idField))) {
                    param.put("value", remark);
                } else {
                    param.put("value", null);
                }
                detail.add(param);
            }


            //提交任务日志
            ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);

            List<ActLogEntity> existingLogs = actLogService.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, taskDefinitionKey);

            ActLogEntity actLogEntity;
            if (existingLogs == null || existingLogs.isEmpty()) {
                actLogEntity = new ActLogEntity();
            } else {
                // 复用已有实体及其主键，避免每次重试都新增
                actLogEntity = existingLogs.get(0);
            }

            actLogEntity.setUserName(userName);
            actLogEntity.setProcessInstanceId(processInstanceId);
            actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
            actLogEntity.setDetail(JSON.toJSONString(detail));
            actLogEntity.setOperateTime(new Date());

            actLogService.saveAndFlush(actLogEntity);

            //提交任务节点
            TaskService taskServcie = ApplicationContextUtil.getObject(TaskService.class);
            taskServcie.claim(taskId, userName);
            taskServcie.setVariable(taskId, "jobBuildResult", true);
            taskServcie.complete(taskId);
            return 1;
        } catch (BusinessException e) {
            e.printStackTrace();
            logger.info("-----------------------------------return 0 err:{},", e.getMessage());

        }
        logger.info("-----------------------------------return 0");
        return 0;
    }

//    private static void saveDcAutoResult(String processInstanceId, String result, String hisId, DcAutoPublishService dcAutoPublishService) {
//        DcAutoPublishResultEntity dcAutoPublishResultEntity = dcAutoPublishService.findByPublishId(hisId);
//        dcAutoPublishResultEntity.setPublishResult(result);
//        dcAutoPublishResultEntity.setUpdateTime(new Date());
//        dcAutoPublishService.save(dcAutoPublishResultEntity);
//    }
}
