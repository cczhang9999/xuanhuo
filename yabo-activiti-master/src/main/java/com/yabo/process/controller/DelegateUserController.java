package com.yabo.process.controller;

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
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.entity.DelegateUserEntity;
import com.yabo.process.service.DelegateUserService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "delegate API", tags = "代理用户接口")
@RestController
@RequestMapping("/delegate")
public class DelegateUserController extends BaseController {
	
	@Autowired
	private DelegateUserService delegateUserService;
	
	@Autowired
	private UserService userService;
	@OperLog(operModul = "代理用户列表接口",operType = "代理用户列表接口",operDesc = "代理用户列表接口",operFlag=false)
	@ApiOperation(value = "代理用户列表接口")
    @RequestMapping(value = "/pageList", method = RequestMethod.GET)
    public Result getPageList(DelegateUserEntity delegate, 
    		@RequestParam(required = false)LocalDateTime startTime, 
            @RequestParam(required = false)LocalDateTime endTime,
    		@PageableDefault(sort = {"id"},
    		size = 10,
    		direction = Direction.ASC) Pageable pageable) {
		Specification<DelegateUserEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.isNoneBlank(delegate.getTaskUserName())) {
                predicates.add(criteriaBuilder.like(root.get("taskUserName").as(String.class), "%" + delegate.getTaskUserName() + "%"));
            }
            
            if (StringUtils.isNoneBlank(delegate.getDelegateUserName())) {
                predicates.add(criteriaBuilder.like(root.get("delegateUserName").as(String.class), "%" + delegate.getDelegateUserName() + "%"));
            }
            
            if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
            	predicates.add(criteriaBuilder.between(root.get("delegateLastTime").as(LocalDateTime.class), startTime, endTime));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Page<DelegateUserEntity> page = delegateUserService.findAll(spec, pageable);
        
        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}
	@OperLog(operModul = "代理用户管理-新增代理用户信息",operType = "新增",operDesc = "新增代理用户信息")
	@ApiOperation(value = "新增代理用户记录")
	@PutMapping("/add")
	public Result add(DelegateUserEntity delegate) {
		DelegateUserEntity existDelegate = delegateUserService.findByTaskUserIdAndDelegateUserId(delegate.getTaskUserId(), delegate.getDelegateUserId());
		if(existDelegate!=null)
			return ResultUtil.error(ResponseCodeEnum.DELEGATE_RECORD_EXISTS);
		Optional<UserEntity> taskUser = userService.findById(delegate.getTaskUserId());
		Optional<UserEntity> delegateUser = userService.findById(delegate.getDelegateUserId());
		if(!taskUser.isPresent() || !delegateUser.isPresent()) return ResultUtil.error(ResponseCodeEnum.CAN_NOT_GET_USER_INFO);
		delegate.setTaskUserName(taskUser.get().getName());
		delegate.setDelegateUserName(delegateUser.get().getName());
		delegate.setCreateUser(delegate.getTaskUserId());
		delegate.setCreateTime(LocalDateTime.now());
		delegateUserService.save(delegate);
		return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
	}
	@OperLog(operModul = "代理用户管理-修改委托代理信息",operType = "修改",operDesc = "修改委托代理信息")
	@ApiOperation(value = "更新委托代理记录")
	@PostMapping("/update")
	public Result update(DelegateUserEntity delegate) {
		if(StringUtils.isBlank(delegate.getId()))
			return ResultUtil.error(ResponseCodeEnum.DELEGATE_RECORD_ID_CAN_NOT_EMPTY);
		Optional<UserEntity> user = getUser();
		Optional<UserEntity> delegateUser = userService.findById(delegate.getDelegateUserId());
		if(!delegateUser.isPresent())  return ResultUtil.error(ResponseCodeEnum.CAN_NOT_GET_USER_INFO);
		
		DelegateUserEntity existDelegate = delegateUserService.findById(delegate.getId());
		
		if(StringUtils.isNotBlank(delegate.getDelegateUserId())) {
			existDelegate.setDelegateUserId(delegate.getDelegateUserId());
			existDelegate.setDelegateUserName(delegateUser.get().getName());
		}
		if(!ObjectUtils.isEmpty(delegate.getDelegateLastTime())) {
			existDelegate.setDelegateLastTime(delegate.getDelegateLastTime());
		}
		existDelegate.setUpdateUser(user.get().getId());
		existDelegate.setUpdateTime(LocalDateTime.now());
		delegateUserService.update(existDelegate);
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}
	@OperLog(operModul = "代理用户管理-删除委托代理信息",operType = "删除",operDesc = "删除委托代理信息")
	@ApiOperation(value = "删除委托代理记录")
	@DeleteMapping("/delete/{id}")
	public Result delete(@PathVariable(required = true) String id) {
		DelegateUserEntity delegate = delegateUserService.findById(id);
		delegateUserService.delete(delegate);
		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}
}
