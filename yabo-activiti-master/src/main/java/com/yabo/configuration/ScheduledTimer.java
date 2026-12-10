package com.yabo.configuration;

import com.yabo.constant.CommonConstants;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ModelCategoryRelationEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.*;

import com.yabo.system.entity.UserEntity;

import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.ApprovalMessagePushUtil;
import com.yabo.util.DateFormateUtil;
import com.yabo.util.JumpTaskCmdService;
import com.yabo.util.MongoUtil;
import com.yabo.util.ProcessUtil;

import org.activiti.engine.HistoryService;

import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;

import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.RepositoryServiceImpl;
import org.activiti.engine.impl.TaskServiceImpl;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


import java.util.*;
import java.util.concurrent.CompletableFuture;

@Component
public class ScheduledTimer {

    private static Map<String, List<ActivityImpl>> processActivitiMap = new HashMap<>();
    @Autowired
    protected UserService userService;
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private TaskService taskService;
    @Autowired
    private RepositoryService repositoryService;
    @Autowired
    private ProcessApplyService processApplyService;
    @Autowired
    private ActLogService actLogService;

    @Autowired
    private ApprovalMessagePushUtil messagePushUtil;
    @Autowired
    private ModelCategoryRelationService modelCategoryRelationService;


    //临时存储流程id避免重复发送
    //private  List<String> idList = new ArrayList<>();

    /**
     * 通过时间秒毫秒数判断两个时间的间隔
     *
     * @param date1
     * @param date2
     * @return
     */
    public static int differentDaysByMillisecond(Date date1, Date date2) {
        int days = (int) ((date2.getTime() - date1.getTime()) / (1000 * 3600 * 24));
        return days;
    }

    @Async
    @Scheduled(cron = "0 0 20 * * ? ")
    public void executeGetRepayTask() {
        StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
        //流程实力查询条件
        Thread current = Thread.currentThread();

        logger.info(" ==================================================================定时任务1:" + current.getId() + ",name:" + current.getName());

        StringBuffer strSql = new StringBuffer(" select * from ACT_RU_TASK ");

        List<Task> tasks = taskService.createNativeTaskQuery().sql(strSql.toString()).list();

        CompletableFuture[] cfs = tasks.stream().map(task -> CompletableFuture.supplyAsync(() -> {

            Map<String, Object> tmp = new HashMap<String, Object>();

            try {
                if (null != task) {
                    ProcessApplyEntity processApplyEntity = processApplyService
                            .findByProcessInstanceId(task.getProcessInstanceId());
                    if (null != processApplyEntity && null != processApplyEntity.getApplyTime()) {
                        int days = differentDaysByMillisecond(DateFormateUtil.asDate(processApplyEntity.getApplyTime()),
                                new Date());
                        if (days >= 15) { // 15天自动结束
                            //判断是否启用了定时关闭开关
                            boolean timedEndSwitch = modelCategoryRelationService.getByTimedEndSwitch(processApplyEntity.getType());
                            if (timedEndSwitch) {
                                TaskServiceImpl taskServiceImpl = (TaskServiceImpl) taskService;
                                // 直接跳转到结束
                                String eventActivityId = getEndEventActivityId(processApplyEntity.getType());
                                taskServiceImpl.getCommandExecutor()
                                        .execute(new JumpTaskCmdService(task.getExecutionId(), eventActivityId));
                                String assignee = task.getAssignee();
                                String taskDefinitionKey = task.getTaskDefinitionKey();
                                String params = "[{\"status\":\"验收\"},{\"id\":\"remark\",\"name\":\"描述\",\"value\":\"系统强制结束\"}]";
                                // 下面是添加日志记录
                                ActLogEntity actLog = new ActLogEntity();
                                actLog.setUserId(assignee);
                                Optional<UserEntity> user = userService.findById(assignee);
                                actLog.setUserName(user.isPresent() ? user.get().getName() : "");
                                actLog.setProcessInstanceId(task.getProcessInstanceId());
                                actLog.setTaskDefinitionKey(taskDefinitionKey);
                                actLog.setDetail(params);
                                actLog.setOperateTime(new Date());
                                actLogService.save(actLog);
                                // 更新流程结束方式


                                processApplyEntity.setEndType(ProcessStatusConstant.FINISH_PROCESS_FORCE);
                                processApplyService.save(processApplyEntity);
                                //推送发起人消息
                                String taskName = task.getName();
                                String taskId = task.getId();
                                String processInstanceId = task.getProcessInstanceId();
                                String processDefinitionId = task.getProcessDefinitionId();
                                ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(task.getProcessDefinitionId()).singleResult();
                                String processDefinitionName = processDefinition.getName();
                                HistoricTaskInstance previousTask = ProcessUtil.findPreviousTask(processInstanceId);
                                Optional<UserEntity> userEntity = userService.findById(previousTask.getAssignee());
                                Optional<UserEntity> approvalUser = userService.findById(task.getAssignee());
                                if (userEntity.isPresent() && approvalUser.isPresent()) {
                                    messagePushUtil.pushHandleMessage(userEntity.get().getId(), approvalUser.get().getName(), processDefinitionId, processDefinitionName, processInstanceId, taskId, taskName, task.getExecutionId());
                                    messagePushUtil.pushSponsorMessage(processApplyEntity.getUserId(), approvalUser.get().getName(), processDefinitionId, processDefinitionName, processInstanceId, taskId, taskName, task.getExecutionId());
                                }
                            }
                        }else if(days ==7) {
//                            Boolean mongoIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.mongo.open")?StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.mongo.open"))?false:Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.mongo.open")):false;
//                            String notifyUrl = ConfigurationPrestrain.configurations.get("task.notify.url")+"?processInstanceId="+task.getProcessInstanceId();
//                            if(mongoIsOpen) {
//                                Map<String, Object> msgContent = getMessageContent(findTaskById(task.getId()),processApplyEntity);
//                                //  idList.add(task.getId());
//                                // if (!idList.contains(task.getId())) {
//                                String content = (String) msgContent.get("content");//通知消息
//                                String msg = content + "审批链接:"+notifyUrl;
//                                String key = processApplyEntity.getType()+"_mongoId";
//                                String tc_str = redisTemplate.opsForValue().get(key);
//                                if(StringUtils.isNotEmpty(tc_str)) {
//                                    String[] tc_Array=tc_str.split(",");//可能同时发送消息到多个群中，如果多个群，id用逗号隔开
//                                    for(String tc:tc_Array) {
//                                        sendMangoMsg(null, msgContent, null, msg, tc,"2");
//                                    }
//                                }
//                            }
                            // }
                        }
                    }
                }
                // Thread.sleep(10000);
            } catch (Exception e) {
                e.printStackTrace();
                logger.info("系统强制结束失败" + task);
            }

            return tmp;
        })).toArray(CompletableFuture[]::new);
        CompletableFuture.allOf(cfs).join();
        // idList.clear();
    }

