package com.yabo.process.listener.taskAssign;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;

/**
 * 已弃用
 */
public class ProjectGroupAssigneeListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		VariableInstance variableInstance = execution.getVariableInstance("project");
		String project = (String) variableInstance.getTextValue();
		
		switch (project.trim()) {
		case "亚博":
			execution.setVariable("assigneeGroup", "8a74808a6f8ec216016fa874696e0131");//运维部-业务运维-亚博运维组
			break;
		case "欧宝":
			execution.setVariable("assigneeGroup", "8a74808a6f8ec216016fa87515780132");//运维部-业务运维-3号平台运维组
			break;
		case "包网":
			execution.setVariable("assigneeGroup", "8a74808a6f8ec216016fa8758f680133");//运维部-业务运维-包网运维组
			break;
		}
		
	}


}
