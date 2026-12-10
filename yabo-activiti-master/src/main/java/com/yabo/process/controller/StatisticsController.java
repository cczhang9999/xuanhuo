package com.yabo.process.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.constant.ProcessConstant;
import com.yabo.process.entity.ModelCategoryRelationEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.repository.ProcessApplyRepository;
import com.yabo.process.service.*;
import com.yabo.process.vo.ProcessNodeAssigeeHisVO;
import com.yabo.process.vo.ProcessOperatorStatisticReq;
import com.yabo.process.vo.StatisticProcessOperatorVO;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.*;
import com.yabo.vo.Result;
import com.yabo.vo.WorkOrderStatisticsBean;
import com.yabo.vo.WorkOrderStatisticsResVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.repository.Model;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Api(value = "statistics API", tags = "流程统计接口")
@RestController
@RequestMapping("/statistics")
public class StatisticsController extends BaseController {

	@Autowired
	private HistoryService historyService;

	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private ModelCategoryRelationService modelCategoryRelationService;

	@Autowired
	private WorkOrderService workOrderService;

	@Autowired
	private UserGroupRelationService userGroupRelationService;

	@Autowired
	private ProcessApplyService processApplyService;

	@Autowired
	private TaskService taskService;
	@Autowired
	private StringRedisTemplate stringRedisTemplate;
	@Autowired
	private ActHiActInstService actHiActInstService;
	@Autowired
	private ProcessApplyRepository processApplyRepository;

