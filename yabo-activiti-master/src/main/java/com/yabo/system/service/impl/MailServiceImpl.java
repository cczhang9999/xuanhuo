package com.yabo.system.service.impl;

import java.io.File;
import java.util.Properties;

import javax.mail.internet.MimeMessage;

import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.system.service.MailService;

@Service
public class MailServiceImpl implements MailService {

	private synchronized JavaMailSenderImpl getJavaMailSender() throws Exception {
        // 获取邮箱发送实例
        String host = ConfigurationPrestrain.configurations.get("inner.mail.host");
        String username = ConfigurationPrestrain.configurations.get("inner.mail.username");
        String password = ConfigurationPrestrain.configurations.get("inner.mail.password");
        String sslPort = ConfigurationPrestrain.configurations.get("inner.mail.port");
        JavaMailSenderImpl javaMailSenderImpl = new JavaMailSenderImpl();
        javaMailSenderImpl.setHost(host);
        javaMailSenderImpl.setUsername(username);
        javaMailSenderImpl.setPassword(password);
        javaMailSenderImpl.setDefaultEncoding("UTF-8");
        Properties properties = new Properties();
        properties.setProperty("mail.smtp.auth", ConfigurationPrestrain.configurations.get("inner.mail.smtp.auth"));
        properties.setProperty("mail.smtp.socketFactory.port", sslPort);
        properties.setProperty("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        properties.setProperty("mail.smtp.starttls.enable", ConfigurationPrestrain.configurations.get("inner.mail.smtp.starttls.enable"));
        properties.setProperty("mail.smtp.starttls.required", ConfigurationPrestrain.configurations.get("inner.mail.smtp.starttls.required"));
        properties.setProperty("mail.smtp.ssl.enable", ConfigurationPrestrain.configurations.get("inner.mail.smtp.ssl.enable"));
        javaMailSenderImpl.setJavaMailProperties(properties);
        return javaMailSenderImpl;
    }
	
	@Override
	public void sendSimpleMail(String[] to, String subject, String content) throws Exception {
    	SimpleMailMessage message = new SimpleMailMessage();
    	message.setFrom(getJavaMailSender().getUsername());
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
		getJavaMailSender().send(message);
	}

	@Override
	public void sendSimpleMail(String[] to, String subject, String content, String... cc) throws Exception {
    	SimpleMailMessage message = new SimpleMailMessage();
    	message.setFrom(getJavaMailSender().getUsername());
        message.setTo(to);
        message.setCc(cc);
        message.setSubject(subject);
        message.setText(content);
		getJavaMailSender().send(message);
	}
	
	@Override
	public void sendSimpleMail(String from, String[] to, String subject, String content) throws Exception {
    	SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
		getJavaMailSender().send(message);
	}
	
	@Override
	public void sendSimpleMail(String from, String[] to, String subject, String content, String... cc) throws Exception {
    	SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setCc(cc);
        message.setSubject(subject);
        message.setText(content);
		getJavaMailSender().send(message);
	}

	@Override
	public void sendHtmlMail(String to, String subject, String content) throws Exception {
		MimeMessage message = getJavaMailSender().createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);
		helper.setFrom(getJavaMailSender().getUsername());
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true);

        getJavaMailSender().send(message);
	}

	@Override
	public void sendHtmlMail(String to, String subject, String content, String... cc)
			throws Exception {
		MimeMessage message = getJavaMailSender().createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);
		helper.setFrom(getJavaMailSender().getUsername());
        helper.setTo(to);
        helper.setCc(cc);
        helper.setSubject(subject);
        helper.setText(content, true);

        getJavaMailSender().send(message);
	}
	
	@Override
	public void sendHtmlMail(String[] to, String subject, String content) throws Exception {
		MimeMessage message = getJavaMailSender().createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);
		helper.setFrom(getJavaMailSender().getUsername());
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true);

        getJavaMailSender().send(message);
		
	}

	@Override
	public void sendAttachmentsMail(String to, String subject, String content, String filePath) throws Exception {
		MimeMessage message = getJavaMailSender().createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);
		helper.setFrom(getJavaMailSender().getUsername());
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true);

        FileSystemResource file = new FileSystemResource(new File(filePath));
        String fileName = filePath.substring(filePath.lastIndexOf(File.separator));
        helper.addAttachment(fileName, file);

        getJavaMailSender().send(message);
	}
	
	@Override
	public void sendAttachmentsMail(String subject, String content, String filePath, String... to) throws Exception {
		MimeMessage message = getJavaMailSender().createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);
		helper.setFrom(getJavaMailSender().getUsername());
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true);

        FileSystemResource file = new FileSystemResource(new File(filePath));
        String fileName = filePath.substring(filePath.lastIndexOf(File.separator));
        helper.addAttachment(fileName, file);

        getJavaMailSender().send(message);
	}

	@Override
	public void sendAttachmentsMail(String to, String subject, String content, String filePath,
			String... cc) throws Exception {
		MimeMessage message = getJavaMailSender().createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);
		helper.setFrom(getJavaMailSender().getUsername());
        helper.setTo(to);
        helper.setCc(cc);
        helper.setSubject(subject);
        helper.setText(content, true);

        FileSystemResource file = new FileSystemResource(new File(filePath));
        String fileName = filePath.substring(filePath.lastIndexOf(File.separator));
        helper.addAttachment(fileName, file);

        getJavaMailSender().send(message);
	}

	@Override
	public void sendResourceMail(String to, String subject, String content, String rscPath, String rscId) throws Exception {
		MimeMessage message = getJavaMailSender().createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);
		helper.setFrom(getJavaMailSender().getUsername());
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true);

        FileSystemResource res = new FileSystemResource(new File(rscPath));
        helper.addInline(rscId, res);

        getJavaMailSender().send(message);
	}

	@Override
	public void sendResourceMail(String to, String subject, String content, String rscPath, String rscId,
			String... cc) throws Exception {
		MimeMessage message = getJavaMailSender().createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);
		helper.setFrom(getJavaMailSender().getUsername());
        helper.setTo(to);
        helper.setCc(cc);
        helper.setSubject(subject);
        helper.setText(content, true);

        FileSystemResource res = new FileSystemResource(new File(rscPath));
        helper.addInline(rscId, res);

        getJavaMailSender().send(message);
	}

}
