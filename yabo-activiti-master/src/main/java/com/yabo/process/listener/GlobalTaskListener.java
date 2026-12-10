package com.yabo.process.listener;

import cn.hutool.core.util.StrUtil;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.ApprovalMessagePushUtil;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.delegate.event.ActivitiEvent;
import org.activiti.engine.delegate.event.ActivitiEventListener;
import org.activiti.engine.delegate.event.ActivitiEventType;
import org.activiti.engine.delegate.event.impl.ActivitiEntityEventImpl;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.repository.ProcessDefinition;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class GlobalTaskListener implements ActivitiEventListener {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    protected UserService userService;
    @Autowired
    private ProcessApplyService processApplyService;
    @Autowired
    private UserGroupRelationService userGroupRelationService;
    @Autowired
    private ApprovalMessagePushUtil messagePushUtil;

    @Override
    public void onEvent(ActivitiEvent event) {
        try {
            logger.info("GlobalTaskListener ActivitiEvent【{}】", event.getType());
            if (event.getType().equals(ActivitiEventType.TASK_CREATED)) {
                //发送待办人审批消息
                ActivitiEntityEventImpl eventImpl = (ActivitiEntityEventImpl) event;
                TaskEntity taskEntity = (TaskEntity) eventImpl.getEntity();
                String taskName = taskEntity.getName();
                String taskId = taskEntity.getId();
                String processInstanceId = taskEntity.getProcessInstanceId();
                String processDefinitionId = taskEntity.getProcessDefinitionId();
                RepositoryService repositoryService = eventImpl.getEngineServices().getRepositoryService();
                ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(taskEntity.getProcessDefinitionId()).singleResult();
                String processDefinitionName = processDefinition.getName();
                String handleUserId = taskEntity.getVariableInstance("userId").getTextValue();
                HistoryService historyService = ApplicationContextUtil.getObject(HistoryService.class);
                List<HistoricTaskInstance> preTask = historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId)
                        .orderByHistoricTaskInstanceEndTime().desc().list();
                if (preTask != null && preTask.size() > 1) {
                    handleUserId = preTask.get(0).getAssignee();
                }
                Set<String> userIds = this.getTaskUserIds(taskEntity);
                Optional<UserEntity> handleUser;
                try {
                    handleUser = userService.findById(handleUserId);
                } catch (Exception e) {
                    logger.error("handle user not found【{}】", handleUserId);
                    return;
                }
                for (String userId : userIds) {
                    try {
                        Optional<UserEntity> toUser = userService.findById(userId);
                    } catch (Exception ex) {
                        logger.error("toUser  not found【{}】", userId);
                        continue;
                    }
                    if (handleUser.isPresent()) {
                        messagePushUtil.pushToDoMessage(userId, handleUser.get().getName(), processDefinitionId, processDefinitionName,
                                processInstanceId, taskId, taskName, taskEntity.getExecutionId());
                    }
                }

            } else if (event.getType().equals(ActivitiEventType.TASK_COMPLETED)) {
                //发送发起人和经办人审批消息
                ActivitiEntityEventImpl eventImpl = (ActivitiEntityEventImpl) event;
                TaskEntity taskEntity = (TaskEntity) eventImpl.getEntity();
                String sponsorUserId = taskEntity.getVariableInstance("userId").getTextValue();
                String taskName = taskEntity.getName();
                String taskId = taskEntity.getId();
                String processInstanceId = taskEntity.getProcessInstanceId();
                String processDefinitionId = taskEntity.getProcessDefinitionId();
                RepositoryService repositoryService = eventImpl.getEngineServices().getRepositoryService();
                ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(taskEntity.getProcessDefinitionId()).singleResult();
                String processDefinitionName = processDefinition.getName();
                if ("流程系统".equals(taskEntity.getAssignee()) || StrUtil.isEmpty(taskEntity.getAssignee())) {
                    return;
                }
                try {
                    Optional<UserEntity> approvalUser = userService.findById(taskEntity.getAssignee());
                    Optional<UserEntity> sponsorUser = userService.findById(sponsorUserId);
                    if (approvalUser.isPresent() && sponsorUser.isPresent()) {
                        logger.info("task complete 经办人消息:目标用户【{}】,处理人用户【{}】,任务id 【{}】, 任务名称【{}】,流程实例id 【{}】", approvalUser.get().getName(), approvalUser.get().getName(), approvalUser.get().getName(), taskEntity.getId(), taskEntity.getName(), processInstanceId);
                        messagePushUtil.updateToDoMessage(taskEntity.getAssignee(), approvalUser.get().getName(), processDefinitionId, processInstanceId, taskEntity.getId());
                        logger.info("task complete 申请人消息:目标用户【{}】,处理人用户【{}】,任务id 【{}】, 任务名称【{}】,流程实例id 【{}】", sponsorUser.get().getName(), approvalUser.get().getName(), taskEntity.getId(), taskEntity.getName(), processInstanceId);
                        messagePushUtil.pushSponsorMessage(sponsorUserId, approvalUser.get().getName(), processDefinitionId,
                                processDefinitionName, processInstanceId, taskId, taskName, taskEntity.getExecutionId());
                    }
                } catch (Exception e) {
                    logger.error("user not found【approvalUser:{},sponsorUser:{}】", taskEntity.getAssignee(), sponsorUserId);
                }

            } else if (event.getType().equals(ActivitiEventType.ACTIVITY_CANCELLED)) {
                //删除所有待办
                String processInstanceId = event.getProcessInstanceId();
                String processDefinitionId = event.getProcessDefinitionId();
                List<HistoricTaskInstance> hisTask = event.getEngineServices().getHistoryService().createHistoricTaskInstanceQuery().processInstanceId(processInstanceId).orderByTaskCreateTime().asc().list();
                logger.info("history task:{}", hisTask.size());
                if (hisTask != null || hisTask.size() > 0) {
                    String taskId = hisTask.get(hisTask.size() - 1).getId();
                    messagePushUtil.removeToDoMessage(processDefinitionId, processInstanceId, taskId);
                }
            }
        } catch (Exception ex) {
            logger.error("push approval message error 【{}】", ex.getMessage());
        }
    }

    /**
     * 获取该任务下的userIds
     *
     * @param taskEntity
     * @return
     */
    private Set<String> getTaskUserIds(TaskEntity taskEntity) {
        String assignee = taskEntity.getAssignee();
        List<IdentityLinkEntity> IdentityLinks = taskEntity.getIdentityLinks();
        Set<String> cUsers = new HashSet<String>();
        if (StringUtils.isNotBlank(assignee)) {
            cUsers.add(assignee);
        }

        for (IdentityLinkEntity identity : IdentityLinks) {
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

    @Override
    public boolean isFailOnException() {
        return false;
    }
}
