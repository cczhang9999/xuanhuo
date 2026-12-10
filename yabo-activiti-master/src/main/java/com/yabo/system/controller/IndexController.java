package com.yabo.system.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.yabo.system.constant.RoleEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.system.constant.ButtonStatusEnum;
import com.yabo.system.entity.ButtonEntity;
import com.yabo.system.entity.PermissionEntity;
import com.yabo.system.entity.RoleEntity;
import com.yabo.system.entity.RoleGroupRelationEntity;
import com.yabo.system.entity.RoleGroupUserRelationEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.entity.UserRoleRelationEntity;
import com.yabo.system.service.RoleGroupRelationService;
import com.yabo.system.service.RoleGroupUserRelationService;
import com.yabo.system.service.RoleService;
import com.yabo.system.service.UserRoleRelationService;
import com.yabo.util.ResultUtil;
import com.yabo.util.TreeUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@Api(value = "index", tags = "首页数据接口")
public class IndexController extends BaseController {
	
	
	@Autowired
	private UserRoleRelationService userRoleRelationService;
	
	@Autowired
	private RoleService roleService;
	
	@Autowired
	private RoleGroupUserRelationService roleGroupUserRelationService;
	
	@Autowired
	private RoleGroupRelationService roleGroupRelationService;
	
	/**
	 *首页数据接口
	 * @param 
	 * @return
	 */
	@OperLog(operModul = "获取首页数据接口",operType = "获取首页数据接口",operDesc = "获取首页数据接口",operFlag=false)
	@ApiOperation(value = "获取首页数据接口")
	@RequestMapping(value="/index",method = RequestMethod.GET)
	public Result index(){

		Map<String, Object> map = new HashMap<String, Object>();

		Result result = new Result();

		Optional<UserEntity> user=getUser();
		List<RoleEntity> allRole=roleService.getAll();

		Set<UserRoleRelationEntity> urs = userRoleRelationService.findByUserId(user.get().getId());

		Set<String> rids = allRole.parallelStream().map(RoleEntity::getId).collect(Collectors.toSet());
//		Set<RoleEntity> roles = urs.parallelStream().filter(ur->rids.contains(ur.getRoleId())).map(ur->roleService.findById(ur.getRoleId())).collect(Collectors.toSet());

		Set<String> urids = urs.parallelStream().map(ur->ur.getRoleId()).collect(Collectors.toSet());
		Set<RoleEntity> roles = allRole.parallelStream().filter(r->r.getIsDefault().equals(RoleEnum.IS_DEFAULT.getCode())||urids.contains(r.getId())).collect(Collectors.toSet());


		//获取人员是否在角色组中，如果在角色组中，也表示在这个角色中
		//用户所在的组
		Set<RoleGroupUserRelationEntity> ugs = roleGroupUserRelationService.findByUserId(user.get().getId());
		//组
		List<RoleGroupRelationEntity> allRoleGroupRelation  =roleGroupRelationService.getAll();

		List<RoleGroupRelationEntity> roleGroupRelations = ugs.stream().filter(ur->allRoleGroupRelation.stream().map(RoleGroupRelationEntity::getGroupId).collect(Collectors.toList()).contains(ur.getGroupId())).map(ur ->allRoleGroupRelation.stream().filter(ug->ur.getGroupId().equals(ug.getGroupId())).findAny().get()).collect(Collectors.toList());

		Set<RoleEntity> roleGropus = roleGroupRelations.parallelStream().filter(ur->rids.contains(ur.getRoleId())).map(ur->roleService.findById(ur.getRoleId())).collect(Collectors.toSet());

		roles.addAll(roleGropus);


		//根据角色获取角色权限，除去重复权限
		Set<String> permissionSet = new HashSet<String>();
		List<PermissionEntity> pms = new ArrayList<PermissionEntity>();

		roles.forEach(role->{
			Set<PermissionEntity> permissions = role.getPermissions();
			permissions.forEach(permission->{
				if(!permissionSet.contains(permission.getId())) {
					pms.add(permission);
				}
				permissionSet.add(permission.getId());
			});
		});

		//树形结构化菜单
		List<PermissionEntity> pmis = TreeUtil.listToTree(pms);

		Set<ButtonEntity> buttons = roles.parallelStream().flatMap(role->role.getButtons().stream()).filter(button->button.getStatus().equals(ButtonStatusEnum.ENABLE.getCode())).collect(Collectors.toSet());

		map.put("user", user);
		map.put("roles", roles);
		map.put("menus", pmis);
		map.put("buttons", buttons);
		result =  ResultUtil.success(map, ResponseCodeEnum.INDEX_SUCCESS);
		return result;
	}
	
	
}
