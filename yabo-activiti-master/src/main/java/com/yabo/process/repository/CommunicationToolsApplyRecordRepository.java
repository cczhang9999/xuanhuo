package com.yabo.process.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.CommunicationToolsApplyRecordEntity;

@Repository
public interface CommunicationToolsApplyRecordRepository
		extends JpaRepository<CommunicationToolsApplyRecordEntity, String>, JpaSpecificationExecutor<CommunicationToolsApplyRecordEntity> {

	List<CommunicationToolsApplyRecordEntity> findByProcessInstanceId(String processInstanceId);

}
