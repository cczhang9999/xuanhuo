package com.yabo.system.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.criteria.Predicate;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.system.entity.ExceptionLogEntity;
import com.yabo.system.entity.OperationLogEntity;
import com.yabo.system.service.ExceptionLogService;
import com.yabo.system.service.OperationLogService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 操作日志管理
 * @author haaland
 *
 */

@Api(value = "operation info API", tags = "操作日志信息管理接口")
@RestController
@RequestMapping("/operationLog")
public class OperationLogController extends BaseController {

	@Autowired
	private OperationLogService operationLogService;

	@Autowired
	private ExceptionLogService exceptionLogService;

	@ApiOperation(value = "操作日志列表接口")
	@RequestMapping(value = "/pageList", method = RequestMethod.GET)
	public Result getPageList(OperationLogEntity operationLog, @RequestParam(required = false) Date startTime,
			@RequestParam(required = false) Date endTime,
			@PageableDefault(sort = { "operCreateTime" }, size = 10, direction = Direction.DESC) Pageable pageable) {

		Specification<OperationLogEntity> spec = (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (StringUtils.isNoneBlank(operationLog.getOperModul()))
				predicates.add(criteriaBuilder.like(root.get("operModul").as(String.class),
						"%" + operationLog.getOperModul() + "%"));

			if (StringUtils.isNoneBlank(operationLog.getOperUri()))
				predicates.add(criteriaBuilder.like(root.get("operUri").as(String.class),
						"%" + operationLog.getOperUri() + "%"));

			if (startTime != null && endTime != null)
				predicates.add(criteriaBuilder.between(root.get("operCreateTime"), startTime, endTime));

			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		Page<OperationLogEntity> page = operationLogService.findAll(spec, pageable);
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "操作异常日志列表接口")
	@RequestMapping(value = "/excePageList", method = RequestMethod.GET)
	public Result excePageList(ExceptionLogEntity exceptionLog, @RequestParam(required = false) Date startTime,
			@RequestParam(required = false) Date endTime,
			@PageableDefault(sort = { "operCreateTime" }, size = 10, direction = Direction.DESC) Pageable pageable) {

		Specification<ExceptionLogEntity> spec = (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (StringUtils.isNotBlank(exceptionLog.getOperModul()))
				predicates.add(criteriaBuilder.like(root.get("operModul").as(String.class),
						"%" + exceptionLog.getOperModul() + "%"));

			if (StringUtils.isNotBlank(exceptionLog.getOperUserName()))
				predicates.add(criteriaBuilder.like(root.get("operUserName").as(String.class),
						"%" + exceptionLog.getOperUserName() + "%"));

			if (StringUtils.isNotBlank(exceptionLog.getOperUri()))
				predicates.add(criteriaBuilder.like(root.get("operUri").as(String.class),
						"%" + exceptionLog.getOperUri() + "%"));

			if (startTime != null && endTime != null)
				predicates.add(criteriaBuilder.between(root.get("operCreateTime"), startTime, endTime));

			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		Page<ExceptionLogEntity> page = exceptionLogService.findAll(spec, pageable);
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}
}
