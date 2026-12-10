package com.yabo.system.service.impl;

import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.system.service.OuterMailService;

@Service
public class OuterMailServiceImpl implements OuterMailService {
	Logger logger = LoggerFactory.getLogger(this.getClass());
	
	private synchronized JavaMailSenderImpl getJavaMailSender() throws Exception {
        // 获取邮箱发送实例
        String host = ConfigurationPrestrain.configurations.get("outer.mail.host");
        String username = ConfigurationPrestrain.configurations.get("outer.mail.username");
        String password = ConfigurationPrestrain.configurations.get("outer.mail.password");
        String sslPort = ConfigurationPrestrain.configurations.get("outer.mail.port");
        JavaMailSenderImpl javaMailSenderImpl = new JavaMailSenderImpl();
        javaMailSenderImpl.setHost(host);
        javaMailSenderImpl.setUsername(username);
        javaMailSenderImpl.setPassword(password);
        javaMailSenderImpl.setDefaultEncoding("UTF-8");
        Properties properties = new Properties();
        properties.setProperty("mail.smtp.auth", ConfigurationPrestrain.configurations.get("outer.mail.smtp.auth"));
        properties.setProperty("mail.smtp.socketFactory.port", sslPort);
        properties.setProperty("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        properties.setProperty("mail.smtp.starttls.enable", ConfigurationPrestrain.configurations.get("outer.mail.smtp.starttls.enable"));
        properties.setProperty("mail.smtp.starttls.required", ConfigurationPrestrain.configurations.get("outer.mail.smtp.starttls.required"));
        properties.setProperty("mail.smtp.ssl.enable", ConfigurationPrestrain.configurations.get("outer.mail.smtp.ssl.enable"));
        javaMailSenderImpl.setJavaMailProperties(properties);
        return javaMailSenderImpl;
    }
	
	@Override
	public void sendSimpleMail(String[] to, String subject, String content) {
		logger.info("简单邮件开始发送");
        try {
            JavaMailSenderImpl javaMailSender = getJavaMailSender();
            String username = javaMailSender.getUsername();
            logger.info("当前发送邮箱: " + username);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(username);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            javaMailSender.send(message);
            logger.info("简单邮件发送成功");
        } catch (Exception e) {
            logger.error("简单邮件发送异常", e);
            e.printStackTrace();
        }
		
	}

	@Override
	public void sendSimpleMail(String[] to, String subject, String content, String[] cc) {
		logger.info("简单邮件开始发送");
        try {
            JavaMailSenderImpl javaMailSender = getJavaMailSender();
            String username = javaMailSender.getUsername();
            logger.info("当前发送邮箱: " + username);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(username);
            message.setTo(to);
            message.setCc(cc);
            message.setSubject(subject);
            message.setText(content);
            javaMailSender.send(message);
            logger.info("简单邮件发送成功");
        } catch (Exception e) {
            logger.error("简单邮件发送异常", e);
            e.printStackTrace();
        }
		
	}
}
