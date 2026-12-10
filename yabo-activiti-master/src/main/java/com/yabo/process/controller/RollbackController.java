package com.yabo.process.controller;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.constant.ProcessConstant;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.entity.ProcessDelegateUserEntity;
import com.yabo.process.pagemodel.ProcessModel;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.service.ProcessDelegateUserService;
import com.yabo.system.entity.ProjectEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.*;
import com.yabo.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.NativeHistoricProcessInstanceQuery;
import org.activiti.engine.impl.form.DefaultStartFormHandler;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Api(value = "activiti API", tags = "回滚任务接口")
@RestController
@RequestMapping("/rollback")
public class RollbackController extends BaseController {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private TaskService taskService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private ProcessApplyService processApplyService;
	@Autowired
	private HistoryService historyService;
	@Autowired
	private ProcessDelegateUserService processDelegateUserService;
	@Autowired
	private GroupService groupService;

	@ApiOperation("回滚列表")
	@GetMapping("/list")
	public Result getRollbackList(@RequestParam(required = false) String finished,
								  @RequestParam(required = false) String processInstanceId,
								  @RequestParam(required = false) String processDefinitionKey,
								  @RequestParam(required = false) String title,
								  @RequestParam(required = false) String text,
								  @RequestParam(required = false) Date startTime,
								  @RequestParam(required = false) Date endTime,
								  @PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) {
		String userId = getUser().get().getId();
		StringBuilder sb = new StringBuilder();
		StringBuilder sbTotal = new StringBuilder();
		sb.append("select a.* from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id")
				.append(" INNER join (select pp.proc_inst_id from process_publish_his pp group by pp.proc_inst_id) p ON a.PROC_INST_ID_ = p.proc_inst_id where 1=1");
		sbTotal.append("select count(1) from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id")
				.append(" INNER join (select pp.proc_inst_id from process_publish_his pp group by pp.proc_inst_id) p ON a.PROC_INST_ID_ = p.proc_inst_id where 1=1");;

		List<GroupEntity> userPermission = this.getUserPermission(userId);
		log.info("--------------userPermission:{}", JSON.toJSONString(userPermission));
		//用户无权限访问
		if(userPermission == null || userPermission.size() == 0){
			return ResultUtil.success(new PageImpl<ProcessModel>(new ArrayList<>(), pageable, 0), ResponseCodeEnum.GET_SUCCESS);
		}
		Map<String,Object> parameters = new HashMap<>();
		int i = 0;
		for (GroupEntity group : userPermission) {
			i ++ ;
			String env = group.getGroupName().contains("生产运维操作") ? "生产环境":"预发环境";
			String type = i == 1 ? " and (" : " or";
			if(group.getGroupName().contains("运维操作")){
				sb.append(type + " (b.type = '"+group.getModelKey()+"' and b.environment = '"+ env +"')");
				sbTotal.append(type + " (b.type = '"+group.getModelKey()+"' and b.environment = '"+ env +"')");
			}else{
				sb.append(type + " b.type = '"+group.getModelKey()+"'" );
				sbTotal.append(type + " b.type = '"+group.getModelKey()+"'" );
			}
		}
		sb.append(")" );
		sbTotal.append(")" );
		//流程是否结束查询
		if (StringUtils.isNotBlank(finished)) {
			if (ProcessConstant.UNFINISHED.equals(finished)) {
				sb.append(" and a.END_TIME_ is null");
				sbTotal.append(" and a.END_TIME_ is null");
			}else {
				sb.append(" and a.END_TIME_ is not null");
				sbTotal.append(" and a.END_TIME_ is not null");
			}
		}
		//流程ID查询
		if (StringUtils.isNotBlank(processInstanceId)) {
			sb.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
			sbTotal.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
			parameters.put("processInstanceId", "%"+processInstanceId+"%");
		}
		//流程模型查询
		if (StringUtils.isNotBlank(processDefinitionKey)) {
			sb.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
			sbTotal.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
			parameters.put("processDefinitionKey", processDefinitionKey);
		}
		//流程申请时间查询
		if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
			String startTimeStr = DateFormateUtil.parseDateToStr(DateFormateUtil.YYYY_MM_DD_HH_MM_SS, startTime);
			String endTimeStr = DateFormateUtil.parseDateToStr(DateFormateUtil.YYYY_MM_DD_HH_MM_SS, endTime);
			sb.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
			sbTotal.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
			parameters.put("startTime", startTimeStr);
			parameters.put("endTime", endTimeStr);
		}else{
			//默认查15天内
			String startDate = LocalDateTime.now().minusDays(15).format(DateTimeFormatter.ofPattern(DateFormateUtil.YYYY_MM_DD_HH_MM_SS));
			sb.append(" and a.START_TIME_ >= #{startDate}");
			sbTotal.append(" and a.START_TIME_ >= #{startDate}");
			logger.info("---------------------startDate:{}",startDate);
			parameters.put("startDate", startDate);
		}
		//按表单标题查询流程
		if (StringUtils.isNotBlank(title)) {
			sb.append(" and b.title like #{title}");
			sbTotal.append(" and b.title like #{title}");
			parameters.put("title", "%"+title+"%");
		}
		//按表单内容查询流程
		if (StringUtils.isNotBlank(text)) {
			sb.append(" and b.detail like #{text}");
			sbTotal.append(" and b.detail like #{text}");
			parameters.put("text", "%"+text+"%");
		}
		sb.append(" order by a.START_TIME_ DESC");
		log.info("========回滚列表 rollback list:[{}]============",sb.toString());
		List<ProcessModel> list = new ArrayList<ProcessModel>();

