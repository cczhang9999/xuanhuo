package com.yabo.process.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.DelegateUserEntity;
import com.yabo.process.repository.DelegateUserRepository;
import com.yabo.process.service.DelegateUserService;

@Service
public class DelegateUserServiceImpl extends BaseServiceImpl<DelegateUserEntity> implements DelegateUserService {

	@Autowired
	private DelegateUserRepository delegateUserRepository;
	
	@Override
	public DelegateUserEntity findByTaskUserIdAndDelegateUserId(String taskUserId, String delegateUserId) {
		return delegateUserRepository.findByTaskUserIdAndDelegateUserId(taskUserId, delegateUserId);
	}

	@Override
	public List<DelegateUserEntity> findByDelegateUserId(String delegateUserId) {
		return delegateUserRepository.findByDelegateUserId(delegateUserId);
	}

	@Override
	public List<DelegateUserEntity> findByDelegateUserIdAndDelegateLastTimeAfter(String userId, String time) {
		return delegateUserRepository.findByDelegateUserIdAndDelegateLastTimeAfter(userId, time);
	}

}
