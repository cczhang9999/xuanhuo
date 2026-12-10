package com.yabo.process.repository;

import com.yabo.process.entity.DomainResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DomainResultRepository extends JpaRepository<DomainResultEntity, String>, JpaSpecificationExecutor<DomainResultEntity> {
    List<DomainResultEntity> findByBuyOrderNo(String id);

    List<DomainResultEntity> findByProcessInstanceId(String id);
}