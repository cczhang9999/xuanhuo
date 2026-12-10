package com.yabo.process.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.alibaba.fastjson.JSON;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.NativeHistoricProcessInstanceQuery;
import org.activiti.engine.impl.RepositoryServiceImpl;
import org.activiti.engine.impl.TaskServiceImpl;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.constant.ProcessConstant;
import com.yabo.process.entity.ActCopyTaskEntity;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.pagemodel.ProcessCopyModel;
import com.yabo.process.service.ActCopyTaskService;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.JumpTaskCmdService;
import com.yabo.util.ProcessUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 抄送任务管理接口
 *
 * @author haaland
 *
 */
@Api(value = "act copytask API", tags = "抄送任务管理接口")
@RestController
@RequestMapping("/actCopyTask")
public class ActCopyTaskController extends BaseController {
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
	private ActCopyTaskService actCopyTaskService;

	@Autowired
	private ActLogService actLogService;

	@Autowired
	private RuntimeService runtimeService;

	@OperLog(operModul = "抄送我的任务列表",operType = "抄送我的任务列表",operDesc = "抄送我的任务列表",operFlag=false)
	@ApiOperation("抄送我的任务列表")
	@GetMapping("/list")
	public Result copyTask(@RequestParam(required = false) String finished,
						   @RequestParam(required = false) String processInstanceId,
						   @RequestParam(required = false) String processDefinitionKey, @RequestParam(required = false) String title,
						   @RequestParam(required = false) String content, @RequestParam(required = false) String userName,
						   @RequestParam(required = false) String involveUserName, @RequestParam(required = false) String startTime,
						   @RequestParam(required = false) String endTime, @RequestParam(required = false) String detail,
						   @PageableDefault(sort = { "startTime" }, size = 10, direction = Direction.DESC) Pageable pageable) {
		StringBuffer sb = new StringBuffer();
		StringBuffer sbtotal = new StringBuffer();
		Map<String,Object> parameters = new HashMap<>();
		Optional<UserEntity> user = getUser();
		parameters.put("userId","%,"+user.get().getId()+",%");
		sb.append("select a.* from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id inner join act_copy_task c on a.PROC_INST_ID_=c.process_instance_id " +
				"where c.user_ids like #{userId}");
		sbtotal.append("select count(1) from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id inner join act_copy_task c on a.PROC_INST_ID_=c.process_instance_id " +
				"where c.user_ids like #{userId}");
		if (StringUtils.isNotBlank(finished)) {
			if (ProcessConstant.UNFINISHED.equals(finished)) {
				sb.append(" and a.END_TIME_ is null");
				sbtotal.append(" and a.END_TIME_ is null");
			} else {
				sb.append(" and a.END_TIME_ is not null");
				sbtotal.append(" and a.END_TIME_ is not null");
			}
		}
		if (StringUtils.isNotBlank(processInstanceId)) {
			sb.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
			sbtotal.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
			parameters.put("processInstanceId", "%"+processInstanceId+"%");
		}
		if (StringUtils.isNotBlank(processDefinitionKey)) {
			sb.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
			sbtotal.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
			parameters.put("processDefinitionKey", processDefinitionKey);
		}
		if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
			sb.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
			sbtotal.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
			parameters.put("startTime", startTime);
			parameters.put("endTime", endTime);
		}else if(StringUtils.isNotBlank(content)){
			LocalDateTime localDateTime = LocalDateTime.now();
			DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			endTime = df.format(localDateTime);
			startTime = df.format(localDateTime.minusMonths(3));
			sb.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
			sbtotal.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
			parameters.put("startTime", startTime);
			parameters.put("endTime", endTime);
		}

		if (StringUtils.isNotBlank(title)) {// 按表单标题查询流程
			sb.append(" and b.title like #{title}");
			sbtotal.append(" and b.title like #{title}");
			parameters.put("title", "%"+title+"%");
		}

		if (StringUtils.isNotBlank(content)) {// 按表单内容查询流程
			sb.append(" and b.detail like #{content}");
			sbtotal.append(" and b.detail like #{content}");
			parameters.put("content", "%"+content+"%");
		}

		if (StringUtils.isNotBlank(userName)) {
			sb.append(" and b.user_name like #{userName}");
			sbtotal.append(" and b.user_name like #{userName}");
			parameters.put("userName", "%"+userName+"%");
		}

		if (StringUtils.isNotBlank(detail)) {

			sb.append("  and (");
			sbtotal.append("  and (");
			String[] detailArr = detail.split(",");

			for (int i = 0; i < detailArr.length; i++) {
				if (i == 0) {
					sb.append(" b.key_word like #{detail"+i+"} ");
					sbtotal.append(" b.key_word like #{detail"+i+"} ");
					parameters.put("detail"+i,"%"+detailArr[i]+"%");
				}
				else {
					sb.append(" or b.key_word like #{detail"+i+"} ");
					sbtotal.append(" or b.key_word like #{detail"+i+"} ");
					parameters.put("detail"+i,"%"+detailArr[i]+"%");
				}
			}
			sb.append(" ) ");
			sbtotal.append(" ) ");

		}
		sb.append(" order by a.START_TIME_ DESC");

