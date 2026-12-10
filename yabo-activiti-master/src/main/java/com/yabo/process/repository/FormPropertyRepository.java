package com.yabo.process.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.FormPropertyEntity;

@Repository
public interface FormPropertyRepository extends JpaRepository<FormPropertyEntity, String>, JpaSpecificationExecutor<FormPropertyEntity> {

}
