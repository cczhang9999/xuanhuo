package com.yabo.system.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;


import javax.persistence.criteria.Predicate;

import cn.hutool.core.util.ObjectUtil;

import org.activiti.bpmn.model.FlowElement;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.system.entity.CounterSignEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.CounterSignService;
import com.yabo.util.ModelUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import com.yabo.process.entity.GroupEntity;
import com.yabo.process.service.GroupService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "counter sign API", tags = "会签接口")
@RestController
@RequestMapping("/counterSign")
public class CounterSignController extends BaseController {
	
	@Autowired
	private CounterSignService counterSignService;
	
	@Autowired
	private GroupService groupService;
	
	@ApiOperation(value = "会签列表接口")
	@RequestMapping(value="/pageList",method=RequestMethod.GET)
	public Result getPageList(CounterSignEntity counterSign, @PageableDefault(
            sort = {"name"},
            size = 10,
            direction = Direction.ASC
    ) Pageable pageable) {
		Specification<CounterSignEntity> spec = (root, query, criteriaBuilder)->{
			List<Predicate> predicates = new ArrayList<>();
			if(StringUtils.isNoneBlank(counterSign.getCode())) 
				predicates.add(criteriaBuilder.like(root.get("code").as(String.class), "%"+counterSign.getCode()+"%"));
			
			if(StringUtils.isNoneBlank(counterSign.getName())) 
				predicates.add(criteriaBuilder.like(root.get("name").as(String.class), "%"+counterSign.getName()+"%"));
			
			if(StringUtils.isNoneBlank(counterSign.getModelKey())) 
				predicates.add(criteriaBuilder.equal(root.get("modelKey").as(String.class), counterSign.getModelKey()));
			
			if(StringUtils.isNoneBlank(counterSign.getLabel())) 
				predicates.add(criteriaBuilder.like(root.get("label").as(String.class), "%"+counterSign.getLabel()+"%"));
			
			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		//查询会签表
		Page<CounterSignEntity> page = counterSignService.findAll(spec, pageable);
		if(ObjectUtil.isNotNull(page) && ObjectUtil.isNotNull(page.getContent())){
			page.getContent().stream().forEach(obj->{
				if(StringUtils.isNoneBlank(obj.getGroupLine())) {
					String[] groupIds = StringUtils.split(obj.getGroupLine(),",");
					List<String> strings = Arrays.asList(groupIds);
					List<String> groups = new ArrayList<>();
					for (String groupId : strings) {
						GroupEntity groupEntity = groupService.findById(groupId);
						if(ObjectUtil.isNotNull(groupEntity)){
							groups.add(groupEntity.getGroupName());
						}
					}
//					List<String> groups = Arrays.asList(groupIds).stream().map(groupId->groupService.findById(groupId)).map(GroupEntity::getGroupName).collect(Collectors.toList());
					obj.setGroups(groups);
				}
				//设置节点信息
				FlowElement node = ModelUtil.getNodeInfo(obj.getModelKey(), obj.getNodeId());
				if(node!=null) obj.setNodeName(node.getName());
			});
		}
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value = "会签列表接口")
	@RequestMapping(value="/list",method=RequestMethod.GET)
	public Result getList() {
		List<CounterSignEntity> list = counterSignService.getAll();
		return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
	}
	@OperLog(operModul = "会签管理-新增会签信息",operType = "新增",operDesc = "新增会签信息")
	@ApiOperation(value = "新增会签")
	@RequestMapping(value="/add", method=RequestMethod.PUT)
	public Result addUser(CounterSignEntity counterSign) {
		Optional<UserEntity> user = getUser();
		//判断该会签在数据库中是否已存在
		CounterSignEntity ecounterSign = counterSignService.findByCode(counterSign.getCode());
		if(ecounterSign!=null)
			return ResultUtil.error(ResponseCodeEnum.COUNTER_SIGN_EXISTS);
		counterSign.setCreateTime(LocalDateTime.now());
		counterSign.setCreateUser(user.get().getId());
		counterSignService.save(counterSign);
		return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
	}
	@OperLog(operModul = "会签管理-修改会签信息",operType = "修改",operDesc = "修改会签信息")
	@ApiOperation(value = "更新会签接口")
	@RequestMapping(value="/update", method=RequestMethod.POST)
	public Result update(CounterSignEntity counterSign) {
		Optional<UserEntity> user = getUser();
		if(StringUtils.isBlank(counterSign.getId()))
			return ResultUtil.error(ResponseCodeEnum.COUNTER_SIGN_ID_CAN_NOT_EMPTY);
		CounterSignEntity c = counterSignService.findById(counterSign.getId());
		if(StringUtils.isNotBlank(counterSign.getName())) c.setName(counterSign.getName());
		if(StringUtils.isNotBlank(counterSign.getCode())) c.setCode(counterSign.getCode());
		if(StringUtils.isNotBlank(counterSign.getModelKey())) c.setModelKey(counterSign.getModelKey());
		if(StringUtils.isNotBlank(counterSign.getNodeId())) c.setNodeId(counterSign.getNodeId());
		c.setLabel(counterSign.getLabel());
		c.setUpdateTime(LocalDateTime.now());
		c.setUpdateUser(user.get().getId());
		counterSignService.update(c);
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}
	@OperLog(operModul = "会签管理-删除会签信息",operType = "删除",operDesc = "删除会签信息")
	@ApiOperation(value = "删除会签接口")
	@RequestMapping(value="/delete/{id}", method=RequestMethod.DELETE)
	public Result delete(@PathVariable(required = true) String id) {
		CounterSignEntity counterSign = counterSignService.findById(id);
		counterSignService.delete(counterSign);
		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}
	
	/**
	 * 分配会签用户组
	 */
	@OperLog(operModul = "会签管理-给会签分配组",operType = "分配",operDesc = "给会签分配组")
	@ApiOperation(value = "给会签分配组")
	@RequestMapping(value="/allocateGroup/{cid}", method=RequestMethod.POST)
	public Result allocatePermission(@PathVariable(required = true) String cid, @RequestParam(name = "groupIds", required = false) String groupIds) {
		Optional<UserEntity> user = getUser();
		CounterSignEntity counterSign = counterSignService.findById(cid);
		counterSign.setGroupLine(groupIds);
		counterSign.setUpdateTime(LocalDateTime.now());
		counterSign.setUpdateUser(user.get().getId());
		counterSignService.save(counterSign);
		return ResultUtil.success(ResponseCodeEnum.ALLOCATE_GROUP_SUCCESS);
	}
}
