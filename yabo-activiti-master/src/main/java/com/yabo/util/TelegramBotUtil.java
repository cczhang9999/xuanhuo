package com.yabo.util;

import java.io.File;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.activiti.engine.ActivitiObjectNotFoundException;
import org.activiti.engine.ActivitiOptimisticLockingException;
import org.activiti.engine.ActivitiTaskAlreadyClaimedException;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
import org.activiti.engine.runtime.Execution;
import org.activiti.engine.task.IdentityLink;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.ObjectUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.CallbackQuery;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.User;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.DeleteMessage;
import com.pengrad.telegrambot.request.EditMessageText;
import com.pengrad.telegrambot.request.SendDocument;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.BaseResponse;
import com.pengrad.telegrambot.response.SendResponse;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.DelegateUserEntity;
import com.yabo.process.entity.ProcessDelegateUserEntity;
import com.yabo.process.entity.TelegramTaskEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.DelegateUserService;
import com.yabo.process.service.ProcessDelegateUserService;
import com.yabo.process.service.TelegramTaskService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;

public class TelegramBotUtil {
	public static Logger logger = LoggerFactory.getLogger(TelegramBotUtil.class);

	/**
	 * 获取小飞机对象
	 * @param token
	 * @return
	 */
	public static synchronized TelegramBot getBot(String token) {
		return new TelegramBot(token);
	}

