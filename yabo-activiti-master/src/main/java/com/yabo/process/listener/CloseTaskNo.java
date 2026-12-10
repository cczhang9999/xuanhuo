package com.yabo.process.listener;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.activiti.engine.ActivitiException;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.PvmActivity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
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
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.InlineKeyboardButton;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.response.SendResponse;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.TelegramTaskEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.FormService;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.TelegramTaskService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.BaseInfoEntity;
import com.yabo.system.entity.ConfigurationEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.BaseInfoService;
import com.yabo.system.service.ConfigurationService;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.MongoUtil;
import com.yabo.util.NotifyNodeUtil;
import com.yabo.util.NotifyStringUtil;
import com.yabo.util.TelegramBotUtil;
import com.yabo.vo.RobotApprovalMsg;

public class CloseTaskNo implements ExecutionListener{
	private Logger logger = LoggerFactory.getLogger(getClass());

	UserService userService = ApplicationContextUtil.getObject(UserService.class);
	GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
	FormService formService = ApplicationContextUtil.getObject(FormService.class);
	StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
	UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
	HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
	ConfigurationService configurationService = ApplicationContextUtil.getObject(ConfigurationService.class);

	private Expression type;
	private Expression chatCode;
	private Expression targetCode;
	private Expression envInfo;

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution delegateTask) {
		String typeV = type==null?"":(String) type.getValue(delegateTask);
		String chatCodeValue = chatCode==null?"":(String) chatCode.getValue(delegateTask);
		String targetCodeValue = targetCode==null?"":(String) targetCode.getValue(delegateTask);
		//	logger.info("------" + "typeV" + ":" +typeV);
		//	logger.info("------" + "chatCodeValue" + ":" +chatCodeValue);
		logger.info("------" + "targetCodeValue" + ":" +targetCodeValue);

		ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();
		Boolean mongoIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.mongo.open")?StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.mongo.open"))?false:Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.mongo.open")):false;
		Boolean telegramIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.telegram.open")?StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.telegram.open"))?false:Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.telegram.open")):false;
		Boolean imIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.im.open")?StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.im.open"))?false:Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.im.open")):false;

		Task task = processEngine.getTaskService().createTaskQuery().processInstanceId(delegateTask.getProcessInstanceId())
				.active().singleResult();

		TaskEntity taskEntity = (TaskEntity) ProcessEngines.getDefaultProcessEngine().getTaskService().createTaskQuery()
				.taskId(task.getId()).singleResult();

		Map<String, Object> msgContent = getMessageContent(taskEntity);

		String notifyUrl = ConfigurationPrestrain.configurations.get("task.notify.url")+"?processInstanceId="+delegateTask.getProcessInstanceId();

		String content = (String) msgContent.get("content");//通知消息

		String uploadPath = msgContent.containsKey("uploadPath")?ObjectUtils.isEmpty(msgContent.get("uploadPath"))?"":(String) msgContent.get("uploadPath"):"";

		@SuppressWarnings("unchecked")
		Set<String> taskUserIds = (Set<String>) msgContent.get("userIds");//私发消息人列表
		//	logger.info("------" + "mongoIsOpen" + ":" +mongoIsOpen);
