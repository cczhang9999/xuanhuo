package com.yabo.process.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.AppReleaseEntity;

import javax.transaction.Transactional;

@Repository
public interface AppReleaseRepository extends JpaRepository<AppReleaseEntity, String>, JpaSpecificationExecutor<AppReleaseEntity> {

	Optional<List<AppReleaseEntity>> findByProcessInstanceId(String procInstId);

	List<AppReleaseEntity> findByProject(String project);

	@Modifying
	@Transactional
	@Query(value = "update app_release set status='0'  where  process_instance_id=:processInstanceId  ",nativeQuery = true)
	void updateStatus(String processInstanceId);
}
