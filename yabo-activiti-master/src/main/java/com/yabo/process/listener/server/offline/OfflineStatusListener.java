package com.yabo.process.listener.server.offline;

import java.util.List;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ServerOfflineEntity;
import com.yabo.process.service.ServerOfflineService;
import com.yabo.util.ApplicationContextUtil;

public class OfflineStatusListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		String processInstanceId = execution.getProcessInstanceId();
		ServerOfflineService serverOfflineService = ApplicationContextUtil.getObject(ServerOfflineService.class);
		List<ServerOfflineEntity> serverOfflines = serverOfflineService.findByProcessInstanceId(processInstanceId);
		serverOfflines.forEach(serverOffline->{
			serverOffline.setStatus(ProcessStatusConstant.FINISH_PROCESS);
			serverOfflineService.update(serverOffline);
		});

	}

}
