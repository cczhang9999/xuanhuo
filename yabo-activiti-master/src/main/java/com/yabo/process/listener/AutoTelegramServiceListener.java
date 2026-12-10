package com.yabo.process.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.InlineKeyboardButton;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.response.SendResponse;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.entity.TelegramTaskEntity;
import com.yabo.process.service.FormService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.service.TelegramTaskService;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.NotifyStringUtil;
import com.yabo.util.TelegramBotUtil;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.ObjectUtils;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/4/28 13:18
 */
public class AutoTelegramServiceListener implements JavaDelegate {
	RepositoryService repositoryService = ApplicationContextUtil.getObject(RepositoryService.class);
	ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
	StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Override
	public void execute(DelegateExecution execution) throws Exception {
		String token = ConfigurationPrestrain.configurations.get("telegram.bot.token") == null ?
				"" :
				ConfigurationPrestrain.configurations.get("telegram.bot.token");
		long chatId = ConfigurationPrestrain.configurations.get("engine.room.telegram.bot.chatId") == null ?
				0L :
				Long.valueOf(ConfigurationPrestrain.configurations.get("engine.room.telegram.bot.chatId"));
		Map<String, Object> mapResult = getMessageContent(execution);
//		TelegramBot bot = TelegramBotUtil.getBot(token);
//		if (mapResult.get("content") != null) {
//			TelegramBotUtil.sendMessage(bot, chatId,
//					mapResult.get("content") == null ? "" : mapResult.get("content").toString());
//		}
		//消息群组
		TelegramTaskService telegramTaskService = ApplicationContextUtil.getObject(TelegramTaskService.class);
		List<TelegramTaskEntity> telegramTasks = telegramTaskService
				.findByProcessInstanceIdAndChatIdOrderByCreateTimeDesc(execution.getProcessInstanceId(), chatId);
		TaskService taskService = ProcessEngines.getDefaultProcessEngine().getTaskService();
		Task task = taskService.createTaskQuery().processInstanceId(execution.getProcessInstanceId()).singleResult();
		String key = chatId + "_" + execution.getProcessInstanceId() + "_" + task.getExecutionId();

		//如果同一流程，同一任务之前有发送相同的审批消息，进行撤回
//		if (StringUtils.isNotBlank(redisTemplate.opsForValue().get(key))) {
//			TelegramBotUtil.deleteMessage(bot, chatId, Integer.parseInt(redisTemplate.opsForValue().get(key)));
//		}
		String notifyUrl =
				ConfigurationPrestrain.configurations.get("task.notify.url") + "?processInstanceId=" + execution
						.getProcessInstanceId();
		InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup(
				new InlineKeyboardButton[]{new InlineKeyboardButton("网页审批").url(notifyUrl)});
		SendResponse sendResponse = null;
		//或取上一次该审批流程发送的消息ID
//		logger.debug("================send telegram message【{}】",mapResult.get("content"));
//		if (telegramTasks.size() > 0) {
//			sendResponse = TelegramBotUtil
//					.sendMessage(bot, chatId, mapResult.get("content")==null?"":mapResult.get("content").toString(), inlineKeyboard, telegramTasks.get(0).getMessageId());
//		} else {
			// 注释纸飞机消息
//			sendResponse = TelegramBotUtil.sendMessage(bot, chatId,  mapResult.get("content")==null?"":mapResult.get("content").toString(), inlineKeyboard);
//		}
//		logger.debug("================send telegram message success");
		if (!ObjectUtils.isEmpty(sendResponse) && sendResponse.errorCode() == 0) {
			int msgId = sendResponse.message().messageId();
			redisTemplate.opsForValue().set(key, String.valueOf(msgId), Duration.ofMinutes(10));//数据保存十分钟
		}
	}

	public Map<String, Object> getMessageContent(DelegateExecution execution) {
		Map<String, VariableInstance> exeMap = execution.getVariableInstances();
		Map<String, Object> result = new HashMap<String, Object>();
		String processDefinitionKey = execution.getProcessBusinessKey();
		VariableInstance title = exeMap.get("processTitle");
		//流程名称
		ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
				.processDefinitionId(execution.getProcessDefinitionId()).singleResult();
		String processName = processDefinition.getName();
		if (title != null && StringUtils.isNotBlank(title.getTextValue())) {
			processName += "-" + title.getTextValue();
		}
		StringBuilder strBuilder = new StringBuilder();
		ProcessApplyEntity processApplyEntity = processApplyService
				.findByProcessInstanceId(execution.getProcessInstanceId());
		strBuilder.append("流程申请人：");
		strBuilder.append(processApplyEntity.getUserName());
		strBuilder.append("\n");
		strBuilder.append("流程名称：");
		strBuilder.append(processName);
		strBuilder.append("\n");
		strBuilder.append("流程编号：");
		strBuilder.append(execution.getProcessInstanceId());
		strBuilder.append("\n");
		strBuilder.append("--------------------------表单信息--------------------------");
		strBuilder.append("\n");
		if (exeMap.containsKey("engineRoomList")) {
			NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("engineRoomList"), "机房：");
		}
		if (exeMap.containsKey("engineRoomPrjList")) {
			NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("engineRoomPrjList"), "机房项目：");
		}
		if (exeMap.containsKey("bz")) {
			NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("projectCycle"), "备注：");
		}
		strBuilder.append("-----------------------------------------------------------------");
		strBuilder.append("\n");
		String content = strBuilder.toString();
		result.put("content", content);
		return result;
	}
}
