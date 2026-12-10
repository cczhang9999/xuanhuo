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
import com.yabo.system.constant.ButtonStatusEnum;
import com.yabo.system.entity.ButtonEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.ButtonService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "button API", tags = "按钮管理接口")
@RestController
@RequestMapping("/button")
public class ButtonController extends BaseController {
	@Autowired
	private ButtonService buttonService;
	
	@ApiOperation(value = "按钮列表接口")
	@RequestMapping(value="/pageList",method=RequestMethod.GET)
	public Result getPageList(ButtonEntity button, @PageableDefault(
            sort = {"id"},
            size = 10,
            direction = Direction.ASC
    ) Pageable pageable) {
		Specification<ButtonEntity> spec = (root, query, criteriaBuilder)->{
			List<Predicate> predicates = new ArrayList<>();
			if(StringUtils.isNoneBlank(button.getCode())) 
				predicates.add(criteriaBuilder.like(root.get("code").as(String.class), "%"+button.getCode()+"%"));
			
			if(StringUtils.isNoneBlank(button.getName())) 
				predicates.add(criteriaBuilder.like(root.get("name").as(String.class), "%"+button.getName()+"%"));
			
			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		Page<ButtonEntity> page = buttonService.findAll(spec, pageable);
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value = "按钮列表接口")
	@RequestMapping(value="/list",method=RequestMethod.GET)
	public Result getList() {
		List<ButtonEntity> list = buttonService.getAll();
		return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
	}
	@OperLog(operModul = "按钮管理-新增按钮信息",operType = "新增",operDesc = "新增按钮信息")
	@ApiOperation(value = "新增按钮接口")
	@RequestMapping(value="/add", method=RequestMethod.PUT)
	public Result addUser(ButtonEntity button) {
		Optional<UserEntity> user = getUser();
		//判断该菜单路径在数据库中是否已存在
		ButtonEntity ebutton = buttonService.findByCode(button.getCode());
		if(ebutton!=null)
			return ResultUtil.error(ResponseCodeEnum.BUTTON_EXISTS);
		button.setCreateTime(LocalDateTime.now());
		button.setCreateUser(user.get().getId());
		button.setStatus(ButtonStatusEnum.ENABLE.getCode());
		buttonService.save(button);
		return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
	}
	@OperLog(operModul = "按钮管理-修改按钮信息",operType = "修改",operDesc = "修改按钮信息")
	@ApiOperation(value = "更新按钮接口")
	@RequestMapping(value="/update", method=RequestMethod.POST)
	public Result update(ButtonEntity button) {
		Optional<UserEntity> user = getUser();
		if(StringUtils.isBlank(button.getId()))
			return ResultUtil.error(ResponseCodeEnum.BUTTON_ID_CAN_NOT_EMPTY);
		ButtonEntity b = buttonService.findById(button.getId());
		if(StringUtils.isNotBlank(button.getName())) b.setName(button.getName());
		if(StringUtils.isNotBlank(button.getCode())) b.setCode(button.getCode());
		if(StringUtils.isNotBlank(button.getUrl())) b.setUrl(button.getUrl());
		if(StringUtils.isNotBlank(button.getStatus())) b.setStatus(button.getStatus());
		b.setUpdateTime(LocalDateTime.now());
		b.setUpdateUser(user.get().getId());
		buttonService.update(b);
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}
	@OperLog(operModul = "按钮管理-删除按钮信息",operType = "删除",operDesc = "删除按钮信息")
	@ApiOperation(value = "删除按钮接口")
	@RequestMapping(value="/delete/{id}", method=RequestMethod.DELETE)
	public Result delete(@PathVariable(required = true) String id) {
		ButtonEntity button = buttonService.findById(id);
		buttonService.delete(button);
		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}
}
