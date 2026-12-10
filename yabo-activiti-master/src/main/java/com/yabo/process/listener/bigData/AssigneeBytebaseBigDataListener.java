package com.yabo.process.listener.bigData;

import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.ActivitiException;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class AssigneeBytebaseBigDataListener implements TaskListener {

    Logger logger = LoggerFactory.getLogger(getClass());
    private static UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
    UserService userService = ApplicationContextUtil.getObject(UserService.class);
    TaskService taskService = ApplicationContextUtil.getObject(TaskService.class);
    private Expression label;

    /**
     * 给未分配的任务节点分配审批组
     */
    private static final long serialVersionUID = 1L;

    @Override
    public void notify(DelegateTask delegateTask) {
        //把lab对应的value值按逗号切割成集合 --project
        List<String> expresses = Optional.ofNullable(label).map(lab-> Arrays.asList(String.valueOf(label.getValue(delegateTask)).split(",")))
                .orElseThrow(()->new ActivitiException("该任务结点未设置动态审批用户分配条件！"));
        //获取groupservice类
        GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);

        TaskEntity task = (TaskEntity)delegateTask;
        String taskId = task.getId();
        //获取执行对象
        ExecutionEntity execution = task.getExecution();
        //从value集合获取变量
        List<String> expList = expresses.stream().map(exrpess->Optional.ofNullable(delegateTask.getVariable(exrpess))
                .map(exp->String.valueOf(exp)).orElseThrow(()->new ActivitiException("该任务结点未设置动态审批用户分配条件！"))).collect(Collectors.toList());
        String condition = StringUtils.join(expList, "-");
        //如果存在Y1、Y2等多选情况下使用
        String[] conditionList=condition.split("、");
        for(String str:conditionList) {
            if(StringUtils.isNotEmpty(str)) {
                String modelKey = execution.getProcessDefinitionKey();
                Set<String> groupIds = Optional.ofNullable(groupService.findByModelKeyAndNodeIdAndLabel(modelKey, task.getTaskDefinitionKey(), str))
                        .map(groups->{
                            return groups.stream().map(GroupEntity::getId).collect(Collectors.toSet());
                        })
                        .orElseThrow(()->new ActivitiException("该任务结点未设置审批用户！"));
                String userId = delegateTask.getVariableInstance("userId").getTextValue();
                for (String groupId : groupIds) {
                    Set<UserGroupRelationEntity> entities = userGroupRelationService.findByGroupId(groupId);
                    List<String> userIds = entities.stream().map(x -> x.getUserId()).collect(Collectors.toList());
                    if (userIds.contains(userId)){
                        Map<String, Object> variables = new HashMap<>();
                        variables.put("approve", true);
                        UserEntity userEntity = userService.findById(userId).get();
                        String userName = userEntity.getName();
                        taskService.claim(taskId, userName);
                        taskService.complete(taskId, variables);
                        break;
                    }
                    task.addCandidateGroups(groupIds);
                }
            }
        }
    }
}