	/**
	 * 绑定小飞机消息更新审批任务
	 * @param bot
	 */
//	public static void setTelegramUpdatesHook(TelegramBot bot) {
//		bot.setUpdatesListener(new UpdatesListener() {
//			public int process(List<Update> updates) {
//		    	for(Update update: updates) {
//		    		StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
//		    		String updateId = String.valueOf(update.updateId());
//		    		//一条消息只由一个监听器处理
//		    		if("1".equals(redisTemplate.opsForValue().get(updateId))) {
//		    			break;
//		    		}
//		    		redisTemplate.opsForValue().setIfAbsent(updateId, "1");
//		    		CallbackQuery callbackQuery = update.callbackQuery();
//					logger.info("=======setTelegramUpdatesHook callbackQuery:【{}】========",callbackQuery);
//		    		if(!ObjectUtils.isEmpty(callbackQuery)) {
//		    			User user = callbackQuery.from();
//		    			String firstName = user.firstName();
//		    			String lastName = user.lastName();
//		    			String username = user.username();
//			    		long userNo = user.id();//小飞机用户ID
//			    		String message = callbackQuery.data();
//						logger.info("=======setTelegramUpdatesHook user:【{}】========",user);
//			    		JSONObject obj = JSON.parseObject(message);
//						logger.info("=======setTelegramUpdatesHook json:【{}】========",obj);
//
//			    		long chatId = callbackQuery.message().chat().id();
//
//			    		String taskId = obj.containsKey("taskId")?obj.getString("taskId"):"";
////			    		String key = String.valueOf(update.updateId());//小飞机消息ID
//
//			    		ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
//			    		UserService userService = ApplicationContextUtil.getObject(UserService.class);
//
//			    		DelegateUserService delegateUserService = ApplicationContextUtil.getObject(DelegateUserService.class);
//			    		ProcessDelegateUserService processDelegateUserService = ApplicationContextUtil.getObject(ProcessDelegateUserService.class);
//
//			    		TaskService taskService = ProcessEngines.getDefaultProcessEngine().getTaskService();
//			    		HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
//			    		Optional<UserEntity> userEntity = userService.findByNo(String.valueOf(userNo));
//			    		if(!userEntity.isPresent()) {
//			    			String uname = StringUtils.isNotBlank(firstName)?firstName:StringUtils.isNotBlank(username)?username:lastName;
//			    			sendMessage(bot, chatId, "小飞机用户"+uname+"未绑定CMDB用户！绑定教程链接：<a href=\"https://xops.itcom888.com/%E7%8E%84%E7%81%AB/%E6%B5%81%E7%A8%8B%E7%AE%A1%E7%90%86/%E5%B0%8F%E9%A3%9E%E6%9C%BAID%E7%BB%91%E5%AE%9A%E6%95%99%E7%A8%8B.html\">ID绑定教程</a>");
//			    			break;
//			    		}
//
//			    		Task task = rollGetTask(taskService, taskId, 5);//轮询查找正在进行中的任务
//
//			    		if(obj.containsKey("download")  && obj.getBoolean("download")) {
//			    			Map<String, Object> variables = ProcessEngines.getDefaultProcessEngine().getRuntimeService().getVariables(task.getExecutionId());
//
//			    			@SuppressWarnings({ "unchecked", "rawtypes" })
//							List<String> files = variables.containsKey("upload") && !ObjectUtils.isEmpty(variables.get("upload")) && !"null".equals(variables.get("upload")) && variables.get("upload").toString().length()>0?new ArrayList(Arrays.asList(variables.get("upload").toString().split(","))):new ArrayList<String>();
//			    			@SuppressWarnings({ "unchecked", "rawtypes" })
//							List<String> attaches = variables.containsKey("attachFile") && !ObjectUtils.isEmpty(variables.get("attachFile")) && !"null".equals(variables.get("attachFile")) && variables.get("attachFile").toString().length()>0?new ArrayList(Arrays.asList(variables.get("attachFile").toString().split(","))):new ArrayList<String>();
//			    			files.addAll(attaches);
//			    			for(String file: files) {
//			    				sendFile(bot, chatId, file);
//			    			}
//			    			break;
//			    		}
//
//			    		/**
//			    		 * 注意点
//			    		 * 1、分布式部署系统（消息ID为key，有人点击缓存进入redis,如缓存系统中有，后续人排队）
//			    		 * 2、同时点击并发
//			    		 * 3、任务不相干人点击(清除redis缓存，以便后续人可以进入审批)
//			    		 */
//			    		//此条任务第一个人进入审批锁定30秒,后续点击人无法进入处理
//			    		if(StringUtils.isNotBlank(taskId) && StringUtils.isBlank(redisTemplate.opsForValue().get(taskId))) {//任务ID不为空，任务ID缓存为空，进行后续处理
//			    			redisTemplate.opsForValue().setIfAbsent(taskId, userEntity.get().getId(), Duration.ofMinutes(10));//缓存数据库保存十分钟
//			    			boolean agree = obj.getBoolean("agree");//同意/不同意
//
//			    			UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
//
//			    			RuntimeService runtimeService = ProcessEngines.getDefaultProcessEngine().getRuntimeService();
//
//			    			RepositoryService repositoryService = ProcessEngines.getDefaultProcessEngine().getRepositoryService();
//			    			//消息群组
//							TelegramTaskService telegramTaskService = ApplicationContextUtil.getObject(TelegramTaskService.class);
////			    			FormService formService = ApplicationContextUtil.getObject(FormService.class);
//			    			String processInstanceId = ObjectUtils.isEmpty(task)?"":task.getProcessInstanceId();
//    						String taskName = ObjectUtils.isEmpty(task)?"":task.getName();
//
//				    		if(!ObjectUtils.isEmpty(task)) {
//				    			String assignee = task.getAssignee();
//				    			List<IdentityLink> IdentityLinks = taskService.getIdentityLinksForTask(taskId);
//				    			Set<String> cUsers = new HashSet<String>();
//				    			if(StringUtils.isNotBlank(assignee)) cUsers.add(assignee);
//				    			for(IdentityLink identity:IdentityLinks) {
//				    				if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId())) {
//				    					cUsers.add(identity.getUserId());
//				    				}
//				    				if(StringUtils.isNotEmpty(identity.getGroupId())) {
//				    					String groupId = identity.getGroupId();
//				    					Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
//				    					if(ugs.size()>0) {
//				    						Set<UserEntity> users = ugs.parallelStream().map(ug->userService.findById(ug.getUserId()))
//				    								.filter(u->u.isPresent()).map(u->u.get()).collect(Collectors.toSet());
//					    					users.forEach(fuser->cUsers.add(fuser.getId()));
//				    					}
//				    				}
//				    			}
//
//				    			//流程代理用户 根据登录代理人获取委托人ID
//				    			ProcessDelegateUserEntity processDelegateUsers = processDelegateUserService.findByProcessInstanceIdAndUserId(task.getProcessInstanceId(), userEntity.get().getId());
//				    			if(processDelegateUsers!=null) cUsers.add(userEntity.get().getId());
//
//				    			//代理用户
//				    			LocalDateTime nowTime = LocalDateTime.now();
//				    			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//				    			String now = nowTime.format(formatter);
//
//				    			List<DelegateUserEntity> delegateUsers = delegateUserService.findByDelegateUserIdAndDelegateLastTimeAfter(userEntity.get().getId(), now);
//				    			Set<String> delegateUserIds = delegateUsers.stream().map(DelegateUserEntity::getTaskUserId).collect(Collectors.toSet());
//				    			delegateUserIds.retainAll(cUsers);
//				    			if(delegateUserIds.size()>0) {
//				    				cUsers.add(userEntity.get().getId());//添加代理用户进允许审批列表中
//				    			}
//
//				    			if(cUsers.contains(userEntity.get().getId())) {
//				    				try {
//				    					if(StringUtils.isBlank(task.getAssignee())) {
//				    						if(assignee!=null) taskService.unclaim(taskId);
//				    						taskService.claim(taskId, userEntity.get().getId());
//				    					}
//				    					if(StringUtils.isNotBlank(task.getAssignee()) && !userEntity.get().getId().equals(task.getAssignee())){//任务已被其他人申领
//				    						/*
//				    						HistoricTaskInstance historicTaskInstance = historyService.createHistoricTaskInstanceQuery().taskId(taskId).singleResult();
//				    						Date clainTime = historicTaskInstance.getClaimTime();
//				    						if(new Date().getTime() - clainTime.getTime() > 5*60000) {//领取任务超过五分钟未审批，可由其他人进行领取审批
//				    							taskService.unclaim(taskId);
//				    							taskService.claim(taskId, userEntity.getId());
//				    						}else {
//				    							UserEntity claimUser = userService.findById(task.getAssignee());
//				    							StringBuilder strBuilder = new StringBuilder();
//						    					strBuilder.append("本任务正在由");
//						    					strBuilder.append(ObjectUtils.isEmpty(claimUser)?"":claimUser.getName());
//						    					strBuilder.append("审批！");
//						    					sendMessage(bot, chatId, strBuilder.toString());
//						    					break;
//				    						}*/
//				    						taskService.unclaim(taskId);
//			    							taskService.claim(taskId, userEntity.get().getId());
//				    					}
//
//
//							    		ProcessDefinitionEntity processDefinition = (ProcessDefinitionEntity) repositoryService.getProcessDefinition(task.getProcessDefinitionId());
//
//							    		//找到当前流程定义最新的发布版本ID
////							    		ProcessDefinition latestProcessDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(processDefinition.getKey()).latestVersion().singleResult();
//
////							    		Model model = repositoryService.createModelQuery().deploymentId(latestProcessDefinition.getDeploymentId()).singleResult();//只有最新发布的才能找到model
//
////							    		FormEntity form = formService.findByModelKeyAndNodeId(model.getKey(),task.getTaskDefinitionKey());
//
//							    		Execution execution = runtimeService.createExecutionQuery().executionId(task.getExecutionId()).singleResult();
//							    		ActivityImpl activityImpl = processDefinition.findActivity(execution.getActivityId());
//							    		List<PvmTransition> transitions = activityImpl.getOutgoingTransitions();
//
//							    		Map<String, Object> variables = getSkipVariable(transitions, agree);
////
////							    		JSONArray  arr = StringUtils.isBlank(form.getConfiguration())?null:JSON.parseArray(form.getConfiguration());
////							    		List<Map<String, Object>> vars = arr.parallelStream().map(node->(Map<String, Object>)node).filter(mapObj->"boolean".equals((String) mapObj.get("type"))&&("approve".equals((String) mapObj.get("idField"))||"agree".equals((String) mapObj.get("idField"))||"consent".equals((String) mapObj.get("idField")))).collect(Collectors.toList());
////							    		if(StringUtils.isBlank(paramName)) {
////								    		vars.parallelStream().forEach(mobj->variables.put((String)mobj.get("idField"), agree));
////							    		}else {
////							    			variables.put(paramName, agree);
////							    		}
////							    		Map<String, Object> ele = vars.get(0);
//
//						    			taskService.complete(taskId, variables);
//
//						    			ActLogEntity actLog = new ActLogEntity();
//						    			actLog.setUserId(userEntity.get().getId());
//						    			actLog.setUserName(userEntity.get().getName());
//						    			actLog.setProcessInstanceId(task.getProcessInstanceId());
//						    			actLog.setTaskDefinitionKey(task.getTaskDefinitionKey());
//
//						    			for(String key: variables.keySet()) {
//						    				String detail = "[{\"status\":\""+task.getName()+"\"},{\"id\":\""+key+"\",\"name\":\"是否同意\",\"value\":"+agree+"},{\"id\":\"remark\",\"name\":\"备注\",\"value\":\"小飞机审批！\"}]";
//						    				actLog.setDetail(detail);
//						    				break;
//						    			}
//						    			actLog.setOperateTime(new Date());
//						    			actLogService.save(actLog);
//
//							    		List<Task> tasks = taskService.createTaskQuery().processInstanceId(processInstanceId).active().list();
//
//							    		List<TelegramTaskEntity> telegramNotices = telegramTaskService.findByProcessInstanceIdAndTaskIdAndStatus(task.getProcessInstanceId(), task.getId(), ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
//							    		//审批成功，更改所有消息的记录
//							    		telegramNotices.parallelStream().forEach(notice->{
//							    			StringBuilder strBuilder = new StringBuilder(StringUtils.replace(notice.getContent(), "任务审批链接", ""));
//								    		strBuilder.append("\n");
//								    		strBuilder.append("审批成功！");
//								    		strBuilder.append("\n");
//								    		strBuilder.append("审批结果：");
//								    		strBuilder.append(BooleanUtils.isTrue(agree)?"审批通过":"审批不通过");
//								    		strBuilder.append("\n");
//								    		strBuilder.append("审批人：");
//								    		strBuilder.append(userEntity.get().getName());
//								    		strBuilder.append("\n");
//								    		strBuilder.append("-----------------------------------------------------------------");
//								    		strBuilder.append("\n");
//								    		strBuilder.append("审批流程进入下一节点：");
//								    		strBuilder.append(tasks.size()>0?StringUtils.join(tasks.stream().map(Task::getName).collect(Collectors.toList()), ","):"");
//
//											notice.setStatus(ProcessStatusConstant.TELEGRAM_TASK_COMPLETE);
//											telegramTaskService.update(notice);
//
//								    		editMessage(bot, notice.getChatId(), notice.getMessageId(), strBuilder.toString());
//							    		});
//				    				}catch(ActivitiTaskAlreadyClaimedException e) {
//				    					StringBuilder strBuilder = new StringBuilder();
//				    					strBuilder.append("流程编号为："+processInstanceId+"的任务("+taskName+")正在由");
//				    					Optional<UserEntity> claimUser = userService.findById(task.getAssignee());
//				    					strBuilder.append(claimUser.map(UserEntity::getName).orElse("用户ID为"+task.getAssignee()+"的用户"));
//				    					strBuilder.append("审批！");
//				    					sendMessage(bot, chatId, strBuilder.toString());
//				    				}catch(ActivitiObjectNotFoundException e) {
//				    					HistoricTaskInstance historicTask = historyService.createHistoricTaskInstanceQuery().taskId(taskId).finished().singleResult();
//				    					if(historicTask!=null) {
//				    						if(StringUtils.isNotBlank(historicTask.getDeleteReason())) {
//				    							StringBuilder strBuilder = new StringBuilder("流程编号为："+historicTask.getProcessInstanceId()+"的流程已被终止！");
//				    							strBuilder.append("\n");
//					    			    		strBuilder.append("终止原因：");
//					    			    		strBuilder.append(historicTask.getDeleteReason());
//					    			    		sendMessage(bot, chatId, strBuilder.toString());
//				    						}else {
//				    							StringBuilder strBuilder = new StringBuilder("流程编号为："+historicTask.getProcessInstanceId()+"的任务("+historicTask.getName()+")已被");
//					    			    		Optional<UserEntity> completeUser = userService.findById(historicTask.getAssignee());
//					    			    		strBuilder.append(completeUser.map(UserEntity::getName).orElse("用户ID为"+historicTask.getAssignee()+"的用户"));
//					    			    		strBuilder.append("审批！");
//					    			    		sendMessage(bot, chatId, strBuilder.toString());
//				    						}
//				    					}else {
//
//				    						sendMessage(bot, chatId, "任务编号为："+processInstanceId+"的任务("+taskName+")审批出错，请联系开发人员。");
//				    					}
//				    				}catch(ActivitiOptimisticLockingException e) {
//				    					sendMessage(bot, chatId, "流程编号为："+processInstanceId+"的任务("+taskName+")正在审批中，请稍候查看结果。");
//				    				}catch(Exception e) {
//				    					redisTemplate.delete(taskId);
//				    					long chat_Id = 916199244;
//				    					sendMessage(bot, chat_Id, e.getMessage());
//				    				}
//					    		}else {
//					    			redisTemplate.delete(taskId);//解决此人任务锁定
//					    			sendMessage(bot, chatId, userEntity.get().getName()+"不在流程编号为"+processInstanceId+"的任务("+taskName+")审批人列表中！");
//					    		}
//				    		}else {//正在进行的任务未找到
//				    			HistoricTaskInstance historicTask = historyService.createHistoricTaskInstanceQuery().taskId(taskId).finished().singleResult();
//
//				    			if(!ObjectUtils.isEmpty(historicTask)) {
//				    				StringBuilder strBuilder = new StringBuilder(StringUtils.replace(callbackQuery.message().text(), "任务审批链接", ""));
//				    				strBuilder.append("\n");
//				    				if(StringUtils.isNotBlank(historicTask.getDeleteReason())) {
//
//				    					ActLogEntity actLog = actLogService.findByProcessInstanceIdAndDetailLike(historicTask.getProcessInstanceId(), "%终止流程%");
//
//		    							strBuilder.append("该流程已被终止！");
//		    							strBuilder.append("\n");
//		    				    		strBuilder.append("终止操作人：");
//		    				    		strBuilder.append(actLog.getUserName());
//		    							strBuilder.append("\n");
//			    			    		strBuilder.append("终止原因：");
//			    			    		strBuilder.append(historicTask.getDeleteReason());
//			    			    		strBuilder.append("\n");
//							    		strBuilder.append("-----------------------------------------------------------------");
//							    		strBuilder.append("\n");
//		    						}else {
//					    				strBuilder.append("该任务已被审批！");
//					    				strBuilder.append("\n");
//							    		strBuilder.append("审批人：");
//							    		Optional<UserEntity> completeUser = userService.findById(historicTask.getAssignee());
//							    		strBuilder.append(completeUser.map(UserEntity::getName).orElse("用户ID为"+historicTask.getAssignee()+"的用户"));
//							    		strBuilder.append("\n");
//							    		strBuilder.append("-----------------------------------------------------------------");
//							    		strBuilder.append("\n");
//		    						}
//				    				editMessage(bot, chatId, callbackQuery.message().messageId(), strBuilder.toString());
//				    			}else {
//				    				sendMessage(bot, chatId, "任务编号："+taskId+"该任务未找到,请联系开发人员！");
//				    			}
//				    		}
//			    		}else if(StringUtils.isNotBlank(taskId) && StringUtils.isNotBlank(redisTemplate.opsForValue().get(taskId))) {
//			    			Optional<HistoricTaskInstance> historicTaskInstanceOptional = Optional.ofNullable(historyService.createHistoricTaskInstanceQuery().taskId(taskId).singleResult());
//			    			String cacheUserId = redisTemplate.opsForValue().get(taskId);
//			    			Optional<UserEntity> cacheUser = userService.findById(cacheUserId);
//
//		    				StringBuilder strBuilder = new StringBuilder();
//		    				if(historicTaskInstanceOptional.isPresent()) {
//		    					strBuilder.append("流程编号为："+historicTaskInstanceOptional.get().getProcessInstanceId()+"的任务("+historicTaskInstanceOptional.get().getName()+")正在由");
//		    				}else {
//		    					strBuilder.append("任务正在由");
//		    				}
//	    					strBuilder.append(cacheUser.map(UserEntity::getName).orElse("用户ID为"+cacheUserId+"的用户"));
//	    					strBuilder.append("审批，请稍后查看结果！");
//	    					sendMessage(bot, chatId, strBuilder.toString());
//			    		}
//		    		}
//		    	}
//		        return UpdatesListener.CONFIRMED_UPDATES_ALL;
//		    }
//		});
//	}

