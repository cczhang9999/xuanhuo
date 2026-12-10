package com.yabo.process.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.EmailContentEntity;

@Repository
public interface EmailContentRepository extends JpaRepository<EmailContentEntity, String>, JpaSpecificationExecutor<EmailContentEntity> {

	List<EmailContentEntity> findByProcessInstanceIdAndNodeIdOrderByCreateTimeDesc(String processInstanceId, String nodeId);

}
