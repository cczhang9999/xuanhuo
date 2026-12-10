package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.RoleGroupEntity;

public interface RoleGroupService extends BaseService<RoleGroupEntity>{
	RoleGroupEntity findByGroupName(String groupName);
}
