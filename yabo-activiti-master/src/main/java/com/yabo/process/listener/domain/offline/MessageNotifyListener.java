package com.yabo.process.listener.domain.offline;

import com.pengrad.telegrambot.TelegramBot;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.util.TelegramBotUtil;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

public class MessageNotifyListener implements JavaDelegate {

	@Override
	public void execute(DelegateExecution execution) throws Exception {
//		String token = ConfigurationPrestrain.configurations.get("telegram.bot.token") == null ?
//				"" :
//				ConfigurationPrestrain.configurations.get("telegram.bot.token");
//		long chatId = ConfigurationPrestrain.configurations.get("domain.yabo.support.telegram.bot.chatId") == null ?
//				0L :
//				Long.valueOf(ConfigurationPrestrain.configurations.get("domain.yabo.support.telegram.bot.chatId"));
//		TelegramBot bot = TelegramBotUtil.getBot(token);
//		Map<String, VariableInstance> exeMap = execution.getVariableInstances();
//		VariableInstance notice = exeMap.get("notice");
//		//流程名称
//		String content = notice.getTextValue();
//
//		if (StringUtils.isNotBlank(content) && !"null".equals(content)) {
//			TelegramBotUtil.sendMessage(bot, chatId, content);
//		}
	}

}
