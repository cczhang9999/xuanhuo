package com.yabo.process.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.yabo.process.entity.DelegateUserEntity;

@Repository
public interface DelegateUserRepository extends JpaRepository<DelegateUserEntity, String>, JpaSpecificationExecutor<DelegateUserEntity> {

	DelegateUserEntity findByTaskUserIdAndDelegateUserId(String taskUserId, String delegateUserId);

	List<DelegateUserEntity> findByDelegateUserId(String delegateUserId);

	List<DelegateUserEntity> findByDelegateUserIdAndDelegateLastTimeAfter(String userId, String time);

}
