package com.yabo.process.listener.communication;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.CommunicationToolsApplyRecordEntity;
import com.yabo.process.service.CommunicationToolsApplyRecordService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;

public class CommunicationApplyListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		CommunicationToolsApplyRecordService CommunicationToolsApplyRecordService = ApplicationContextUtil.getObject(CommunicationToolsApplyRecordService.class);
		String processInstanceId = execution.getProcessInstanceId();
		Map<String, VariableInstance> map = execution.getVariableInstances();
		UserService userService = ApplicationContextUtil.getObject(UserService.class);
		String userId = map.get("userId")==null?null:map.get("userId").getTextValue();
		Optional<UserEntity> user = userService.findById(userId);
		CommunicationToolsApplyRecordEntity communicationToolsApplyRecord = new CommunicationToolsApplyRecordEntity();
		communicationToolsApplyRecord.setProcessInstanceId(processInstanceId);
		communicationToolsApplyRecord.setApplyUserId(userId);
		communicationToolsApplyRecord.setApplyUserName(user.map(UserEntity::getName).orElse(""));
		communicationToolsApplyRecord.setApplyTime(LocalDateTime.now());
		
		VariableInstance communication_tools = map.get("communication_tools");
		VariableInstance communication_platform = map.get("communication_platform");
		VariableInstance remark = map.get("remark");
		communicationToolsApplyRecord.setCommunicationTool(communication_tools==null?"":communication_tools.getTextValue());
		communicationToolsApplyRecord.setCommunicationPlateform(communication_platform==null?"":communication_platform.getTextValue());
		communicationToolsApplyRecord.setRemark(remark==null?"":remark.getTextValue());
		communicationToolsApplyRecord.setStatus(ProcessStatusConstant.PROCESSING);
		CommunicationToolsApplyRecordService.save(communicationToolsApplyRecord);
	}

}
