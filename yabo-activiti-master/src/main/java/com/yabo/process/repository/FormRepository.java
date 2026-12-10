package com.yabo.process.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.FormEntity;

@Repository
public interface FormRepository extends JpaRepository<FormEntity, String>, JpaSpecificationExecutor<FormEntity> {
	FormEntity findByModelKeyAndNodeId(String modelKey, String nodeId);

	List<FormEntity> findByModelKey(String modelKey);

	void deleteByModelKey(String modelKey);
}
