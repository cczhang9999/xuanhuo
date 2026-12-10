package com.yabo.process.listener.portMapping;

import java.util.List;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.PortMappingRecordEntity;
import com.yabo.process.service.PortMappingRecordService;
import com.yabo.util.ApplicationContextUtil;

public class PortMappingRecordFinishListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		String processInstanceId = execution.getProcessInstanceId();
		PortMappingRecordService portMappingRecordService = ApplicationContextUtil.getObject(PortMappingRecordService.class);
		List<PortMappingRecordEntity> portMappingRecords = portMappingRecordService.findByProcessInstanceId(processInstanceId);
		portMappingRecords.forEach(portMappingRecord->{
			portMappingRecord.setStatus(ProcessStatusConstant.FINISH_PROCESS);
			portMappingRecordService.update(portMappingRecord);
		});

	}

}
