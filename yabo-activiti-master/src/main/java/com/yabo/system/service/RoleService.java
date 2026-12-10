package com.yabo.system.service;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.RoleEntity;

public interface RoleService extends BaseService<RoleEntity> {
	public RoleEntity findByRoleName(String roleName);

	public void deleteById(String id);

	public void updateByUserIdsAndRoleId(String userIds, String rid);
	
	public Page<RoleEntity> findAllByPageable(String roleName,List<String> queryStr,Pageable pageable);

	public void update(RoleEntity roleEntity);

	public int copyRole(String roleId,String roleName);

	void batchSave(Set<String> userIds, String rid);
}
