package com.yabo.system.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.system.entity.ProcessMutexConfigureEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.ProcessMutexConfigureService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "processMutexConfigure API", tags = "应用互斥接口")
@RestController
@RequestMapping("/processMutexConfigure")
public class ProcessMutexConfigureController extends BaseController {
	@Autowired
	private ProcessMutexConfigureService processMutexConfigureService;

	@ApiOperation(value = "根据模型key获取应用互斥信息")
	@RequestMapping(value = "/modelKey", method = RequestMethod.GET)
	public Result getcode(ProcessMutexConfigureEntity processMutexConfigure) {
		List<ProcessMutexConfigureEntity> ProcessMutexConfigureInfos = processMutexConfigureService
				.findByModelKey(processMutexConfigure.getModelKey());
		return ResultUtil.success(ProcessMutexConfigureInfos, ResponseCodeEnum.SUCCESS);
	}

	@OperLog(operModul = "应用互斥-新增应用信息", operType = "新增", operDesc = "新增应用信息")
	@ApiOperation(value = "新增应用信息接口")
	@RequestMapping(value = "/add", method = RequestMethod.PUT)
	public Result addBaseInfo(ProcessMutexConfigureEntity processMutexConfigure) {
		Optional<UserEntity> user = getUser();
		processMutexConfigure.setCreateTime(LocalDateTime.now());
		processMutexConfigure.setCreateUser(user.get().getId());
		processMutexConfigureService.save(processMutexConfigure);
		return ResultUtil.success(processMutexConfigure, ResponseCodeEnum.SAVE_SUCCESS);
	}

	@OperLog(operModul = "应用互斥-修改应用信息", operType = "修改", operDesc = "修改应用信息")
	@ApiOperation(value = "修改应用信息接口")
	@RequestMapping(value = "/update", method = RequestMethod.POST)
	public Result updateBaseInfo(ProcessMutexConfigureEntity processMutexConfigure) {
		Optional<UserEntity> user = getUser();
		if (StringUtils.isBlank(processMutexConfigure.getId()))
			return ResultUtil.error(ResponseCodeEnum.CONFIG_ID_CAN_NOT_EMPTY);
		ProcessMutexConfigureEntity c = processMutexConfigureService.findById(processMutexConfigure.getId());
		if (StringUtils.isNotBlank(processMutexConfigure.getModelName()))
			c.setModelName(processMutexConfigure.getModelName());
		if (StringUtils.isNotBlank(processMutexConfigure.getModelKey()))
			c.setModelKey(processMutexConfigure.getModelKey());
		if (StringUtils.isNotBlank(processMutexConfigure.getAppNameEach()))
			c.setAppNameEach(processMutexConfigure.getAppNameEach());
		if (StringUtils.isNotBlank(processMutexConfigure.getAppNameOther()))
			c.setAppNameOther(processMutexConfigure.getAppNameOther());
		c.setCreateTime(LocalDateTime.now());
		c.setCreateUser(user.get().getId());
		processMutexConfigureService.update(c);
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}

	@OperLog(operModul = "应用互斥-删除应用信息", operType = "删除", operDesc = "删除应用信息")
	@ApiOperation(value = "删除应用信息接口")
	@RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
	public Result delete(@PathVariable(required = true) String id) {
		ProcessMutexConfigureEntity processMutexConfigure = processMutexConfigureService.findById(id);
		processMutexConfigureService.delete(processMutexConfigure);
		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}
}
