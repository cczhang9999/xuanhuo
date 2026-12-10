package com.yabo.system.repository;

import com.yabo.system.entity.RoleProcessRelationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;

import java.util.List;
import java.util.Set;

/**
 * @author Administrator
 */
@Repository
public interface RoleProcessRelationRepository extends JpaRepository<RoleProcessRelationEntity, String>,
        JpaSpecificationExecutor<RoleProcessRelationEntity> {

    Set<RoleProcessRelationEntity> findByRoleId(String roleID);

    Set<RoleProcessRelationEntity> findByProcessId(String processID);

    @Modifying
    @Transactional
    void deleteByRoleId(String roleID);

	void deleteByProcessId(String processId);
	
	@Query(nativeQuery = true, value = " SELECT  a.* FROM  role_process_relation a INNER JOIN user_role_relation b ON a.role_id=b.role_id WHERE b.user_id=:userId ")
	List<RoleProcessRelationEntity> selectRoleProcessRelationUserId(String userId);
}
