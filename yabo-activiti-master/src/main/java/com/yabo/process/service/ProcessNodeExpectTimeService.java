package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ProcessNodeExpectTimeEntity;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ProcessNodeExpectTimeService extends BaseService<ProcessNodeExpectTimeEntity> {

    Optional<ProcessNodeExpectTimeEntity> findByProcessInstanceIdAndTaskIdAndUserId(
            String processInstanceId, String taskId, String userId);

    List<ProcessNodeExpectTimeEntity> findByProcessInstanceId(String processInstanceId);

    List<ProcessNodeExpectTimeEntity> findByProcessInstanceIds(Collection<String> processInstanceIds);

    /**
     * 按流程实例ID分组
     */
    Map<String, List<ProcessNodeExpectTimeEntity>> groupByProcessInstanceId(Collection<String> processInstanceIds);

    ProcessNodeExpectTimeEntity upsert(ProcessNodeExpectTimeEntity entity);
}
