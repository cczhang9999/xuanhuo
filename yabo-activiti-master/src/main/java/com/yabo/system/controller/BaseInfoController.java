package com.yabo.system.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.yabo.util.CollectionUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.BaseInfoService;
import com.yabo.system.entity.BaseInfoEntity;
import com.yabo.util.ResultUtil;
import com.yabo.util.TreeUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "base info API", tags = "基础信息管理接口")
@RestController
@RequestMapping("/baseInfo")
public class BaseInfoController extends BaseController{
	@Autowired
	private BaseInfoService baseInfoService;
	
	@ApiOperation(value = "基础信息接口")
	@RequestMapping(value="/list",method=RequestMethod.GET)
	public Result getList(BaseInfoEntity baseInfo) {
		ExampleMatcher matcher = ExampleMatcher.matching().withIgnorePaths("parentId","seq");//忽略字段，即不管是什么值都不加入查询条件
		Example<BaseInfoEntity> example=Example.of(baseInfo,matcher);
		List<BaseInfoEntity> baseInfos = baseInfoService.findAll(example);
		baseInfos = TreeUtil.listToTreeBaseInfo(baseInfos);
		return ResultUtil.success(baseInfos,ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value = "根据code获取基础信息接口")
	@RequestMapping(value="/code",method=RequestMethod.GET)
	public Result getcode(BaseInfoEntity baseInfo) {
		List<BaseInfoEntity> baseInfos = baseInfoService.findByCodeOrderBySeqAsc(baseInfo.getCode());
		baseInfos = TreeUtil.listToTreeBaseInfo(baseInfos);
		if(CollectionUtils.isEmpty(baseInfos)){
			return ResultUtil.success(ResponseCodeEnum.BASE_INFO_NOT_FOUND);
		}
		return ResultUtil.success(baseInfos.get(0).getChildren(),ResponseCodeEnum.SUCCESS);
	}

	@OperLog(operModul = "基础信息-新增基础信息",operType = "新增",operDesc = "新增基础信息")
	@ApiOperation(value = "新增基础信息接口")
	@RequestMapping(value="/add", method=RequestMethod.PUT)
	public Result addBaseInfo(BaseInfoEntity baseInfo) {
		Optional<UserEntity> user = getUser();
		baseInfo.setCreateTime(LocalDateTime.now());
		baseInfo.setCreateUser(user.get().getId());
		baseInfoService.save(baseInfo);
		return ResultUtil.success(baseInfo,ResponseCodeEnum.SAVE_SUCCESS);
	}
	@OperLog(operModul = "基础信息-修改基础信息",operType = "修改",operDesc = "修改基础信息")
	@ApiOperation(value = "更新基础信息接口")
	@RequestMapping(value="/update", method=RequestMethod.POST)
	public Result updateBaseInfo(BaseInfoEntity baseInfo) {
		Optional<UserEntity> user = getUser();
		if(StringUtils.isBlank(baseInfo.getId()))
			return ResultUtil.error(ResponseCodeEnum.CONFIG_ID_CAN_NOT_EMPTY);
		BaseInfoEntity c = baseInfoService.findById(baseInfo.getId());
		if(StringUtils.isNotBlank(baseInfo.getParentId())) c.setParentId(baseInfo.getParentId());
		if(StringUtils.isNotBlank(baseInfo.getBaseName())) c.setBaseName(baseInfo.getBaseName());
		if(StringUtils.isNotBlank(baseInfo.getCode())) c.setCode(baseInfo.getCode());
		if(StringUtils.isNotBlank(baseInfo.getRemark())) c.setRemark(baseInfo.getRemark());
		if(StringUtils.isNotBlank(baseInfo.getValue())) c.setValue(baseInfo.getValue());
		if(baseInfo.getSeq()!=0) c.setSeq(baseInfo.getSeq());
		c.setUpdateTime(LocalDateTime.now());
		c.setUpdateUser(user.get().getId());
		baseInfoService.update(c);
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}
	@OperLog(operModul = "基础信息-删除基础信息",operType = "删除",operDesc = "删除基础信息")
	@ApiOperation(value = "删除基础信息接口")
	@RequestMapping(value="/delete/{id}", method=RequestMethod.DELETE)
	public Result delete(@PathVariable(required = true) String id) {
		//先递归删除儿子
		List<BaseInfoEntity> baseInfos = baseInfoService.getAll();
		List<BaseInfoEntity> childMenu=new ArrayList<>();
		childMenu=TreeUtil.getParentNode(childMenu,baseInfos,id);
		for(BaseInfoEntity baseInfoEntity:childMenu) {
			baseInfoService.delete(baseInfoEntity);
		}
		//在删除自己
		BaseInfoEntity baseInfo = baseInfoService.findById(id);
		baseInfoService.delete(baseInfo);
		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}
	
}
