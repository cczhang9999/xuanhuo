package com.yabo.process.repository;


import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.ProcessApplyEntity;

import javax.transaction.Transactional;
import java.util.*;

@Repository
public interface ProcessApplyRepository extends JpaRepository<ProcessApplyEntity, String>, JpaSpecificationExecutor<ProcessApplyEntity> {
	ProcessApplyEntity findByProcessInstanceId(String processInstanceId);
	Page<ProcessApplyEntity> findByTypeOrderByApplyTimeDesc(String type, Pageable pageable);
	Page<ProcessApplyEntity> findByTypeInOrderByApplyTimeDesc(Set<String> type, Pageable pageable);
	Page<ProcessApplyEntity> findByTypeInAndTitleLikeOrUserNameLikeOrDetailLikeOrderByApplyTimeDesc(Collection<String> type, String title, String userName, String detail, Pageable pageable);
	Page<ProcessApplyEntity> findByTypeAndTitleLikeOrUserNameLikeOrDetailLikeOrderByApplyTimeDesc(String type, String title, String userName, String detail, Pageable pageable);
	List<ProcessApplyEntity> findByTitleLikeOrDetailLike(String title, String detail);
	List<ProcessApplyEntity> findByDetailLike(String detail);
	List<ProcessApplyEntity> findByTitleLike(String title);
	@Query(value = "select * from process_apply u where u.key_word LIKE BINARY CONCAT('%',:detail,'%')",nativeQuery = true)
    List<ProcessApplyEntity> selectDetailInfo(String detail);
	List<ProcessApplyEntity> findByUserNameLike(String userName);
	List<ProcessApplyEntity> findByType(String type);
	@Query(value = "select * from process_apply u where u.type=:processKey and u.apply_time>=:applyTime",nativeQuery = true)
	List<ProcessApplyEntity> selectProcessApplyTypeApplyTime(String processKey,Date applyTime);
	@Query(value = "select * from process_apply u where u.type=:processKey and u.apply_time>=:startTime and u.apply_time<=:endTime",nativeQuery = true)
	List<ProcessApplyEntity> selectProcessApplyTypeApplyTimeSort(String processKey,Date startTime,Date endTime);
	@Query(value = "SELECT (SELECT COUNT(1) FROM  ACT_HI_PROCINST a " +
			"LEFT JOIN process_apply p ON a.PROC_INST_ID_ = p.process_instance_id " +
			"LEFT JOIN ACT_RE_MODEL ar ON ar.KEY_ = p.type " +
			"LEFT JOIN model_category_relation mc ON mc.model_id=ar.ID_ " +
			"WHERE mc.order_statistical_switch = 1 AND START_TIME_>:start AND START_TIME_<:end AND END_TIME_ is NOT NULL)/\r\n"
			+ "\r\n"
			+ "(SELECT COUNT(1) FROM  ACT_HI_PROCINST a " +
			"LEFT JOIN process_apply p ON a.PROC_INST_ID_ = p.process_instance_id " +
			"LEFT JOIN ACT_RE_MODEL ar ON ar.KEY_ = p.type " +
			"LEFT JOIN model_category_relation mc ON mc.model_id=ar.ID_ " +
			"WHERE mc.order_statistical_switch = 1 AND START_TIME_>:start AND START_TIME_<:end)",nativeQuery = true)
	String quarterCompletion(String start,String end);

	@Query(value = "SELECT process_instance_id from process_apply u where u.type ='domainOfflineProcess'",nativeQuery = true)
    List<String> findProcessInstanceIdByType();

	@Query(value = "SELECT process_instance_id from process_apply u where u.type ='domainOnlineProcess'",nativeQuery = true)
	List<String> findProcessInstanceIdOnlineByType();
	//服务器上线processInstanceId
	@Query(value = "SELECT DISTINCT a.process_instance_id from process_apply u, act_log a where a.process_instance_id = u.process_instance_id and a.operate_time >=:selectMonthFirstDay and a.operate_time <=:selectMonthLastDay and u.type ='serverOnlineProcess'",nativeQuery = true)
	List<String> findServerOnlineProcessInstanceIdByType(Date selectMonthFirstDay,Date selectMonthLastDay);
	//服务器下线processInstanceId
	@Query(value = "SELECT DISTINCT a.process_instance_id from process_apply u, act_log a where a.process_instance_id = u.process_instance_id and a.operate_time >=:selectMonthFirstDay and a.operate_time <=:selectMonthLastDay and u.type ='serviceOfflineProcess'",nativeQuery = true)
	List<String> findServerOfflineProcessInstanceIdByType(Date selectMonthFirstDay,Date selectMonthLastDay);
	//域名上线processInstanceId
	@Query(value = "SELECT DISTINCT a.process_instance_id from process_apply u, act_log a where a.process_instance_id = u.process_instance_id and a.operate_time >=:selectMonthFirst and a.operate_time <=:selectMonthLast and u.type ='domainOnlineProcess'",nativeQuery = true)
	List<String> findDomainOnlineProcessInstanceIdByType(Date selectMonthFirst, Date selectMonthLast);
	//域名下线pessInstanrocceId
	@Query(value = "SELECT DISTINCT a.process_instance_id from process_apply u, act_log a where a.process_instance_id = u.process_instance_id and a.operate_time >=:selectMonthFirst and a.operate_time <=:selectMonthLast and u.type ='domainOfflineProcess'",nativeQuery = true)
	List<String> findDomainOfflineProcessInstanceIdByType(Date selectMonthFirst, Date selectMonthLast);


