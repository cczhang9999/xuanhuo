package com.yabo.system.service;

public interface OuterMailService {

	public void sendSimpleMail(String[] to, String subject, String content);

	public void sendSimpleMail(String[] to, String subject, String content, String[] cc);
	
}
