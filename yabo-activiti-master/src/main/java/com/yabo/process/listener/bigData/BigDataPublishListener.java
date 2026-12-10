package com.yabo.process.listener.bigData;


import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.TaskEntity;

import org.activiti.engine.task.IdentityLink;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 大数据会签节点
 */
public class BigDataPublishListener implements TaskListener {


    UserService userService = ApplicationContextUtil.getObject(UserService.class);
    TaskService taskService = ApplicationContextUtil.getObject(TaskService.class);
    private static UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);

    @Override
    public void notify(DelegateTask delegateTask) {
        TaskEntity task = (TaskEntity) delegateTask;
        String processInstanceId = task.getProcessInstanceId();

        String assign = task.getAssignee();
        //获取当前任务可参与人
        Set<String> users = new HashSet<String>();
        if (StringUtils.isNotBlank(assign) && !StringUtils.equals("流程系统", assign)) {//任务被申领，只显示任务锁定人
            Optional<UserEntity> user = userService.findById(assign);
            if (!user.isPresent()) {
                throw new RuntimeException("大数据流程" + processInstanceId + "已被" + assign + "领取，但没有查询到该用户信息，请尽快核实");
            }
            users.add(user.get().getId());
        } else {
            TaskService taskService = ProcessEngines.getDefaultProcessEngine().getTaskService();
            String assignee = task.getAssignee();
            List<IdentityLink> identitys = taskService.getIdentityLinksForTask(task.getId());

            Set<String> cUsers = identitys.stream().map(identity -> {//候选人
                Set<UserEntity> userEntities = new HashSet<>();
                if (StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
                    Optional<UserEntity> user = userService.findById(identity.getUserId());

                    if (user.isPresent()) userEntities.add(user.get());
                }
                Set<UserEntity> userObjects = Optional.ofNullable(identity.getGroupId())
                        .flatMap(gid -> Optional.ofNullable(userGroupRelationService.findByGroupId(gid)).map(ugs -> ugs.stream()
                                .map(ug -> userService.findById(ug.getUserId())).filter(user -> user.isPresent()).map(user -> user.get()).collect(Collectors.toSet()))).orElse(new HashSet<UserEntity>());
                userEntities.addAll(userObjects);
                return userEntities;
            }).flatMap(userEntities -> userEntities.stream().map(UserEntity::getId)).collect(Collectors.toSet());

            Optional<UserEntity> assigneeUser = userService.findById(assignee);
            if (assigneeUser.isPresent()) cUsers.add(assigneeUser.get().getId());
            users.addAll(cUsers);
        }

        String userId = task.getVariableInstance("userId").getTextValue();

        if (users.size() > 0) {
            for (String user : users) {
                if (userId.equals(user)) {
                    String taskId = task.getId();
                    Map<String, Object> variables = new HashMap<>();
                    variables.put("approve", true);
                    UserEntity userEntity = userService.findById(user).get();
                    String userName = userEntity.getName();
                    taskService.claim(taskId, userName);
                    taskService.complete(taskId, variables);
                    break;
                }
            }
        }
    }
}
