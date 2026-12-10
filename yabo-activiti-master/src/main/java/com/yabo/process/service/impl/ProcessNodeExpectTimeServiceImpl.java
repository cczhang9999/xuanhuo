package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ProcessNodeExpectTimeEntity;
import com.yabo.process.repository.ProcessNodeExpectTimeRepository;
import com.yabo.process.service.ProcessNodeExpectTimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProcessNodeExpectTimeServiceImpl extends BaseServiceImpl<ProcessNodeExpectTimeEntity>
        implements ProcessNodeExpectTimeService {

    @Autowired
    private ProcessNodeExpectTimeRepository processNodeExpectTimeRepository;

    @Override
    public Optional<ProcessNodeExpectTimeEntity> findByProcessInstanceIdAndTaskIdAndUserId(
            String processInstanceId, String taskId, String userId) {
        return processNodeExpectTimeRepository.findByProcessInstanceIdAndTaskIdAndUserId(
                processInstanceId, taskId, userId);
    }

    @Override
    public List<ProcessNodeExpectTimeEntity> findByProcessInstanceId(String processInstanceId) {
        return processNodeExpectTimeRepository.findByProcessInstanceIdOrderByCreateTimeAsc(processInstanceId);
    }

    @Override
    public List<ProcessNodeExpectTimeEntity> findByProcessInstanceIds(Collection<String> processInstanceIds) {
        if (processInstanceIds == null || processInstanceIds.isEmpty()) {
            return Collections.emptyList();
        }
        return processNodeExpectTimeRepository.findByProcessInstanceIdIn(processInstanceIds);
    }

    @Override
    public Map<String, List<ProcessNodeExpectTimeEntity>> groupByProcessInstanceId(
            Collection<String> processInstanceIds) {
        return findByProcessInstanceIds(processInstanceIds).stream()
                .collect(Collectors.groupingBy(ProcessNodeExpectTimeEntity::getProcessInstanceId));
    }

    @Override
    public ProcessNodeExpectTimeEntity upsert(ProcessNodeExpectTimeEntity entity) {
        Optional<ProcessNodeExpectTimeEntity> existing =
                processNodeExpectTimeRepository.findByProcessInstanceIdAndTaskIdAndUserId(
                        entity.getProcessInstanceId(), entity.getTaskId(), entity.getUserId());
        LocalDateTime now = LocalDateTime.now();
        if (existing.isPresent()) {
            ProcessNodeExpectTimeEntity db = existing.get();
            db.setExpectCompleteTime(entity.getExpectCompleteTime());
            db.setTaskDefinitionKey(entity.getTaskDefinitionKey());
            db.setTaskName(entity.getTaskName());
            db.setUserName(entity.getUserName());
            db.setUpdateTime(now);
            return processNodeExpectTimeRepository.save(db);
        }
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        return processNodeExpectTimeRepository.save(entity);
    }
}
