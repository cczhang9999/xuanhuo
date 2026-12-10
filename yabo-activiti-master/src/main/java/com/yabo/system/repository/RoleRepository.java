package com.yabo.system.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.RoleEntity;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, String>, JpaSpecificationExecutor<RoleEntity> {

	RoleEntity findByRoleName(String roleName);

	@Query(nativeQuery = true, value = "select * from role    where if(?1 !='',role_name like concat('%',?1,'%'),1=1) and (coalesce (?2 , null) is null or id IN ( ?2 )) ",
			countQuery = "select count(*) from role   where if(?1 !='',role_name like concat('%',?1,'%'),1=1) and (coalesce (?2 , null) is null or id IN ( ?2 )) ")
	Page<RoleEntity> findAllByPageable(String roleName,List<String> queryStr,Pageable pageable);


	@Modifying
	@Query("update RoleEntity r set r.isDefault ='0' where r.id <> ?1")
	void updateAllNotDefaultById(String id);
}

//and if(?2 !='',sex=?2,1=1)"