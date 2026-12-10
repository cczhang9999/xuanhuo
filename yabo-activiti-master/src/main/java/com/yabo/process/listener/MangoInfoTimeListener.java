package com.yabo.process.listener;


import java.text.ParseException;
import java.text.SimpleDateFormat;

import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Collectors;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ManagementService;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.context.Context;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.TimerEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.PvmActivity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.activiti.engine.runtime.Execution;
import org.activiti.engine.task.IdentityLink;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.ObjectUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.FormService;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.MongoUtil;
import com.yabo.util.NotifyNodeUtil;
import com.yabo.util.NotifyStringUtil;
/**
 * 超时mango提示
 * @author haaland
 *
 */

public class MangoInfoTimeListener implements ExecutionListener {

	private Logger logger = LoggerFactory.getLogger(getClass());

	UserService userService = ApplicationContextUtil.getObject(UserService.class);
	GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
	FormService formService = ApplicationContextUtil.getObject(FormService.class);
	StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
	UserGroupRelationService userGroupRelationService = ApplicationContextUtil
			.getObject(UserGroupRelationService.class);
	HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();

	ManagementService managementService = ProcessEngines.getDefaultProcessEngine().getManagementService();

	private Expression targetCode;

	private Expression overTime;// 超时 分钟

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws ParseException {
//		String targetCodeValue = targetCode == null ? "" : (String) targetCode.getValue(execution);
//		int targetOverTime = overTime == null ? 60 : Integer.parseInt(overTime.getValue(execution).toString());
//		ExecutionEntity exe = (ExecutionEntity) execution;
//		Execution execution1 = ProcessEngines.getDefaultProcessEngine().getRuntimeService().createExecutionQuery()// 创建执行对象查询
//				.processInstanceId(execution.getProcessInstanceId())// 使用流程实例ID查询
//				.activityId(exe.getActivityId())// 当前活动的id，对应receiveTask.bpmn文件中的活动节点的id的属性值
//				.singleResult();
//		List<TimerEntity> teList = Context.getCommandContext().getJobEntityManager()
//				.findTimersByExecutionId(execution1.getId());
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// 小写的mm表示的是分钟
//		String gmt08DateTime = "";
//		for (TimerEntity timerEntity : teList) {
//			if (timerEntity.getProcessInstanceId().equals(execution.getProcessInstanceId())) {
//				String duedate = sdf.format(timerEntity.getDuedate());
//				if(timerEntity.getRepeat()==null) return;
//				String repeat = timerEntity.getRepeat().split("/")[1].replace("T", " ");
//				java.util.Date date = sdf.parse(repeat);
//				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//				dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+8"));
//				gmt08DateTime = dateFormat.format(date);
//				Date d1 = sdf.parse(duedate);
//				Date d2 = sdf.parse(repeat);
//				long diff = d1.getTime() - d2.getTime();
//				long days = diff / (1000 * 60);
//				if (days < targetOverTime) {
//					return;
//				}
//				break;
//			}
//
//		}
//
//		logger.info("------" + "targetCodeValue" + ":" + targetCodeValue);

//		ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();

//		Boolean mongoIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.mongo.open")
//				? StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.mongo.open")) ? false
//				: Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.mongo.open"))
//				: false;

//		Task task = processEngine.getTaskService().createTaskQuery().processInstanceId(execution.getProcessInstanceId())
//				.active().singleResult();
//
//		TaskEntity taskEntity = (TaskEntity) ProcessEngines.getDefaultProcessEngine().getTaskService().createTaskQuery()
//				.taskId(task.getId()).singleResult();
//
//		Map<String, Object> msgContent = getMessageContent(taskEntity, gmt08DateTime);
//
//		String notifyUrl = ConfigurationPrestrain.configurations.get("task.notify.url") + "?processInstanceId="
//				+ execution.getProcessInstanceId();
//
//		String content = (String) msgContent.get("content");// 通知消息
//
//		String uploadPath = msgContent.containsKey("uploadPath")
//				? ObjectUtils.isEmpty(msgContent.get("uploadPath")) ? "" : (String) msgContent.get("uploadPath")
//				: "";
//
//		if (mongoIsOpen) {
//			String msg = content + "审批链接:" + notifyUrl ;
//			String tc = ConfigurationPrestrain.configurations.get(targetCodeValue);
//			logger.info("------" + "tc" + ":" + tc);
//			if (StringUtils.isEmpty(tc))
//				throw new RuntimeException(targetCodeValue + "配置值未设置！");
//			MongoUtil.sendMsg(msg, tc, "2");
//
//			if (StringUtils.isNotBlank(uploadPath)) {
//				String[] filePaths = uploadPath.split(",");
//				for (String filePath : filePaths) {
//					if (filePath.toLowerCase().endsWith(".jpg") || filePath.toLowerCase().endsWith(".jpeg")
//							|| filePath.toLowerCase().endsWith(".png") || filePath.toLowerCase().endsWith(".gif")) {
//						MongoUtil.sendPic(filePath, tc, "2");
//					} else {
//						MongoUtil.sendDoc(filePath, tc, "2");
//					}
//				}
//
//			}
//		}
	}

