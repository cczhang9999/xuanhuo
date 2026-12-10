package com.yabo.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.ServiceOrderRecordEntity;

@Repository
public interface ServiceOrderRecordRepository extends JpaRepository<ServiceOrderRecordEntity, String>, JpaSpecificationExecutor<ServiceOrderRecordEntity> {

	ServiceOrderRecordEntity findByProcessInstanceId(String processInstanceId);

}
