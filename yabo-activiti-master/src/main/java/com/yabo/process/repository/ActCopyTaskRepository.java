package com.yabo.process.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.ActCopyTaskEntity;



@Repository
public interface ActCopyTaskRepository extends JpaRepository<ActCopyTaskEntity, String>, JpaSpecificationExecutor<ActCopyTaskEntity>  {
	ActCopyTaskEntity findByProcessInstanceId(String processInstanceId);
}
