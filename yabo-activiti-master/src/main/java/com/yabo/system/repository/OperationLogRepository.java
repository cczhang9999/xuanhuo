package com.yabo.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.OperationLogEntity;



@Repository
public interface OperationLogRepository extends JpaRepository<OperationLogEntity, String>, JpaSpecificationExecutor<OperationLogEntity> {

}