		List<ProcessCopyModel> list = new ArrayList<ProcessCopyModel>();

		NativeHistoricProcessInstanceQuery query = historyService.createNativeHistoricProcessInstanceQuery().sql(sb.toString());
		NativeHistoricProcessInstanceQuery countQuery = historyService.createNativeHistoricProcessInstanceQuery().sql(sbtotal.toString());
		for (String parameterName : parameters.keySet()) {
			query.parameter(parameterName, parameters.get(parameterName));
			countQuery.parameter(parameterName, parameters.get(parameterName));
		}

		List<HistoricProcessInstance> processInstancesHistory = query.listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());

		list = convertEntityToModel(processInstancesHistory);
		long count = countQuery.count();
		list = list.stream().map(obj -> {
			Set<String> tasks = Optional
					.ofNullable(taskService.createTaskQuery().processInstanceId(obj.getProcessInstanceid()).list())
					.map(tks -> tks.stream().map(Task::getName).collect(Collectors.toSet()))
					.orElse(new HashSet<String>());
			if (tasks.size() > 0)
				obj.setCurrentTaskName(StringUtils.join(tasks, ","));

			ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionId(obj.getProcessDefinitionId()).singleResult();
			obj.setProcessDefinitionKey(processDefinition.getKey());
			obj.setProcessDefinitionName(processDefinition.getName());
			return obj;
		}).collect(Collectors.toList());
		Page<ProcessCopyModel> processPage = new PageImpl<ProcessCopyModel>(list, pageable, count);
		return ResultUtil.success(processPage, ResponseCodeEnum.GET_SUCCESS);
	}

	/**
	 * 模型转换
	 *
	 * @param <T>
	 * @param objList
	 * @return
	 */

	private <T> List<ProcessCopyModel> convertEntityToModel(List<T> objList) {
		if (objList == null || objList.size() == 0)
			return new ArrayList<ProcessCopyModel>();
		List<ProcessCopyModel> list = objList.stream().map(obj -> {
			ProcessCopyModel processModel = null;
			HistoricProcessInstance processInstance = (HistoricProcessInstance) obj;
			ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(processInstance.getId());
			if (processApply == null) {
				logger.info("流程模型转换错误，流程ID为" + processInstance.getId() + "的记录不存在！");
				throw new RuntimeException("流程模型转换错误，流程ID为" + processInstance.getId() + "的记录不存在！");
			}
			ActCopyTaskEntity actCopyTask = actCopyTaskService.findByProcessInstanceId(processInstance.getId());
			if (actCopyTask == null) {
				logger.info("抄送流程模型转换错误，流程ID为" + processInstance.getId() + "的记录不存在！");
				throw new RuntimeException("抄送流程模型转换错误，流程ID为" + processInstance.getId() + "的记录不存在！");
			}
			processModel = new ProcessCopyModel(processApply.getTitle(), processInstance.getId(),
					processInstance.getId(), processInstance.getProcessDefinitionId(),
					processInstance.getProcessDefinitionKey(), processInstance.getProcessDefinitionName(),
					processInstance.getStartTime(), processInstance.getBusinessKey(), "", processApply,
					processInstance.getEndTime() == null ? false : true, actCopyTask);
			return processModel;
		}).collect(Collectors.toList());
		return list;
	}

	@OperLog(operModul = "抄送任务-修改任务状态",operType = "修改成已读",operDesc = "修改任务状态")
	@ApiOperation(value = "修改抄送任务状态")
	@PostMapping(value = "/modifyRead")
	public Result modifyRead(@RequestParam(required = true) String id) {
		ActCopyTaskEntity actCopyTask=actCopyTaskService.findById(id);
		if(ObjectUtils.isEmpty(actCopyTask)){
			return  ResultUtil.error(ResponseCodeEnum.COPY_TASK_NOT_EXISTS);
		}
		Optional<UserEntity> user=getUser();
		actCopyTask.setReadFlag(1);
		actCopyTask.setReadTime(new Date());
		actCopyTask.setRemark("已读");
		actCopyTask.setReadUserId(user.get().getId());
		actCopyTaskService.save(actCopyTask);
		return  ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}

	/**
	 * 结束流程用的
	 *
	 * @param dkey        processApplyEntity的type
	 * @param businessKey processApplyEntity的id
	 */
	@OperLog(operModul = "我的流程-结束流程",operType = "结束流程",operDesc = "结束流程")
	@ApiOperation("结束流程")
	@PostMapping("/endProcess")
	public Result endProcess(String dkey, String businessKey) {

		if (null != businessKey) {

			HistoricProcessInstance processInstanceId = historyService.createHistoricProcessInstanceQuery()
					.processInstanceBusinessKey(businessKey).singleResult();

			Task task = taskService.createTaskQuery().processInstanceId(processInstanceId.getId()).singleResult();

			if (null != task) {

				TaskServiceImpl taskServiceImpl = (TaskServiceImpl) taskService;

				// 直接跳转到结束

				String eventActivityId = getEndEventActivityId(dkey);

				taskServiceImpl.getCommandExecutor()
						.execute(new JumpTaskCmdService(task.getExecutionId(), eventActivityId));

				try {
					String assignee = task.getAssignee();
					String taskDefinitionKey = task.getTaskDefinitionKey();
					String params = "[{\"status\":\"验收\"},{\"id\":\"remark\",\"name\":\"描述\",\"value\":\"人工手动验收\"}]";
					// 下面是添加日志记录
					ActLogEntity actLog = new ActLogEntity();
					actLog.setUserId(assignee);
					Optional<UserEntity> user = userService.findById(assignee);
					actLog.setUserName(user.isPresent() ? user.get().getName() : "");
					actLog.setProcessInstanceId(processInstanceId.getId());
					actLog.setTaskDefinitionKey(taskDefinitionKey);
					actLog.setDetail(params);
					actLog.setOperateTime(new Date());
					actLogService.save(actLog);
				} catch (Exception e) {
					e.printStackTrace();
					logger.info("系统定时审批验收失败" + task);
				}

			}

		}
		return ResultUtil.success(ResponseCodeEnum.EXECUTE_SUCCESS);

	}

	/**
	 * 结束流程用的
	 *
	 * @param processInstanceId processApplyEntity的id
	 */
	@OperLog(operModul = "我的流程-结束流程",operType = "结束流程",operDesc = "结束流程")
	@ApiOperation("结束流程")
	@PostMapping("/endRunProcessInstance")
	public Result endRunProcessInstance(String processInstanceId) {

		if (null != processInstanceId) {


			Task task = taskService.createTaskQuery().processInstanceId(processInstanceId).singleResult();

			ProcessApplyEntity processApplyEntity=processApplyService.findByProcessInstanceId(processInstanceId);

			if (null != task) {

				TaskServiceImpl taskServiceImpl = (TaskServiceImpl) taskService;

				// 直接跳转到结束

				String eventActivityId = getEndEventActivityId(processApplyEntity.getType());

				logger.info("--------------结束流程 eventActivityId:{}",eventActivityId);
				logger.info("--------------结束流程 task.getExecutionId():{}",task.getExecutionId());

				taskServiceImpl.getCommandExecutor()
						.execute(new JumpTaskCmdService(task.getExecutionId(), eventActivityId));

				try {
					Optional<UserEntity> optUser = getUser();
					String assignee = task.getAssignee();
					String taskDefinitionKey = task.getTaskDefinitionKey();
					String params = "[{\"status\":\"验收\"},{\"id\":\"remark\",\"name\":\"描述\",\"value\":\"人工手动结束，操作人：" + optUser.get().getName() + "\"}]";
					// 下面是添加日志记录
					ActLogEntity actLog = new ActLogEntity();
					actLog.setUserId(assignee);
					Optional<UserEntity> user = userService.findById(assignee);
					actLog.setUserName(user.isPresent() ? user.get().getName() : "");
					actLog.setProcessInstanceId(processInstanceId);
					actLog.setTaskDefinitionKey(taskDefinitionKey);
					actLog.setDetail(params);
					actLog.setOperateTime(new Date());
					actLogService.save(actLog);
				} catch (Exception e) {

					Optional<UserEntity> user = this.getUser();
					runtimeService.deleteProcessInstance(processInstanceId, "结束" );
					Map<String, Object> ret = new HashMap<String, Object>();
					ret.put("userId", user.get().getId());
					//修改排班消息推送状态为终止
					// ProcessUtil.deleteProcessAllocationHistory(user.get(),processInstanceId);
					return ResultUtil.success(ret, ResponseCodeEnum.TERMINATE_SUCCESS);


					//e.printStackTrace();
					//logger.info("系统定时审批验收失败" + task);
				}

			}

		}
		return ResultUtil.success(ResponseCodeEnum.EXECUTE_SUCCESS);

	}

	/**
	 * 查找结束节点
	 * @param dkey
	 * @return
	 */
	public String getEndEventActivityId(String dkey) {

		String endActivityId = null;

		List<ActivityImpl> allActivities = getAllActivities(dkey);

		for (ActivityImpl activity : allActivities) {

			String type = activity.getProperty("type").toString();

			if (type.equals("endEvent")) {

				endActivityId = activity.getId();

				break;

			}

		}

		return endActivityId;

	}

	private static Map<String, List<ActivityImpl>> processActivitiMap = new HashMap<>();

	public List<ActivityImpl> getAllActivities(String dkey) {

		List<ActivityImpl> activities = processActivitiMap.get(dkey);

		if (activities == null) {

			// ProcessDefinition definition =
			// repositoryService.createProcessDefinitionQuery().processDefinitionKey(dkey).singleResult();
			ProcessDefinition definition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(dkey)
					.latestVersion().singleResult();

			ProcessDefinitionEntity processDefinition = (ProcessDefinitionEntity) ((RepositoryServiceImpl) repositoryService)

					.getDeployedProcessDefinition(definition.getId());

			// 获取所有的activity

			activities = processDefinition.getActivities();

			processActivitiMap.put(dkey, activities);

		}

		return activities;

	}
}
