package com.yabo.process.controller;

import java.util.Date;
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
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.FormService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "form API", tags = "审批表单管理接口")
@RestController
@RequestMapping("/form")
public class FormController extends BaseController {
	@Autowired
	private FormService formService;
	
	@ApiOperation(value = "表单列表接口")
	@RequestMapping(value="/{modelKey}/list",method=RequestMethod.GET)
	public Result getPageList(@PathVariable(required = true) String modelKey) {
		List<FormEntity> froms = formService.findByModelKey(modelKey);
		return ResultUtil.success(froms, ResponseCodeEnum.SUCCESS);
	}

	/**
	 * 动态表单属性
	 * @param modelKey
	 * @param nodeId
	 * @return
	 */
	@ApiOperation(value = "查询节点对应表单信息")
	@RequestMapping(value="/{modelKey}/{nodeId}", method=RequestMethod.GET)
	public Result getSingleNodeConfiguration(@PathVariable(required = true) String modelKey, @PathVariable(required = true) String nodeId) {
		FormEntity form = formService.findByModelKeyAndNodeId(modelKey, nodeId);
		return ResultUtil.success(form==null?null:form.getConfiguration(), ResponseCodeEnum.GET_SUCCESS);
	}
	@OperLog(operModul = "表单管理-新增表单信息",operType = "新增",operDesc = "新增表单信息")
	@ApiOperation(value = "新增表单接口")
	@RequestMapping(value="/add", method=RequestMethod.PUT)
	public Result addUser(FormEntity form) {
		Optional<UserEntity> user = getUser();
		FormEntity eform = formService.findByModelKeyAndNodeId(form.getModelKey(), form.getNodeId());
		if(eform == null) {
			form.setCreateUser(user.get().getId());
			form.setCreateTime(new Date());
			formService.save(form);
		}else {
			if(StringUtils.isNotBlank(form.getConfiguration())) eform.setConfiguration(form.getConfiguration());
			eform.setUpdateTime(new Date());
			eform.setUpdateUser(user.get().getId());
			formService.update(eform);
		}
		
		return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
	}
}
