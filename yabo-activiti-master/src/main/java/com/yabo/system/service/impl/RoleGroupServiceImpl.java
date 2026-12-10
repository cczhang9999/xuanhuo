package com.yabo.system.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.RoleGroupEntity;
import com.yabo.system.repository.RoleGroupRepository;
import com.yabo.system.service.RoleGroupService;

@Service
public class RoleGroupServiceImpl extends BaseServiceImpl<RoleGroupEntity> implements RoleGroupService {
	@Autowired
	private RoleGroupRepository roleGroupRepository;
	
	@Override
	public RoleGroupEntity findByGroupName(String groupName) {
		return roleGroupRepository.findByGroupName(groupName);
	}
}