	/**
	 * 发送小飞机消息
	 * @param token
	 * @param chatId
	 * @param text
	 */
	public static void sendMessage(TelegramBot bot, long chatId, String text) {
		SendMessage request = new SendMessage(chatId, text)
		        .parseMode(ParseMode.HTML)
		        .disableWebPagePreview(true)
		        .disableNotification(true);

		bot.execute(request);
	}
	
	public static void sendMessage(TelegramBot bot, long chatId, String text, int messageId) {
		SendMessage request = new SendMessage(chatId, text)
		        .parseMode(ParseMode.HTML)
		        .disableWebPagePreview(true)
		        .replyToMessageId(messageId)
		        .disableNotification(true);

		bot.execute(request);
	}

	/**
	 * 更改小飞机消息
	 * @param token
	 * @param chatId
	 * @param originMessageId
	 * @param text
	 */
	public static BaseResponse editMessage(TelegramBot bot, long chatId, int originMessageId, String text) {
		EditMessageText editMessageText = new EditMessageText(chatId, originMessageId, text)
		        .parseMode(ParseMode.HTML)
		        .disableWebPagePreview(true);
		BaseResponse baseResponse = bot.execute(editMessageText);
		return baseResponse;
	}

	/**
	 * 发送带审批按钮的消息
	 * @param bot
	 * @param chatId
	 * @param text
	 * @param inlineKeyboard
	 */
	public static SendResponse sendMessage(TelegramBot bot, long chatId, String text, InlineKeyboardMarkup inlineKeyboard) {
		SendMessage request = new SendMessage(chatId, text)
		        .parseMode(ParseMode.HTML)
		        .disableWebPagePreview(true)
		        .disableNotification(true)
		        .replyMarkup(inlineKeyboard);

		SendResponse sendResponse = bot.execute(request);
		return sendResponse;
	}
	
