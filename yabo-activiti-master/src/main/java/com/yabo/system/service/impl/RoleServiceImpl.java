package com.yabo.system.service.impl;

import java.util.*;
import java.util.stream.Collectors;

import com.yabo.constant.ResponseCodeEnum;
import com.yabo.exception.BusinessException;
import com.yabo.system.constant.RoleEnum;
import com.yabo.system.entity.*;
import com.yabo.system.service.RoleGroupRelationService;
import com.yabo.system.service.RoleProcessRelationService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.repository.RoleRepository;
import com.yabo.system.service.RoleService;
import com.yabo.system.service.UserRoleRelationService;
import org.springframework.util.ObjectUtils;


@Transactional(propagation=Propagation.REQUIRED,isolation=Isolation.DEFAULT,timeout=20)
@Service
public class RoleServiceImpl extends BaseServiceImpl<RoleEntity> implements RoleService {


	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private UserRoleRelationService userRoleRelationService;
	@Autowired
	private RoleProcessRelationService roleProcessRelationService;
	@Autowired
	private RoleGroupRelationService roleGroupRelationService;

	@Override
	public RoleEntity findByRoleName(String roleName) {
		return roleRepository.findByRoleName(roleName);
	}

	@Override
	public void update(RoleEntity roleEntity){
		roleRepository.save(roleEntity);
		if(StringUtils.isNotBlank(roleEntity.getIsDefault())&&roleEntity.getIsDefault().equals(RoleEnum.IS_DEFAULT.getCode())) {
			roleRepository.updateAllNotDefaultById(roleEntity.getId());
		}
	}

	@Override
	public void deleteById(String id) {
		roleRepository.deleteById(id);

		//删除角色与用户的关联关系
		userRoleRelationService.removeByRoleId(id);
		//删除用户流程关系
		roleProcessRelationService.deleteByRoleId(id);
		//删除用户组关系
		roleGroupRelationService.deleteByRoleId(id);
	}

	@Override
	public synchronized void   updateByUserIdsAndRoleId(String userIds, String roleId) {
    	Set<String> euids = userRoleRelationService.findByRoleId(roleId).stream().map(UserRoleRelationEntity::getUserId).collect(Collectors.toSet());

        if (StringUtils.isNotBlank(userIds)) {
        	Set<String> nuids = new HashSet<String>(Arrays.asList(userIds.split(",")));

        	nuids.stream().filter(uid->!euids.contains(uid))
            .forEach(userId -> {
                UserRoleRelationEntity UserRoleRelation = new UserRoleRelationEntity();
                UserRoleRelation.setUserId(userId);
                UserRoleRelation.setRoleId(roleId);
                userRoleRelationService.save(UserRoleRelation);
            });

        	euids.stream().filter(uid->!nuids.contains(uid))
			.forEach(userId->{
				userRoleRelationService.removeByUserIdAndRoleId(userId, roleId);
			});
        }else {
        	userRoleRelationService.removeByRoleId(roleId);
        }
	}

	@Override
	public Page<RoleEntity> findAllByPageable(String roleName,List<String> queryStr, Pageable pageable) {
		return roleRepository.findAllByPageable(roleName,queryStr,pageable);
	}

	@Override
	public int copyRole(String roleId,String roleName){

		if(StringUtils.isBlank(roleId)){
			throw new BusinessException(ResponseCodeEnum.ROLE_ID_IS_EMPTY);
		}
		if(StringUtils.isBlank(roleName)){
			throw new BusinessException(ResponseCodeEnum.ROLE_NAME_IS_EMPTY);
		}
		RoleEntity roleSave = findByRoleName(roleName);
		if(!ObjectUtils.isEmpty(roleSave)){
			throw new BusinessException(ResponseCodeEnum.ROLE_EXISTS);
		}
		RoleEntity role = findById(roleId);
		if(ObjectUtils.isEmpty(role)){
			throw new BusinessException(ResponseCodeEnum.ROLE_NOT_EXISTS);
		}
		//克隆角色
		roleSave = new RoleEntity();
		roleSave.setRoleName(roleName);
		roleSave.setIsDefault(RoleEnum.NOT_DEFAULT.getCode());
		//克隆菜单
		if(CollectionUtils.isNotEmpty(role.getPermissions())) {
			Set<PermissionEntity> permissions = role.getPermissions().parallelStream().map(permission->permission).collect(Collectors.toSet());
			roleSave.setPermissions(permissions);
		}
		//克隆按钮
		if(CollectionUtils.isNotEmpty(role.getButtons())) {
			Set<ButtonEntity> buttons=role.getButtons().parallelStream().map(button->button).collect(Collectors.toSet());
			roleSave.setButtons(buttons);
		}
		//保存克隆的角色
		roleSave = save(roleSave);
		// 克隆流程
		Set<RoleProcessRelationEntity> roleProcessRelations=roleProcessRelationService.getByRoleId(roleId);
		for (RoleProcessRelationEntity roleProcessRelation : roleProcessRelations) {
			RoleProcessRelationEntity entity = new RoleProcessRelationEntity();
			entity.setRoleId(roleSave.getId());
			entity.setProcessId(roleProcessRelation.getProcessId());
			roleProcessRelationService.save(entity);
		}
		//克隆用户
		Set<UserRoleRelationEntity> userRoleRelations=userRoleRelationService.findByRoleId(roleId);
		if(CollectionUtils.isNotEmpty(userRoleRelations)){
			for(UserRoleRelationEntity urr:userRoleRelations){
				UserRoleRelationEntity UserRoleRelation = new UserRoleRelationEntity();
				UserRoleRelation.setUserId(urr.getUserId());
				UserRoleRelation.setRoleId(roleSave.getId());
				userRoleRelationService.save(UserRoleRelation);
			}
		}
		//克隆用户组
		Set<RoleGroupRelationEntity> roleGroupRelations=roleGroupRelationService.findByRoleId(roleId);
		if(CollectionUtils.isNotEmpty(roleGroupRelations)){
			for(RoleGroupRelationEntity urr:roleGroupRelations){
				RoleGroupRelationEntity userGroupEntity = new RoleGroupRelationEntity();
				userGroupEntity.setGroupId(urr.getGroupId());
				userGroupEntity.setRoleId(roleSave.getId());
				roleGroupRelationService.save(userGroupEntity);
			}
		}
		return 1;
	}

	@Override
	public void batchSave(Set<String> userIds, String roleId) {
		Set<String> euids = userRoleRelationService.findByRoleId(roleId).stream().map(UserRoleRelationEntity::getUserId).collect(Collectors.toSet());
        List<UserRoleRelationEntity> userRoleRelationList = new ArrayList<>();
        userIds.stream().filter(uid->!euids.contains(uid))
                .forEach(userId -> {
                    UserRoleRelationEntity userRoleRelation = new UserRoleRelationEntity();
                    userRoleRelation.setUserId(userId);
                    userRoleRelation.setRoleId(roleId);
                    userRoleRelationList.add(userRoleRelation);
                });
        if(CollectionUtils.isNotEmpty(userRoleRelationList)) {
            userRoleRelationService.batchSave(userRoleRelationList);
        }
	}
}
