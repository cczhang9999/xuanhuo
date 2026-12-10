package com.yabo.process.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ActExecutionDefaultValueEntity;
import com.yabo.process.repository.ActExecutionDefaultValueRepository;
import com.yabo.process.service.ActExecutionDefaultValueService;

@Service
public class ActExecutionDefaultValueServiceImpl extends BaseServiceImpl<ActExecutionDefaultValueEntity>
		implements ActExecutionDefaultValueService {

	@Autowired
	private ActExecutionDefaultValueRepository actExecutionDefaultValueRepository;
	
	@Override
	public List<ActExecutionDefaultValueEntity> findByExecutionId(String executionId) {
		return actExecutionDefaultValueRepository.findByExecutionId(executionId);
	}

}