	@Query(value = "SELECT " +
			"a.PROC_INST_ID_ as processInstanceId," +
			"a.START_TIME_ as startTime," +
			"a.END_TIME_ as endTime," +
			"a.START_ACT_ID_ as startActId," +
			"a.END_ACT_ID_ as endActId," +
			"b.title as title," +
			"b.type as type," +
			"b.detail as detail," +
			"b.end_type as endType," +
			"b.process_status as processStatus " +
			"from ACT_HI_PROCINST a " +
			"inner join process_apply b ON a.PROC_INST_ID_=b.process_instance_id " +
			"where 1=1 and b.type = :type AND a.END_TIME_ is not null AND END_TIME_ BETWEEN :startTime AND :endTime",nativeQuery = true)
	List<Map<String,String>> findByTime(@Param("startTime") String startTime, @Param("endTime") String endTime,@Param("type") String type);

	//与上一个功能相同 去除掉 b.detail as detail 仅供发版次数使用
	@Query(value = "SELECT " +
			"a.PROC_INST_ID_ as processInstanceId," +
			"a.START_TIME_ as startTime," +
			"a.END_TIME_ as endTime," +
			"a.START_ACT_ID_ as startActId," +
			"a.END_ACT_ID_ as endActId," +
			"b.title as title," +
			"b.type as type," +
			"b.end_type as endType," +
			"b.process_status as processStatus," +
			"b.environment as environment " +
			"from ACT_HI_PROCINST a " +
			"inner join process_apply b ON a.PROC_INST_ID_=b.process_instance_id " +
			"where 1=1 and b.type = :proKey AND a.END_TIME_ is not null AND END_TIME_ BETWEEN :startTime AND :endTime",nativeQuery = true)
	List<Map<String, String>> findByTimeNoDetail(String startTime, String endTime, String proKey);


	@Modifying
	@Transactional
	@Query(nativeQuery = true, value = "DELETE FROM act_hi_procinst WHERE `END_TIME_` < NOW() - INTERVAL :day MONTH")
	void delData(@Param("day") int day);

	@Query(value = "select a.PROC_INST_ID_ AS processInstanceId," +
			"pa.title AS processName," +
			"pa.type AS processType," +
			"am.NAME_ AS typeName," +
			"a.ID_ AS taskId," +
			"a.NAME_ AS taskName," +
			"a.ASSIGNEE_ AS userId," +
			"pa.user_name AS userName," +
			"a.END_TIME_ AS `time`" +
			"from ACT_HI_TASKINST a " +
			"LEFT JOIN process_apply pa on a.PROC_INST_ID_ = pa.process_instance_id " +
			"LEFT JOIN ACT_RE_MODEL am on pa.type = am.KEY_ " +
			"WHERE a.END_TIME_ > :startDate AND a.END_TIME_ < :endDate " +
			"UNION " +
			"SELECT " +
			"pa.process_instance_id AS processInstanceId," +
			"pa.title AS processName," +
			"pa.type AS processType," +
			"am.NAME_ AS typeName," +
			"pa.id AS taskId," +
			"\'流程单申请\' AS taskName," +
			"pa.user_id AS userId," +
			"pa.user_name AS userName," +
			"pa.apply_time AS `time` " +
			"FROM process_apply pa " +
			"LEFT JOIN ACT_RE_MODEL am on pa.type = am.KEY_ " +
			"WHERE apply_time > :startDate AND apply_time < :endDate ORDER BY `time` ASC ",nativeQuery = true)
	List<Map<String, Object>> findListByTime(String startDate, String endDate);


	@Query(value = "SELECT * FROM `process_apply` WHERE type = :appPermissionProcess AND apply_time > :startTime AND apply_time < :endTime",nativeQuery = true)
	List<ProcessApplyEntity> findByTypeAndTime(String appPermissionProcess, String startTime, String endTime);
}
