package com.yabo.process.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ProcessDelegateUserEntity;
import com.yabo.process.repository.ProcessDelegateUserRepository;
import com.yabo.process.service.ProcessDelegateUserService;

@Service
public class ProcessDelegateUserServiceImpl extends BaseServiceImpl<ProcessDelegateUserEntity>
		implements ProcessDelegateUserService {

	@Autowired
	private ProcessDelegateUserRepository processDelegateUserRepository;
	
	@Override
	public List<ProcessDelegateUserEntity> findByUserId(String userId) {
		return processDelegateUserRepository.findByUserId(userId);
	}

	@Override
	public ProcessDelegateUserEntity findByProcessInstanceId(String processInstanceId) {
		return processDelegateUserRepository.findByProcessInstanceId(processInstanceId);
	}

	@Override
	public ProcessDelegateUserEntity findByProcessInstanceIdAndUserId(String processInstanceId, String userId) {
		return processDelegateUserRepository.findByProcessInstanceIdAndUserId(processInstanceId, userId);
	}

}
