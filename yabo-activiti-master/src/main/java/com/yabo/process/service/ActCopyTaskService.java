package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ActCopyTaskEntity;


public interface ActCopyTaskService  extends BaseService<ActCopyTaskEntity> {
	public ActCopyTaskEntity findByProcessInstanceId(String processInstanceId);
}
