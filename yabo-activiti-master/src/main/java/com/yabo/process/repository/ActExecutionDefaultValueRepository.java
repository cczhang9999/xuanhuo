package com.yabo.process.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.ActExecutionDefaultValueEntity;

@Repository
public interface ActExecutionDefaultValueRepository extends JpaRepository<ActExecutionDefaultValueEntity, String>, JpaSpecificationExecutor<ActExecutionDefaultValueEntity> {

	List<ActExecutionDefaultValueEntity> findByExecutionId(String executionId);

}
