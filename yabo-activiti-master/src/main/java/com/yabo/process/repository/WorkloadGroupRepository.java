package com.yabo.process.repository;


import com.yabo.process.entity.WorkOrderEntity;
import com.yabo.process.entity.WorkloadGroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkloadGroupRepository extends JpaRepository<WorkloadGroupEntity, String>, JpaSpecificationExecutor<WorkloadGroupEntity> {


    List<WorkloadGroupEntity> findByGroupName(String groupName);

    void removeById(String groupId);
}
