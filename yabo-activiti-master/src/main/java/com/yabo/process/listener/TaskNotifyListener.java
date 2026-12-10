package com.yabo.process.listener;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.PvmActivity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.activiti.engine.task.IdentityLink;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.NotifyNodeUtil;
import com.yabo.util.NotifyStringUtil;
import com.yabo.util.TelegramBotUtil;

public class TaskNotifyListener implements TaskListener {

	private Logger logger = LoggerFactory.getLogger(getClass());
	
	UserService userService = ApplicationContextUtil.getObject(UserService.class);
	GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
	FormService formService = ApplicationContextUtil.getObject(FormService.class);
	UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
	HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
	
	private Expression type;
	private Expression chatCode;

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask) {

		String typeV = type==null?"":(String) type.getValue(delegateTask);
		String chatCodeValue = chatCode==null?"":(String) chatCode.getValue(delegateTask);

		String token = ConfigurationPrestrain.configurations.get("telegram.bot.token")==null?"":ConfigurationPrestrain.configurations.get("telegram.bot.token");
		long chatId = ConfigurationPrestrain.configurations.get(chatCodeValue)==null?0L:Long.valueOf(ConfigurationPrestrain.configurations.get(chatCodeValue));
//		TelegramBot bot = TelegramBotUtil.getBot(token);
		
		String notifyUrl = ConfigurationPrestrain.configurations.get("task.notify.url")+"?processInstanceId="+delegateTask.getProcessInstanceId();
		
		try {
			TaskEntity task = (TaskEntity)delegateTask;
			ExecutionEntity execution = task.getExecution();
			String processDefinitionKey = execution.getProcessDefinitionKey();
			List<IdentityLinkEntity> idls= task.getProcessInstance().getIdentityLinks();

			String assignee = delegateTask.getAssignee();
			Set<IdentityLink> identitys = delegateTask.getCandidates();
			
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
			strBuilder.append(delegateTask.getProcessInstanceId());
			strBuilder.append("\n");
			strBuilder.append("当前任务节点：");
			if(StringUtils.isNotBlank(gNames)) {
				strBuilder.append(delegateTask.getName());
//				strBuilder.append(delegateTask.getName()+"  ("+gNames+")");
			}else {
				strBuilder.append(delegateTask.getName());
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
			List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(transitions, exeMap, delegateTask.getProcessInstanceId());
			
			for(PvmActivity source: sources) {//开始，调整
				FormEntity form = formService.findByModelKeyAndNodeId(processDefinitionKey,source.getId());
				
				if("sequential".equals(execution.getActivity().getProperty("multiInstance"))) {
					List<HistoricTaskInstance> historyTasks = historyService.createHistoricTaskInstanceQuery().processInstanceId(delegateTask.getProcessInstanceId()).taskDefinitionKey(task.getTaskDefinitionKey()).orderByTaskCreateTime().desc().list();
					if(historyTasks.size()>0) {
						form = formService.findByModelKeyAndNodeId(processDefinitionKey, task.getTaskDefinitionKey());
					}
				}
				
				JSONArray arr = form==null?new JSONArray():JSONArray.parseArray(form.getConfiguration());
				
				Boolean flag = true;
				for(Object obj: arr) {
					JSONObject json = (JSONObject)obj;
					if("upload".equals((String) json.get("idField")) ||"attachFile".equals((String) json.get("idField"))) {
						continue;
//						VariableInstance fileVar = exeMap.get((String) json.get("idField"));
//						if(!ObjectUtils.isEmpty(fileVar) && StringUtils.isNotBlank(fileVar.getTextValue())&& !"null".equals(fileVar.getTextValue())) {
//							files = fileVar.getTextValue().split(",");
//						}
					}else if("environment".equals(((String) json.get("idField"))) ||"releaseType".equals(((String) json.get("idField")))) {
						NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get((String) json.get("idField")), (String) json.get("name")+"：");
						flag = false;
					}else if("comboBox".equals(((String) json.get("idField")))){
						strBuilder.append("上线信息：");
						strBuilder.append("|");
						strBuilder.append("\n");
						
						VariableInstance comboInstance = exeMap.get("comboBox");
						if(comboInstance!=null && !"null".equals(comboInstance.getTextValue()) && StringUtils.isNotBlank(comboInstance.getTextValue())) {
							JSONArray comboxArr = JSON.parseArray(exeMap.get("comboBox").getTextValue());
							for (Object cObj : comboxArr) {
								@SuppressWarnings("unchecked")
								List<Map<String, Object>> listMap = (List<Map<String, Object>>)cObj;
								listMap.stream().forEach(map->{
									NotifyStringUtil.appendStr(strBuilder, map, "appType", "应用类型：");
									NotifyStringUtil.appendStr(strBuilder, map, "repository", "仓库地址：");
									NotifyStringUtil.appendStr(strBuilder, map, "branch", "分支：");
									NotifyStringUtil.appendStr(strBuilder, map, "commit", "上线commit：");
									NotifyStringUtil.appendStr(strBuilder, map, "rollbackCommit", "回滚commit：");
									NotifyStringUtil.appendStr(strBuilder, map, "releaseRemark", "操作备注：");
								});
								strBuilder.append("*************\n");
							}
						}

						strBuilder.append("|");
						strBuilder.append("\n");
					}else {
						NotifyStringUtil.appendStr(strBuilder, exeMap.get((String) json.get("idField")), (String) json.get("name")+"：");
					}
				}
				if(flag && exeMap.containsKey("environment")) {
					NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("environment"), "上线环境：");
				}
				if(flag && exeMap.containsKey("releaseType")) {
					NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("releaseType"), "发布类型：");
				}
			}
			
			strBuilder.append("-----------------------------------------------------------------");
			strBuilder.append("\n");
			

			TelegramTaskEntity telegramTaskEntity = new TelegramTaskEntity();
			telegramTaskEntity.setToken(token);
			telegramTaskEntity.setChatId(chatId);
			
			telegramTaskEntity.setContent(strBuilder.toString());

			String content = strBuilder.toString();
			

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
			
			if(StringUtils.isBlank(typeV)) {
//				InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
//						new InlineKeyboardButton("网页审批").url(notifyUrl)
//				});
//
//				或取上一次该审批流程发送的消息ID
//				if(telegramTasks.size()>0) {
					// 注释纸飞机消息
//					TelegramBotUtil.sendMessage(bot, chatId, content,inlineKeyboard, telegramTasks.get(0).getMessageId());
//				}else {
//					TelegramBotUtil.sendMessage(bot, chatId, content,inlineKeyboard);
//				}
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
					
//					SendResponse sendResponse = telegramTasks.size()>0?TelegramBotUtil.sendMessage(bot, chatId, content, inlineKeyboard, telegramTasks.get(0).getMessageId()):TelegramBotUtil.sendMessage(bot, chatId, content, inlineKeyboard);
//					if(!ObjectUtils.isEmpty(sendResponse) && sendResponse.errorCode()==0) {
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
//							telegramTask.setContent(strBuilder.toString());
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
		} catch(Exception e) {
			logger.info("\n************************消息发送失败信息****************************\n");
			logger.info(e.getMessage());
			logger.info("\n****************************************************\n");
			
			InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
					new InlineKeyboardButton("网页审批").url(notifyUrl)
			});
			
			String text = "小飞消息拼装或发送异常，请去网页进行审批操作";
//			TelegramBotUtil.sendMessage(bot, chatId, text, inlineKeyboard);
		}
	}

}
