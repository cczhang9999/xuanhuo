package com.yabo.system.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.UserConfigEntity;

@Repository
public interface UserCongfigRepository extends JpaRepository<UserConfigEntity, String>, JpaSpecificationExecutor<UserConfigEntity> {

	UserConfigEntity findByUserId(String userId);
}
