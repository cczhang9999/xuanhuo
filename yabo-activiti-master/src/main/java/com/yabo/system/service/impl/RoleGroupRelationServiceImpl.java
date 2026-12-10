package com.yabo.system.service.impl;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.RoleGroupRelationEntity;
import com.yabo.system.repository.RoleGroupRelationRepository;
import com.yabo.system.service.RoleGroupRelationService;

@Service
public class RoleGroupRelationServiceImpl extends BaseServiceImpl<RoleGroupRelationEntity>
implements RoleGroupRelationService {
	@Autowired
	private RoleGroupRelationRepository roleGroupRelationRepository;

	@Override
	public void updateByGroupIdsAndRoleId(String groupIds, String roleId) {
		Set<String> euids = roleGroupRelationRepository.findByRoleId(roleId).stream()
				.map(RoleGroupRelationEntity::getGroupId).collect(Collectors.toSet());

		if (StringUtils.isNotBlank(groupIds)) {
			Set<String> nuids = new HashSet<String>(Arrays.asList(groupIds.split(",")));

			nuids.stream().filter(uid -> !euids.contains(uid)).forEach(groupId -> {
				RoleGroupRelationEntity userGroupEntity = new RoleGroupRelationEntity();
				userGroupEntity.setRoleId(roleId);
				userGroupEntity.setGroupId(groupId);
				roleGroupRelationRepository.save(userGroupEntity);
			});

			euids.stream().filter(uid -> !nuids.contains(uid)).forEach(groupId -> {
				roleGroupRelationRepository.removeByRoleIdAndGroupId(roleId, groupId);
			});
		} else {
			roleGroupRelationRepository.removeByRoleId(roleId);
		}

	}
	@Override
	public Set<RoleGroupRelationEntity> findByRoleId(String rid) {
		return roleGroupRelationRepository.findByRoleId(rid);
	}

	@Override
	public void deleteByRoleId(String roleId){
		roleGroupRelationRepository.deleteByRoleId(roleId);
	}
}
