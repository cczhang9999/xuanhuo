
package com.yabo.process.service;

import java.util.List;
import java.util.Map;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ActLogEntity;



public interface ActLogService extends BaseService<ActLogEntity> {
	public List<ActLogEntity> findByProcessInstanceIdOrderByOperateTimeAsc(String processInstanceId);
	public ActLogEntity findByProcessInstanceIdAndTaskDefinitionKey(String processInstanceId, String taskDefinitionKey);
	public List<ActLogEntity> findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(String processInstanceId, String taskDefinitionKey);
	public ActLogEntity findByProcessInstanceIdAndDetailLike(String processInstanceId, String content);
	public List<ActLogEntity> findByModelKey(String modelKey,String startTime,String endTime);
	public List<ActLogEntity> findByProcessInstanceId(String procInstId);

	public List<Map<String, String>> findByModelKey2(String modelKey, String startTime, String endTime);

}

