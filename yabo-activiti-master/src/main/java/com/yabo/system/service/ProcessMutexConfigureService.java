package com.yabo.system.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.ProcessMutexConfigureEntity;

public interface ProcessMutexConfigureService extends BaseService<ProcessMutexConfigureEntity>{
	List<ProcessMutexConfigureEntity> findByModelKey(String modelKey);
}
