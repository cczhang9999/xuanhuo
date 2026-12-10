package com.yabo.system.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.RoleGroupUserRelationEntity;
@Repository
public interface RoleGroupUserRelationRepository extends JpaRepository<RoleGroupUserRelationEntity, String>, JpaSpecificationExecutor<RoleGroupUserRelationEntity> {
	Set<RoleGroupUserRelationEntity> findByGroupId(String groupId);
	Set<RoleGroupUserRelationEntity> findByUserId(String userId);
	List<RoleGroupUserRelationEntity> removeByUserIdAndGroupId(String userId, String groupId);
	List<RoleGroupUserRelationEntity> removeByGroupId(String groupId);
}
