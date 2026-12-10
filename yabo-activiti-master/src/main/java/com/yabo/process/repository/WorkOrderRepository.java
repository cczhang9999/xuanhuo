package com.yabo.process.repository;

import com.yabo.process.entity.WorkOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkOrderRepository extends JpaRepository<WorkOrderEntity, String>, JpaSpecificationExecutor<WorkOrderEntity> {

    WorkOrderEntity findByProcessInstanceId(String processInstanceId);
}
