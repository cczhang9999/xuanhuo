package com.yabo.starterBoot;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.pengrad.telegrambot.TelegramBot;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.util.TelegramBotUtil;

@Component
public class TelegramTaskExamineStarterBoot implements ApplicationRunner {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public void run(ApplicationArguments args) throws Exception {
//		String token = ConfigurationPrestrain.configurations.get("telegram.bot.token")==null?"":ConfigurationPrestrain.configurations.get("telegram.bot.token");
//		Boolean telegramIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.telegram.open")?StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.telegram.open"))?false:Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.telegram.open")):false;
//		logger.info("============test token :【{}】=============",token);
//		logger.info("============test telegramIsOpen :【{}】=============",telegramIsOpen);
//		if(telegramIsOpen && StringUtils.isNotBlank(token)) {
//			TelegramBot bot = TelegramBotUtil.getBot(token);
//			TelegramBotUtil.setTelegramUpdatesHook(bot);
//		}
	}

}
