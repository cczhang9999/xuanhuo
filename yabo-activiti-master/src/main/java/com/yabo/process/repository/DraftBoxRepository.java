package com.yabo.process.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.DraftBoxEntity;

@Repository
public interface DraftBoxRepository
		extends JpaRepository<DraftBoxEntity, String>, JpaSpecificationExecutor<DraftBoxEntity> {

}
