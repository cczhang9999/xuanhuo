package com.yabo.process.listener.bastion;

import com.yabo.process.entity.GroupEntity;
import com.yabo.process.service.GroupService;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.ActivitiException;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class AssigneeByDepartmentListener implements TaskListener {
	Logger logger = LoggerFactory.getLogger(getClass());

	private Expression label;
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask) {
		VariableInstance departmentVariableInstance = delegateTask.getVariableInstance("department");//应用类型
		String departmentValue = departmentVariableInstance.getTextValue();

		GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
		
		TaskEntity task = (TaskEntity)delegateTask;
		ExecutionEntity execution = task.getExecution();
		String modelKey = execution.getProcessDefinitionKey();

		logger.info("===AssigneeByDepartmentListener==departmentValue:{}", departmentValue);
		String label = StringUtils.EMPTY;
		if(departmentValue.equals("SKG大数据")) {
			label = "BIGDATA";
		}else{
			label = "BW";
		}
		Set<String> groupIds = Optional.ofNullable(groupService.findByModelKeyAndNodeIdAndLabel(modelKey, task.getTaskDefinitionKey(), label))
				.map(groups->{
					return groups.stream().map(GroupEntity::getId).collect(Collectors.toSet());
				})
				.orElseThrow(()->new ActivitiException("该任务结点未设置审批用户！"));
		task.addCandidateGroups(groupIds);
	}
}
