package com.yabo.process.listener.portMapping;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;

public class PortMappingAssignInvolveListener implements ExecutionListener {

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
			execution.setVariable("assigneeGroup", "2c928fac700f304f01700f5f96200011");//运维部-业务运维-亚博运维组
			break;
		case "欧宝":
			execution.setVariable("assigneeGroup", "2c928fac700f304f01700f5fc5760012");//运维部-业务运维-3号平台运维组
			break;
		case "包网":
			execution.setVariable("assigneeGroup", "2c928fac700f304f01700f5f602b0010");//运维部-业务运维-包网运维组
			break;
		}
	}
}
