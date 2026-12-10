package com.yabo.system.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.UserConfigEntity;
import com.yabo.system.repository.UserCongfigRepository;
import com.yabo.system.service.UserConfigService;

@Service
public class UserConfigServiceImpl extends BaseServiceImpl<UserConfigEntity> implements UserConfigService{
	@Autowired
	private UserCongfigRepository userCongfigRepository;
	@Override
	public UserConfigEntity findByUserId(String userId) {
		return userCongfigRepository.findByUserId(userId);
	}

}
