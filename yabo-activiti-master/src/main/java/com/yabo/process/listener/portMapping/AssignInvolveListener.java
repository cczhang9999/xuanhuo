package com.yabo.process.listener.portMapping;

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
		CustomAssigneeService customAssigneeService = ApplicationContextUtil.getObject(CustomAssigneeService.class);
		ExecutionEntity exe = (ExecutionEntity)execution;
		
		VariableInstance platformInstance = execution.getVariableInstance("platform");
		String platform = (String) platformInstance.getTextValue();
		
		VariableInstance projectInstance = execution.getVariableInstance("project");
		String project = (String) projectInstance.getTextValue();
		
		CustomAssigneeEntity platformAssignee = customAssigneeService.findByProcessKeyAndName(exe.getProcessDefinitionKey(), platform.trim())==null?customAssigneeService.findByProcessKeyAndName(exe.getProcessDefinitionKey(), platform.trim()+"-"+project.trim()):customAssigneeService.findByProcessKeyAndName(exe.getProcessDefinitionKey(), platform.trim());
		execution.setVariable("platformAssignee", platformAssignee.getGroupId());
		
		CustomAssigneeEntity projectAssignee = customAssigneeService.findByProcessKeyAndName(exe.getProcessDefinitionKey(), project.trim());
		execution.setVariable("projectAssignee", projectAssignee.getGroupId());
	}
}
