package com.yabo.process.listener.server.online;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;

import com.yabo.system.entity.CustomAssigneeEntity;
import com.yabo.system.service.CustomAssigneeService;
import com.yabo.util.ApplicationContextUtil;

public class AssignInvolveListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		VariableInstance variableInstance = execution.getVariableInstance("project");
		String project = (String) variableInstance.getTextValue();
		
		CustomAssigneeService customAssigneeService = ApplicationContextUtil.getObject(CustomAssigneeService.class);
		ExecutionEntity exe = (ExecutionEntity)execution;
		
		CustomAssigneeEntity projectAssignee = customAssigneeService.findByProcessKeyAndName(exe.getProcessDefinitionKey(), project.trim());
		execution.setVariable("assigneeGroup", projectAssignee.getGroupId());
	}


}
