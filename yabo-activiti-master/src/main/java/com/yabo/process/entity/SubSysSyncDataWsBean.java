package com.yabo.process.entity;

import cn.hutool.json.JSONUtil;
import com.yabo.util.WebSocketSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.websocket.*;

@ClientEndpoint
public class SubSysSyncDataWsBean {

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	private String sessionKey;

	public SubSysSyncDataWsBean(String sessionKey) {
		this.sessionKey = sessionKey;
	}

	@OnOpen
	public void onOpen(Session session) {
		logger.info("websocket连接上......");
	}
	
	@OnMessage
	public void onMessage(String message) {
		logger.info("========SubSysSyncDataWsBean=========="+message);
		WebSocketSupport.push(WebSocketSupport.getWsSessionManager().get(sessionKey), message);
	}

	@OnClose
	public void onClose() {
		WebSocketSupport.releaseSession(WebSocketSupport.getWsSessionManager().get(sessionKey));
		logger.info("========SubSysSyncDataWsBean=====onClose=====");
	}

}
