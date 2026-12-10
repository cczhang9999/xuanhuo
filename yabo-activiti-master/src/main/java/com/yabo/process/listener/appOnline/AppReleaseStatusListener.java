package com.yabo.process.listener.appOnline;

import com.yabo.process.service.AppReleaseService;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;

public class AppReleaseStatusListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		String processInstanceId = execution.getProcessInstanceId();
		AppReleaseService appReleaseService = ApplicationContextUtil.getObject(AppReleaseService.class);

		appReleaseService.asyncUpdateStatus(processInstanceId);
	}

}
