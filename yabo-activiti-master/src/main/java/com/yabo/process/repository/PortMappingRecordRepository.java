package com.yabo.process.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.PortMappingRecordEntity;

@Repository
public interface PortMappingRecordRepository extends JpaRepository<PortMappingRecordEntity, String>, JpaSpecificationExecutor<PortMappingRecordEntity> {

	List<PortMappingRecordEntity> findByProcessInstanceId(String processInstanceId);

	PortMappingRecordEntity findByOriginIpAndOuterIp(String originIp, String outerIp);

}
