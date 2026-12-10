package com.yabo.process.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.PortMappingRecordEntity;
import com.yabo.process.repository.PortMappingRecordRepository;
import com.yabo.process.service.PortMappingRecordService;

@Repository
public class PortMappingRecordServiceImpl extends BaseServiceImpl<PortMappingRecordEntity>
		implements PortMappingRecordService {

	@Autowired
	private PortMappingRecordRepository portMappingRecordRepository;
	
	@Override
	public List<PortMappingRecordEntity> findByProcessInstanceId(String processInstanceId) {
		return portMappingRecordRepository.findByProcessInstanceId(processInstanceId);
	}

	@Override
	public PortMappingRecordEntity findByOriginIpAndOuterIp(String originIp, String outerIp) {
		return portMappingRecordRepository.findByOriginIpAndOuterIp(originIp, outerIp);
	}


}