	public static SendResponse sendMessage(TelegramBot bot, long chatId, String text, InlineKeyboardMarkup inlineKeyboard, int messageId) {
		SendMessage request = new SendMessage(chatId, text)
		        .parseMode(ParseMode.HTML)
		        .disableWebPagePreview(true)
		        .disableNotification(true)
		        .replyToMessageId(messageId)
		        .replyMarkup(inlineKeyboard);

		SendResponse sendResponse = bot.execute(request);
		return sendResponse;
	}

	/**
	 * 发送文件
	 * @param bot
	 * @param chatId
	 * @param filePath
	 * @return
	 */
	public static SendResponse sendFile(TelegramBot bot, long chatId, String filePath) {
		File file = new File(filePath);
		SendDocument request = new SendDocument(chatId, file);
		SendResponse sendResponse = null;
		try {
			sendResponse = bot.execute(request);
		}catch(Exception e) {
//			sendMessage(bot, chatId, "文件获取失败，文件不存在或获取异常");
		}
		
		return sendResponse;
	}
	
	/**
	 * 删除消息
	 * @param bot
	 * @param chatId
	 * @param messageId
	 * @return
	 */
	public static BaseResponse deleteMessage(TelegramBot bot, long chatId, int messageId) {
		DeleteMessage deleteMessage = new DeleteMessage(chatId, messageId);
		BaseResponse baseResponse = bot.execute(deleteMessage);
		return baseResponse;
	}
	
