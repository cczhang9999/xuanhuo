package com.yabo.system.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.persistence.criteria.Predicate;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.service.GroupService;
import com.yabo.system.entity.CustomAssigneeEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.CustomAssigneeService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "custom assignee API", tags = "审批用户组定制")
@RestController
@RequestMapping("/customAssignee")
public class CustomAssigneeController extends BaseController {

	@Autowired
	private CustomAssigneeService customAssigneeService;
	
	@Autowired
	private GroupService groupService;
	
	@ApiOperation(value = "流程审批用户组列表接口")
	@RequestMapping(value="/pageList",method=RequestMethod.GET)
	public Result getPageList(CustomAssigneeEntity customAssignee, @PageableDefault(
            sort = {"id"},
            size = 10,
            direction = Direction.ASC
    ) Pageable pageable) {
		Specification<CustomAssigneeEntity> spec = (root, query, criteriaBuilder)->{
			List<Predicate> predicates = new ArrayList<>();
			if(StringUtils.isNoneBlank(customAssignee.getProcessKey())) 
				predicates.add(criteriaBuilder.like(root.get("processKey").as(String.class), "%"+customAssignee.getProcessKey()+"%"));
			
			if(StringUtils.isNoneBlank(customAssignee.getName())) 
				predicates.add(criteriaBuilder.like(root.get("name").as(String.class), "%"+customAssignee.getName()+"%"));
			if(StringUtils.isNoneBlank(customAssignee.getGroupName())) 
				predicates.add(criteriaBuilder.like(root.get("groupName").as(String.class), "%"+customAssignee.getGroupName()+"%"));
			
			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		Page<CustomAssigneeEntity> page = customAssigneeService.findAll(spec, pageable);

		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value = "流程审批用户组列表接口")
	@RequestMapping(value="/list",method=RequestMethod.GET)
	public Result getList() {
		List<CustomAssigneeEntity> list = customAssigneeService.getAll();
		return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
	}
	@OperLog(operModul = "审批用户组-新增流程审批用户组",operType = "新增",operDesc = "新增流程审批用户组")
	@ApiOperation(value = "新增流程审批用户组")
	@RequestMapping(value="/add", method=RequestMethod.PUT)
	public Result addUser(CustomAssigneeEntity customAssignee) {
		Optional<UserEntity> user = getUser();
		//判断该会签在数据库中是否已存在
		CustomAssigneeEntity ecustomAssignee = customAssigneeService.findByProcessKeyAndName(customAssignee.getProcessKey(), customAssignee.getName());
		if(ecustomAssignee!=null)
			return ResultUtil.error(ResponseCodeEnum.CUSTOM_ASSIGNEE_EXISTS);
		customAssignee.setGroupName(groupService.findById(customAssignee.getGroupId()).getGroupName());
		customAssignee.setCreateTime(LocalDateTime.now());
		customAssignee.setCreateUser(user.get().getId());
		customAssigneeService.save(customAssignee);
		return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
	}
	@OperLog(operModul = "审批用户组-修改流程审批用户组",operType = "修改",operDesc = "修改流程审批用户组")
	@ApiOperation(value = "更新流程审批用户组接口")
	@RequestMapping(value="/update", method=RequestMethod.POST)
	public Result update(CustomAssigneeEntity customAssignee) {
		Optional<UserEntity> user = getUser();
		if(StringUtils.isBlank(customAssignee.getId()))
			return ResultUtil.error(ResponseCodeEnum.CUSTOM_ASSIGNEE_ID_CAN_NOT_EMPTY);
		CustomAssigneeEntity c = customAssigneeService.findById(customAssignee.getId());
		if(StringUtils.isNotBlank(customAssignee.getName())) c.setName(customAssignee.getName());
		if(StringUtils.isNotBlank(customAssignee.getProcessKey())) c.setProcessKey(customAssignee.getProcessKey());
		if(StringUtils.isNotBlank(customAssignee.getGroupId())) {
			c.setGroupId(customAssignee.getGroupId());
			c.setGroupName(groupService.findById(customAssignee.getGroupId()).getGroupName());
		}
		c.setUpdateTime(LocalDateTime.now());
		c.setUpdateUser(user.get().getId());
		customAssigneeService.update(c);
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}
	@OperLog(operModul = "审批用户组-删除流程审批用户组",operType = "删除",operDesc = "删除流程审批用户组")
	@ApiOperation(value = "删除流程审批用户组接口")
	@RequestMapping(value="/delete/{id}", method=RequestMethod.DELETE)
	public Result delete(@PathVariable(required = true) String id) {
		CustomAssigneeEntity customAssignee = customAssigneeService.findById(id);
		customAssigneeService.delete(customAssignee);
		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}
}
