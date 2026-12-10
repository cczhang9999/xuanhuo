package com.yabo.system.service;

import java.util.Set;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.RoleGroupRelationEntity;


public interface RoleGroupRelationService extends BaseService<RoleGroupRelationEntity>{
	public void updateByGroupIdsAndRoleId(String groupIds, String roleId);
	public Set<RoleGroupRelationEntity> findByRoleId(String rid);
	public void deleteByRoleId(String roleId);
}
