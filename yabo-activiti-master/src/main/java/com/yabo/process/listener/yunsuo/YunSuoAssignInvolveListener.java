package com.yabo.process.listener.yunsuo;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;

public class YunSuoAssignInvolveListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		VariableInstance variableInstance = execution.getVariableInstance("platform");
		String platform = (String) variableInstance.getTextValue();
		
		switch (platform.trim()) {
		case "大数据":
			execution.setVariable("assigneeGroup", "2c928fac703821b80170382a8cbb0000");//大数据
			break;
		case "运维":
			execution.setVariable("assigneeGroup", "2c928fac703821b80170382aab620001");//运维
			break;
		case "B端":
			execution.setVariable("assigneeGroup", "2c928fac703821b80170382acb020002");//B端
			break;
		case "比分网":
			execution.setVariable("assigneeGroup", "2c928fac703821b80170382af2f70003");//比分网
			break;
		}
	}
}