//		if(mongoIsOpen) {
//			String msg = content + "审批链接:"+notifyUrl;
//			String tc_str = ConfigurationPrestrain.configurations.get(targetCodeValue);
//			//如果是有分环境（比如测试，预发，生成等环境，动态获取mango发送地址）
////			String envInfoValue=getEnvInfo(delegateTask);
////			if(StringUtils.isNotBlank(envInfoValue)) {
////				tc=envInfoValue;
////			}
//			if(StringUtils.isEmpty(tc_str)) {
//				tc_str=getMangoValue(targetCodeValue);
//			}
//			logger.info("------" + "tc_str" + ":" +tc_str);
//			if(StringUtils.isEmpty(tc_str)) throw new RuntimeException(targetCodeValue+"配置值未设置！");
//			String[] tc_Array=tc_str.split(",");//可能同时发送消息到多个群中，如果多个群，id用逗号隔开
//			for(String tc:tc_Array) {
//				MongoUtil.sendMsg(msg, tc, "2");
//				//MongoUtil.sendMsgButton(msg, tc, "2");
//				if(StringUtils.isNotBlank(uploadPath)) {
//					String[] filePaths = uploadPath.split(",");
//					for(String filePath: filePaths) {
//						if(filePath.toLowerCase().endsWith(".jpg") || filePath.toLowerCase().endsWith(".jpeg") || filePath.toLowerCase().endsWith(".png") || filePath.toLowerCase().endsWith(".gif")) {
//							MongoUtil.sendPic(filePath, tc, "2");
//						}else {
//							MongoUtil.sendDoc(filePath, tc, "2");
//						}
//					}
//
//				}
//			}
//		}


