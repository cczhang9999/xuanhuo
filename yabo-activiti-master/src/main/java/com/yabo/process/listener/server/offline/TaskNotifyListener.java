package com.yabo.process.listener.server.offline;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.activiti.engine.task.IdentityLink;
import org.apache.commons.lang3.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.InlineKeyboardButton;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.response.SendResponse;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.TelegramTaskEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.TelegramTaskService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.MailService;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.NotifyStringUtil;
import com.yabo.util.TelegramBotUtil;

public class TaskNotifyListener implements TaskListener {

	private Expression type;


	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask) {
		String typeV = type==null?"":(String) type.getValue(delegateTask);

		UserService userService = ApplicationContextUtil.getObject(UserService.class);
		UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);

		String token = ConfigurationPrestrain.configurations.get("telegram.bot.token")==null?"":ConfigurationPrestrain.configurations.get("telegram.bot.token");
		long chatId = ConfigurationPrestrain.configurations.get("task.notify.chatId")==null?0L:Long.valueOf(ConfigurationPrestrain.configurations.get("task.notify.chatId"));
//		TelegramBot bot = TelegramBotUtil.getBot(token);

		TelegramTaskEntity telegramTaskEntity = new TelegramTaskEntity();
		telegramTaskEntity.setToken(token);
		telegramTaskEntity.setChatId(chatId);

		TaskEntity task = (TaskEntity)delegateTask;
		ExecutionEntity execution = task.getProcessInstance();
		List<IdentityLinkEntity> idls= execution.getIdentityLinks();

		Set<String> userEmails = new HashSet<String>();

		String assignee = delegateTask.getAssignee();
		Set<IdentityLink> identitys = delegateTask.getCandidates();

		Set<String> cUsers = new HashSet<String>();
		for(IdentityLink identity:identitys) {
			if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
				Optional<UserEntity> cUser = userService.findById(identity.getUserId());
				if(cUser.isPresent()) {
					cUsers.add(cUser.get().getName());
					if(!userEmails.contains(cUser.get().getEmail()) && StringUtils.isNotBlank(cUser.get().getEmail())) {
						userEmails.add(cUser.get().getEmail());
					}
				}
				
			}
			if(StringUtils.isNotEmpty(identity.getGroupId())) {
				String groupId = identity.getGroupId();
				Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
				Set<UserEntity> users = ugs.parallelStream().map(ug->userService.findById(ug.getUserId())).filter(user->user.isPresent()).map(user->user.get()).collect(Collectors.toSet());
				users.forEach(user->{
					if(!StringUtils.equals(user.getId(), assignee))
						cUsers.add(user.getName());
					if(!userEmails.contains(user.getEmail()) && StringUtils.isNotBlank(user.getEmail())) {
						userEmails.add(user.getEmail());
					}
				});
			}
		}

		Map<String, VariableInstance> exeMap = execution.getVariableInstances();
		VariableInstance title = exeMap.get("processTitle");//流程名称
		ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
		String processName = processDefinition.getName();
		if(title!=null && StringUtils.isNotBlank(title.getTextValue())) processName+="-"+title.getTextValue();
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
		strBuilder.append(delegateTask.getName());
		strBuilder.append("\n");
		strBuilder.append("-----------------------------------------------------------------");
		strBuilder.append("\n");
		if(StringUtils.isNoneBlank(assignee)) {
			strBuilder.append("当前任务受理人：");
			Optional<UserEntity> user = userService.findById(assignee);
			if(user.isPresent()) {
				if(!userEmails.contains(user.get().getEmail()) && StringUtils.isNotBlank(user.get().getEmail())) {
					userEmails.add(user.get().getEmail());
				}
				strBuilder.append("@");
				strBuilder.append(user.get().getName());
			}
			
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
		VariableInstance details = exeMap.get("details");//机器列表
		VariableInstance offlineTime = exeMap.get("offlineTime");//服务器下线时间
		VariableInstance isOuter = exeMap.get("isOuter");//是否走外部审批
		VariableInstance isRoom = exeMap.get("isRoom");//是否是机房机器
		VariableInstance project = exeMap.get("project");//所属项目
		VariableInstance remark = exeMap.get("sourceRemark");//备注

		strBuilder.append("机器列表：");
		strBuilder.append("|");
		strBuilder.append("\n");
		if(details!=null && !"null".equals(details.getTextValue()) && StringUtils.isNotBlank(details.getTextValue())) {
			JSONArray arr = JSON.parseArray(details.getTextValue());
			for (Object obj : arr) {
				@SuppressWarnings("unchecked")
				List<Map<String, Object>> listMap = (List<Map<String, Object>>)obj;
				listMap.stream().forEach(map->{
					NotifyStringUtil.appendStr(strBuilder, map, "domainName", "服务器主机名：");
					NotifyStringUtil.appendStr(strBuilder, map, "innerIP", "服务器内网IP：");
					NotifyStringUtil.appendStr(strBuilder, map, "outerIP", "服务器外网IP：");
					NotifyStringUtil.appendStr(strBuilder, map, "remark", "备注：");
				});
				strBuilder.append("************\n");
			}
		}

		strBuilder.append("|");
		NotifyStringUtil.appendStr(strBuilder, project, "所属项目：");
		NotifyStringUtil.appendStr(strBuilder, isOuter, "是否走外部审批：");
		NotifyStringUtil.appendStr(strBuilder, offlineTime, "服务器下线时间：");
		NotifyStringUtil.appendStr(strBuilder, isRoom, "是否是机房机器：");
		NotifyStringUtil.appendStr(strBuilder, remark, "备注：");
		strBuilder.append("\n");
		strBuilder.append("-----------------------------------------------------------------");
		strBuilder.append("\n");

		telegramTaskEntity.setContent(strBuilder.toString());

		String notifyUrl = ConfigurationPrestrain.configurations.get("task.notify.url")+"?processInstanceId="+delegateTask.getProcessInstanceId();
//		strBuilder.append("<a href=\""+notifyUrl+"\">任务审批链接</a>");
		String contents = strBuilder.toString();

		Map<String, Object> agreeMap = new HashMap<String, Object>();
		agreeMap.put("taskId", delegateTask.getId());
		agreeMap.put("agree", true);
		String agreeStr = JSON.toJSONString(agreeMap);

		Map<String, Object> disAgreeMap = new HashMap<String, Object>();
		disAgreeMap.put("taskId", delegateTask.getId());
		disAgreeMap.put("agree", false);
		String disAgreeStr = JSON.toJSONString(disAgreeMap);

		InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
				new InlineKeyboardButton("网页审批").url(notifyUrl),
				new InlineKeyboardButton("审批通过").callbackData(agreeStr),
				new InlineKeyboardButton("审批不通过").callbackData(disAgreeStr)
        });

		if("examine".equals(typeV)) {
			TelegramTaskService telegramTaskService = ApplicationContextUtil.getObject(TelegramTaskService.class);

//			SendResponse sendResponse = TelegramBotUtil.sendMessage(bot, chatId, contents, inlineKeyboard);
//			if(sendResponse!=null&&sendResponse.message()!=null) {
//				telegramTaskEntity.setProcessInstanceId(delegateTask.getProcessInstanceId());
//				telegramTaskEntity.setTaskId(delegateTask.getId());
//				telegramTaskEntity.setMessageId(sendResponse.message().messageId());
//				telegramTaskEntity.setStatus(ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
//				telegramTaskEntity.setCreateTime(LocalDateTime.now());
//				telegramTaskService.save(telegramTaskEntity);
//			}
		}else if("email".equals(typeV)){
			String[] to = userEmails.toArray(new String[userEmails.size()]);
			try {
				MailService mailService = ApplicationContextUtil.getObject(MailService.class);
				mailService.sendSimpleMail(to, "服务器下线任务通知", contents);
			}catch(Exception e) {
//				long chat_Id = 916199244;
//				try {
//					InetAddress address = InetAddress.getLocalHost();
//					TelegramBotUtil.sendMessage(bot, chat_Id, e.getMessage()+address.getHostAddress());
//				} catch (UnknownHostException e1) {
//					e1.printStackTrace();
//				}
//
//				TelegramBotUtil.sendMessage(bot, chatId, "任务审批成功,任务邮件通知失败！");
			}
		}else {
//			inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
//					new InlineKeyboardButton("网页审批").url(notifyUrl)
//			});
//			TelegramBotUtil.sendMessage(bot, chatId, contents,inlineKeyboard);
		}
	}


}
