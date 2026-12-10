package com.yabo.system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.CounterSignEntity;

@Repository
public interface CounterSignRepository extends JpaRepository<CounterSignEntity, String>, JpaSpecificationExecutor<CounterSignEntity> {

	CounterSignEntity findByCode(String code);

	List<CounterSignEntity> findByModelKeyAndNodeId(String modelKey, String nodeId);

	Optional<CounterSignEntity> findByModelKeyAndNodeIdAndLabel(String modelKey, String nodeId, String label);

	Optional<CounterSignEntity> findByNameAndModelKeyAndNodeIdAndLabel(String category, String modelKey, String nodeId,
			String label);

	Optional<List<CounterSignEntity>> findByGroupLineLike(String groupId);

}
