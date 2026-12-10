package com.yabo.system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.ProcessMutexConfigureEntity;

@Repository
public interface ProcessMutexConfigureRepository extends JpaRepository<ProcessMutexConfigureEntity, String>, JpaSpecificationExecutor<ProcessMutexConfigureEntity> {
	List<ProcessMutexConfigureEntity> findByModelKey(String modelKey);
}
