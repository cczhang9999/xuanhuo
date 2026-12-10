package com.yabo.process.service;

import java.util.List;
import java.util.Optional;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.AppReleaseEntity;

public interface AppReleaseService extends BaseService<AppReleaseEntity> {

	Optional<List<AppReleaseEntity>> findByProcessInstanceId(String procInstId);

	List<AppReleaseEntity> findByProject(String project);

	void asyncUpdateStatus(String procInstId);
}