	@ApiOperation(value = "流程申请统计")
	@RequestMapping(value = "/apply/process", method = RequestMethod.GET)
	public Result getProcessApplyStatistics() {
		Map<String, Object> map = new HashMap<String, Object>();
		List<HistoricProcessInstance> historicProcesses = historyService.createHistoricProcessInstanceQuery().list();
		Map<String, Long> statisticsProcessByDayUnOrder = historicProcesses.parallelStream()
				.collect(Collectors.groupingBy(process -> {
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
					return sdf.format(process.getStartTime());
				}, Collectors.counting()));
		Map<String, Long> statisticsProcessByMonthUnOrder = historicProcesses.parallelStream()
				.collect(Collectors.groupingBy(process -> {
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMM");
					return sdf.format(process.getStartTime());
				}, Collectors.counting()));
		Map<String, Object> statisticsProcessByDay = MapUtil
				.subMapByOrderAndNum(statisticsProcessByDayUnOrder, "DESC", 30);
		Map<String, Object> statisticsProcessByMonth = MapUtil
				.subMapByOrderAndNum(statisticsProcessByMonthUnOrder, "DESC", 12);
		map.put("statisticsProcessByDay", statisticsProcessByDay);
		map.put("statisticsProcessByMonth", statisticsProcessByMonth);
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "按流程分类申请统计")
	@RequestMapping(value = "/category/process", method = RequestMethod.GET)
	public Result getProcessCategoryStatistics() {
		Map<String, Object> map = new HashMap<String, Object>();
		List<HistoricProcessInstance> historicProcesses = historyService.createHistoricProcessInstanceQuery().list();
		Map<String, Long> statisticsProcessByCategory = historicProcesses.parallelStream()
				.filter(process -> process.getProcessDefinitionKey() != null).collect(Collectors.groupingBy(process -> {
					String key = process.getProcessDefinitionKey();
					Model model = repositoryService.createModelQuery().modelKey(key).singleResult();
					ModelCategoryRelationEntity modelCategoryRelation = modelCategoryRelationService
							.getByModelId(model.getId());
					return modelCategoryRelation.getModelCategoryName();
				}, Collectors.counting()));
		map.put("statisticsProcessByCategory", statisticsProcessByCategory);
		//	getProcessCategoryMonthAndDay();
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "按流程分类申请统计")
	@RequestMapping(value = "/category/process/multi", method = RequestMethod.GET)
	public Result getProcessCategoryMultiStatistics() {
		Map<String, Object> map = new HashMap<String, Object>();
		List<HistoricProcessInstance> historicProcesses = historyService.createHistoricProcessInstanceQuery().list();
		Map<String, List<HistoricProcessInstance>> statisticsProcessByCategory = historicProcesses.parallelStream()
				.filter(process -> process.getProcessDefinitionKey() != null).collect(Collectors.groupingBy(process -> {
					String key = process.getProcessDefinitionKey();
					Model model = repositoryService.createModelQuery().modelKey(key).singleResult();
					ModelCategoryRelationEntity modelCategoryRelation = modelCategoryRelationService
							.getByModelId(model.getId());
					return modelCategoryRelation.getModelCategoryName();
				}, Collectors.toList()));

		Optional<HistoricProcessInstance> earlyProcess = historicProcesses.parallelStream()
				.collect(Collectors.minBy(Comparator.comparing(HistoricProcessInstance::getStartTime)));

		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMM");

		Date minMonth = earlyProcess.get().getStartTime();

		List<String> monthAxis = DateFormateUtil.getTimeAxis(minMonth);

		statisticsProcessByCategory.keySet().stream().forEach(processKey -> {
			Map<String, Long> monStatics = statisticsProcessByCategory.get(processKey).stream()
					.collect(Collectors.groupingBy(process -> {
						return sdf.format(process.getStartTime());
					}, Collectors.counting()));

			monthAxis.stream().forEach(month -> {
				if (!monStatics.containsKey(month)) {
					monStatics.put(month, 0L);
				}
			});
			Map<String, Object> orderMonStatics = MapUtil.subMapByOrderAndNum(monStatics, "DESC", 12);
			map.put(processKey, orderMonStatics);
		});

		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "按流程分类申请统计(月，天)")
	@RequestMapping(value = "/category/process/monthday", method = RequestMethod.GET)
	public Result getProcessCategoryMonthAndDay() {
		StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
		if (redisTemplate.opsForValue().get("processCategoryMonthAndDay") != null) {
			String processCategoryMonthAndDay = redisTemplate.opsForValue().get("processCategoryMonthAndDay");
			@SuppressWarnings("unchecked") Map<String, Object> maps = (Map<String, Object>) JSON
					.parse(processCategoryMonthAndDay);
			return ResultUtil.success(maps, ResponseCodeEnum.SUCCESS);
		}
		Map<String, Map<String, String>> mapDay = new LinkedHashMap<String, Map<String, String>>();
		Map<String, Object> map = new HashMap<String, Object>();
		Calendar c = Calendar.getInstance();
		//过去一月
		c.setTime(new Date());
		c.add(Calendar.MONTH, -1);
		Date minDay = c.getTime();
		List<HistoricProcessInstance> historicProcesses = historyService.createHistoricProcessInstanceQuery()
				.startedAfter(minDay).list();//只查询当前时间之后的
		Map<String, List<HistoricProcessInstance>> statisticsProcessByCategory = historicProcesses.parallelStream()
				.filter(process -> process.getProcessDefinitionKey() != null).collect(Collectors.groupingBy(process -> {
					String key = process.getProcessDefinitionKey();
					if(StrUtil.isNotEmpty(key)) {
					Model model = repositoryService.createModelQuery().modelKey(key).singleResult();
					if(model!=null) {
					ModelCategoryRelationEntity modelCategoryRelation = modelCategoryRelationService
							.getByModelId(model.getId());
					return modelCategoryRelation.getModelCategoryName();
					}else {
						return ""; 
					}
					}else {
						return ""; 
					}
				}, Collectors.toList()));

		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");


		List<String> dayAxis = DateFormateUtil.getTimeAxisDay(minDay);

		statisticsProcessByCategory.keySet().stream().forEach(processKey -> {
			Map<String, Long> dayStatics = statisticsProcessByCategory.get(processKey).stream()
					.collect(Collectors.groupingBy(process -> {
						return sdf.format(process.getStartTime());
					}, Collectors.counting()));

			dayAxis.stream().forEach(month -> {
				if (!dayStatics.containsKey(month)) {
					dayStatics.put(month, 0L);
				}
			});
			Map<String, Object> orderMonStatics = MapUtil.subMapByOrderAndNum(dayStatics, "DESC", dayAxis.size());
			MapUtil.getChangeData(processKey, orderMonStatics, mapDay);
		});

		Map<String, Map<String, String>> mapMonth = new LinkedHashMap<String, Map<String, String>>();

		Optional<HistoricProcessInstance> earlyProcess = historicProcesses.parallelStream()
				.collect(Collectors.minBy(Comparator.comparing(HistoricProcessInstance::getStartTime)));

		SimpleDateFormat sdfMonth = new SimpleDateFormat("yyyyMM");

		Date minMonth = earlyProcess.get().getStartTime();

		List<String> monthAxis = DateFormateUtil.getTimeAxis(minMonth);

		statisticsProcessByCategory.keySet().stream().forEach(processKey -> {
			Map<String, Long> monStatics = statisticsProcessByCategory.get(processKey).stream()
					.collect(Collectors.groupingBy(process -> {
						return sdfMonth.format(process.getStartTime());
					}, Collectors.counting()));

			monthAxis.stream().forEach(month -> {
				if (!monStatics.containsKey(month)) {
					monStatics.put(month, 0L);
				}
			});
			Map<String, Object> orderMonStatics = MapUtil.subMapByOrderAndNum(monStatics, "DESC", 12);
			MapUtil.getChangeData(processKey, orderMonStatics, mapMonth);
		});

		map.put("statisticsProcessByDay", mapDay);
		map.put("statisticsProcessByMonth", mapMonth);
		redisTemplate.opsForValue()
				.set("processCategoryMonthAndDay", JSONObject.toJSONString(map), Duration.ofMinutes(30));
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);

	}

	@ApiOperation(value = "按我的相关流程申请统计")
	@RequestMapping(value = "/various/process", method = RequestMethod.GET)
	public Result getProcessVariousStatistics() {
		Map<String, Object> map = new HashMap<String, Object>();
		Optional<UserEntity> user = getUser();
		// 获取我申请未完成的流程数量
		List<HistoricProcessInstance> processInstancesHistory = new ArrayList<HistoricProcessInstance>();
		processInstancesHistory = historyService.createHistoricProcessInstanceQuery().startedBy(user.get().getId())
				.orderByProcessInstanceStartTime().desc().unfinished().list();
		map.put("myApplyUnfinished", processInstancesHistory.size());
		//我验收的流程数量
		int myApplyCheck = 0;
		for (int i = 0; i < processInstancesHistory.size(); i++) {
			Task task = taskService.createTaskQuery().processInstanceId(processInstancesHistory.get(i).getId())
					.singleResult();
			if (task != null && "验收".equals(task.getName())) {
				myApplyCheck++;
			}
		}
		map.put("myApplyCheck", myApplyCheck);
		//获取我能审批的任务
		Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByUserId(user.get().getId());
		List<String> groupIds = ugs.parallelStream().map(ug -> ug.getGroupId()).distinct().collect(Collectors.toList());
		String gidStrs = groupIds.isEmpty() ? "" : "'" + StringUtils.join(groupIds, "','") + "'";
		StringBuffer sb = new StringBuffer();
		sb.append("SELECT count(*) FROM ((SELECT  * FROM  ACT_RU_TASK res WHERE res.ASSIGNEE_='" + user.get().getId()
				+ "') UNION ");
		sb.append(
				"(select distinct RES.* from ACT_RU_TASK RES inner join ACT_RU_IDENTITYLINK I on I.TASK_ID_ = RES.ID_  WHERE I.USER_ID_ = '"
						+ user.get().getId() + "' ) ");
		sb.append(
				"UNION (select distinct RES.* from ACT_RU_TASK RES inner join ACT_RU_IDENTITYLINK I on I.TASK_ID_ = RES.ID_ WHERE 1=1 ");
		if (StringUtils.isNotBlank(gidStrs)) {
			sb.append("and ( I.GROUP_ID_ IN (" + gidStrs + ") )");
		} else {
			sb.append("and ( I.GROUP_ID_ IN ('') )");
		}
		sb.append(")) a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id  WHERE 1=1 ");
		sb.append(" order by b.apply_time desc ");
		long myApproval = taskService.createNativeTaskQuery().sql(sb.toString()).count();
		map.put("myApproval", myApproval);
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
	}


	@ApiOperation(value = "域名上线和下线统计")
	@RequestMapping(value = "/domainOfflineAndOnline/process", method = RequestMethod.GET)
	public Result domainOfflineAndOnline() {
		StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
		if (redisTemplate.opsForValue().get("statisticsDomainOnlineProcess") != null) {
			String processCategoryMonthAndDay = redisTemplate.opsForValue().get("statisticsDomainOnlineProcess");
			@SuppressWarnings("unchecked") Map<String, Object> maps = (Map<String, Object>) JSON
					.parse(processCategoryMonthAndDay);
			return ResultUtil.success(maps, ResponseCodeEnum.SUCCESS);
		}
		Calendar c = Calendar.getInstance();
		//过去一月
		c.setTime(new Date());
		c.add(Calendar.MONTH, -1);
		Date minDay = c.getTime();
		List<String> dayAxis = DateFormateUtil.getTimeAxisDay(minDay);

		Map<String, Object> map = new HashMap<String, Object>();

		List<ProcessApplyEntity> listOfflineDay = processApplyService
				.selectProcessApplyTypeApplyTime("domainOfflineProcess", minDay);

		Map<String, Long> statisticsServerByDayUnOrderOffline = listOfflineDay.parallelStream()
				.collect(Collectors.groupingBy(server -> {
					DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
					return server.getApplyTime().format(dateTimeFormatter);
				}, Collectors.counting()));

		dayAxis.stream().forEach(month -> {
			if (!statisticsServerByDayUnOrderOffline.containsKey(month)) {
				statisticsServerByDayUnOrderOffline.put(month, 0L);
			}
		});
		Map<String, Object> statisticsServerByDayOffline = MapUtil
				.subMapByOrderAndNum(statisticsServerByDayUnOrderOffline, "DESC", dayAxis.size());


		List<ProcessApplyEntity> listOnlineDay = processApplyService
				.selectProcessApplyTypeApplyTime("domainOnlineProcess", minDay);


		Map<String, Long> statisticsServerByDayUnOrderOnline = listOnlineDay.parallelStream()
				.collect(Collectors.groupingBy(server -> {
					DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");

					return server.getApplyTime().format(dateTimeFormatter);
				}, Collectors.counting()));

		dayAxis.stream().forEach(month -> {
			if (!statisticsServerByDayUnOrderOnline.containsKey(month)) {
				statisticsServerByDayUnOrderOnline.put(month, 0L);
			}
		});

		Map<String, Object> statisticsServerByDayOnline = MapUtil
				.subMapByOrderAndNum(statisticsServerByDayUnOrderOnline, "DESC", dayAxis.size());

		Map<String, Map<String, String>> mapDay = new LinkedHashMap<String, Map<String, String>>();

		MapUtil.getChangeData("域名上线", statisticsServerByDayOnline, mapDay);
		MapUtil.getChangeData("域名下线", statisticsServerByDayOffline, mapDay);

		map.put("statisticsServerByDay", mapDay);
		redisTemplate.opsForValue().set("statisticsDomainOnlineProcess", JSONObject.toJSONString(map), Duration.ofMinutes(30));
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "运维工单统计报表", notes = "type(日报表：daily;周报表：week;月报表：month)")
	@GetMapping(value = "/workOrderReport")
	public Result<WorkOrderStatisticsResVo> workOrderReport(
			@RequestParam(name = "type", defaultValue = "daily") String type) {
		List<WorkOrderStatisticsBean> workOrderList = workOrderService.findWorkOrderList();
		int start = 0, autoDone = 0, manualDone = 0, accept = 0, thirdDayProcess = 0, thirdOutDayProcess = 0;
		for (WorkOrderStatisticsBean bean : workOrderList) {
			//统计发起流程
			if (this.checkDateByType(type, bean.getStartTime().getTime())) {
				start++;
			}
			//统计已完成流程
			if (bean.getEndTime() != null) {
				if (bean.getEndType() == '0') {
					if (this.checkDateByType(type, bean.getEndTime().getTime())) {
						manualDone++;
					}
				} else {
					if (this.checkDateByType(type, bean.getEndTime().getTime())) {
						autoDone++;
					}
				}
			} else {
				if (bean.getCurrentTaskName().equals("验收")) {
					//统计待验收
					if (this.checkDateByType(type, bean.getAcceptTime().getTime())) {
						accept++;
					}
				} else {
					//正在处理的流程
					if (DateUtils.countDays(new Date(), bean.getStartTime()) > 3) {
						thirdOutDayProcess++;
					} else {
						thirdDayProcess++;
					}
				}
			}
		}
		WorkOrderStatisticsResVo vo = new WorkOrderStatisticsResVo(start, autoDone, manualDone, accept, thirdDayProcess,
				thirdOutDayProcess);
		return ResultUtil.success(vo, ResponseCodeEnum.SUCCESS);
	}

	private boolean checkDateByType(String type, long time) {
		if (type.equals("week")) {
			return DateUtils.isThisWeek(time);
		} else if (type.equals("month")) {
			return DateUtils.isThisMonth(time);
		} else {
			return DateUtils.isToday(time);
		}
	}

	@ApiOperation("工单完成率")
	@GetMapping("/quarterCompletion")
	public Result quarterCompletion() {
		//添加缓存
		StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
		if (redisTemplate.opsForValue().get("quarterCompletion") != null) {
			String processCategoryMonthAndDay = redisTemplate.opsForValue().get("quarterCompletion");
			@SuppressWarnings("unchecked") Map<String, Object> maps = (Map<String, Object>) JSON
					.parse(processCategoryMonthAndDay);
			return ResultUtil.success(maps, ResponseCodeEnum.SUCCESS);
		}
		String start;
		String end;
		// 本月工单完成率
		start = DateUtils.getMonthStartTime(System.currentTimeMillis());
		end = DateUtils.getMonthEndTime(System.currentTimeMillis());
		String thisMonth = processApplyService.quarterCompletion(start, end);
		if (!StringUtils.isNotEmpty(thisMonth)) {
			thisMonth = "0";
		}
		// 上月工单完成率
		start = DateUtils.getBackMonthStartTime(System.currentTimeMillis());
		end = DateUtils.getBackMonthEndTime(System.currentTimeMillis());
		String lastMonth = processApplyService.quarterCompletion(start, end);
		if (!StringUtils.isNotEmpty(lastMonth)) {
			lastMonth = "0";
		}
		// 本季度工单完成率
		start = DateUtils.getQuarterStart(new Date());
		end = DateUtils.getQuarterEnd(new Date());
		String thisQuarter = processApplyService.quarterCompletion(start, end);
		if (!StringUtils.isNotEmpty(thisQuarter)) {
			thisQuarter = "0";
		}
		// 上季度工单完成率
		start = DateUtils.getLastQuarterStart(new Date());
		end = DateUtils.getLastQuarterEnd(new Date());
		String lastQuarter = processApplyService.quarterCompletion(start, end);
		if (!StringUtils.isNotEmpty(lastQuarter)) {
			lastQuarter = "0";
		}
		Map<String, String> resultMap = new HashMap<>();
		resultMap.put("thisMonth", thisMonth);
		resultMap.put("lastMonth", lastMonth);
		resultMap.put("thisQuarter", thisQuarter);
		resultMap.put("lastQuarter", lastQuarter);
		redisTemplate.opsForValue().set("quarterCompletion", JSONObject.toJSONString(resultMap), Duration.ofMinutes(10));
		return ResultUtil.success(resultMap, ResponseCodeEnum.GET_SUCCESS);
	}

	@ApiOperation("审批人按流程节点统计")
	@GetMapping("/processNode/operator")
	public Result<Page<StatisticProcessOperatorVO>> statisticNodeOperator(ProcessOperatorStatisticReq req,
			@PageableDefault(sort = {"approvalCount"}, size = 10, direction = Sort.Direction.DESC) Pageable pageable) {
		String processConfig = stringRedisTemplate.opsForValue()
				.get(ProcessConstant.PROCESS_NODE_ASSIGN_STATISTIC_REDIS_KEY);
		if (StrUtil.isEmpty(processConfig)) {
			//redis存储配置统计流程节点数据为空
			return ResultUtil.error(ResponseCodeEnum.MODEL_TASK_NOT_CONFIG);
		}
		Map<String, List<String>> modelConfigNodeMap = new HashMap<>();
		//配置流程节点非空，且格式为modelKey:SID:SID一个节点
		if (StrUtil.isNotEmpty(processConfig) && processConfig.indexOf(",") == -1) {
			//配置流程节点非空，且格式为modelKey:SID:SID
			if (processConfig.indexOf(":") != -1) {
				String key = processConfig.split(":")[0];
				List<String> values = Arrays.stream(processConfig.split(":")).skip(1).collect(Collectors.toList());
				if (values == null || values.size() == 0) {
					//配置流程节点非空，异常格式为modelKey:
					return ResultUtil.error(ResponseCodeEnum.MODEL_TASK_CONFIG_ERROR);
				} else {
					modelConfigNodeMap.put(key, values);
				}
			} else {
				//配置流程节点非空，且格式非modelKey:SID:SID
				return ResultUtil.error(ResponseCodeEnum.MODEL_TASK_CONFIG_ERROR);
			}

		} else {
			//配置流程节点非空，且格式为modelKey:SID:SID,modelKey:SID:SID多个节点
			modelConfigNodeMap = Optional.ofNullable(processConfig).map(x -> Arrays.stream(x.split(",")).collect(
					Collectors.toMap(k -> k.split(":")[0],
							v -> Arrays.stream(v.split(":")).skip(1).collect(Collectors.toList()), (x1, x2) -> x2)))
					.orElse(new HashMap<>());
		}
		if (StrUtil.isNotEmpty(req.getModelKey()) && !modelConfigNodeMap.containsKey(req.getModelKey())) {
			//选择的流程未配置统计节点
			return ResultUtil.error(ResponseCodeEnum.MODEL_TASK_NOT_CONFIG);
		}
		List<String> nodeSids = new ArrayList<>();
		List<String> configModelKeys = new ArrayList<>();
		if (StrUtil.isNotEmpty(req.getModelKey())) {
			//如果modelkey非空，则config中必包含该key
			configModelKeys.add(req.getModelKey());
			nodeSids = modelConfigNodeMap.get(req.getModelKey());
		} else {
			configModelKeys = modelConfigNodeMap.keySet().stream().collect(Collectors.toList());
			nodeSids = modelConfigNodeMap.entrySet().stream().map(x -> x.getValue()).flatMap(Collection::stream)
					.collect(Collectors.toList());
		}
		Page<ProcessNodeAssigeeHisVO> statisticAssigneeVO = actHiActInstService
				.statisticTaskAssigneeByModelKey(req, configModelKeys, nodeSids, pageable);

		List<ProcessNodeAssigeeHisVO> vos = new ArrayList<>();
		for (ProcessNodeAssigeeHisVO vo : statisticAssigneeVO.getContent()) {
			ProcessNodeAssigeeHisVO operatorVO = BeanUtil.copyProperties(vo,ProcessNodeAssigeeHisVO.class);
			CMDBUtil.getUserById(operatorVO.getUserId()).ifPresent(x->operatorVO.setUserName(x.getName()));
			vos.add(operatorVO);
		}
		Page<ProcessNodeAssigeeHisVO> newPage = new PageImpl<ProcessNodeAssigeeHisVO>(vos, pageable,
				statisticAssigneeVO.getTotalElements());
		return ResultUtil.success(newPage, ResponseCodeEnum.GET_SUCCESS);
	}

	@ApiOperation("审批人按流程节点审批详情")
	@GetMapping("/processNode/operatorDetails")
	public Result<Page<StatisticProcessOperatorVO>> statisticNodeOperatorDetails(ProcessOperatorStatisticReq req,
			@PageableDefault(sort = {"END_TIME_"}, size = 10, direction = Sort.Direction.DESC) Pageable pageable) {
		if (StrUtil.isEmpty(req.getUserId())) {
			return ResultUtil.error(ResponseCodeEnum.ILLEGAL_PARAMETERS);
		}
		String processConfig = stringRedisTemplate.opsForValue()
				.get(ProcessConstant.PROCESS_NODE_ASSIGN_STATISTIC_REDIS_KEY);
		if (StrUtil.isEmpty(processConfig)) {
			//redis存储配置统计流程节点数据为空
			return ResultUtil.error(ResponseCodeEnum.MODEL_TASK_NOT_CONFIG);
		}
		Map<String, List<String>> modelConfigNodeMap = new HashMap<>();
		//配置流程节点非空，且格式为modelKey:SID:SID一个节点
		if (StrUtil.isNotEmpty(processConfig) && processConfig.indexOf(",") == -1) {
			//配置流程节点非空，且格式为modelKey:SID:SID
			if (processConfig.indexOf(":") != -1) {
				String key = processConfig.split(":")[0];
				List<String> values = Arrays.stream(processConfig.split(":")).skip(1).collect(Collectors.toList());
				if (values == null || values.size() == 0) {
					//配置流程节点非空，异常格式为modelKey:
					return ResultUtil.error(ResponseCodeEnum.MODEL_TASK_CONFIG_ERROR);
				} else {
					modelConfigNodeMap.put(key, values);
				}
			} else {
				//配置流程节点非空，且格式非modelKey:SID:SID
				return ResultUtil.error(ResponseCodeEnum.MODEL_TASK_CONFIG_ERROR);
			}

		} else {
			//配置流程节点非空，且格式为modelKey:SID:SID,modelKey:SID:SID多个节点
			modelConfigNodeMap = Optional.ofNullable(processConfig).map(x -> Arrays.stream(x.split(",")).collect(
					Collectors.toMap(k -> k.split(":")[0],
							v -> Arrays.stream(v.split(":")).skip(1).collect(Collectors.toList()), (x1, x2) -> x2)))
					.orElse(new HashMap<>());
		}
		if (StrUtil.isNotEmpty(req.getModelKey()) && !modelConfigNodeMap.containsKey(req.getModelKey())) {
			//选择的流程未配置统计节点
			return ResultUtil.error(ResponseCodeEnum.MODEL_TASK_NOT_CONFIG);
		}
		List<String> nodeSids = new ArrayList<>();
		List<String> configModelKeys = new ArrayList<>();
		if (StrUtil.isNotEmpty(req.getModelKey())) {
			//如果modelkey非空，则config中必包含该key
			configModelKeys.add(req.getModelKey());
			nodeSids = modelConfigNodeMap.get(req.getModelKey());
		} else {
			configModelKeys = modelConfigNodeMap.keySet().stream().collect(Collectors.toList());
			nodeSids = modelConfigNodeMap.entrySet().stream().map(x -> x.getValue()).flatMap(Collection::stream)
					.collect(Collectors.toList());
		}
		Page<StatisticProcessOperatorVO> statisticAssigneeVO = actHiActInstService
				.taskAssigneeDetailsByUserId(req, configModelKeys, nodeSids, pageable);
		List<StatisticProcessOperatorVO> content = statisticAssigneeVO.getContent();
		List<Model> models = repositoryService.createModelQuery().list();
		List<StatisticProcessOperatorVO> vos = new ArrayList<>();
		for (StatisticProcessOperatorVO vo : content) {
			StatisticProcessOperatorVO operatorVO = new StatisticProcessOperatorVO();
			models.stream().filter(x -> x.getKey().equals(vo.getModelKey())).findAny()
					.ifPresent(x -> operatorVO.setModelName(x.getName()));
			operatorVO.setTaskName(vo.getTaskName());
			operatorVO.setOperateTime(vo.getOperateTime());
			ProcessApplyEntity applyProcess = processApplyRepository.findByProcessInstanceId(vo.getProcessInstanceId());
			if (applyProcess != null) {
				operatorVO.setProcessTitle(applyProcess.getTitle());
			}
			vos.add(operatorVO);
		}
		Page<StatisticProcessOperatorVO> newPage = new PageImpl<StatisticProcessOperatorVO>(vos, pageable,
				statisticAssigneeVO.getTotalElements());
		return ResultUtil.success(newPage, ResponseCodeEnum.GET_SUCCESS);
	}
}
