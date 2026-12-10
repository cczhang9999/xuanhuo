package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.repository.UserGroupRelationRepository;
import com.yabo.process.service.UserGroupRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class UserGroupRelationServiceImpl extends BaseServiceImpl<UserGroupRelationEntity>
        implements UserGroupRelationService {

    @Autowired
    private UserGroupRelationRepository userGroupRelationRepository;

    @Override
    public void batchSave(List<UserGroupRelationEntity> userGroupRelationEntities) {
        userGroupRelationRepository.saveAll(userGroupRelationEntities);
    }

    @Override
    public Set<UserGroupRelationEntity> findByGroupId(String gid) {
        return userGroupRelationRepository.findByGroupId(gid);
    }

    @Override
    public Set<UserGroupRelationEntity> findByUserId(String uid) {
        return userGroupRelationRepository.findByUserId(uid);
    }

    @Override
    public UserGroupRelationEntity findByUserIdAndGroupId(String uid, String gid) {
        return userGroupRelationRepository.findByUserIdAndGroupId(uid, gid);
    }

    @Override
    public List<UserGroupRelationEntity> removeByUserId(String userId) {
        return userGroupRelationRepository.removeByUserId(userId);
    }

    @Override
    public List<UserGroupRelationEntity> removeByUserIdAndGroupId(String userId, String groupId) {
        return userGroupRelationRepository.removeByUserIdAndGroupId(userId, groupId);
    }

    @Override
    public List<UserGroupRelationEntity> removeByGroupId(String groupId) {
        return userGroupRelationRepository.removeByGroupId(groupId);
    }

}
