package com.yabo.domainsPool.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.exception.BusinessException;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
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

import java.util.*;

public class JenkinsBuildResultTask {

    public static Logger logger = LoggerFactory.getLogger(JenkinsBuildResultTask.class);

    public final static String jenkinsBuildResultTask = "process:task:jenkins_build_result_task_Unicorn";
    private final static String jenkinsBuildResultTaskLock = "process:task:jenkins_build_result_task_Unicorn:lock";

    /**
     * 获取任务锁的key
     *
     * @return
     */
    public static String getJenkinsBuildResultTaskLock(String taskId) {
        return jenkinsBuildResultTaskLock.concat(":").concat(taskId);
    }

    /**
     * 执行自动购买域名查询结果任务
     *
     * @param taskId 任务id
     * @return 1查询完毕，0查询等待，-1查询异常
     */
    public static int executeTask(String taskId) {

        try {
            logger.info("===============BIB2-jenkins发布结果查询taskId:" + taskId + "=================");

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

            //节点数据
            Map<String, Object> params = null;
//            Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
//            logger.info("---------------【jenkins发布结果查询】mapParam:");


            String historyId = "";
            boolean jobBuildResult = false;
            String remark = "";
            //获取historyId
            ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
            List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node7");

            ActLogEntity initActLog = initActLogList.get(0);
            List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
            logger.info("---------------【BIB2-jenkins发布结果查询】 detailArr:{}", detailArr);

            for (Object detail2 : detailArr) {
                Map<String, Object> paramForm = JSON.parseObject(detail2.toString(), Map.class);
                if (StringUtils.equals("historyId", (String) paramForm.get("id"))) {
                    historyId = paramForm.get("value").toString();
                }
            }

            logger.info("---------------【BIB2-jenkins发布结果查询】 historyId:{}", historyId);

            if (StringUtils.isNotEmpty(historyId)) {
                String resultMsg = CMDBUtil
                        .getApiValue("publish-new-java", "/publish/history/log/" + historyId);
                logger.info("---------------------【BIB2-jenkins发布结果查询】  resultMsg:{}", resultMsg);

                try {
                    JSONObject jsonObject = JSON.parseObject(resultMsg);

                    int code = (Integer) jsonObject.get("code");

                    if (code == 0) {

                        JSONObject jsonObject2 = JSON.parseObject(jsonObject.getString("data"));
                        logger.info("---------------------【BIB2-jenkins发布结果查询】 jsonObject2:{}", jsonObject2);

                        if (jsonObject2.getBoolean("hasMoreData")) { //数据还没接收完

                            logger.info("---------------------【BIB2-jenkins发布结果查询】 hasMoreData:{}", jsonObject2.getBoolean("hasMoreData"));
                            return 0;
                        }
                        String consoleLog = jsonObject2.getString("consoleLog");
                        String[] logArr = consoleLog.split("PLAY RECAP");
                        if (logArr.length >= 2) {
                            remark = logArr[1];
                        }
                        logger.info("---------------------【BIB2-jenkins发布结果查询】 consoleLog:{}", consoleLog);
                        if (consoleLog.indexOf("Finished: SUCCESS") != -1) {
                            jobBuildResult = true;
                        }

                    } else {
                        logger.info("---------------------【BIB2-jenkins发布结果查询】 重试");
                        return 0;
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    jobBuildResult = false;
                }
            }
            logger.info("---------------------【BIB2-jenkins发布结果查询】 jobBuildResult:{}", jobBuildResult);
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
//                param.put("value",params.get(idField.toString()));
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
            taskServcie.setVariable(taskId, "jobBuildResult", jobBuildResult);
//            taskServcie.setVariable(taskId, "jobBuildResult", true);
            taskServcie.complete(taskId, params);
            return 1;
        } catch (BusinessException e) {
            e.printStackTrace();
            logger.info("-----------------------------------return 0 err:{},", e.getMessage());

        }
        logger.info("--------------------BIB2-return 0");
        return 0;
    }
}
