package com.yabo.system.service.impl;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.UserRoleRelationEntity;
import com.yabo.system.repository.UserRoleRelationRepository;
import com.yabo.system.service.UserRoleRelationService;

@Service
public class UserRoleRelationServiceImpl extends BaseServiceImpl<UserRoleRelationEntity>
		implements UserRoleRelationService {

	@Autowired
	private UserRoleRelationRepository userRoleRelationRepository;
	
	@Override
	public Set<UserRoleRelationEntity> findByRoleId(String rid) {
		return userRoleRelationRepository.findByRoleId(rid);
	}

	@Override
	public Set<UserRoleRelationEntity> findByUserId(String uid) {
		return userRoleRelationRepository.findByUserId(uid);
	}

	@Override
	public void removeByRoleId(String roleId) {
		userRoleRelationRepository.removeByRoleId(roleId);
	}

	@Override
	public void removeByUserIdAndRoleId(String userId, String roleId) {
		userRoleRelationRepository.removeByUserIdAndRoleId(userId, roleId);
	}

	@Override
	public void batchSave(List<UserRoleRelationEntity> userRoleRelationList) {
		userRoleRelationRepository.saveAll(userRoleRelationList);
	}
}
