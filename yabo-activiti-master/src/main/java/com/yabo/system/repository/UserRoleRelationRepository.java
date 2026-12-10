package com.yabo.system.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.UserRoleRelationEntity;

@Repository
public interface UserRoleRelationRepository extends JpaRepository<UserRoleRelationEntity, String>, JpaSpecificationExecutor<UserRoleRelationEntity> {

	Set<UserRoleRelationEntity> findByRoleId(String rid);

	Set<UserRoleRelationEntity> findByUserId(String uid);

	List<UserRoleRelationEntity> removeByRoleId(String roleId);

	List<UserRoleRelationEntity> removeByUserIdAndRoleId(String userId, String roleId);

}
