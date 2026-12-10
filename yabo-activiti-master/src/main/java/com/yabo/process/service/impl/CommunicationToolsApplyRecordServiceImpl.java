package com.yabo.process.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.CommunicationToolsApplyRecordEntity;
import com.yabo.process.repository.CommunicationToolsApplyRecordRepository;
import com.yabo.process.service.CommunicationToolsApplyRecordService;

@Service
public class CommunicationToolsApplyRecordServiceImpl extends BaseServiceImpl<CommunicationToolsApplyRecordEntity>
		implements CommunicationToolsApplyRecordService {

	@Autowired
	private CommunicationToolsApplyRecordRepository communicationToolsApplyRecordRepository;
	
	@Override
	public List<CommunicationToolsApplyRecordEntity> findByProcessInstanceId(String processInstanceId) {
		return communicationToolsApplyRecordRepository.findByProcessInstanceId(processInstanceId);
	}

}
