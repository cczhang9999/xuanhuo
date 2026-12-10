package com.yabo.system.service;

import java.util.Set;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.RoleGroupUserRelationEntity;

public interface RoleGroupUserRelationService extends BaseService<RoleGroupUserRelationEntity>{
	public void updateByUserIdsAndRoleId(String userIds, String rid);
	
	public  Set<RoleGroupUserRelationEntity> findByGroupId(String groupId);
	
	public  Set<RoleGroupUserRelationEntity> findByUserId(String userId);

	public void batchSave(Set<String> existUserIdSet, String gid);
}
