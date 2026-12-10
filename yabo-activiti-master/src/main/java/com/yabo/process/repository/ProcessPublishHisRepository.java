package com.yabo.process.repository;

import com.yabo.process.entity.ProcessPublishHisEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessPublishHisRepository
		extends JpaRepository<ProcessPublishHisEntity, String>, JpaSpecificationExecutor<ProcessPublishHisEntity> {

	@Query(nativeQuery = true, value = " SELECT a.* FROM  process_publish_his a  WHERE a.proc_inst_id=:procInstId ")
	List<ProcessPublishHisEntity> selectByProcInstId(String procInstId);
	@Query(nativeQuery = true, value = " SELECT a.deploy_time FROM  process_publish_his a  WHERE a.proc_inst_id=:procInstId AND deploy_time IS NOT null  ORDER BY deploy_time ASC LIMIT 1")
	String findLastTimeByProcInstId(String procInstId);

	@Query(nativeQuery = true, value = "SELECT history_id FROM `process_publish_his` WHERE proc_inst_id = :proId")
    List<String> findHistoryIdByProId(String proId);

	@Query(nativeQuery = true, value = "SELECT a.* FROM process_publish_his a WHERE a.history_id = :historyId LIMIT 1")
	ProcessPublishHisEntity findByHistoryId(String historyId);
}
