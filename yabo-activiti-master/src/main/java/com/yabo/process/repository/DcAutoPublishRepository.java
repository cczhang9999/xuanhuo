package com.yabo.process.repository;


import com.yabo.process.entity.DcAutoPublishResultEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface DcAutoPublishRepository  extends JpaRepository<DcAutoPublishResultEntity, String>, JpaSpecificationExecutor<DcAutoPublishResultEntity> {
    DcAutoPublishResultEntity findByPublishId(String publishId);
}
