package com.yabo.process.repository;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.DomainOfflineTagEntity;

@Repository
public interface DomainOfflineTagRepository extends JpaRepository<DomainOfflineTagEntity, String>, JpaSpecificationExecutor<DomainOfflineTagEntity>{
	@Modifying
	@Transactional
	@Query(value = "update domain_offline_tag set status=:status  where  process_instance_id=:processInstanceId  ",nativeQuery = true)
	 void updateStatusByProcessInstanceId(String processInstanceId,String status);
}
