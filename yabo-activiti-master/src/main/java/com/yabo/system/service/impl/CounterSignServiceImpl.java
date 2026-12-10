package com.yabo.system.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.CounterSignEntity;
import com.yabo.system.repository.CounterSignRepository;
import com.yabo.system.service.CounterSignService;

@Service
public class CounterSignServiceImpl extends BaseServiceImpl<CounterSignEntity> implements CounterSignService {

	@Autowired
	private CounterSignRepository counterSignRepository;
	
	@Override
	public CounterSignEntity findByCode(String code) {
		return counterSignRepository.findByCode(code);
	}

	@Override
	public List<CounterSignEntity> findByModelKeyAndNodeId(String modelKey, String nodeId) {
		return counterSignRepository.findByModelKeyAndNodeId(modelKey, nodeId);
	}

	@Override
	public Optional<CounterSignEntity> findByModelKeyAndNodeIdAndLabel(String modelKey, String nodeId, String label) {
		return counterSignRepository.findByModelKeyAndNodeIdAndLabel(modelKey, nodeId, label);
	}

	@Override
	public Optional<CounterSignEntity> findByNameAndModelKeyAndNodeIdAndLabel(String category, String modelKey, String nodeId,
			String label) {
		return counterSignRepository.findByNameAndModelKeyAndNodeIdAndLabel(category, modelKey, nodeId, label);
	}

	@Override
	public Optional<List<CounterSignEntity>> findByGroupLineLike(String groupId) {
		return counterSignRepository.findByGroupLineLike(groupId);
	}

}
