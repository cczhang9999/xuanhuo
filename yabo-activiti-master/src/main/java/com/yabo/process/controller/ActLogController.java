package com.yabo.process.controller;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "act log API", tags = "审批日志管理接口")
@RestController
@RequestMapping("/actLog")
public class ActLogController extends BaseController {
	@Autowired
	private ActLogService actLogService;
	
	@ApiOperation(value = "审批日志修改")
	@PostMapping("/modify/{processInstanceId}/{taskDefinitionKey}")
	public Result modifyActLog(@PathVariable String processInstanceId, @PathVariable String taskDefinitionKey, @RequestParam String detail) {
		Optional<UserEntity> user = getUser();
		ActLogEntity actLog = actLogService.findByProcessInstanceIdAndTaskDefinitionKey(processInstanceId, taskDefinitionKey);
		actLog.setDetail(detail);
		actLog.setUpdateUser(user.get().getId());
		actLog.setUpdateTime(LocalDateTime.now());
		actLogService.save(actLog);
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}
}
