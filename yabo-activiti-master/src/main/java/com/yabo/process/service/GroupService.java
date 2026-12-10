package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.GroupEntity;

import java.util.List;
import java.util.Set;

public interface GroupService extends BaseService<GroupEntity> {
    GroupEntity findByGroupName(String groupName);

    List<GroupEntity> findByModelKey(String modelKey);

    void deleteById(String id);

    void updateByUserIdsAndGroupId(String userIds, String groupId, boolean keepExist);

    List<GroupEntity> findByModelKeyAndNodeIdAndLabel(String key, String nodeId, String project);

    List<GroupEntity> findByModelKeyAndNodeId(String key, String nodeId);

    List<GroupEntity> findByModelKeyAndDescriptionAndLabel(String modelKey, String description, String project);

    List<GroupEntity> findByModelKeyAndGroupName(String modelKey, String groupName);

    List<GroupEntity> selectGroupUserId(String userId);

    void batchSave(Set<String> userIds, String groupId);

    List<GroupEntity> findByModelKey(List<String> groupNameList, String userId);
}
