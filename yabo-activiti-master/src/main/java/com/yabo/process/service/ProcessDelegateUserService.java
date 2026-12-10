package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ProcessDelegateUserEntity;

public interface ProcessDelegateUserService extends BaseService<ProcessDelegateUserEntity> {

	List<ProcessDelegateUserEntity> findByUserId(String userId);
	ProcessDelegateUserEntity findByProcessInstanceId(String processInstanceId);
	ProcessDelegateUserEntity findByProcessInstanceIdAndUserId(String processInstanceId, String userId);

}
