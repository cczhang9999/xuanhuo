package com.yabo.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.RoleGroupEntity;

@Repository
public interface RoleGroupRepository extends JpaRepository<RoleGroupEntity, String>, JpaSpecificationExecutor<RoleGroupEntity>{
	RoleGroupEntity findByGroupName(String groupName);
}