		NativeHistoricProcessInstanceQuery query = historyService.createNativeHistoricProcessInstanceQuery().sql(sb.toString());
		logger.info("--------------------回滚列表 query:{},{}",query,JSON.toJSONString(query));

		NativeHistoricProcessInstanceQuery countQuery = historyService.createNativeHistoricProcessInstanceQuery().sql(sbTotal.toString());
		for (String parameterName : parameters.keySet()) {
			logger.info("--------------------回滚列表 parameterName:{},{}",parameterName,JSON.toJSONString(parameterName));
			query.parameter(parameterName, parameters.get(parameterName));
			countQuery.parameter(parameterName, parameters.get(parameterName));
		}
		logger.info("--------------------回滚列表 query2:{},{}",query,JSON.toJSONString(query));
		logger.info("------------------pageable:{}，{}",pageable.getPageNumber() , pageable.getPageSize());
		List<HistoricProcessInstance> processInstancesHistory = query.listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());
		logger.info("--------------------回滚列表 processInstancesHistory:{}",JSON.toJSONString(processInstancesHistory));
		list = this.convertEntityToModel(processInstancesHistory);
		logger.info("--------------------回滚列表 list:{}",JSON.toJSONString(list));
		//
		list = list.stream().map(obj -> {
			Set<String> tasks = Optional.ofNullable(taskService.createTaskQuery().processInstanceId(obj.getProcessInstanceid()).list()).map(tks -> tks.stream().map(Task::getName).collect(Collectors.toSet())).orElse(new HashSet<String>());
			logger.info("--------------------回滚列表 tasks:{}",JSON.toJSONString(tasks));
			if (tasks.size() > 0)
				obj.setCurrentTaskName(StringUtils.join(tasks, ","));
			ProcessDelegateUserEntity processDelegateUserEntity = processDelegateUserService.findByProcessInstanceId(obj.getProcessInstanceid());
			if (processDelegateUserEntity != null) {
				obj.setDelegateUser(processDelegateUserEntity.getUserName());
			}
			ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(obj.getProcessDefinitionId()).singleResult();
			ProcessDefinitionEntity processDefinitionEntity = (ProcessDefinitionEntity) repositoryService.getProcessDefinition(processDefinition.getId());
			obj.setProcessDefinitionKey(processDefinition.getKey());
			obj.setProcessDefinitionName(processDefinition.getName());
			//新增formKey
			if (processDefinition.hasStartFormKey()) {
				DefaultStartFormHandler startFormHandler = (DefaultStartFormHandler) processDefinitionEntity.getStartFormHandler();
				String formKey = startFormHandler.getFormKey().getExpressionText();
				obj.setFormkey(formKey);
			}
			return obj;
		}).collect(Collectors.toList());
		logger.info("--------------------回滚列表 list2:{}",JSON.toJSONString(list));
		long count = countQuery.count();
		logger.info("--------------------回滚列表 count:{}",count);
		Page<ProcessModel> processPage = new PageImpl<ProcessModel>(list, pageable, count);
		return ResultUtil.success(processPage, ResponseCodeEnum.GET_SUCCESS);
	}

	@ApiOperation("根据流程实例获取回滚项目")
	@GetMapping("/getPublishProjectName")
	public Result getProjectName(String processInstanceId) {
		ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
		//设置流程启动表单参数
		String detail = processApplyEntity.getDetail();
		List<Object> detailJson = JSONArray.parseArray(detail);
		if (detailJson.size() == 1) {
			@SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
					.get(0);//开始节点
			for (Map<String, Object> map : detailListMap) {
				//获取发布项目信息
				if ("application".equals(map.get("id"))) {//获取发布项目信息
					List<ProjectEntity> jsonList = MapUtil.publishRollbackProject(map.get("children").toString());
					return ResultUtil.success(jsonList, ResponseCodeEnum.GET_SUCCESS);
				}
			}
		}
		return ResultUtil.success("获取失败", ResponseCodeEnum.ERROR);
	}

	@ApiOperation("按流程ID与项目查询回滚应用信息")
	@GetMapping("/taskInfo")
	public Result publishRollbackTask(String processInstanceId, String projectName) throws UnsupportedEncodingException {
		Optional<UserEntity> user = getUser();
		//如果中文乱码，线解决乱码
		Pattern p = Pattern.compile("[\u4e00-\u9fa5]");
		Matcher m = p.matcher(projectName);
		if (!m.find()) {
			projectName = new String(projectName.getBytes("ISO-8859-1"), "UTF-8");
			projectName = java.net.URLDecoder.decode(projectName, "UTF-8");
		}

		ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
		//设置流程启动表单参数
		String detail = processApplyEntity.getDetail();
		List<Object> detailJson = JSONArray.parseArray(detail);
		if (detailJson.size() == 1) {
			@SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
					.get(0);//开始节点
			for (Map<String, Object> map : detailListMap) {
				//获取发布信息
				if ("application".equals(map.get("id"))) {//获取发布信息

					List<Object> json = MapUtil.publishRollbackJson(map.get("children").toString(), projectName,processApplyEntity,user.get());
					return ResultUtil.success(json, ResponseCodeEnum.GET_SUCCESS);
				}
			}
		}
		return ResultUtil.success("获取失败", ResponseCodeEnum.ERROR);
	}

	/**
	 * 模型转换
	 *
	 * @param <T>
	 * @param objList
	 * @return
	 */
	private <T> List<ProcessModel> convertEntityToModel(List<T> objList) {
		if (objList == null || objList.size() == 0)
			return new ArrayList<ProcessModel>();
		List<ProcessModel> list = objList.stream().map(obj -> {
			ProcessModel processModel = null;
			HistoricProcessInstance processInstance = (HistoricProcessInstance) obj;
			ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(processInstance.getId());
			if (processApply == null) {
				throw new RuntimeException("流程模型转换错误，流程ID为" + processInstance.getId() + "的记录不存在！");
			}
			processModel = new ProcessModel(processApply.getTitle(),
					processInstance.getId(), processInstance.getId(),
					processInstance.getProcessDefinitionId(),
					processInstance.getProcessDefinitionKey(),
					processInstance.getProcessDefinitionName(),
					processInstance.getStartTime(), processInstance.getEndTime(),
					processInstance.getBusinessKey(), "", processApply,
					processInstance.getEndTime() != null
			);
			return processModel;
		}).collect(Collectors.toList());
		return list;
	}

	private List<GroupEntity> getUserPermission(String userId){
		List<String> groupNameList = new ArrayList<>();
		groupNameList.add("ZF应用发布-预发运维操作");
		groupNameList.add("ZF应用发布-生产运维操作");
		groupNameList.add("BW应用发布-发布人员操作");
		groupNameList.add("BAS应用发布流程-生产运维操作");
		groupNameList.add("BAS应用发布流程-预发运维操作");
		groupNameList.add("DC-ebpay应用发布流程-预发运维操作");
		groupNameList.add("DC-ebpay应用发布流程-生产运维操作");
		groupNameList.add("DC-nexus应用发布流程-预发运维操作");
		groupNameList.add("DC-nexus应用发布流程-生产运维操作");
		groupNameList.add("yibifu应用发布流程-生产运维操作");
		groupNameList.add("yibifu应用发布流程-预发运维操作");
		groupNameList.add("BIB应用发布流程-运维操作压测预发");
		groupNameList.add("BIB应用发布流程-运维操作生产");
		return groupService.findByModelKey(groupNameList,userId);
	}

	@ApiOperation("流程应用回滚")
	@PostMapping("/releaseJob")
	public Result releaseJob(@RequestBody List<OaRollbackVo> oaRollbackVos) {
		String resultMsg = CMDBUtil
				.postApiValue("publish-new-java", "/publish/rollback/oa/rollback", oaRollbackVos);
		return ResultUtil.success(resultMsg, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation("我的回滚列表")
	@GetMapping("/myList")
	public Result myList(@RequestParam(required = false) String jobName,
						 @RequestParam(required = false) String env,
						 @RequestParam(required = false) String processInstanceId,
						 @RequestParam(required = false) String batch,
						 @RequestParam(required = false) String version,
						 @RequestParam(required = false, defaultValue = "1") Integer current,
						 @RequestParam(required = false, defaultValue = "20") Integer size) {
		String userName = getUser().get().getName();
		String url = "/publish/rollback/oa/pageList?userName="+userName+"&current="+current+"&size="+size;
		if(StringUtils.isNotBlank(jobName)){
			url += "&appName="+jobName;
		}
		if(StringUtils.isNotBlank(env)){
			url += "&env="+env;
		}
		if(StringUtils.isNotBlank(processInstanceId)){
			url += "&processInstanceId="+processInstanceId;
		}
		if(StringUtils.isNotBlank(version)){
			url += "&version="+version;
		}
		if(StringUtils.isNotBlank(batch)){
			url += "&batch="+batch;
		}
		String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
		return ResultUtil.success(resultMsg, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation("回滚详情列表")
	@GetMapping("/detailList")
	public Result myList(@RequestParam String processInstanceId,
						 @RequestParam(required = false, defaultValue = "1") Integer current,
						 @RequestParam(required = false, defaultValue = "20") Integer size) {
		String url = "/publish/rollback/oa/pageList?processInstanceId="+processInstanceId+"&current="+current+"&size="+size;
		String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
		return ResultUtil.success(resultMsg, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation("查询项目")
	@GetMapping("/history/project")
	public Result projectList() {
		String resultMsg = CMDBUtil
				.getApiValue("publish-new-java", "/publish/rollback/allProject");
		return ResultUtil.success(resultMsg, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation("查询分组")
	@GetMapping("/history/group")
	public Result groupList(@RequestParam(name = "projectId", required = false) Integer projectId,
							@RequestParam(name = "environment", required = false) String environment) {
		String resultMsg = CMDBUtil
				.getApiValue("publish-new-java", "/publish/rollback/group?projectId="+projectId+"&environment="+this.convertValue(environment));
		return ResultUtil.success(resultMsg, ResponseCodeEnum.SUCCESS);
	}

	private String convertValue(String name){
		return StringUtils.isBlank(name) ? StringUtils.EMPTY : name;
	}

	@ApiOperation("回滚历史")
	@GetMapping("/history/list")
	public Result historyList(@RequestParam(required = false) String jobName,
							  @RequestParam(required = false) String env,
							  @RequestParam(required = false) String processInstanceId,
							  @RequestParam(required = false) String batch,
							  @RequestParam(required = false) String version,
							  @RequestParam(required = false) String projectId,
							  @RequestParam(required = false) String groupId,
							  @RequestParam(required = false) String userName,
							  @RequestParam(required = false, defaultValue = "1") Integer current,
							  @RequestParam(required = false, defaultValue = "20") Integer size) {
		String url = "/publish/rollback/oa/pageList?appName="+this.convertValue(jobName)+"&env="+this.convertValue(env)
				+"&processInstanceId="+this.convertValue(processInstanceId)+"&batch="+this.convertValue(batch)+"&userName="+this.convertValue(userName)
				+"&version="+this.convertValue(version)+"&projectId="+this.convertValue(projectId)+"&groupId="+this.convertValue(groupId)
				+"&current="+current+"&size="+size;
		String resultMsg = CMDBUtil
				.getApiValue("publish-new-java", url);
		return ResultUtil.success(resultMsg, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "查询回滚详情日志")
	@GetMapping("/queryDetailLog")
	public Result<String> queryDetailLog(
			@ApiParam(required = true, value = "id", example = "1") @RequestParam(name = "id") Integer id) {
		String url = "/publish/rollback/queryDetailLog?id="+id;
		String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
		return ResultUtil.success(resultMsg , ResponseCodeEnum.SUCCESS);
	}

	@SuppressWarnings("unchecked")
	@ApiOperation(value = "按环境统计报表", notes = "查询日期段需默认本月")
	@GetMapping("/publishReportByEnv")
	public Result<String> publishReportByEnv(
			@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate", required = false) String beginDate,
			@ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate", required = false) String endDate) {
		if (StringUtils.isNotEmpty(beginDate)&&StringUtils.isNotEmpty(endDate)) {
			String url = "/publish/rollback/oa/publishReportByEnv?beginDate="+beginDate+"&endDate="+endDate;
			String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
			return ResultUtil.success(resultMsg , ResponseCodeEnum.SUCCESS);
		}
		return ResultUtil.success(ResponseCodeEnum.DATE_CANNOT_NULL);
	}

	@ApiOperation(value = "按环境统计报表导出", notes = "查询日期段需默认本月")
	@GetMapping("/publishReportByEnvExcel")
	public void publishReportByEnvExcel(HttpServletResponse response,
			@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate") String beginDate,
			@ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate") String endDate) {
		if (StringUtils.isNotEmpty(beginDate)&&StringUtils.isNotEmpty(endDate)) {
			try {
				//按环境查询统计各类字段总数
				String url = "/publish/rollback/oa/publishReportByEnv?beginDate="+beginDate+"&endDate="+endDate;
				String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
				log.info("=========resultMsg:"+resultMsg);
				cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(resultMsg);
				int code = (Integer) jsonObject.get("code");
				List<ReprotStattisticsEnvExcelVo> updateSalesInfoDtos = new ArrayList<ReprotStattisticsEnvExcelVo>();
				if (code == 0) {
					cn.hutool.json.JSONArray voList = (cn.hutool.json.JSONArray) jsonObject.get("data");

					updateSalesInfoDtos = com.alibaba.fastjson.JSONObject.parseArray(voList.toString(), ReprotStattisticsEnvExcelVo.class);

				}
				if (updateSalesInfoDtos.size()>0) {
					for (int i =0;i<updateSalesInfoDtos.size();i++) {
						if (updateSalesInfoDtos.get(i).getEnvironment().equals(ProcessStatusConstant.UAT)) {
							updateSalesInfoDtos.get(i).setEnvironment(ProcessStatusConstant.UAT_CN);
						}
						if (updateSalesInfoDtos.get(i).getEnvironment().equals(ProcessStatusConstant.UAT02)) {
							updateSalesInfoDtos.get(i).setEnvironment(ProcessStatusConstant.YC_CN);
						}
						if (updateSalesInfoDtos.get(i).getEnvironment().equals(ProcessStatusConstant.PRD)) {
							updateSalesInfoDtos.get(i).setEnvironment(ProcessStatusConstant.PRD_CN);
						}

					}
				}

				//				List<ReprotStattisticsEnvExcelVo> voList =  reportStatisticsService.queryByEnv(beginDate, endDate);
				String[] columnNames = { "环境类型","发布操作数","回滚操作数","回滚占比"};
				String fileName = "环境统计";
				ExportExcelWrapper<ReprotStattisticsEnvExcelVo> util = new ExportExcelWrapper<>();
				util.exportExcel(fileName, fileName, columnNames, updateSalesInfoDtos, response, ExportExcelUtil.EXCEl_FILE_2007);
			}catch(Exception e) {
				log.error("=====publishReportByEnvExcel error======{}",e.getMessage());
			}
		}

	}


	@SuppressWarnings("unchecked")
	@ApiOperation(value = "按项目统计报表", notes = "查询日期段需默认本月")
	@GetMapping("/publishReportByProject")
	public Result<String> publishReportByProject(
			@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate", required = false) String beginDate,
			@ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate", required = false) String endDate,
			@RequestParam(name = "project", required = false) String project) {
		if (StringUtils.isNotEmpty(beginDate)&&StringUtils.isNotEmpty(endDate)) {
			String url = "/publish/rollback/oa/publishReportByProject?beginDate="+beginDate+"&endDate="+endDate+"&project="+project;
			String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
			return ResultUtil.success(resultMsg , ResponseCodeEnum.SUCCESS);
		}
		return ResultUtil.success(ResponseCodeEnum.DATE_CANNOT_NULL);

	}


	@ApiOperation(value = "按项目统计报表导出", notes = "查询日期段需默认本月")
	@GetMapping("/publishReportByProjectExcel")
	public void publishReportByProjectExcel(HttpServletResponse response,
			@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate") String beginDate,
			@ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate") String endDate,
			@ApiParam(required = false, value = "项目名;全部:空") @RequestParam(name = "project", required = false) String project) {
		if (StringUtils.isNotEmpty(beginDate)&&StringUtils.isNotEmpty(endDate)) {

			try {
				String url = "/publish/rollback/oa/publishReportByProject?beginDate="+beginDate+"&endDate="+endDate+"&project="+project;
				String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);

				log.info("=========resultMsg:"+resultMsg);
				cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(resultMsg);
				int code = (Integer) jsonObject.get("code");
				List<ReportStattisticsByProjectExcelVo> updateSalesInfoDtos = new ArrayList<ReportStattisticsByProjectExcelVo>();
				if (code == 0) {
					cn.hutool.json.JSONArray voList = (cn.hutool.json.JSONArray) jsonObject.get("data");

					updateSalesInfoDtos = com.alibaba.fastjson.JSONObject.parseArray(voList.toString(), ReportStattisticsByProjectExcelVo.class);

				}
				String[] columnNames = { "项目名称", "发布操作数","预发总数", "预发占比","生产总数","生产占比","后端总数","后端占比","前端总数","前端占比","回滚操作数", "回滚占比"};
				String fileName = "项目统计";
				ExportExcelWrapper<ReportStattisticsByProjectExcelVo> util = new ExportExcelWrapper<>();
				util.exportExcel(fileName, fileName, columnNames, updateSalesInfoDtos, response, ExportExcelUtil.EXCEl_FILE_2007);
			}catch(Exception e) {
				log.error("=====publishReportByProjectExcel error======{}",e.getMessage());
			}
		}

	}

	@SuppressWarnings("unchecked")
	@ApiOperation(value = "按类型统计报表", notes = "查询日期段需默认本月")
	@GetMapping("/publishReportByCategory")
	public Result<String> publishReportByCategory(
			@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate", required = false) String beginDate,
			@ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate", required = false) String endDate) {
		if (StringUtils.isNotEmpty(beginDate)&&StringUtils.isNotEmpty(endDate)) {
			String url = "/publish/rollback/oa/publishReportByCategory?beginDate="+beginDate+"&endDate="+endDate;
			String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
			return ResultUtil.success(resultMsg , ResponseCodeEnum.SUCCESS);
		}
		return ResultUtil.success(ResponseCodeEnum.DATE_CANNOT_NULL);
	}

	@ApiOperation(value = "按分类统计报表导出", notes = "查询日期段需默认本月")
	@GetMapping("/publishReportByCategoryExcel")
	public void publishReportByCategoryExcel(HttpServletResponse response,
			@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate") String beginDate,
			@ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate") String endDate) {
		if (StringUtils.isNotEmpty(beginDate)&&StringUtils.isNotEmpty(endDate)) {
			try {
				String url = "/publish/rollback/oa/publishReportByCategory?beginDate="+beginDate+"&endDate="+endDate;
				String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
				log.info("=========resultMsg:"+resultMsg);
				cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(resultMsg);
				int code = (Integer) jsonObject.get("code");
				List<ReprotStattisticsCategoryExcelVo> updateSalesInfoDtos = new ArrayList<ReprotStattisticsCategoryExcelVo>();
				if (code == 0) {
					cn.hutool.json.JSONArray voList = (cn.hutool.json.JSONArray) jsonObject.get("data");

					updateSalesInfoDtos = com.alibaba.fastjson.JSONObject.parseArray(voList.toString(), ReprotStattisticsCategoryExcelVo.class);

				}

				String[] columnNames = { "应用分类","发布操作数","回滚操作数","回滚占比"};
				String fileName = "类型统计";
				ExportExcelWrapper<ReprotStattisticsCategoryExcelVo> util = new ExportExcelWrapper<>();
				if (updateSalesInfoDtos.size()>0) {
					for (int i =0;i<updateSalesInfoDtos.size();i++) {
						if (updateSalesInfoDtos.get(i).getApplicationType().equals(ProcessStatusConstant.UAT)) {
							updateSalesInfoDtos.get(i).setApplicationType(ProcessStatusConstant.UAT_CN);
						}
						if (updateSalesInfoDtos.get(i).getApplicationType().equals(ProcessStatusConstant.UAT02)) {
							updateSalesInfoDtos.get(i).setApplicationType(ProcessStatusConstant.YC_CN);
						}
						if (updateSalesInfoDtos.get(i).getApplicationType().equals(ProcessStatusConstant.PRD)) {
							updateSalesInfoDtos.get(i).setApplicationType(ProcessStatusConstant.PRD_CN);
						}

					}
				}
				util.exportExcel(fileName, fileName, columnNames, updateSalesInfoDtos, response, ExportExcelUtil.EXCEl_FILE_2007);
			}catch(Exception e) {
				log.error("=====publishReportByEnvExcel error======{}",e.getMessage());
			}
		}

	}
	@SuppressWarnings("unchecked")
	@ApiOperation(value = "获取详情", notes = "获取详情")
	@GetMapping("/publishReportDetail")
	public Result<String> publishReportDetail(
			@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate", required = false) String beginDate,
			@ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate", required = false) String endDate,
			@RequestParam(name = "groupBy", required = false) String groupBy) {
		if (StringUtils.isNotEmpty(beginDate)&&StringUtils.isNotEmpty(endDate)&&StringUtils.isNotEmpty(groupBy)) {
			String url = "/publish/rollback/oa/publishReportDetail?beginDate="+beginDate+"&endDate="+endDate+"&groupBy="+groupBy;
			String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
			return ResultUtil.success(resultMsg , ResponseCodeEnum.SUCCESS);
		}
		return ResultUtil.success(ResponseCodeEnum.DATE_CANNOT_NULL);
	}
}
