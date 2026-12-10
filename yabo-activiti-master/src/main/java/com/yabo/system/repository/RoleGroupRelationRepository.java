package com.yabo.system.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.RoleGroupRelationEntity;


@Repository
public interface RoleGroupRelationRepository extends JpaRepository<RoleGroupRelationEntity, String>, JpaSpecificationExecutor<RoleGroupRelationEntity> {
	Set<RoleGroupRelationEntity> findByRoleId(String roleId);
	Set<RoleGroupRelationEntity> findByGroupId(String groupId);
	void deleteByRoleId(String roleId);
	List<RoleGroupRelationEntity> removeByRoleIdAndGroupId(String roleId, String groupId);
	List<RoleGroupRelationEntity> removeByRoleId(String RoleId);
}
