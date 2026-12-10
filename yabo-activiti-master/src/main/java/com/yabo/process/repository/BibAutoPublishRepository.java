package com.yabo.process.repository;

import com.yabo.process.entity.BibAutoPublishResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface BibAutoPublishRepository extends JpaRepository<BibAutoPublishResultEntity, String>, JpaSpecificationExecutor<BibAutoPublishResultEntity> {
    BibAutoPublishResultEntity findByProcessInstanceId(String processInstanceId);
}
