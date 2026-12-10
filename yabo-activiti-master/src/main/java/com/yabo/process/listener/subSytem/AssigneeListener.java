package com.yabo.process.listener.subSytem;

import com.yabo.process.entity.GroupEntity;
import com.yabo.process.service.GroupService;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.ActivitiException;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 根据模型，任务节点及审批人变更条件进行审批人自动切换
 * @author garrett
 *
 */
public class AssigneeListener implements TaskListener {
	Logger logger = LoggerFactory.getLogger(getClass());
	
	private Expression label;
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask) {
		String projectCode = delegateTask.getExecution().getVariableInstance("projectCode").getTextValue();
//		String projectCode = Optional.ofNullable(label).map(lab->String.valueOf(label.getValue(delegateTask)))
//		.orElseThrow(()->new ActivitiException("该任务结点未设置动态审批用户分配条件！"));
		
		GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
		
		TaskEntity task = (TaskEntity)delegateTask;
		ExecutionEntity execution = task.getExecution();

		Set<String> groupIds = Optional.ofNullable(groupService.findByModelKeyAndNodeIdAndLabel(execution.getProcessDefinitionKey(), task.getTaskDefinitionKey(), projectCode))
				.map(groups->{
					return groups.stream().map(GroupEntity::getId).collect(Collectors.toSet());
				})
				.orElseThrow(()->new ActivitiException("该任务结点未设置审批用户！"));
		task.addCandidateGroups(groupIds);
	}
}
