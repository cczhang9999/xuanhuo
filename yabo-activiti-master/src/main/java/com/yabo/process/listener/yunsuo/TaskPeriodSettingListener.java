package com.yabo.process.listener.yunsuo;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;

public class TaskPeriodSettingListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		VariableInstance variableInstance = execution.getVariableInstance("period");
		String period = (String) variableInstance.getTextValue();
		
		switch (period.trim()) {
		case "1小时":
			execution.setVariable("period", "PT1H");//1小时
			break;
		case "2小时":
			execution.setVariable("period", "PT2H");//2小时
			break;
		case "6小时":
			execution.setVariable("period", "PT6H");//6小时
			break;
		}
	}

}
