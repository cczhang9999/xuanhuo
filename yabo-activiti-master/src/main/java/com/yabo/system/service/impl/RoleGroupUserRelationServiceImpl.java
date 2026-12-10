package com.yabo.system.service.impl;

import java.util.*;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.RoleGroupUserRelationEntity;
import com.yabo.system.repository.RoleGroupUserRelationRepository;
import com.yabo.system.service.RoleGroupUserRelationService;

@Service
public class RoleGroupUserRelationServiceImpl extends BaseServiceImpl<RoleGroupUserRelationEntity>
		implements RoleGroupUserRelationService {
	@Autowired
	private RoleGroupUserRelationRepository roleGroupUserRelationRepository;

	@Override
	public void updateByUserIdsAndRoleId(String userIds, String groupId) {
		Set<String> euids = roleGroupUserRelationRepository.findByGroupId(groupId).stream()
				.map(RoleGroupUserRelationEntity::getUserId).collect(Collectors.toSet());

		if (StringUtils.isNotBlank(userIds)) {
			Set<String> nuids = new HashSet<String>(Arrays.asList(userIds.split(",")));

			nuids.stream().filter(uid -> !euids.contains(uid)).forEach(userId -> {
				RoleGroupUserRelationEntity userGroupEntity = new RoleGroupUserRelationEntity();
				userGroupEntity.setUserId(userId);
				userGroupEntity.setGroupId(groupId);
				roleGroupUserRelationRepository.save(userGroupEntity);
			});

			euids.stream().filter(uid -> !nuids.contains(uid)).forEach(userId -> {
				roleGroupUserRelationRepository.removeByUserIdAndGroupId(userId, groupId);
			});
		} else {
			roleGroupUserRelationRepository.removeByGroupId(groupId);
		}

	}

	@Override
	public Set<RoleGroupUserRelationEntity> findByGroupId(String groupId) {
		return roleGroupUserRelationRepository.findByGroupId(groupId);
	}

	@Override
	public Set<RoleGroupUserRelationEntity> findByUserId(String userId) {
		return roleGroupUserRelationRepository.findByUserId(userId);
	}

	@Override
	public void batchSave(Set<String> userIds, String groupId) {
		List<RoleGroupUserRelationEntity> roleGroupUserList = new ArrayList<>();
		Set<String> euids = roleGroupUserRelationRepository.findByGroupId(groupId).stream().map(RoleGroupUserRelationEntity::getUserId).collect(Collectors.toSet());
		userIds.stream().filter(uid -> !euids.contains(uid)).forEach(userId -> {
			RoleGroupUserRelationEntity userGroupEntity = new RoleGroupUserRelationEntity();
			userGroupEntity.setUserId(userId);
			userGroupEntity.setGroupId(groupId);
			roleGroupUserList.add(userGroupEntity);
		});
		if(CollectionUtils.isNotEmpty(roleGroupUserList)) {
			roleGroupUserRelationRepository.saveAll(roleGroupUserList);
		}
	}
}
