package com.yabo.process.controller;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.criteria.Predicate;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.service.ProcessApplyService;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.web.PageableDefault;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.entity.ServerOfflineEntity;
import com.yabo.process.entity.ServerOnlineEntity;
import com.yabo.process.service.ServerOfflineService;
import com.yabo.process.service.ServerOnlineService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.DateFormateUtil;
import com.yabo.util.MapUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "server API", tags = "服务器上线下线机器明细接口")
@RestController
@RequestMapping("/server")
public class ServerRecordController extends BaseController {

	@Autowired
	private ServerOnlineService serverOnlineService;

	@Autowired
	private ServerOfflineService serverOfflineService;

	@Autowired
	private ProcessApplyService processApplyService;

	@ApiOperation(value = "上线机器分页列表接口")
	@RequestMapping(value="/online/pageList",method=RequestMethod.GET)
	public Result getPageList(ServerOnlineEntity server,
							  @RequestParam(required = false)LocalDateTime startTime,
							  @RequestParam(required = false)LocalDateTime endTime,
							  @PageableDefault(sort = {"applyTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
		Specification<ServerOnlineEntity> spec = (root, query, criteriaBuilder)->{
			List<Predicate> predicates = new ArrayList<>();
			if(StringUtils.isNoneBlank(server.getServerName()))
				predicates.add(criteriaBuilder.like(root.get("serverName").as(String.class), "%"+server.getServerName()+"%"));
			if(StringUtils.isNoneBlank(server.getUserName()))
				predicates.add(criteriaBuilder.like(root.get("userName").as(String.class), "%"+server.getUserName()+"%"));
			if(StringUtils.isNoneBlank(server.getServerInnerIp()))
				predicates.add(criteriaBuilder.like(root.get("serverInnerIp").as(String.class), "%"+server.getServerInnerIp()+"%"));
			if(StringUtils.isNoneBlank(server.getServerOuterIp()))
				predicates.add(criteriaBuilder.like(root.get("serverOuterIp").as(String.class), "%"+server.getServerOuterIp()+"%"));
			if(startTime!=null && endTime!=null)
				predicates.add(criteriaBuilder.between(root.get("applyTime"), startTime, endTime));

			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		Page<ServerOnlineEntity> page = serverOnlineService.findAll(spec, pageable);
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "下线机器分页列表接口")
	@RequestMapping(value="/offline/pageList",method=RequestMethod.GET)
	public Result getPageList(ServerOfflineEntity server,
							  @RequestParam(required = false)LocalDateTime startTime,
							  @RequestParam(required = false)LocalDateTime endTime,
							  @PageableDefault(sort = {"applyTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
		Specification<ServerOfflineEntity> spec = (root, query, criteriaBuilder)->{
			List<Predicate> predicates = new ArrayList<>();
			if(StringUtils.isNoneBlank(server.getServerName()))
				predicates.add(criteriaBuilder.like(root.get("serverName").as(String.class), "%"+server.getServerName()+"%"));
			if(StringUtils.isNoneBlank(server.getUserName()))
				predicates.add(criteriaBuilder.like(root.get("userName").as(String.class), "%"+server.getUserName()+"%"));
			if(StringUtils.isNoneBlank(server.getServerInnerIp()))
				predicates.add(criteriaBuilder.like(root.get("serverInnerIp").as(String.class), "%"+server.getServerInnerIp()+"%"));
			if(StringUtils.isNoneBlank(server.getServerOuterIp()))
				predicates.add(criteriaBuilder.like(root.get("serverOuterIp").as(String.class), "%"+server.getServerOuterIp()+"%"));
			if(startTime!=null && endTime!=null)
				predicates.add(criteriaBuilder.between(root.get("applyTime"), startTime, endTime));

			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		Page<ServerOfflineEntity> page = serverOfflineService.findAll(spec, pageable);
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "上线机器列表接口")
	@RequestMapping(value="/online/list",method=RequestMethod.GET)
	public Result getOnlineList() {
		List<ServerOnlineEntity> list = serverOnlineService.getAll();
		return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "下线机器列表接口")
	@RequestMapping(value="/offline/list",method=RequestMethod.GET)
	public Result getOfflineList() {
		List<ServerOfflineEntity> list = serverOfflineService.getAll();
		return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "上线机器统计")
	@RequestMapping(value = "/online/statistics",method=RequestMethod.GET)
	public Result getOnlineStatistics() {
		Map<String, Object> map = new HashMap<String, Object>();
		List<ServerOnlineEntity> list = serverOnlineService.getAll();
		Map<String, Long> statisticsServerByUser = list.parallelStream().collect(Collectors.groupingBy(ServerOnlineEntity::getUserName, Collectors.counting()));
		Map<String, Long> statisticsServerByMonthUnOrder = list.parallelStream().collect(Collectors.groupingBy(server->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMM");

			return server.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsServerByMonth = MapUtil.subMapByOrderAndNum(statisticsServerByMonthUnOrder, "DESC", 12);

		Map<String, Long> statisticsServerByDayUnOrder = list.parallelStream().collect(Collectors.groupingBy(server->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");

			return server.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsServerByDay = MapUtil.subMapByOrderAndNum(statisticsServerByDayUnOrder, "DESC", 30);
		Map<String, Long> statisticsServerByWeekUnOrder = list.parallelStream().collect(Collectors.groupingBy(server->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyww");

			return server.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsServerByWeek = MapUtil.subMapByOrderAndNum(statisticsServerByWeekUnOrder, "DESC", 15);
		map.put("statisticsServerByUser", statisticsServerByUser);
		map.put("statisticsServerByMonth", statisticsServerByMonth);
		map.put("statisticsServerByDay", statisticsServerByDay);
		map.put("statisticsServerByWeek", statisticsServerByWeek);
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "下线机器统计")
	@RequestMapping(value = "/offline/statistics",method=RequestMethod.GET)
	public Result getOfflineStatistics() {
		Map<String, Object> map = new HashMap<String, Object>();
		List<ServerOfflineEntity> list = serverOfflineService.getAll();
		Map<String, Long> statisticsServerByUser = list.parallelStream().collect(Collectors.groupingBy(ServerOfflineEntity::getUserName, Collectors.counting()));
		Map<String, Long> statisticsServerByMonthUnOrder = list.parallelStream().collect(Collectors.groupingBy(server->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMM");

			return server.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsServerByMonth = MapUtil.subMapByOrderAndNum(statisticsServerByMonthUnOrder, "DESC", 12);
		Map<String, Long> statisticsServerByDayUnOrder = list.parallelStream().collect(Collectors.groupingBy(server->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");

			return server.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsServerByDay = MapUtil.subMapByOrderAndNum(statisticsServerByDayUnOrder, "DESC", 30);
		Map<String, Long> statisticsServerByWeekUnOrder = list.parallelStream().collect(Collectors.groupingBy(server->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyww");

			return server.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		Map<String, Object> statisticsServerByWeek = MapUtil.subMapByOrderAndNum(statisticsServerByWeekUnOrder, "DESC", 15);
		map.put("statisticsServerByUser", statisticsServerByUser);
		map.put("statisticsServerByMonth", statisticsServerByMonth);
		map.put("statisticsServerByDay", statisticsServerByDay);
		map.put("statisticsServerByWeek", statisticsServerByWeek);
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value="服务器上线机器名校验")
	@RequestMapping(value = "/validate/{serverName}",method=RequestMethod.GET)
	public Result validateOnlineServiceName(@PathVariable String serverName) {
		//校验主机名是否重复
		try {
			String content = CMDBUtil.searchServerByInfo(serverName,null,null);
			
			if(StringUtils.isNoneBlank(content)) {
				JSONObject obj = JSON.parseObject(content);
				if(obj.getIntValue("code")==0) {
					@SuppressWarnings("unchecked")
					List<Map<String, Object>> serverList = obj.getObject("data", ArrayList.class);
					if(serverList.size()>0) {
						return ResultUtil.success(true, ResponseCodeEnum.SUCCESS);
					}
				}
			}
			return ResultUtil.success(false, ResponseCodeEnum.SUCCESS);
		} catch (Exception e) {
			return ResultUtil.error(ResponseCodeEnum.ERROR, "服务器查询异常");
		}
	}
	
	@ApiOperation(value = "服务器上线和下线机器统计")
	@RequestMapping(value = "/offlineAndOnline/statistics",method=RequestMethod.GET)
	public Result offlineAndOnlineStatistics() {
		StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
		if (redisTemplate.opsForValue().get("statisticsServerByDay") != null) {
			String processCategoryMonthAndDay = redisTemplate.opsForValue().get("statisticsServerByDay");
			@SuppressWarnings("unchecked") Map<String, Object> maps = (Map<String, Object>) JSON
					.parse(processCategoryMonthAndDay);
			return ResultUtil.success(maps, ResponseCodeEnum.SUCCESS);
		}
		Map<Object, Object> map = new HashMap<Object, Object>();
		Calendar c = Calendar.getInstance();
        //过去一月
        c.setTime(new Date());
        c.add(Calendar.MONTH, -1);
        Date minDay = c.getTime();
		List<String> dayAxis = getTimeAxisDay(minDay);
		
		
		List<ServerOfflineEntity> listOfflineDay = serverOfflineService.selectServerApplyTime(minDay);
		
		Map<String, Long> statisticsServerByDayUnOrderOffline = listOfflineDay.parallelStream().collect(Collectors.groupingBy(server->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
			return server.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		
		dayAxis.stream().forEach(month->{
			if(!statisticsServerByDayUnOrderOffline.containsKey(month)) {
				statisticsServerByDayUnOrderOffline.put(month, 0L);
			}
		});
		Map<String, Object> statisticsServerByDayOffline = MapUtil.subMapByOrderAndNum(statisticsServerByDayUnOrderOffline, "DESC", dayAxis.size());

		
		List<ServerOnlineEntity> listOnlineDay = serverOnlineService.selectServerApplyTime(minDay);
	

		Map<String, Long> statisticsServerByDayUnOrderOnline = listOnlineDay.parallelStream().collect(Collectors.groupingBy(server->{
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");

			return server.getApplyTime().format(dateTimeFormatter);
		}, Collectors.counting()));
		
		dayAxis.stream().forEach(month->{
			if(!statisticsServerByDayUnOrderOnline.containsKey(month)) {
				statisticsServerByDayUnOrderOnline.put(month, 0L);
			}
		});
		
		Map<String, Object> statisticsServerByDayOnline = MapUtil.subMapByOrderAndNum(statisticsServerByDayUnOrderOnline, "DESC", dayAxis.size());
	
		Map<String, Map<String, String>> mapDay = new LinkedHashMap<String, Map<String,String>>();
		
		getChangeData("服务器上线", statisticsServerByDayOnline, mapDay);
		getChangeData("服务器下线", statisticsServerByDayOffline, mapDay);
		
		map.put("statisticsServerByDay", mapDay);
	        // 设置过期时间，单位是分钟
		redisTemplate.opsForValue().set("statisticsServerByDay", JSONObject.toJSONString(map), Duration.ofMinutes(30));
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
	}
	
	@ApiOperation(value = "服务器上线明细导入")
	@PostMapping(value = "/online/import")
	public Result portMapping(@RequestParam("file") MultipartFile file) {
		try {
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();
			Optional<UserEntity> user=getUser();
			List<ServerOnlineEntity> serverOnlineList=new ArrayList<ServerOnlineEntity>();
			for(int i=1; i<rowCount; i++) {//跳过第一行，表头行
				XSSFRow row = sheet.getRow(i);
				if(ObjectUtils.isEmpty(row.getCell(0).getStringCellValue())) {
					break;
				}
				ServerOnlineEntity serverOnline=new ServerOnlineEntity();
				if(!ObjectUtils.isEmpty(row.getCell(0))) serverOnline.setServerName(row.getCell(0).getStringCellValue());
				if(!ObjectUtils.isEmpty(row.getCell(1))) serverOnline.setServerInnerIp(row.getCell(1).getStringCellValue());
				if(!ObjectUtils.isEmpty(row.getCell(2))) serverOnline.setServerOuterIp(row.getCell(2).getStringCellValue());
				serverOnline.setProcessInstanceId(row.getCell(3).getStringCellValue());
				serverOnline.setApplyTime(DateFormateUtil.getLocalDateNow());
				serverOnline.setRemark("人工导入");
				serverOnline.setStatus("0");
				serverOnline.setUserId(user.get().getId());
				serverOnline.setUserName(user.get().getName());
				serverOnlineList.add(serverOnline);
			}
			if(serverOnlineList.size()>0) {
			   serverOnlineService.batchInsert(serverOnlineList);
			}
		} catch (IOException e) {
			e.printStackTrace();
			return ResultUtil.success(ResponseCodeEnum.ERROR);
		}
		return ResultUtil.success(ResponseCodeEnum.SUCCESS);
	}
	
	
	/**
	 * 满足前端要求，转换格式
	 * @param processKey
	 * @param orderStatics
	 * @param mapAll
	 */
	private void getChangeData(String processKey, Map<String, Object> orderStatics,Map<String, Map<String,String>> mapAll) {
		for(Map.Entry<String, Object> entry : orderStatics.entrySet()){
		    String mapKey = entry.getKey();
		    String dataStr="";
		    if(mapKey.length()>6) {
		    	dataStr=mapKey.substring(0, 4)+"-"+mapKey.substring(4, 6)+"-"+mapKey.substring(6, mapKey.length());
		    }else {
		    	dataStr=mapKey.substring(0, 4)+"-"+mapKey.substring(4, 6);
		    }
		    String mapValue = entry.getValue().toString();
		    if(mapAll.get(mapKey)!=null) {
		    	Map<String,String> mapSon=mapAll.get(mapKey);
		    	mapSon.put(processKey, mapValue);
		    }else {
		    	Map<String, String> mapSon = new HashMap<String,String>();
		    	mapSon.put("日期", dataStr);
		    	mapSon.put(processKey, mapValue);
		    	mapAll.put(mapKey, mapSon);
		    }
		}
	}
	/**
	 * 获取月份时间轴
	 * @param minMonth
	 * @return
	 */
	public List<String> getTimeAxis(Date minMonth){
		GregorianCalendar gc =new GregorianCalendar();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMM");
		List<String> monthes = new ArrayList<String>();
		monthes.add(sdf.format(minMonth));
		gc.setTime(minMonth);
		Date now = new Date();
		while(Long.valueOf(sdf.format(gc.getTime())) < Long.valueOf(sdf.format(now))) {
			gc.add(2, 1);
			monthes.add(sdf.format(gc.getTime()));
		}
		
		return monthes;
	}
	
	
	/**
	 * 获取天数时间轴
	 * @param minMonth
	 * @return
	 */
	private List<String> getTimeAxisDay(Date minMonth){
		GregorianCalendar gc =new GregorianCalendar();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		List<String> monthes = new ArrayList<String>();
		monthes.add(sdf.format(minMonth));
		gc.setTime(minMonth);
		Date now = new Date();
		while(Long.valueOf(sdf.format(gc.getTime())) < Long.valueOf(sdf.format(now))) {
			gc.add(Calendar.DATE, 1);
			monthes.add(sdf.format(gc.getTime()));
		}
		
		return monthes;
	}

	@ApiOperation(value = "服务器资源下线满七天列表")
	@GetMapping(value="/offline/saven")
	public Result getOfflineSavenPageList(@PageableDefault(sort = {"resourceStatus"}, size = 10, direction = Direction.ASC) Pageable pageable) {
		Specification<ServerOfflineEntity> spec = (root, query, criteriaBuilder)->{
			List<Predicate> predicates = new ArrayList<>();
			predicates.add(criteriaBuilder.like(root.get("sevenFlag").as(String.class), ProcessStatusConstant.SAVEN_FLAG_Y));
			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		Page<ServerOfflineEntity> page = serverOfflineService.findAll(spec, pageable);
		page.getContent().forEach(serverOfflineEntity -> {
			ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(serverOfflineEntity.getProcessInstanceId());
			if (null!=processApplyEntity) {
				serverOfflineEntity.setServerName(processApplyEntity.getTitle());
			}
			
		});
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "修改服务器资源状态")
	@PostMapping(value="/offline/updateOfflineResourceStatus")
	public Result updateOfflineResourceStatus(@ApiParam(required = true, value = "ID") @RequestParam(name = "id") String id,
											  @ApiParam(required = true, value = "服务器资源状态;0:等待处理;1:处理完成") @RequestParam(name = "resourceStatus") String resourceStatus) {
		serverOfflineService.updateResourceStatus(id, resourceStatus);
		return ResultUtil.success(ResponseCodeEnum.SUCCESS);
	}
	
}
