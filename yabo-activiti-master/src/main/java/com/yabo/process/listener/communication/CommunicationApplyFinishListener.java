package com.yabo.process.listener.communication;

import java.util.List;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.CommunicationToolsApplyRecordEntity;
import com.yabo.process.service.CommunicationToolsApplyRecordService;
import com.yabo.util.ApplicationContextUtil;

public class CommunicationApplyFinishListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		String processInstanceId = execution.getProcessInstanceId();
		CommunicationToolsApplyRecordService communicationToolsApplyRecordService = ApplicationContextUtil.getObject(CommunicationToolsApplyRecordService.class);
		List<CommunicationToolsApplyRecordEntity> communicationToolsApplyRecords = communicationToolsApplyRecordService.findByProcessInstanceId(processInstanceId);
		communicationToolsApplyRecords.forEach(communicationToolsApplyRecord->{
			communicationToolsApplyRecord.setStatus(ProcessStatusConstant.FINISH_PROCESS);
			communicationToolsApplyRecordService.update(communicationToolsApplyRecord);
		});
	}

}
