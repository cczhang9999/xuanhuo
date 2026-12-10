package com.yabo.process.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.yabo.process.entity.EnumValueEntity;

public interface EnumValueRepository extends JpaRepository<EnumValueEntity, String>, JpaSpecificationExecutor<EnumValueEntity> {

}
