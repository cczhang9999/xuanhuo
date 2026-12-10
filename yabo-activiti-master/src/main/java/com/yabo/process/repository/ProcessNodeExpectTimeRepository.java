package com.yabo.process.repository;

import com.yabo.process.entity.ProcessNodeExpectTimeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProcessNodeExpectTimeRepository
        extends JpaRepository<ProcessNodeExpectTimeEntity, String>,
        JpaSpecificationExecutor<ProcessNodeExpectTimeEntity> {

    Optional<ProcessNodeExpectTimeEntity> findByProcessInstanceIdAndTaskIdAndUserId(
            String processInstanceId, String taskId, String userId);

    List<ProcessNodeExpectTimeEntity> findByProcessInstanceIdOrderByCreateTimeAsc(String processInstanceId);

    List<ProcessNodeExpectTimeEntity> findByProcessInstanceIdIn(Collection<String> processInstanceIds);

    List<ProcessNodeExpectTimeEntity> findByProcessInstanceIdAndTaskId(String processInstanceId, String taskId);
}
