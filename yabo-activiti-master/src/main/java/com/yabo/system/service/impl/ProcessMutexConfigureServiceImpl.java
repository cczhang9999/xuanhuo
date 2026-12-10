package com.yabo.system.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.ProcessMutexConfigureEntity;
import com.yabo.system.repository.ProcessMutexConfigureRepository;
import com.yabo.system.service.ProcessMutexConfigureService;

@Service
public class ProcessMutexConfigureServiceImpl extends BaseServiceImpl<ProcessMutexConfigureEntity> implements ProcessMutexConfigureService{
	@Autowired
	private ProcessMutexConfigureRepository processMutexConfigureRepository;

	@Override
	public List<ProcessMutexConfigureEntity> findByModelKey(String modelKey) {
		// TODO Auto-generated method stub
		return processMutexConfigureRepository.findByModelKey(modelKey);
	}

}
