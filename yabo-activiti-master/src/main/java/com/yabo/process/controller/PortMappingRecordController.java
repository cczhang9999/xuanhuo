package com.yabo.process.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.Predicate;

import lombok.extern.slf4j.Slf4j;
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
import com.yabo.process.entity.PortMappingRecordEntity;
import com.yabo.process.service.PortMappingRecordService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "port mapping API", tags = "端口映射明细接口")
@Slf4j
@RestController
@RequestMapping("/portMapping")
public class PortMappingRecordController extends BaseController {
	
	@Autowired
	private PortMappingRecordService portMappingRecordService;
	
	@ApiOperation(value = "端口映射列表接口")
	@RequestMapping(value="/pageList",method=RequestMethod.GET)
	public Result getPageList(PortMappingRecordEntity portMapping,@RequestParam(required = false)LocalDateTime startTime, @RequestParam(required = false)LocalDateTime endTime, @PageableDefault(
            sort = {"applyTime"},
            size = 10,
            direction = Direction.DESC
    ) Pageable pageable) {
		Specification<PortMappingRecordEntity> spec = (root, query, criteriaBuilder)->{
			List<Predicate> predicates = new ArrayList<>();
			if(StringUtils.isNoneBlank(portMapping.getOriginIp())) 
				predicates.add(criteriaBuilder.like(root.get("originIp").as(String.class), "%"+portMapping.getOriginIp()+"%"));
			if(StringUtils.isNoneBlank(portMapping.getOuterIp())) 
				predicates.add(criteriaBuilder.like(root.get("outerIp").as(String.class), "%"+portMapping.getOuterIp()+"%"));
			if(StringUtils.isNoneBlank(portMapping.getApplyUserName())) 
				predicates.add(criteriaBuilder.like(root.get("applyUserName").as(String.class), "%"+portMapping.getApplyUserName()+"%"));
			if(StringUtils.isNoneBlank(portMapping.getOperateUserName())) 
				predicates.add(criteriaBuilder.like(root.get("serverOuterIp").as(String.class), "%"+portMapping.getOperateUserName()+"%"));
			if(StringUtils.isNoneBlank(portMapping.getProcessInstanceId())) 
				predicates.add(criteriaBuilder.like(root.get("processInstanceId").as(String.class), "%"+portMapping.getProcessInstanceId()+"%"));
			if(startTime!=null && endTime!=null)
				predicates.add(criteriaBuilder.between(root.get("applyTime"), startTime, endTime));
			
			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		Page<PortMappingRecordEntity> page = portMappingRecordService.findAll(spec, pageable);
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value = "新增端口映射记录")
    @RequestMapping(value = "/add", method = RequestMethod.PUT)
    public Result addUser(PortMappingRecordEntity portMapping) {
        //判断映射在数据库中是否存在
		PortMappingRecordEntity eportMapping = portMappingRecordService.findByOriginIpAndOuterIp(portMapping.getOriginIp(), portMapping.getOuterIp());
        if (eportMapping != null)
            return ResultUtil.error(ResponseCodeEnum.PORT_MAPPING_RECORD_EXISTS);
        portMappingRecordService.save(portMapping);
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    @ApiOperation(value = "更新端口映射记录")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Result update(PortMappingRecordEntity portMapping) {
        if (StringUtils.isBlank(portMapping.getId()))
            return ResultUtil.error(ResponseCodeEnum.PORT_MAPPING_ID_CAN_NOT_EMPTY);
        PortMappingRecordEntity pm = portMappingRecordService.findById(portMapping.getId());
        if (StringUtils.isNotBlank(portMapping.getProcessInstanceId())) pm.setProcessInstanceId(portMapping.getProcessInstanceId());
        if (StringUtils.isNotBlank(portMapping.getOriginIp())) pm.setOriginIp(portMapping.getOriginIp());
        if (StringUtils.isNotBlank(portMapping.getOriginPort())) pm.setOriginPort(portMapping.getOriginPort());
        if (StringUtils.isNotBlank(portMapping.getOuterIp())) pm.setOuterIp(portMapping.getOuterIp());
        if (StringUtils.isNotBlank(portMapping.getOuterPort())) pm.setOuterPort(portMapping.getOuterPort());
        if (StringUtils.isNotBlank(portMapping.getStatus())) pm.setStatus(portMapping.getStatus());
        if (StringUtils.isNotBlank(portMapping.getRemark())) pm.setRemark(portMapping.getRemark());
        portMappingRecordService.update(pm);
        return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
    }

    @ApiOperation(value = "删除端口映射记录")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(required = true) String id) {
	    log.info("----- 删除端口映射记录 -----");
    	PortMappingRecordEntity portMappingRecord = portMappingRecordService.findById(id);
        portMappingRecordService.delete(portMappingRecord);
        return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
    }
}
