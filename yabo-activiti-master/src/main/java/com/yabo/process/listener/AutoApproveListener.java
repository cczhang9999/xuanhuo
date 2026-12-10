package com.yabo.process.listener;

import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.task.IdentityLink;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Slf4j
public class AutoApproveListener implements TaskListener {

    private static final long serialVersionUID = 1L;

    UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
    UserService userService = ApplicationContextUtil.getObject(UserService.class);
    private Expression agreeFiledName;
    private Expression remarkFiledName;

    @Override
    public void notify(DelegateTask delegateTask) {


        String agreeFiledValue = agreeFiledName==null?"":(String) agreeFiledName.getValue(delegateTask);
        String remarkFiledValue = remarkFiledName==null?"":(String) remarkFiledName.getValue(delegateTask);

        ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
        String processInstanceId = delegateTask.getProcessInstanceId();
        TaskService taskService = ProcessEngines.getDefaultProcessEngine().getTaskService();
        HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
        List<HistoricTaskInstance> historicTaskInstances = historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId).list();
        Set<String> hisAssigneeSet = new HashSet<>();
        //获取历史审批人员
        for (HistoricTaskInstance historicTask : historicTaskInstances) {
            hisAssigneeSet.add(historicTask.getAssignee());
        }
        log.info("===========hisAssignee:[{}]===========",hisAssigneeSet);
        TaskEntity currentTask = (TaskEntity)delegateTask;
        //获取当前可审批的人员
        Set<String> cUsers = this.getCurrentTaskUsers(taskService, currentTask);
        log.info("==============current users:[{}]===================",cUsers);
        Map<String, Object> variables = new HashMap<>();
        ActLogEntity actLog = new ActLogEntity();
        for (String user: hisAssigneeSet) {
            //检查历史审批人 是否存在 当前审批列表
            if(cUsers.contains(user)){
                variables.put(agreeFiledValue,true);
                variables.put(remarkFiledValue,"一键审批");
                actLog.setUserId(user);
                Optional<UserEntity> userEntity = userService.findById(user);
                actLog.setUserName(userEntity.isPresent()?userEntity.get().getName():"");
                actLog.setProcessInstanceId(processInstanceId);
                actLog.setTaskDefinitionKey(currentTask.getTaskDefinitionKey());
                String taskName = currentTask.getName();
                String detail = "[{\"status\":\""+taskName+"\"},{\"id\":\"agree\",\"name\":\"是否同意\",\"value\":true},{\"id\":\"reason\",\"name\":\"备注\",\"value\":\"一键审批\"}]";
                actLog.setDetail(detail);
                actLog.setOperateTime(new Date());
//                delegateTask.setVariable("_FLOWABLE_SKIP_EXPRESSION_ENABLED",true);
//                //自动审批
//                ExecutorService executor = Executors.newCachedThreadPool();
//                executor.execute(new AutoApproveTask(actLogService,actLog,taskService,currentTask.getId(),variables));
                break;
            }
        }
        try {
            taskService.complete(currentTask.getId(),variables);
            actLogService.save(actLog);
            log.info("=============自动审批end==========");
        } catch (Exception e) {
            // 下游 create 监听器异常会被 Activiti 包成双重 TaskListener 异常；此处打清日志便于定位
            log.error("AutoApproveListener 自动审批失败(将向上抛出), taskId={}, processInstanceId={}, root={}",
                    currentTask.getId(), processInstanceId, e.getMessage(), e);
            throw e;
        }

    }

    private Set<String> getCurrentTaskUsers(TaskService taskService, TaskEntity currentTask) {
        String assignee = currentTask.getAssignee();
        List<IdentityLink> identityLinksForTask = taskService.getIdentityLinksForTask(currentTask.getId());
        Set<String> cUsers = new HashSet<String>();
        if (StringUtils.isNotBlank(assignee)) cUsers.add(assignee);

        for (IdentityLink identity : identityLinksForTask) {
            if (StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId())) {
                cUsers.add(identity.getUserId());
            }
            if (StringUtils.isNotEmpty(identity.getGroupId())) {
                String groupId = identity.getGroupId();
                Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
                if (ugs.size() > 0) {
                    Set<UserEntity> users = ugs.parallelStream().map(ug -> userService.findById(ug.getUserId()))
                            .filter(u -> u.isPresent()).map(u -> u.get()).collect(Collectors.toSet());
                    users.forEach(fuser -> cUsers.add(fuser.getId()));
                }
            }
        }
        return cUsers;
    }

}
@Slf4j
class AutoApproveTask implements Runnable{

    private String taskId;
    private Map<String,Object> variables;
    private TaskService taskService;
    private ActLogEntity actLog;
    private ActLogService actLogService;

    public AutoApproveTask(ActLogService actLogService, ActLogEntity actLog, TaskService taskService, String taskId, Map variables){
        this.taskService = taskService;
        this.taskId = taskId;
        this.variables = variables;
        this.actLog = actLog;
        this.actLogService = actLogService;
    }
    @Override
    public void run() {
        log.info("======start=======");
        try {
            Thread.sleep(500l);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        taskService.complete(taskId, variables);
        actLogService.save(actLog);
        log.info("======done=======");
    }
}