    /**
     * 查找结束节点
     *
     * @param dkey
     * @return
     */
    public String getEndEventActivityId(String dkey) {

        String endActivityId = null;

        List<ActivityImpl> allActivities = getAllActivities(dkey);

        for (ActivityImpl activity : allActivities) {

            String type = activity.getProperty("type").toString();

            if (type.equals("endEvent")) {

                endActivityId = activity.getId();

                break;

            }

        }

        return endActivityId;

    }

    public List<ActivityImpl> getAllActivities(String dkey) {

        List<ActivityImpl> activities = processActivitiMap.get(dkey);

        if (activities == null) {

            ProcessDefinition definition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(dkey)
                    .latestVersion().singleResult();

            ProcessDefinitionEntity processDefinition = (ProcessDefinitionEntity) ((RepositoryServiceImpl) repositoryService)

                    .getDeployedProcessDefinition(definition.getId());

            // 获取所有的activity

            activities = processDefinition.getActivities();

            processActivitiMap.put(dkey, activities);

        }

        return activities;

    }
    /**
     * 根据任务ID获得任务实例
     * @param taskId 任务ID
     * @return 任务实例
     * @throws Exception
     */
    public TaskEntity findTaskById(String taskId) throws Exception {
        TaskEntity task = (TaskEntity) taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task == null) {
            throw new Exception("任务实例未找到!");
        }
        return task;
    }

    /**
     * 获取消息发送内容
     * @param delegateTask
     * @return
     */
    public Map<String, Object> getMessageContent(TaskEntity task,ProcessApplyEntity processApplyEntity) {
        Map<String, Object> result = new HashMap<String, Object>();

        String assignee = task.getAssignee();
        List<UserEntity> userEntitys = new ArrayList<>();
        Set<String> taskUserIds = new HashSet<String>();
        StringBuilder strBuilder = new StringBuilder();
        StringBuilder strBuilderCustom = new StringBuilder();//服务器下线CMDB消息再次提醒,也可以自定义消息提醒
        strBuilder.append("超时任务7天提醒：任务已经超过7天未审批，请及时审批！");
        strBuilder.append("\n");

        strBuilder.append("流程标题：");
        strBuilder.append(processApplyEntity.getTitle());
        strBuilder.append("\n");
        strBuilder.append("流程编号：");
        strBuilder.append(task.getProcessInstanceId());
        strBuilder.append("\n");
        strBuilderCustom.append(strBuilder.toString()); //服务器下线CMDB消息再次提醒
        strBuilder.append("--------------------------------");
        strBuilder.append("\n");
        if(StringUtils.isNoneBlank(assignee)) {
            strBuilder.append("当前任务受理人：");
            Optional<UserEntity> user = userService.findById(assignee);
            strBuilder.append("@");
            strBuilder.append(user.map(UserEntity::getName).orElse(""));
            strBuilder.append("\n");
        }

        String content = strBuilder.toString();
        String custom =strBuilderCustom.toString();
        result.put("userIds", taskUserIds);
        result.put("content", content);
        result.put("custom", custom);
        result.put("userEntitys", userEntitys);
        return result;
    }

    private synchronized void  sendMangoMsg(String customCodeValue, Map<String, Object> msgContent, String uploadPath, String msg,
                                            String tc,String tag) {
        //发送自定义消息

        if(StringUtils.isNotBlank(customCodeValue)) {
            String customMessage=(String) msgContent.get("custom")+customCodeValue;
            MongoUtil.sendMsg(customMessage, tc,tag);
        }
        MongoUtil.sendMsg(msg, tc, tag);
        if(StringUtils.isNotBlank(uploadPath)) {
            String[] filePaths = uploadPath.split(",");
            for(String filePath: filePaths) {
                if(filePath.toLowerCase().endsWith(".jpg") || filePath.toLowerCase().endsWith(".jpeg") || filePath.toLowerCase().endsWith(".png") || filePath.toLowerCase().endsWith(".gif")) {
                    MongoUtil.sendPic(filePath, tc, tag);
                }else {
                    MongoUtil.sendDoc(filePath, tc, tag);
                }
            }

        }
    }
    /**
     * 存储redis信息
     * @param type
     * @param mangoId
     */
    public static void putTargetCodeValue(String type, String mangoId) {
        String key = type+"_mongoId";
        StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
        redisTemplate.opsForValue().set(key, mangoId);
    }




}
