package com.yabo.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.CustomAssigneeEntity;

@Repository
public interface CustomAssigneeRepository extends JpaRepository<CustomAssigneeEntity, String>, JpaSpecificationExecutor<CustomAssigneeEntity> {

	CustomAssigneeEntity findByProcessKeyAndNameAndGroupId(String processKey, String name, String groupId);

	CustomAssigneeEntity findByProcessKeyAndName(String processDefinitionKey, String name);

}
