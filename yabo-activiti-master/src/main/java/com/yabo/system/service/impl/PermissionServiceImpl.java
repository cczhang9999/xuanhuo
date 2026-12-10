package com.yabo.system.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.PermissionEntity;
import com.yabo.system.repository.PermissionRepository;
import com.yabo.system.service.PermissionService;


@Transactional(propagation=Propagation.REQUIRED,isolation=Isolation.DEFAULT,timeout=20)
@Service
public class PermissionServiceImpl extends BaseServiceImpl<PermissionEntity> implements PermissionService {
	
	@Autowired
	private PermissionRepository permissionRepository;
	
	@Override
	public PermissionEntity findByUrl(String url) {
		return permissionRepository.findByUrl(url);
	}
	
}
