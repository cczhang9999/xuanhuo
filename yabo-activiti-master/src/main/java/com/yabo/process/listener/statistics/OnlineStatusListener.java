package com.yabo.process.listener.statistics;

import java.util.List;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ServerOnlineEntity;
import com.yabo.process.service.ServerOnlineService;
import com.yabo.util.ApplicationContextUtil;

public class OnlineStatusListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		String processInstanceId = execution.getProcessInstanceId();
		ServerOnlineService serverOnlineService = ApplicationContextUtil.getObject(ServerOnlineService.class);
		List<ServerOnlineEntity> serverOnlines = serverOnlineService.findByProcessInstanceId(processInstanceId);
		serverOnlines.forEach(serverOnline->{
			serverOnline.setStatus(ProcessStatusConstant.FINISH_PROCESS);
			serverOnlineService.update(serverOnline);
		});

	}

}