	/**
	 * 滚动查询任务是否已就绪
	 * @param taskService
	 * @param taskId
	 * @param n
	 * @return
	 */
	public static synchronized Task rollGetTask(TaskService taskService, String taskId, int n) {
		Task task = null;
		do {
			task = taskService.createTaskQuery().taskId(taskId).singleResult();
			if(task!=null) break;
			try {
				TimeUnit.SECONDS.sleep(2);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			n--;
		}while(n>0);
		return task;
	}

	/**
	 * 审批节点的变更值
	 * @param processDefinition
	 * @param activitiId
	 * @param val
	 * @return
	 */
	public static Map<String, Object> getSkipVariable(List<PvmTransition> transitions, Object val) {
		Map<String, Object> variable = new HashMap<String, Object>();
		for(PvmTransition transition: transitions) {
			if(StringUtils.equals("exclusiveGateway",(CharSequence) transition.getDestination().getProperty("type"))) {//下一节点是网关节点
				for(PvmTransition tran: transition.getDestination().getOutgoingTransitions()) {
					if(!ObjectUtils.isEmpty(tran.getProperty("conditionText"))) {
						String condition = (String)tran.getProperty("conditionText");
						String paramName = RegExUtils.removePattern(condition, "[${}]");
						if(paramName.startsWith("!") && BooleanUtils.isFalse((Boolean) val)) {//如果跳转条件是布而变量，且以！开始，则传递条件val为false是正确的跳转路，设置变量值
							variable.put(RegExUtils.removePattern(paramName, "[!]"), (Boolean) val);
						}
						if(!paramName.startsWith("!") && BooleanUtils.isTrue((Boolean) val)) {//如果跳转条件是布而变量，且不以！开始，则传递条件val为true是正确的跳转路，设置变量值
							variable.put(paramName, val);
						}
						if(paramName.contains("==")) {
							String[] conditions = paramName.split("==");
							String conditionValue = RegExUtils.removePattern(conditions[1].trim(), "['']");
							if(StringUtils.equals(conditionValue, String.valueOf(val))) {
								variable.put(conditions[0].trim(), val);
							}
						}
//						if(paramName.contains("==") || paramName.contains("!=")) {
//							String[] conditions = paramName.contains("==")?paramName.split("=="):paramName.split("!=");
//							String conditionValue = RegExUtils.removePattern(conditions[1].trim(), "['']");
//							if(StringUtils.equals(conditionValue, String.valueOf(val))) {
//								variable.put(conditions[0].trim(), val);
//							}
//						}
					}
				}
			}
		}
		return variable;
	}
}
