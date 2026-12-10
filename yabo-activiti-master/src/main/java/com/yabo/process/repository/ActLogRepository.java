package com.yabo.process.repository;

import java.util.List;
import java.util.Map;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.ActLogEntity;

@Repository
public interface ActLogRepository extends JpaRepository<ActLogEntity, String>, JpaSpecificationExecutor<ActLogEntity> {
	List<ActLogEntity> findByProcessInstanceIdOrderByOperateTimeAsc(String processInstanceId);


	ActLogEntity findByProcessInstanceIdAndTaskDefinitionKey(String processInstanceId, String taskDefinitionKey);

	List<ActLogEntity> findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(String processInstanceId, String taskDefinitionKey);

	ActLogEntity findByProcessInstanceIdAndDetailLike(String processInstanceId, String content);

	@Query(value = "select  l.* from ACT_HI_PROCINST a inner join act_log l on a.PROC_INST_ID_=l.process_instance_id" +
			"   where substring_index(a.PROC_DEF_ID_, \":\", 1) =:modelKey " +
			"AND  a.START_TIME_ >= :startTime and a.START_TIME_ < :endTime   ORDER BY process_instance_id, operate_time",nativeQuery = true)
	List<ActLogEntity> findByModelKey(String modelKey,String startTime,String endTime);

	@Query(value = "select * from act_log where process_instance_id =:procInstId",nativeQuery = true)
	List<ActLogEntity> findByProcessInstanceId(String procInstId);

	@Query(value = "select  l.*,p.title,p.apply_time from ACT_HI_PROCINST a inner join act_log l on a.PROC_INST_ID_=l.process_instance_id" +
			" inner join process_apply p on l.process_instance_id = p.process_instance_id " +
			"   where substring_index(a.PROC_DEF_ID_, \":\", 1) =:modelKey " +
			"AND  a.START_TIME_ >= :startTime and a.START_TIME_ < :endTime   ORDER BY process_instance_id, operate_time",nativeQuery = true)
	List<Map<String, String>> findByModelKey2(String modelKey, String startTime, String endTime);


}
