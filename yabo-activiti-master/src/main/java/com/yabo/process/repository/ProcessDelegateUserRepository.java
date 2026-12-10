package com.yabo.process.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.ProcessDelegateUserEntity;

@Repository
public interface ProcessDelegateUserRepository extends JpaRepository<ProcessDelegateUserEntity, String>, JpaSpecificationExecutor<ProcessDelegateUserEntity> {

	List<ProcessDelegateUserEntity> findByUserId(String userId);

	ProcessDelegateUserEntity findByProcessInstanceId(String processInstanceId);

	ProcessDelegateUserEntity findByProcessInstanceIdAndUserId(String processInstanceId, String userId);

}
