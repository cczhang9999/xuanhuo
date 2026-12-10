package com.yabo.system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.BaseInfoEntity;

@Repository
public interface BaseInfoRepository extends JpaRepository<BaseInfoEntity, String>, JpaSpecificationExecutor<BaseInfoEntity> {
	List<BaseInfoEntity> findByCodeOrderBySeqAsc(String code);
	List<BaseInfoEntity> findByCodeAndBaseName(String code,String baseName);
	
}