//		if(imIsOpen) {
//			ImUtil.sendMsg(getMessageImContent(task,notifyUrl),"2BLtygJnQWgiem_fIBFYGo",3);
//		}
		long chatId = ConfigurationPrestrain.configurations.get("close.task.telegram.bot.chatId")==null?0L:Long.valueOf(ConfigurationPrestrain.configurations.get("close.task.telegram.bot.chatId"));

		if(telegramIsOpen && chatId != 0L) {
			String token = ConfigurationPrestrain.configurations.get("close.task.telegram.bot.token")==null?"":ConfigurationPrestrain.configurations.get("close.task.telegram.bot.token");

//			TelegramBot bot = TelegramBotUtil.getBot(token);

			TelegramTaskEntity telegramTaskEntity = new TelegramTaskEntity();
			telegramTaskEntity.setToken(token);
			telegramTaskEntity.setChatId(chatId);

			telegramTaskEntity.setContent(content);

			Map<String, Object> agreeMap = new HashMap<String, Object>();
			agreeMap.put("taskId", delegateTask.getId());
			agreeMap.put("agree", true);
			String agreeStr = JSON.toJSONString(agreeMap);

			Map<String, Object> disAgreeMap = new HashMap<String, Object>();
			disAgreeMap.put("taskId", delegateTask.getId());
			disAgreeMap.put("agree", false);
			String disAgreeStr = JSON.toJSONString(disAgreeMap);

			//消息群组
			TelegramTaskService telegramTaskService = ApplicationContextUtil.getObject(TelegramTaskService.class);

			List<TelegramTaskEntity> telegramTasks = telegramTaskService.findByProcessInstanceIdAndChatIdOrderByCreateTimeDesc(delegateTask.getProcessInstanceId(), chatId);

			//发送文件
//			if(files!=null && files.length>0) {
//				Map<String, Object> downloadMap = new HashMap<String, Object>();
//				downloadMap.put("taskId", delegateTask.getId());
//				String downloadStr = JSON.toJSONString(downloadMap);
//				for(String file: files) {
//					TelegramBotUtil.sendFile(bot, chatId, file);
//				}
//			}

			Object uploadObject = ProcessEngines.getDefaultProcessEngine().getRuntimeService().getVariable(task.getExecutionId(), "upload");
			Object attachObject = ProcessEngines.getDefaultProcessEngine().getRuntimeService().getVariable(task.getExecutionId(), "attachFile");

			String key = chatId+"_"+delegateTask.getProcessInstanceId()+"_"+delegateTask.getId();

			//如果同一流程，同一任务之前有发送相同的审批消息，进行撤回
//			if(StringUtils.isNotBlank(redisTemplate.opsForValue().get(key))) {
//				TelegramBotUtil.deleteMessage(bot, chatId, Integer.parseInt(redisTemplate.opsForValue().get(key)));
//			}

			if(StringUtils.isBlank(typeV)) {
				InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
						new InlineKeyboardButton("网页审批").url(notifyUrl)
				});

				SendResponse sendResponse = null;

				//或取上一次该审批流程发送的消息ID
				if(telegramTasks.size()>0) {
					// 注释纸飞机消息
//					sendResponse = TelegramBotUtil.sendMessage(bot, chatId, content,inlineKeyboard, telegramTasks.get(0).getMessageId());
				}else {
//					sendResponse = TelegramBotUtil.sendMessage(bot, chatId, content,inlineKeyboard);
				}

				if(!ObjectUtils.isEmpty(sendResponse) && sendResponse.errorCode()==0) {
					int msgId = sendResponse.message().messageId();
					redisTemplate.opsForValue().set(key, String.valueOf(msgId), Duration.ofMinutes(10));//数据保存十分钟
				}
			}else {
				String[] msg = typeV.split(",");
				List<String> msgL = Arrays.asList(msg);

				if(msgL.contains("examine")) {
					Map<String, Object> downloadMap = new HashMap<String, Object>();
					downloadMap.put("taskId", delegateTask.getId());
					downloadMap.put("download", true);
					String downloadStr = JSON.toJSONString(downloadMap);
					InlineKeyboardMarkup inlineKeyboard = (ObjectUtils.isEmpty(uploadObject)||"null".equals(uploadObject)) &&(ObjectUtils.isEmpty(attachObject)||"null".equals(attachObject))?new InlineKeyboardMarkup(new InlineKeyboardButton[]{
							new InlineKeyboardButton("网页审批").url(notifyUrl),
							new InlineKeyboardButton("审批通过").callbackData(agreeStr),
							new InlineKeyboardButton("审批不通过").callbackData(disAgreeStr)
					}):new InlineKeyboardMarkup(new InlineKeyboardButton[]{
							new InlineKeyboardButton("网页审批").url(notifyUrl),
							new InlineKeyboardButton("审批通过").callbackData(agreeStr),
							new InlineKeyboardButton("审批不通过").callbackData(disAgreeStr),
							new InlineKeyboardButton("获取上传文件").callbackData(downloadStr)
					});

					// 注释纸飞机消息
//					SendResponse sendResponse = telegramTasks.size()>0?TelegramBotUtil.sendMessage(bot, chatId, content, inlineKeyboard, telegramTasks.get(0).getMessageId()):TelegramBotUtil.sendMessage(bot, chatId, content, inlineKeyboard);
//					if(!ObjectUtils.isEmpty(sendResponse) && sendResponse.errorCode()==0) {
//						int msgId = sendResponse.message().messageId();
//						redisTemplate.opsForValue().set(key, String.valueOf(msgId), Duration.ofMinutes(10));//数据保存十分钟
//						telegramTaskEntity.setProcessInstanceId(delegateTask.getProcessInstanceId());
//						telegramTaskEntity.setTaskId(delegateTask.getId());
//						telegramTaskEntity.setMessageId(sendResponse.message().messageId());
//						telegramTaskEntity.setStatus(ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
//						telegramTaskEntity.setCreateTime(LocalDateTime.now());
//						telegramTaskService.save(telegramTaskEntity);
//					}else {
//						logger.info("\n************************群消息发送失败信息****************************\n");
//						logger.info("消息发送是否成功："+String.valueOf(sendResponse.isOk()));
//						logger.info("\n");
//						logger.info("消息发送返回信息码："+String.valueOf(sendResponse.errorCode()));
//						logger.info("\n");
//						logger.info("消息发送返回描述："+sendResponse.description());
//						logger.info("\n");
//						logger.info(sendResponse.toString());
//						logger.info("\n****************************************************\n");
//					}

					//发送给审批人员消息
//					taskUserIds.parallelStream().map(uid->userService.findById(uid)).filter(user->user.isPresent()).filter(user->StringUtils.isNotBlank(user.get().getNo())).forEach(user->{
//						SendResponse privateSendResponse = TelegramBotUtil.sendMessage(bot, Long.valueOf(user.get().getNo()), content, inlineKeyboard);
//						if(!ObjectUtils.isEmpty(privateSendResponse) && privateSendResponse.errorCode()==0) {
//							TelegramTaskEntity telegramTask = new TelegramTaskEntity();
//							telegramTask.setMessageId(privateSendResponse.message().messageId());
//							telegramTask.setContent(content);
//							telegramTask.setToken(token);
//							telegramTask.setChatId(Long.valueOf(user.get().getNo()));
//							telegramTask.setProcessInstanceId(delegateTask.getProcessInstanceId());
//							telegramTask.setTaskId(delegateTask.getId());
//							telegramTask.setStatus(ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
//							telegramTask.setCreateTime(LocalDateTime.now());
//							telegramTaskService.save(telegramTask);
//						}else {
//							logger.info("\n************************个人消息发送失败信息****************************\n");
//							logger.info(user.map(UserEntity::getName).orElse(""));
//							logger.info("\n");
//							logger.info("消息发送是否成功："+String.valueOf(privateSendResponse.isOk()));
//							logger.info("\n");
//							logger.info("消息发送返回信息码："+String.valueOf(privateSendResponse.errorCode()));
//							logger.info("\n");
//							logger.info("消息发送返回描述："+privateSendResponse.description());
//							logger.info("\n");
//							logger.info(privateSendResponse.toString());
//							logger.info("\n****************************************************\n");
//						}
//					});
				}
			}
		}
	}

	/**
	 * 获取消息发送内容
	 * @param delegateTask
	 * @return
	 */
	public Map<String, Object> getMessageContent(TaskEntity task) {
		Map<String, Object> result = new HashMap<String, Object>();

		ExecutionEntity execution = task.getExecution();
		String processDefinitionKey = execution.getProcessDefinitionKey();
		List<IdentityLinkEntity> idls= task.getProcessInstance().getIdentityLinks();

		String assignee = task.getAssignee();
		Set<IdentityLink> identitys = task.getCandidates();

		Set<String> cUsers = new HashSet<String>();
//			Set<String> groupNames = new HashSet<String>();
		Set<String> gids = groupService.getAll().parallelStream().map(GroupEntity::getId).collect(Collectors.toSet());
		Set<String> uids = userService.getAll().parallelStream().map(UserEntity::getId).collect(Collectors.toSet());
		Set<String> candidateGroupIds = new HashSet<String>();
		Set<String> taskUserIds = new HashSet<String>();
		for(IdentityLink identity:identitys) {
			if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
				Optional<UserEntity> cUser = userService.findById(identity.getUserId());
				taskUserIds.add(identity.getUserId());
				if(cUser.isPresent()) cUsers.add(cUser.get().getName());
			}
			if(StringUtils.isNotEmpty(identity.getGroupId())) {
				String groupId = identity.getGroupId();
				Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
				candidateGroupIds.add(groupId);
//					groupNames = ugs.parallelStream().filter(ug->gids.contains(ug.getGroupId())).map(ug->groupService.findById(ug.getGroupId()).getGroupName()).collect(Collectors.toSet());

				Set<UserEntity> users = ugs.parallelStream().filter(ug->uids.contains(ug.getUserId())).map(ug->userService.findById(ug.getUserId()))
						.filter(user->user.isPresent())
						.map(user->user.get())
						.collect(Collectors.toSet());
				users.forEach(user->{
					if(!StringUtils.equals(user.getId(), assignee)) {
						taskUserIds.add(user.getId());
						cUsers.add(user.getName());
					}
				});
			}
		}

		Set<String> groupNames = candidateGroupIds.parallelStream().filter(cgid->gids.contains(cgid)).map(gid->groupService.findById(gid).getGroupName()).collect(Collectors.toSet());

		Map<String, VariableInstance> exeMap = execution.getVariableInstances();
		VariableInstance title = exeMap.get("processTitle");//流程名称
		ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
		String processName = processDefinition.getName();

		if(title!=null && StringUtils.isNotBlank(title.getTextValue())) {
			processName+="-"+title.getTextValue();
		}

		String gNames = String.join(",", groupNames);
		StringBuilder strBuilder = new StringBuilder();
		//流程驳回标题
		VariableInstance callBackInfo=exeMap.get("callBackInfo");
		if(callBackInfo!=null) {
			strBuilder.append(callBackInfo.getTextValue());
			strBuilder.append("\n");
			execution.removeVariable("callBackInfo");
		}
		for(IdentityLinkEntity il: idls) {
			if(il.getType().equals("starter")) {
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
		if(StringUtils.isNotBlank(gNames)) {
			strBuilder.append(task.getName());
//				strBuilder.append(delegateTask.getName()+"  ("+gNames+")");
		}else {
			strBuilder.append(task.getName());
		}
		strBuilder.append("\n");
		strBuilder.append("当前任务审批组：");
		strBuilder.append(gNames);
		strBuilder.append("\n");
		strBuilder.append("-----------------------------------------------------------------");
		strBuilder.append("\n");
		if(StringUtils.isNoneBlank(assignee)) {
			strBuilder.append("当前任务受理人：");
			Optional<UserEntity> user = userService.findById(assignee);
			strBuilder.append("@");
			strBuilder.append(user.map(UserEntity::getName).orElse(""));
			strBuilder.append("\n");
		}

		if(identitys.size()>0)
			strBuilder.append("当前任务候选人：");

		if(cUsers.size()>0) {
			String userStr = StringUtils.join(cUsers, ",@");
			strBuilder.append("@");
			strBuilder.append(userStr);
			strBuilder.append("\n");
		}
		strBuilder.append("--------------------------表单信息--------------------------");
		strBuilder.append("\n");

		List<PvmTransition> transitions = execution.getActivity().getIncomingTransitions();
		List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(transitions, exeMap, task.getProcessInstanceId());

		for(PvmActivity source: sources) {//开始，调整
			FormEntity form = formService.findByModelKeyAndNodeId(processDefinitionKey,source.getId());

			if("sequential".equals(execution.getActivity().getProperty("multiInstance"))) {
				List<HistoricTaskInstance> historyTasks = historyService.createHistoricTaskInstanceQuery().processInstanceId(task.getProcessInstanceId()).taskDefinitionKey(task.getTaskDefinitionKey()).orderByTaskCreateTime().desc().list();
				if(historyTasks.size()>0) {
					form = formService.findByModelKeyAndNodeId(processDefinitionKey, task.getTaskDefinitionKey());
				}
			}

			JSONArray arr = form==null?new JSONArray():JSONArray.parseArray(form.getConfiguration());

			Boolean flag = true;
			for(Object obj: arr) {
				JSONObject json = (JSONObject)obj;
				if("upload".equals(((String) json.get("type")))) {//文件上传节点
					String idField = (String) json.get("idField");
					VariableInstance uploadInstance = exeMap.get(idField);
					String uploadPath = !ObjectUtils.isEmpty(uploadInstance) && !"null".equals(uploadInstance.getTextValue()) && StringUtils.isNotBlank(uploadInstance.getTextValue())?uploadInstance.getTextValue():"";
					result.put("uploadPath", uploadPath);
					continue;
				}else if("environment".equals(((String) json.get("idField"))) ||"releaseType".equals(((String) json.get("idField")))||"projectCycle".equals(((String) json.get("idField")))||"category".equals(((String) json.get("idField")))) {
					NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get((String) json.get("idField")), (String) json.get("name")+"：");
					flag = false;
				}else if("array".equals(((String) json.get("type")))){
					String idField = (String) json.get("idField");
					strBuilder.append((String) json.get("name"));
					strBuilder.append(":");
					strBuilder.append("|");
					strBuilder.append("\n");

					@SuppressWarnings("unchecked")
					List<Object> fieldArray = (List<Object>) json.get("children");

					VariableInstance comboInstance = exeMap.get(idField);
					if(comboInstance!=null && !"null".equals(comboInstance.getTextValue()) && StringUtils.isNotBlank(comboInstance.getTextValue())) {
						JSONArray comboxArr = JSON.parseArray(comboInstance.getTextValue());
						for (Object cObj : comboxArr) {
							@SuppressWarnings("unchecked")
							List<Map<String, Object>> listMap = (List<Map<String, Object>>)cObj;
							listMap.stream().forEach(map->{
								for(Object fieldObject : fieldArray) {
									@SuppressWarnings("unchecked")
									Map<String, Object> objMap = (Map<String, Object>)fieldObject;
									NotifyStringUtil.appendStr(strBuilder, map, (String)objMap.get("idField"), (String)objMap.get("name")+"：");
								}
							});
							strBuilder.append("*************\n");
						}
					}

					strBuilder.append("|");
					strBuilder.append("\n");
				}else {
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
			if(flag && exeMap.containsKey("environment")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("environment"), "上线环境：");
			}
			if(flag && exeMap.containsKey("releaseType")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("releaseType"), "发布类型：");
			}
			if(flag && exeMap.containsKey("projectCycle")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("projectCycle"), "项目：");
			}
			if(flag && exeMap.containsKey("category")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("category"), "平台：");
			}
		}

		strBuilder.append("-----------------------------------------------------------------");
		strBuilder.append("\n");

		String content = strBuilder.toString();

		result.put("userIds", taskUserIds);
		result.put("content", content);
		return result;
	}

	/**
	 * 获取消息发送内容
	 * @param delegateTask
	 * @return
	 */
	public String getMessageImContent(TaskEntity task,String notifyUrl) {
		RobotApprovalMsg robotApprovalMsg=new RobotApprovalMsg();
		Map<String, Object> result = new HashMap<String, Object>();
		Map<String, Object> mentionedInfo = new HashMap<String, Object>();
		ExecutionEntity execution = task.getExecution();
		String processDefinitionKey = execution.getProcessDefinitionKey();
		List<IdentityLinkEntity> idls= task.getProcessInstance().getIdentityLinks();
		//设置流程实例id为审批消息id
		robotApprovalMsg.setApprovalId(task.getId());
		robotApprovalMsg.setApprovalUrl(notifyUrl);
		robotApprovalMsg.setExtra("");
		String assignee = task.getAssignee();
		Set<IdentityLink> identitys = task.getCandidates();

		Set<String> cUsers = new HashSet<String>();
		Set<String> cNos = new HashSet<String>();
//			Set<String> groupNames = new HashSet<String>();
		Set<String> gids = groupService.getAll().parallelStream().map(GroupEntity::getId).collect(Collectors.toSet());
		Set<String> uids = userService.getAll().parallelStream().map(UserEntity::getId).collect(Collectors.toSet());
		Set<String> candidateGroupIds = new HashSet<String>();
		Set<String> taskUserIds = new HashSet<String>();
		for(IdentityLink identity:identitys) {
			if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
				Optional<UserEntity> cUser = userService.findById(identity.getUserId());
				taskUserIds.add(identity.getUserId());
				if(cUser.isPresent()) cUsers.add(cUser.get().getName());
				if(cUser.isPresent()) cNos.add(cUser.get().getStaff_uid());

			}
			if(StringUtils.isNotEmpty(identity.getGroupId())) {
				String groupId = identity.getGroupId();
				Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
				candidateGroupIds.add(groupId);
//					groupNames = ugs.parallelStream().filter(ug->gids.contains(ug.getGroupId())).map(ug->groupService.findById(ug.getGroupId()).getGroupName()).collect(Collectors.toSet());

				Set<UserEntity> users = ugs.parallelStream().filter(ug->uids.contains(ug.getUserId())).map(ug->userService.findById(ug.getUserId()))
						.filter(user->user.isPresent())
						.map(user->user.get())
						.collect(Collectors.toSet());
				users.forEach(user->{
					if(!StringUtils.equals(user.getId(), assignee)) {
						taskUserIds.add(user.getId());
						cUsers.add(user.getName());
						cNos.add(user.getStaff_uid());
					}
				});
			}
		}

		Set<String> groupNames = candidateGroupIds.parallelStream().filter(cgid->gids.contains(cgid)).map(gid->groupService.findById(gid).getGroupName()).collect(Collectors.toSet());

		Map<String, VariableInstance> exeMap = execution.getVariableInstances();
		VariableInstance title = exeMap.get("processTitle");//流程名称
		ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
		String processName = processDefinition.getName();

		if(title!=null && StringUtils.isNotBlank(title.getTextValue())) {
			processName+="-"+title.getTextValue();
		}

		String gNames = String.join(",", groupNames);
		StringBuilder strBuilder = new StringBuilder();
		for(IdentityLinkEntity il: idls) {
			if(il.getType().equals("starter")) {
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
		if(StringUtils.isNotBlank(gNames)) {
			strBuilder.append(task.getName());
//				strBuilder.append(delegateTask.getName()+"  ("+gNames+")");
		}else {
			strBuilder.append(task.getName());
		}
		strBuilder.append("\n");
		strBuilder.append("当前任务审批组：");
		strBuilder.append(gNames);
		strBuilder.append("\n");
//		strBuilder.append("----------------------------------------");
//		strBuilder.append("\n");
//		if(StringUtils.isNoneBlank(assignee)) {
//			strBuilder.append("当前任务受理人：");
//			Optional<UserEntity> user = userService.findById(assignee);
//			strBuilder.append("@");
//			strBuilder.append(user.map(UserEntity::getName).orElse(""));
//			strBuilder.append("\n");
//		}

//		if(identitys.size()>0)
//			strBuilder.append("当前任务候选人：");
//		

//		if(cUsers.size()>0) {
//			String userStr = StringUtils.join(cUsers, ",@");
//			strBuilder.append("@");
//			strBuilder.append(userStr);
//			strBuilder.append("\n");
//		}

		String[] strs = cNos.toArray(new String[cNos.size()]);
		robotApprovalMsg.setCandidateIdList(strs);
		mentionedInfo.put("type", "2");
		mentionedInfo.put("userIdList", strs);
		mentionedInfo.put("mentionedContent", "有人@你");
		robotApprovalMsg.setMentionedInfo(mentionedInfo);
		strBuilder.append("----------------表单信息---------------");
		strBuilder.append("\n");

		List<PvmTransition> transitions = execution.getActivity().getIncomingTransitions();
		List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(transitions, exeMap, task.getProcessInstanceId());

		for(PvmActivity source: sources) {//开始，调整
			FormEntity form = formService.findByModelKeyAndNodeId(processDefinitionKey,source.getId());

			if("sequential".equals(execution.getActivity().getProperty("multiInstance"))) {
				List<HistoricTaskInstance> historyTasks = historyService.createHistoricTaskInstanceQuery().processInstanceId(task.getProcessInstanceId()).taskDefinitionKey(task.getTaskDefinitionKey()).orderByTaskCreateTime().desc().list();
				if(historyTasks.size()>0) {
					form = formService.findByModelKeyAndNodeId(processDefinitionKey, task.getTaskDefinitionKey());
				}
			}

			JSONArray arr = form==null?new JSONArray():JSONArray.parseArray(form.getConfiguration());

			Boolean flag = true;
			for(Object obj: arr) {
				JSONObject json = (JSONObject)obj;
				if("upload".equals(((String) json.get("type")))) {//文件上传节点
					String idField = (String) json.get("idField");
					VariableInstance uploadInstance = exeMap.get(idField);
					String uploadPath = !ObjectUtils.isEmpty(uploadInstance) && !"null".equals(uploadInstance.getTextValue()) && StringUtils.isNotBlank(uploadInstance.getTextValue())?uploadInstance.getTextValue():"";
					result.put("uploadPath", uploadPath);
					continue;
				}else if("environment".equals(((String) json.get("idField"))) ||"releaseType".equals(((String) json.get("idField")))||"projectCycle".equals(((String) json.get("idField")))||"category".equals(((String) json.get("idField")))) {
					NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get((String) json.get("idField")), (String) json.get("name")+"：");
					flag = false;
				}else if("array".equals(((String) json.get("type")))){
					String idField = (String) json.get("idField");
					strBuilder.append((String) json.get("name"));
					strBuilder.append(":");
					strBuilder.append("|");
					strBuilder.append("\n");

					@SuppressWarnings("unchecked")
					List<Object> fieldArray = (List<Object>) json.get("children");

					VariableInstance comboInstance = exeMap.get(idField);
					if(comboInstance!=null && !"null".equals(comboInstance.getTextValue()) && StringUtils.isNotBlank(comboInstance.getTextValue())) {
						JSONArray comboxArr = JSON.parseArray(comboInstance.getTextValue());
						for (Object cObj : comboxArr) {
							@SuppressWarnings("unchecked")
							List<Map<String, Object>> listMap = (List<Map<String, Object>>)cObj;
							listMap.stream().forEach(map->{
								for(Object fieldObject : fieldArray) {
									@SuppressWarnings("unchecked")
									Map<String, Object> objMap = (Map<String, Object>)fieldObject;
									NotifyStringUtil.appendStr(strBuilder, map, (String)objMap.get("idField"), (String)objMap.get("name")+"：");
								}
							});
							strBuilder.append("*************\n");
						}
					}

					strBuilder.append("|");
					strBuilder.append("\n");
				}else {
					//NotifyStringUtil.appendStr(strBuilder, exeMap.get((String) json.get("idField")), (String) json.get("name")+"：");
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
			if(flag && exeMap.containsKey("environment")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("environment"), "上线环境：");
			}
			if(flag && exeMap.containsKey("releaseType")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("releaseType"), "发布类型：");
			}
			if(flag && exeMap.containsKey("projectCycle")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("projectCycle"), "项目：");
			}
			if(flag && exeMap.containsKey("category")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("category"), "平台：");
			}
		}

		//strBuilder.append("----------------------------------------");
		//strBuilder.append("\n");

		String content = strBuilder.toString();
		robotApprovalMsg.setContent(content);
		result.put("userIds", taskUserIds);
		result.put("content", content);
		return JSONObject.toJSONString(robotApprovalMsg);
	}


	/**
	 * 获取不同环境的mango发送地址
	 * @param delegateTask
	 * @return
	 */
	public String getEnvInfo(DelegateTask delegateTask) {
		if(envInfo==null) {
			return null;
		}
		List<String> expresses = Optional.ofNullable(envInfo).map(lab->Arrays.asList(String.valueOf(envInfo.getValue(delegateTask)).split(",")))
				.orElseThrow(()->new ActivitiException("该任务结点未设置动态部署环境mango发送消息分配条件！"));
		TaskEntity task = (TaskEntity)delegateTask;
		ExecutionEntity execution = task.getExecution();
		List<String> expList = expresses.stream().map(exrpess->Optional.ofNullable(delegateTask.getVariable(exrpess))
				.map(exp->String.valueOf(exp)).orElseThrow(()->new ActivitiException("该任务结点未设置动态部署环境mango发送消息分配条件！"))).collect(Collectors.toList());
		String baseName = StringUtils.join(expList, "-");
		String code = execution.getProcessDefinitionKey();
		BaseInfoService baseInfoService = ApplicationContextUtil.getObject(BaseInfoService.class);
		List<BaseInfoEntity> list= baseInfoService.findByCodeAndBaseName(code, baseName);
		if(list!=null&&list.size()>0) {
			return list.get(0).getValue();
		}
		return null;
	}

	private String getMangoValue(String targetCodeValue) {
		ConfigurationEntity configurationEntity=configurationService.findByCode(targetCodeValue);
		if(configurationEntity!=null) {
			return  configurationEntity.getValue();
		}
		return null;
	}


}
