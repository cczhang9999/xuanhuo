package com.yabo.process.listener;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.JavaDelegate;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.apache.commons.lang3.StringUtils;
import com.yabo.process.entity.ActCopyTaskEntity;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.ActCopyTaskService;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;

public class SendCopyListener implements JavaDelegate {
	private Expression groupName;
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	UserService userService = ApplicationContextUtil.getObject(UserService.class);
	GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
	ActCopyTaskService actCopyTaskService = ApplicationContextUtil.getObject(ActCopyTaskService.class);
	UserGroupRelationService userGroupRelationService = ApplicationContextUtil
			.getObject(UserGroupRelationService.class);

	@Override
	public void execute(DelegateExecution execution) {
		ExecutionEntity exe = (ExecutionEntity) execution;
		String modelKey = exe.getActivity().getProcessDefinition().getKey();
		String groupNameValue = groupName == null ? "" : (String) groupName.getValue(execution);
		List<GroupEntity> groupIds = groupService.findByModelKeyAndGroupName(modelKey, groupNameValue);
		if (groupIds != null && groupIds.size() > 0) {
			List<String> ugs = userGroupRelationService.findByGroupId(groupIds.get(0).getId()).stream().map(UserGroupRelationEntity::getUserId).collect(Collectors.toList());
            String userIds = ","+StringUtils.join(ugs, ",")+",";
			copyToUser(userIds, execution, groupNameValue);
		}
	}

	/**
	 * 数据保存在抄送表
	 *
	 * @param userIds 抄送用户ids
	 * @return
	 */
	public void copyToUser(String userIds, DelegateExecution execution,String groupNameValue) {
		ActCopyTaskEntity act = new ActCopyTaskEntity();
		act.setUserIds(userIds);
		act.setExecutionId(execution.getId());
		act.setProcessInstanceId(execution.getProcessInstanceId());
		act.setProcessDefinitionId(execution.getProcessDefinitionId());
		act.setCreateTime(new Date());
		act.setReadFlag(0);
		act.setNodeName(groupNameValue);
		// 批量保存
		actCopyTaskService.save(act);
//    		  ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();
//    		  Task task = processEngine.getTaskService().createTaskQuery().processInstanceId(execution.getProcessInstanceId())
//    				.active().singleResult();
//    		  Task newtask = taskService.newTask();
//            newtask.setAssignee("2502");
//            newtask.setName("jshaaland");
//            newtask.setParentTaskId(task.getId());//父任务id
//            taskService.saveTask(newtask);
	}
}
