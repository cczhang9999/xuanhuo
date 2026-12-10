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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.CommunicationToolsApplyRecordEntity;
import com.yabo.process.service.CommunicationToolsApplyRecordService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "communication API", tags = "通讯工具申请明细接口")
@RestController
@RequestMapping("/communication")
public class CommunicationToolsApplyRecordController extends BaseController {
	
	@Autowired
	private CommunicationToolsApplyRecordService communicationToolsApplyRecordService;
	
	@Autowired
	private UserService userService;
	
	@ApiOperation(value = "端口映射列表接口")
	@RequestMapping(value="/pageList",method=RequestMethod.GET)
	public Result getPageList(CommunicationToolsApplyRecordEntity communicationToolsApplyRecord,@RequestParam(required = false)LocalDateTime startTime, @RequestParam(required = false)LocalDateTime endTime, @PageableDefault(
            sort = {"applyTime"},
            size = 10,
            direction = Direction.DESC
    ) Pageable pageable) {
		Specification<CommunicationToolsApplyRecordEntity> spec = (root, query, criteriaBuilder)->{
			List<Predicate> predicates = new ArrayList<>();
			if(StringUtils.isNoneBlank(communicationToolsApplyRecord.getCommunicationTool())) 
				predicates.add(criteriaBuilder.like(root.get("communicationTool").as(String.class), "%"+communicationToolsApplyRecord.getCommunicationTool()+"%"));
			if(StringUtils.isNoneBlank(communicationToolsApplyRecord.getCommunicationPlateform())) 
				predicates.add(criteriaBuilder.like(root.get("communicationPlateform").as(String.class), "%"+communicationToolsApplyRecord.getCommunicationPlateform()+"%"));
			if(StringUtils.isNoneBlank(communicationToolsApplyRecord.getApplyUserName())) 
				predicates.add(criteriaBuilder.like(root.get("applyUserName").as(String.class), "%"+communicationToolsApplyRecord.getApplyUserName()+"%"));
			if(StringUtils.isNoneBlank(communicationToolsApplyRecord.getProcessInstanceId())) 
				predicates.add(criteriaBuilder.like(root.get("processInstanceId").as(String.class), "%"+communicationToolsApplyRecord.getProcessInstanceId()+"%"));
			if(StringUtils.isNotBlank(communicationToolsApplyRecord.getStatus()))
				predicates.add(criteriaBuilder.equal(root.get("status"), communicationToolsApplyRecord.getStatus()));
			if(startTime!=null && endTime!=null)
				predicates.add(criteriaBuilder.between(root.get("applyTime"), startTime, endTime));
			
			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		Page<CommunicationToolsApplyRecordEntity> page = communicationToolsApplyRecordService.findAll(spec, pageable);
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value = "新增通讯工具开通记录")
    @RequestMapping(value = "/add", method = RequestMethod.PUT)
    public Result addUser(CommunicationToolsApplyRecordEntity communicationToolsApplyRecord) {
		Optional<UserEntity> user = userService.findById(communicationToolsApplyRecord.getApplyUserId());
		if(!user.isPresent()) return ResultUtil.error(ResponseCodeEnum.CAN_NOT_GET_USER_INFO);
		communicationToolsApplyRecord.setApplyUserName(user.get().getName());
		communicationToolsApplyRecordService.save(communicationToolsApplyRecord);
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    @ApiOperation(value = "更新通讯工具开通记录")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Result update(CommunicationToolsApplyRecordEntity communicationToolsApplyRecord) {
        if (StringUtils.isBlank(communicationToolsApplyRecord.getId()))
            return ResultUtil.error(ResponseCodeEnum.COMMUNICATION_TOOL_RECORD_ID_CAN_NOT_EMPTY);
        CommunicationToolsApplyRecordEntity ctar = communicationToolsApplyRecordService.findById(communicationToolsApplyRecord.getId());
        if (StringUtils.isNotBlank(communicationToolsApplyRecord.getProcessInstanceId())) ctar.setProcessInstanceId(communicationToolsApplyRecord.getProcessInstanceId());
        if (StringUtils.isNotBlank(communicationToolsApplyRecord.getCommunicationTool())) ctar.setCommunicationTool(communicationToolsApplyRecord.getCommunicationTool());
        if (StringUtils.isNotBlank(communicationToolsApplyRecord.getCommunicationPlateform())) ctar.setCommunicationPlateform(communicationToolsApplyRecord.getCommunicationPlateform());
        if (StringUtils.isNotBlank(communicationToolsApplyRecord.getStatus())) ctar.setStatus(communicationToolsApplyRecord.getStatus());
        if (StringUtils.isNotBlank(communicationToolsApplyRecord.getRemark())) ctar.setRemark(communicationToolsApplyRecord.getRemark());
        communicationToolsApplyRecordService.update(ctar);
        return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
    }

    @ApiOperation(value = "删除通讯工具开通记录")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(required = true) String id) {
    	CommunicationToolsApplyRecordEntity communicationToolsApplyRecord = communicationToolsApplyRecordService.findById(id);
    	communicationToolsApplyRecordService.delete(communicationToolsApplyRecord);
        return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
    }
}