	/**
	 * 获取消息发送内容
	 *
	 * @param delegateTask
	 * @return
	 */
	public Map<String, Object> getMessageContent(TaskEntity task, String repeat) {
		Set<String> gids = groupService.getAll().parallelStream().map(GroupEntity::getId).collect(Collectors.toSet());
		Set<String> uids = userService.getAll().parallelStream().map(UserEntity::getId).collect(Collectors.toSet());
		Map<String, Object> result = new HashMap<String, Object>();

		ExecutionEntity execution = task.getExecution();
		String processDefinitionKey = execution.getProcessDefinitionKey();
		List<IdentityLinkEntity> idls = task.getProcessInstance().getIdentityLinks();

		String assignee = task.getAssignee();
		Set<IdentityLink> identitys = task.getCandidates();

		Set<String> cUsers = new HashSet<String>();
//			Set<String> groupNames = new HashSet<String>();

		Set<String> candidateGroupIds = new HashSet<String>();
		Set<String> taskUserIds = new HashSet<String>();
		for (IdentityLink identity : identitys) {
			if (StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId())
					&& !StringUtils.equals(assignee, identity.getUserId())) {
				Optional<UserEntity> cUser = userService.findById(identity.getUserId());
				taskUserIds.add(identity.getUserId());
				if (cUser.isPresent())
					cUsers.add(cUser.get().getName());
			}
			if (StringUtils.isNotEmpty(identity.getGroupId())) {
				String groupId = identity.getGroupId();
				Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
				candidateGroupIds.add(groupId);
//					groupNames = ugs.parallelStream().filter(ug->gids.contains(ug.getGroupId())).map(ug->groupService.findById(ug.getGroupId()).getGroupName()).collect(Collectors.toSet());

				Set<UserEntity> users = ugs.parallelStream().filter(ug -> uids.contains(ug.getUserId()))
						.map(ug -> userService.findById(ug.getUserId())).filter(user -> user.isPresent())
						.map(user -> user.get()).collect(Collectors.toSet());
				users.forEach(user -> {
					if (!StringUtils.equals(user.getId(), assignee)) {
						taskUserIds.add(user.getId());
						cUsers.add(user.getName());
					}
				});
			}
		}

		Set<String> groupNames = candidateGroupIds.parallelStream().filter(cgid -> gids.contains(cgid))
				.map(gid -> groupService.findById(gid).getGroupName()).collect(Collectors.toSet());

		Map<String, VariableInstance> exeMap = execution.getVariableInstances();
		VariableInstance title = exeMap.get("processTitle");// 流程名称
		ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
		String processName = processDefinition.getName();

		if (title != null && StringUtils.isNotBlank(title.getTextValue())) {
			processName += "-" + title.getTextValue();
		}

		String gNames = String.join(",", groupNames);
		StringBuilder strBuilder = new StringBuilder();
		strBuilder.append("超时任务提醒：本任务已经超过预定审批时间，请尽快处理!");
		strBuilder.append("\n");
		strBuilder.append("本节点开始时间：" + repeat);
		strBuilder.append("\n");
		for (IdentityLinkEntity il : idls) {
			if (il.getType().equals("starter")) {
				String starterId = il.getUserId();
				Optional<UserEntity> startUser = userService.findById(starterId);
				strBuilder.append("流程申请人：");
				strBuilder.append(startUser.map(UserEntity::getName).orElse(""));
				strBuilder.append("\n");
			}
		}

		strBuilder.append("流程名称：");
		strBuilder.append(processName);
		strBuilder.append("\n");
		strBuilder.append("流程编号：");
		strBuilder.append(task.getProcessInstanceId());
		strBuilder.append("\n");
		strBuilder.append("当前任务节点：");
		if (StringUtils.isNotBlank(gNames)) {
			strBuilder.append(task.getName());
//				strBuilder.append(delegateTask.getName()+"  ("+gNames+")");
		} else {
			strBuilder.append(task.getName());
		}
		strBuilder.append("\n");
		strBuilder.append("当前任务审批组：");
		strBuilder.append(gNames);
		strBuilder.append("\n");
		strBuilder.append("-----------------------------------------------------------------");
		strBuilder.append("\n");
		if (StringUtils.isNoneBlank(assignee)) {
			strBuilder.append("当前任务受理人：");
			Optional<UserEntity> user = userService.findById(assignee);
			strBuilder.append("@");
			strBuilder.append(user.map(UserEntity::getName).orElse(""));
			strBuilder.append("\n");
		}

