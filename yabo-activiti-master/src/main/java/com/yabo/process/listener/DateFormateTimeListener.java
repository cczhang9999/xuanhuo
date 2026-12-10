package com.yabo.process.listener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;

public class DateFormateTimeListener implements ExecutionListener {

	/**
	 * 时间转换监听器
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		VariableInstance variableInstance = execution.getVariableInstance("closeTime");
		String closeTimeVariable = (String) variableInstance.getTextValue();
		Date time = new Date();
	//	SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        time = sdf.parse(closeTimeVariable);
	 
	    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
	    String closeTime = sdf2.format(time);
		
		execution.setVariable("closeTime", closeTime);
	}

}
