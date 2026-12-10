package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.UserGroupRelationEntity;

import java.util.List;
import java.util.Set;

public interface UserGroupRelationService extends BaseService<UserGroupRelationEntity> {

    Set<UserGroupRelationEntity> findByUserId(String uid);

    void batchSave(List<UserGroupRelationEntity> userGroupRelationEntities);

    Set<UserGroupRelationEntity> findByGroupId(String gid);

    UserGroupRelationEntity findByUserIdAndGroupId(String uid, String gid);

    List<UserGroupRelationEntity> removeByUserId(String userId);

    List<UserGroupRelationEntity> removeByUserIdAndGroupId(String userId, String groupId);

    List<UserGroupRelationEntity> removeByGroupId(String groupId);

}
