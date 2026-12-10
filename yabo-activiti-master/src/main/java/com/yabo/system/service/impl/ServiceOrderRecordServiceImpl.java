package com.yabo.system.service.impl;

import com.yabo.system.service.ServiceOrderRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.ServiceOrderRecordEntity;
import com.yabo.system.repository.ServiceOrderRecordRepository;

@Service
public class ServiceOrderRecordServiceImpl extends BaseServiceImpl<ServiceOrderRecordEntity>
		implements ServiceOrderRecordService {

	@Autowired
	private ServiceOrderRecordRepository serviceOrderRecordRepository;
	
	@Override
	public ServiceOrderRecordEntity findByProcessInstanceId(String processInstanceId) {
		return serviceOrderRecordRepository.findByProcessInstanceId(processInstanceId);
	}

}
