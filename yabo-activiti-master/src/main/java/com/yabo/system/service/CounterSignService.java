package com.yabo.system.service;

import java.util.List;
import java.util.Optional;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.CounterSignEntity;

public interface CounterSignService extends BaseService<CounterSignEntity> {

	CounterSignEntity findByCode(String code);
	List<CounterSignEntity> findByModelKeyAndNodeId(String modelKey, String nodeId);
	Optional<CounterSignEntity> findByModelKeyAndNodeIdAndLabel(String modelKey, String nodeId, String label);
	Optional<CounterSignEntity> findByNameAndModelKeyAndNodeIdAndLabel(String category, String modelKey, String nodeId,
			String label);
	Optional<List<CounterSignEntity>> findByGroupLineLike(String groupId);
}
