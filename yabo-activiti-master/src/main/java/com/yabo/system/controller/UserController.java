package com.yabo.system.controller;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.yabo.util.ApplicationContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSON;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.system.entity.UserConfigEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserConfigService;
import com.yabo.system.service.UserService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Slf4j
@Api(value = "user API", tags = "用户管理接口")
@RestController
@RequestMapping("/user")
public class UserController extends BaseController {
	@Autowired
	protected UserConfigService userConfigService;
	
	@ApiOperation(value = "用户列表接口")
	@RequestMapping(value="/list",method=RequestMethod.GET)
	public Result getList() {
		List<UserEntity> list = userService.getAll();
		if(list.size()>0) {
			list.sort(Comparator.comparing(UserEntity::getName));
		}
		return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value = "获取用户接口")
	@RequestMapping(value="/get/{id}", method=RequestMethod.GET)
	public Result getUser(@PathVariable(required = true) String id) {
		Optional<UserEntity> user = userService.findById(id);
		if(!user.isPresent())
			return ResultUtil.error(ResponseCodeEnum.CAN_NOT_GET_USER_INFO);
		return ResultUtil.success(user,ResponseCodeEnum.GET_SUCCESS);
	}
	
	@ApiOperation(value = "搜索用户列表接口")
	@RequestMapping(value="/search",method=RequestMethod.GET)
	public Result getList(String search) {
		List<UserEntity> list = userService.searchUser(search);
		if(list.size()>0) {
			list.sort(Comparator.comparing(UserEntity::getName));
		}
		return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
	}
	@OperLog(operModul = "用户管理-修改用户信息",operType = "修改",operDesc = "修改用户信息")
	@ApiOperation(value = "更新用户接口")
	@RequestMapping(value="/update",method=RequestMethod.POST)
	public Result update(UserEntity user) {
		if (StringUtils.isBlank(user.getId()))
            return ResultUtil.error(ResponseCodeEnum.USER_ID_CAN_NOT_EMPTY);
		Optional<UserEntity> u = userService.findById(user.getId());
		if(!u.isPresent())
			return ResultUtil.error(ResponseCodeEnum.CAN_NOT_GET_USER_INFO);
		if(StringUtils.isNotBlank(user.getName())) u.get().setName(user.getName());
		if(StringUtils.isNotBlank(user.getTel())) u.get().setTel(user.getTel());
		if(StringUtils.isNotBlank(user.getDepartment())) u.get().setDepartment(user.getDepartment());
		if(StringUtils.isNotBlank(user.getNo())) u.get().setNo(user.getNo());
		
		String result = userService.update(u.get());
		
		@SuppressWarnings("unchecked")
		Map<String, Object> mapResult = (Map<String, Object>) JSON.parse(result);
		if((int)mapResult.get("code")==0) {
			return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
		}
		return ResultUtil.success(ResponseCodeEnum.ERROR);
		
	}

	/**
	 * 流程列表访问历史信息
	 * @param id
	 * @return
	 */
	@ApiOperation(value = "获取用户配置接口")
	@RequestMapping(value="/getConfig/{id}", method=RequestMethod.GET)
	public Result getConfig(@PathVariable(required = true) String id) {
		UserConfigEntity userConfig = userConfigService.findByUserId(id);
		if(ObjectUtils.isEmpty(userConfig)) {
			UserConfigEntity config = new UserConfigEntity();
			config.setUserId(id);
			return ResultUtil.success(config,ResponseCodeEnum.GET_SUCCESS);
		}
			
		return ResultUtil.success(userConfig,ResponseCodeEnum.GET_SUCCESS);
	}
	@ApiOperation(value = "更新用户配置接口")
	@RequestMapping(value="/updateConfig",method=RequestMethod.POST)
	public Result updateConfig(@RequestParam(required = false) String userId, @RequestParam(required = false) String configParam) {
		UserConfigEntity u = userConfigService.findByUserId(userId);
		if(ObjectUtils.isEmpty(u)) {
			UserConfigEntity config = new UserConfigEntity();
			config.setUserId(userId);
			config.setConfigParam(configParam);
			userConfigService.save(config);
		}else {
			u.setConfigParam(configParam);
			userConfigService.update(u);	
		}
		return ResultUtil.success(ResponseCodeEnum.SUCCESS);
		
	}


	@ApiOperation(value = "用户列表同步")
	@RequestMapping(value="/sync",method=RequestMethod.GET)
	public Result sync() {
		StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
		if (redisTemplate.opsForValue().get("users") != null) {
			log.info("------开始清除redis users------");
			redisTemplate.delete("users");
		}
		log.info("----已清除redis user----");
		List<UserEntity> list = userService.getAll();
		return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
	}
}