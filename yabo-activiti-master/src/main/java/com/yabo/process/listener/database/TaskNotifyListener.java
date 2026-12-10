package com.yabo.process.listener.database;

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
	private Expression type;
	
	UserService userService = ApplicationContextUtil.getObject(UserService.class);
	GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
	FormService formService = ApplicationContextUtil.getObject(FormService.class);
	UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
	HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
	TelegramTaskService telegramTaskService = ApplicationContextUtil.getObject(TelegramTaskService.class);
	

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask) {
		try {
			String typeV = type==null?"":(String) type.getValue(delegateTask);

			
			

			TaskEntity task = (TaskEntity)delegateTask;
			ExecutionEntity execution = task.getExecution();
			List<IdentityLinkEntity> idls= task.getProcessInstance().getIdentityLinks();

			String assignee = delegateTask.getAssignee();
			Set<IdentityLink> identitys = delegateTask.getCandidates();

			String processDefinitionKey = execution.getProcessDefinitionKey();
			
			Set<String> cUsers = new HashSet<String>();
			Set<String> groupNames = new HashSet<String>();
			for(IdentityLink identity:identitys) {
				if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
					Optional<UserEntity> cUser = userService.findById(identity.getUserId());
					if(cUser.isPresent()) cUsers.add(cUser.get().getName());
				}
				if(StringUtils.isNotEmpty(identity.getGroupId())) {
					String groupId = identity.getGroupId();
					Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
					Set<String> gids = groupService.getAll().parallelStream().map(GroupEntity::getId).collect(Collectors.toSet());
					groupNames = ugs.parallelStream().filter(ug->gids.contains(ug.getGroupId())).map(ug->groupService.findById(ug.getGroupId()).getGroupName()).collect(Collectors.toSet());
					Set<String> uids = userService.getAll().parallelStream().map(UserEntity::getId).collect(Collectors.toSet());
					Set<UserEntity> users = ugs.parallelStream().filter(ug->uids.contains(ug.getUserId())).map(ug->userService.findById(ug.getUserId()))
							.filter(user->user.isPresent()).map(user->user.get())
							.collect(Collectors.toSet());
					users.forEach(user->{
						if(!StringUtils.equals(user.getId(), assignee))
							cUsers.add(user.getName());
					});
				}
			}
			
			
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
				strBuilder.append(delegateTask.getName()+"  ("+gNames+")");
			}else {
				strBuilder.append(delegateTask.getName());
			}
			strBuilder.append("\n");
			strBuilder.append("-----------------------------------------------------------------");
			strBuilder.append("\n");
			if(StringUtils.isNoneBlank(assignee)) {
				strBuilder.append("当前任务受理人：");
				Optional<UserEntity> user = userService.findById(assignee);
				if(user.isPresent()) {
					strBuilder.append("@");
					strBuilder.append(user.get().getName());
					strBuilder.append("\n");
				}
			}

			strBuilder.append("\n");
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
				
				for(Object obj: arr) {
					JSONObject json = (JSONObject)obj;
					
					NotifyStringUtil.appendStr(strBuilder, exeMap.get((String) json.get("idField")), (String) json.get("name")+"：");
				}
			}
			
			VariableInstance project = exeMap.get("project");//项目组
			strBuilder.append("-----------------------------------------------------------------");
			strBuilder.append("\n");
			
			String inform = "亚博".equals(project.getTextValue())?"yabo":"baowang";
			String token = ConfigurationPrestrain.configurations.get("telegram.bot.token")==null?"":ConfigurationPrestrain.configurations.get("telegram.bot.token");
			long chatId = ConfigurationPrestrain.configurations.get("database."+inform+".task.telegram.bot.chatId")==null?0L:Long.valueOf(ConfigurationPrestrain.configurations.get("database."+inform+".task.telegram.bot.chatId"));
//			TelegramBot bot = TelegramBotUtil.getBot(token);

			TelegramTaskEntity telegramTaskEntity = new TelegramTaskEntity();
			telegramTaskEntity.setToken(token);
			telegramTaskEntity.setChatId(chatId);
			
			telegramTaskEntity.setContent(strBuilder.toString());

			String notifyUrl = ConfigurationPrestrain.configurations.get("task.notify.url")+"?processInstanceId="+delegateTask.getProcessInstanceId();
//			strBuilder.append("<a href=\""+notifyUrl+"\">任务审批链接</a>");
			String content = strBuilder.toString();

			Map<String, Object> agreeMap = new HashMap<String, Object>();
			agreeMap.put("taskId", delegateTask.getId());
			agreeMap.put("agree", true);
			String agreeStr = JSON.toJSONString(agreeMap);

			Map<String, Object> disAgreeMap = new HashMap<String, Object>();
			disAgreeMap.put("taskId", delegateTask.getId());
			disAgreeMap.put("agree", false);
			String disAgreeStr = JSON.toJSONString(disAgreeMap);

			

//			if(StringUtils.isBlank(typeV)) {
//				InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
//						new InlineKeyboardButton("网页审批").url(notifyUrl)
//				});
//				TelegramBotUtil.sendMessage(bot, chatId, content,inlineKeyboard);
//			}else {
//				String[] msg = typeV.split(",");
//				List<String> msgL = Arrays.asList(msg);
//
//				if(msgL.contains("examine")) {
//					InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
//							new InlineKeyboardButton("网页审批").url(notifyUrl),
//							new InlineKeyboardButton("审批通过").callbackData(agreeStr),
//							new InlineKeyboardButton("审批不通过").callbackData(disAgreeStr)
//			        });
//
//					SendResponse sendResponse = TelegramBotUtil.sendMessage(bot, chatId, content, inlineKeyboard);
//					telegramTaskEntity.setProcessInstanceId(delegateTask.getProcessInstanceId());
//					telegramTaskEntity.setTaskId(delegateTask.getId());
//					telegramTaskEntity.setMessageId(sendResponse.message().messageId());
//					telegramTaskEntity.setStatus(ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
//					telegramTaskEntity.setCreateTime(LocalDateTime.now());
//
//					telegramTaskService.save(telegramTaskEntity);
//				}
//			}
		}catch (Exception e) {
			logger.info("****************************************************\n");
			logger.info(e.getMessage());
			logger.info("****************************************************\n");
		}
	}
	
}
