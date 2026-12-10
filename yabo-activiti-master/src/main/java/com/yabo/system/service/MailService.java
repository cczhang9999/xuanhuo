package com.yabo.system.service;

import javax.mail.MessagingException;

public interface MailService {
	/**
	 * 发送文本邮件
	 * @param to
	 * @param subject
	 * @param content
	 * @throws Exception 
	 */
	public void sendSimpleMail(String[] to, String subject, String content) throws Exception;
	
	public void sendSimpleMail(String[] to, String subject, String content, String... cc) throws Exception;
	
	public void sendSimpleMail(String from, String[] to, String subject, String content) throws Exception;
	
	public void sendSimpleMail(String from, String[] to, String subject, String content, String... cc) throws Exception;
	
	/**
	 * 发送HTML邮件
	 * @param to
	 * @param subject
	 * @param content
	 * @throws MessagingException
	 * @throws Exception 
	 */
	public void sendHtmlMail(String to, String subject, String content) throws MessagingException, Exception;
	
	public void sendHtmlMail(String to, String subject, String content, String... cc) throws MessagingException, Exception;
	
	public void sendHtmlMail(String[] to, String subject, String content) throws MessagingException, Exception;
	
	/**
	 * 发送带附件的邮件
	 * @param to
	 * @param subject
	 * @param content
	 * @param filePath
	 * @throws MessagingException
	 * @throws Exception 
	 */
	public void sendAttachmentsMail(String to, String subject, String content, String filePath) throws MessagingException, Exception;
	
	public void sendAttachmentsMail(String subject, String content, String filePath, String... to) throws Exception;
	
	public void sendAttachmentsMail(String to, String subject, String content, String filePath, String... cc) throws MessagingException, Exception;
	
	/**
	 * 发送正文中有静态资源的邮件
	 * @param to
	 * @param subject
	 * @param content
	 * @param rscPath
	 * @param rscId
	 * @throws MessagingException
	 * @throws Exception 
	 */
	public void sendResourceMail(String to, String subject, String content, String rscPath, String rscId) throws MessagingException, Exception;
	
	public void sendResourceMail(String to, String subject, String content, String rscPath, String rscId, String... cc) throws MessagingException, Exception;

}
