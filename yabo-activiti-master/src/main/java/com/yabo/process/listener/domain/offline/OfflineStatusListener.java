package com.yabo.process.listener.domain.offline;

import java.util.List;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.DomainOfflineEntity;
import com.yabo.process.service.DomainOfflineService;
import com.yabo.util.ApplicationContextUtil;

public class OfflineStatusListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		String processInstanceId = execution.getProcessInstanceId();
		DomainOfflineService domainOfflineService = ApplicationContextUtil.getObject(DomainOfflineService.class);
		List<DomainOfflineEntity> domainOfflines = domainOfflineService.findByProcessInstanceId(processInstanceId);
		domainOfflines.forEach(domainOffline->{
			domainOffline.setStatus(ProcessStatusConstant.FINISH_PROCESS);
			domainOfflineService.update(domainOffline);
		});
	}
}
