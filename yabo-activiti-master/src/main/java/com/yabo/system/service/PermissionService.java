package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.PermissionEntity;

public interface PermissionService extends BaseService<PermissionEntity> {
	public PermissionEntity findByUrl(String url);
}
