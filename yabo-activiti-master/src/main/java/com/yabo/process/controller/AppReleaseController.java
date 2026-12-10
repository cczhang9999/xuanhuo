package com.yabo.process.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.criteria.Predicate;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.AppReleaseEntity;
import com.yabo.process.service.AppReleaseService;
import com.yabo.util.MapUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "app release API", tags = "应用发布明细接口")
@RestController
@RequestMapping("/release")
public class AppReleaseController extends BaseController {
	
	@Autowired
	private AppReleaseService appReleaseService;
	
	@ApiOperation(value = "应用上线明细分页列表接口")
	@GetMapping(value = "/pageList")
	public Result getPageList(AppReleaseEntity app,
			  @RequestParam(required = false)LocalDateTime startTime,
			  @RequestParam(required = false)LocalDateTime endTime,
			  @PageableDefault(sort = {"applyTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
		
		Specification<AppReleaseEntity> spec = (root, query, criteriaBuilder)->{
			List<Predicate> predicates = new ArrayList<>();
			if(StringUtils.isNoneBlank(app.getProject()))
				predicates.add(criteriaBuilder.equal(root.get("project").as(String.class), app.getProject()));
			if(StringUtils.isNoneBlank(app.getCategory()))
				predicates.add(criteriaBuilder.equal(root.get("category").as(String.class), app.getCategory()));
			if(StringUtils.isNoneBlank(app.getEnvironment()))
				predicates.add(criteriaBuilder.equal(root.get("environment").as(String.class), app.getEnvironment()));
			if(StringUtils.isNoneBlank(app.getReleaseType()))
				predicates.add(criteriaBuilder.equal(root.get("releaseType").as(String.class), app.getReleaseType()));
			if(StringUtils.isNoneBlank(app.getStandardPlatformName()))
				predicates.add(criteriaBuilder.equal(root.get("standardPlatformName").as(String.class), app.getStandardPlatformName()));
			if(StringUtils.isNoneBlank(app.getStandardAppName()))
				predicates.add(criteriaBuilder.equal(root.get("standardAppName").as(String.class), app.getStandardAppName()));
			if(!ObjectUtils.isEmpty(app.getSqlUpdate()))
				predicates.add(criteriaBuilder.equal(root.get("sqlUpdate").as(String.class), app.getSqlUpdate()));
			if(!ObjectUtils.isEmpty(app.getMainBusiness()))
				predicates.add(criteriaBuilder.equal(root.get("mainBusiness").as(String.class), app.getMainBusiness()));
			if(startTime!=null && endTime!=null)
				predicates.add(criteriaBuilder.between(root.get("applyTime"), startTime, endTime));
			if(StringUtils.isNoneBlank(app.getUserName()))
				predicates.add(criteriaBuilder.like(root.get("userName").as(String.class), "%"+app.getUserName()+"%"));
			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		
		Page<AppReleaseEntity> page = appReleaseService.findAll(spec, pageable);
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value = "应用上线统计接口")
	@GetMapping(value = "/statistics/yabo")
	public Result getYaboStatistics() {
		Map<String, Object> map = new HashMap<String, Object>();
		
		List<AppReleaseEntity> list = appReleaseService.findByProject("亚博");
		//按人统计
		Map<String, Long> statisticsReleaseByUser = list.parallelStream().collect(Collectors.groupingBy(AppReleaseEntity::getUserName, Collectors.counting()));
		
		//按应用分类统计
		Map<String, Long> statisticsReleaseByCategory = list.parallelStream().collect(Collectors.groupingBy(AppReleaseEntity::getCategory, Collectors.counting()));
		
		//按发布类型统计
		Map<String, Long> statisticsReleaseByReleasType = list.parallelStream().collect(Collectors.groupingBy(AppReleaseEntity::getReleaseType, Collectors.counting()));
		
		//按预发和生产环境统计
		Map<String, Long> statisticsReleaseByEnvironment = list.parallelStream().collect(Collectors.groupingBy(AppReleaseEntity::getEnvironment, Collectors.counting()));
		
		Map<String, Long> statisticsReleaseByMonthUnOrder = list.parallelStream().collect(Collectors.groupingBy(app->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMM");

			return app.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsReleaseByMonth = MapUtil.subMapByOrderAndNum(statisticsReleaseByMonthUnOrder, "DESC", 12);

		Map<String, Long> statisticsReleaseByDayUnOrder = list.parallelStream().collect(Collectors.groupingBy(app->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");

			return app.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsReleaseByDay = MapUtil.subMapByOrderAndNum(statisticsReleaseByDayUnOrder, "DESC", 30);
		
		Map<String, Long> statisticsReleaseByWeekUnOrder = list.parallelStream().collect(Collectors.groupingBy(app->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyww");

			return app.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsReleaseByWeek = MapUtil.subMapByOrderAndNum(statisticsReleaseByWeekUnOrder, "DESC", 15);
		
		map.put("statisticsReleaseByUser", statisticsReleaseByUser);
		map.put("statisticsReleaseByCategory", statisticsReleaseByCategory);
		map.put("statisticsReleaseByReleasType", statisticsReleaseByReleasType);
		map.put("statisticsReleaseByEnvironment", statisticsReleaseByEnvironment);
		
		map.put("statisticsReleaseByMonth", statisticsReleaseByMonth);
		map.put("statisticsReleaseByDay", statisticsReleaseByDay);
		map.put("statisticsReleaseByWeek", statisticsReleaseByWeek);
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value = "应用上线统计接口")
	@GetMapping(value = "/statistics/baowang")
	public Result getBaowangStatistics() {
		Map<String, Object> map = new HashMap<String, Object>();
		
		List<AppReleaseEntity> list = appReleaseService.findByProject("包网");
		//按人统计
		Map<String, Long> statisticsReleaseByUser = list.parallelStream().collect(Collectors.groupingBy(AppReleaseEntity::getUserName, Collectors.counting()));
		
		//按应用分类统计
		Map<String, Long> statisticsReleaseByCategory = list.parallelStream().collect(Collectors.groupingBy(AppReleaseEntity::getCategory, Collectors.counting()));
		
		//按预发和生产环境统计
		Map<String, Long> statisticsReleaseByEnvironment = list.parallelStream().collect(Collectors.groupingBy(AppReleaseEntity::getEnvironment, Collectors.counting()));
		
		Map<Boolean, Long> statisticsReleaseByMainProcess = list.parallelStream().collect(Collectors.groupingBy(AppReleaseEntity::getMainBusiness, Collectors.counting()));
		
		Map<String, Long> statisticsReleaseByMonthUnOrder = list.parallelStream().collect(Collectors.groupingBy(app->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMM");

			return app.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsReleaseByMonth = MapUtil.subMapByOrderAndNum(statisticsReleaseByMonthUnOrder, "DESC", 12);

		Map<String, Long> statisticsReleaseByDayUnOrder = list.parallelStream().collect(Collectors.groupingBy(app->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");

			return app.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsReleaseByDay = MapUtil.subMapByOrderAndNum(statisticsReleaseByDayUnOrder, "DESC", 30);
		
		Map<String, Long> statisticsReleaseByWeekUnOrder = list.parallelStream().collect(Collectors.groupingBy(app->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyww");

			return app.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsReleaseByWeek = MapUtil.subMapByOrderAndNum(statisticsReleaseByWeekUnOrder, "DESC", 15);
		
		map.put("statisticsReleaseByUser", statisticsReleaseByUser);
		map.put("statisticsReleaseByCategory", statisticsReleaseByCategory);
		map.put("statisticsReleaseByMainProcess", statisticsReleaseByMainProcess);
		map.put("statisticsReleaseByEnvironment", statisticsReleaseByEnvironment);
		
		map.put("statisticsReleaseByMonth", statisticsReleaseByMonth);
		map.put("statisticsReleaseByDay", statisticsReleaseByDay);
		map.put("statisticsReleaseByWeek", statisticsReleaseByWeek);
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
	}
}
