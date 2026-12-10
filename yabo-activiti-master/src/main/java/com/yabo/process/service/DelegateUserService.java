package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.DelegateUserEntity;

public interface DelegateUserService extends BaseService<DelegateUserEntity> {

	DelegateUserEntity findByTaskUserIdAndDelegateUserId(String taskUserId, String delegateUserId);

	List<DelegateUserEntity> findByDelegateUserId(String delegateUserId);

	List<DelegateUserEntity> findByDelegateUserIdAndDelegateLastTimeAfter(String userId, String time);

}
