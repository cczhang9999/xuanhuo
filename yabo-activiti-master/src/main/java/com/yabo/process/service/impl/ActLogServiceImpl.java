package com.yabo.process.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.repository.ActLogRepository;
import com.yabo.process.service.ActLogService;

@Service
public class ActLogServiceImpl extends BaseServiceImpl<ActLogEntity> implements ActLogService {

	@Autowired
	private ActLogRepository actLogRepository;

	@Override
	public List<ActLogEntity> findByProcessInstanceIdOrderByOperateTimeAsc(String processInstanceId) {
		return actLogRepository.findByProcessInstanceIdOrderByOperateTimeAsc(processInstanceId);
	}

	@Override
	public ActLogEntity findByProcessInstanceIdAndTaskDefinitionKey(String processInstanceId,
																	String taskDefinitionKey) {
		return actLogRepository.findByProcessInstanceIdAndTaskDefinitionKey(processInstanceId, taskDefinitionKey);
	}

	@Override
	public List<ActLogEntity> findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(String processInstanceId,
																								String taskDefinitionKey) {
		return actLogRepository.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, taskDefinitionKey);
	}

	@Override
	public ActLogEntity findByProcessInstanceIdAndDetailLike(String processInstanceId, String content) {
		return actLogRepository.findByProcessInstanceIdAndDetailLike(processInstanceId, content);
	}

	@Override
	public List<ActLogEntity> findByModelKey(String modelKey,String startTime,String endTime){
		return actLogRepository.findByModelKey(modelKey,startTime,endTime);
	}

	@Override
	public List<ActLogEntity> findByProcessInstanceId(String procInstId) {
		return actLogRepository.findByProcessInstanceId(procInstId);
	}

	public List<Map<String, String>> findByModelKey2(String modelKey, String startTime, String endTime) {
		return actLogRepository.findByModelKey2(modelKey, startTime, endTime);
	}
}

