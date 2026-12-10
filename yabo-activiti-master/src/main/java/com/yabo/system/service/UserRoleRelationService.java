package com.yabo.system.service;

import java.util.List;
import java.util.Set;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.UserRoleRelationEntity;

public interface UserRoleRelationService extends BaseService<UserRoleRelationEntity> {

	Set<UserRoleRelationEntity> findByRoleId(String rid);

	Set<UserRoleRelationEntity> findByUserId(String uid);

	void removeByRoleId(String roleId);

	void removeByUserIdAndRoleId(String userId, String roleId);

    void batchSave(List<UserRoleRelationEntity> userRoleRelationList);
}