		if (identitys.size() > 0)
			strBuilder.append("当前任务候选人：");

		if (cUsers.size() > 0) {
			String userStr = StringUtils.join(cUsers, ",@");
			strBuilder.append("@");
			strBuilder.append(userStr);
			strBuilder.append("\n");
		}
		strBuilder.append("--------------------------表单信息--------------------------");
		strBuilder.append("\n");

		List<PvmTransition> transitions = execution.getActivity().getIncomingTransitions();
		List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(transitions, exeMap, task.getProcessInstanceId());

		for (PvmActivity source : sources) {// 开始，调整
			FormEntity form = formService.findByModelKeyAndNodeId(processDefinitionKey, source.getId());

			if ("sequential".equals(execution.getActivity().getProperty("multiInstance"))) {
				List<HistoricTaskInstance> historyTasks = historyService.createHistoricTaskInstanceQuery()
						.processInstanceId(task.getProcessInstanceId()).taskDefinitionKey(task.getTaskDefinitionKey())
						.orderByTaskCreateTime().desc().list();
				if (historyTasks.size() > 0) {
					form = formService.findByModelKeyAndNodeId(processDefinitionKey, task.getTaskDefinitionKey());
				}
			}

			JSONArray arr = form == null ? new JSONArray() : JSONArray.parseArray(form.getConfiguration());

			Boolean flag = true;
			for (Object obj : arr) {
				JSONObject json = (JSONObject) obj;
				if ("upload".equals(((String) json.get("type")))) {// 文件上传节点
					String idField = (String) json.get("idField");
					VariableInstance uploadInstance = exeMap.get(idField);
					String uploadPath = !ObjectUtils.isEmpty(uploadInstance)
							&& !"null".equals(uploadInstance.getTextValue())
							&& StringUtils.isNotBlank(uploadInstance.getTextValue()) ? uploadInstance.getTextValue()
							: "";
					result.put("uploadPath", uploadPath);
					continue;
				} else if ("environment".equals(((String) json.get("idField")))
						|| "releaseType".equals(((String) json.get("idField")))) {
					NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get((String) json.get("idField")),
							(String) json.get("name") + "：");
					flag = false;
				} else if ("array".equals(((String) json.get("type")))) {
					String idField = (String) json.get("idField");
					strBuilder.append((String) json.get("name"));
					strBuilder.append(":");
					strBuilder.append("|");
					strBuilder.append("\n");

					@SuppressWarnings("unchecked")
					List<Object> fieldArray = (List<Object>) json.get("children");

					VariableInstance comboInstance = exeMap.get(idField);
					if (comboInstance != null && !"null".equals(comboInstance.getTextValue())
							&& StringUtils.isNotBlank(comboInstance.getTextValue())) {
						JSONArray comboxArr = JSON.parseArray(comboInstance.getTextValue());
						for (Object cObj : comboxArr) {
							@SuppressWarnings("unchecked")
							List<Map<String, Object>> listMap = (List<Map<String, Object>>) cObj;
							listMap.stream().forEach(map -> {
								for (Object fieldObject : fieldArray) {
									@SuppressWarnings("unchecked")
									Map<String, Object> objMap = (Map<String, Object>) fieldObject;
									NotifyStringUtil.appendStr(strBuilder, map, (String) objMap.get("idField"),
											(String) objMap.get("name") + "：");
								}
							});
							strBuilder.append("*************\n");
						}
					}

					strBuilder.append("|");
					strBuilder.append("\n");
				} else {
					VariableInstance instance= exeMap.get((String) json.get("idField")+"label");
					if(instance!=null) {
						NotifyStringUtil.appendStr(strBuilder, instance,
								(String) json.get("name") + "：");
					}else {
						NotifyStringUtil.appendStr(strBuilder, exeMap.get((String) json.get("idField")),
								(String) json.get("name") + "：");
					}
				}
			}
			if (flag && exeMap.containsKey("environment")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("environment"), "上线环境：");
			}
			if (flag && exeMap.containsKey("releaseType")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("releaseType"), "发布类型：");
			}
		}

		strBuilder.append("-----------------------------------------------------------------");
		strBuilder.append("\n");

		String content = strBuilder.toString();

		result.put("userIds", taskUserIds);
		result.put("content", content);
		return result;
	}
}
