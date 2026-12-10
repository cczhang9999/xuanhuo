package com.yabo.process.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.UserGroupRelationEntity;

@Repository
public interface UserGroupRelationRepository extends JpaRepository<UserGroupRelationEntity, String>, JpaSpecificationExecutor<UserGroupRelationEntity> {

	Set<UserGroupRelationEntity> findByGroupId(String gid);

	Set<UserGroupRelationEntity> findByUserId(String uid);

	UserGroupRelationEntity findByUserIdAndGroupId(String uid, String gid);

	List<UserGroupRelationEntity> removeByUserId(String userId);

	List<UserGroupRelationEntity> removeByUserIdAndGroupId(String userId, String groupId);

	List<UserGroupRelationEntity> removeByGroupId(String groupId);

}
