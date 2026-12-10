package com.yabo.process.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ActCopyTaskEntity;
import com.yabo.process.repository.ActCopyTaskRepository;
import com.yabo.process.service.ActCopyTaskService;

@Service
public class ActCopyTaskServiceImpl extends BaseServiceImpl<ActCopyTaskEntity> implements ActCopyTaskService{
	@Autowired
	private ActCopyTaskRepository actCopyTaskRepository;

	@Override
	public ActCopyTaskEntity findByProcessInstanceId(String processInstanceId) {
		return actCopyTaskRepository.findByProcessInstanceId(processInstanceId);
	}
}
