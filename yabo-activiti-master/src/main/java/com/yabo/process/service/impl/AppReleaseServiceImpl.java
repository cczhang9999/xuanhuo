package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.AppReleaseEntity;
import com.yabo.process.repository.AppReleaseRepository;
import com.yabo.process.service.AppReleaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AppReleaseServiceImpl extends BaseServiceImpl<AppReleaseEntity> implements AppReleaseService {

	@Autowired
	private AppReleaseRepository appReleaseRepository;
	
	@Override
	public Optional<List<AppReleaseEntity>> findByProcessInstanceId(String procInstId) {
		return appReleaseRepository.findByProcessInstanceId(procInstId);
	}

	@Async("oaActivityThreadPoolTaskExecutor")
	@Override
	public void asyncUpdateStatus(String processInstanceId) {
		appReleaseRepository.updateStatus(processInstanceId);
	}

	@Override
	public List<AppReleaseEntity> findByProject(String project) {
		return appReleaseRepository.findByProject(project);
	}

}
