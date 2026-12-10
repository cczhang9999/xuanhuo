package com.yabo.system.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.system.entity.PermissionEntity;
import com.yabo.system.service.PermissionService;
import com.yabo.util.ResultUtil;
import com.yabo.util.TreeUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "permission API", tags = "权限管理接口")
@RestController
@RequestMapping("/permission")
public class PermissionController extends BaseController {
	@Autowired
	private PermissionService permissionService;
	
//	@ApiOperation(value = "菜单列表接口")
//	@RequestMapping(value="/list",method=RequestMethod.GET)
//	public Page<PermissionEntity> getList(PermissionEntity user, @PageableDefault(
//            sort = {"id"},
//            size = 10,
//            direction = Direction.ASC
//    ) Pageable pageable) {
//		ExampleMatcher matcher = ExampleMatcher.matching().withIgnorePaths("seq");//忽略字段，即不管是什么值都不加入查询条件
//		user.setParentId(0);//顶级节点
//		Example<PermissionEntity> example=Example.of(user,matcher);
//		Page<PermissionEntity> page = permissionService.findAll(example, pageable);
//		List<PermissionEntity> permissions = permissionService.getAll();
//		return page;
//	}
	@ApiOperation(value = "菜单列表接口")
	@RequestMapping(value="/list",method=RequestMethod.GET)
	public Result getList(PermissionEntity user) {
		ExampleMatcher matcher = ExampleMatcher.matching().withIgnorePaths("parentId","seq");//忽略字段，即不管是什么值都不加入查询条件
		Example<PermissionEntity> example=Example.of(user,matcher);
		List<PermissionEntity> permissions = permissionService.findAll(example);
		permissions = TreeUtil.listToTree(permissions);
		return ResultUtil.success(permissions,ResponseCodeEnum.SUCCESS);
	}
	@OperLog(operModul = "菜单管理-新增菜单信息",operType = "新增",operDesc = "新增菜单信息")
	@ApiOperation(value = "新增菜单接口")
	@RequestMapping(value="/add", method=RequestMethod.PUT)
	public Result addUser(PermissionEntity permission) {
		//判断该菜单路径在数据库中是否已存在
		PermissionEntity epermission = permissionService.findByUrl(permission.getUrl());
		if(epermission!=null)
			return ResultUtil.error(ResponseCodeEnum.MENU_EXISTS);
		permissionService.save(permission);
		return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
	}
	@OperLog(operModul = "菜单管理-修改菜单信息",operType = "修改",operDesc = "修改菜单信息")
	@ApiOperation(value = "更新菜单接口")
	@RequestMapping(value="/update", method=RequestMethod.POST)
	public Result update(PermissionEntity permission) {
		if(StringUtils.isBlank(permission.getId()))
			return ResultUtil.error(ResponseCodeEnum.MENU_ID_CAN_NOT_EMPTY);
		PermissionEntity p = permissionService.findById(permission.getId());
		if(StringUtils.isNotBlank(permission.getName())) p.setName(permission.getName());
		if(StringUtils.isNotBlank(permission.getParentId())) p.setParentId(permission.getParentId());
		if(StringUtils.isNotBlank(permission.getUrl())) p.setUrl(permission.getUrl());
		p.setIcon(permission.getIcon());
		if(permission.getSeq()!=0) p.setSeq(permission.getSeq());
		permissionService.update(p);
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}
	@OperLog(operModul = "菜单管理-删除菜单信息",operType = "删除",operDesc = "删除菜单信息")
	@ApiOperation(value = "删除菜单接口")
	@RequestMapping(value="/delete/{id}", method=RequestMethod.DELETE)
	public Result delete(@PathVariable(required = true) String id) {
		PermissionEntity permission = permissionService.findById(id);
		permissionService.delete(permission);
		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}
}
