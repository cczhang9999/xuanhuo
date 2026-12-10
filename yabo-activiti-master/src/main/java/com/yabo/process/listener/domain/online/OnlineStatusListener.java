package com.yabo.process.listener.domain.online;

import java.util.List;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.DomainOnlineEntity;
import com.yabo.process.service.DomainOnlineService;
import com.yabo.util.ApplicationContextUtil;

public class OnlineStatusListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		String processInstanceId = execution.getProcessInstanceId();
		DomainOnlineService domainOnlineService = ApplicationContextUtil.getObject(DomainOnlineService.class);
		List<DomainOnlineEntity> domainOnlines = domainOnlineService.findByProcessInstanceId(processInstanceId);
		domainOnlines.forEach(domainOnline->{
			domainOnline.setStatus(ProcessStatusConstant.FINISH_PROCESS);
			domainOnlineService.update(domainOnline);
		});
	}
}