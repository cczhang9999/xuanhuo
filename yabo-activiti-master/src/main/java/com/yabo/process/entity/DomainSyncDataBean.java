package com.yabo.process.entity;

import com.yabo.constant.CommonConstants;
import com.yabo.process.service.SubSysOperateService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.UnicodeUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import javax.websocket.*;
import java.time.LocalDateTime;

@ClientEndpoint
public class DomainSyncDataBean {

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	private SubSysOperateService subSysOperateService;

	private OperateTypeLogEntity entity;

	public DomainSyncDataBean(OperateTypeLogEntity entity) {
		this.entity = entity;
		this.subSysOperateService = ApplicationContextUtil.getObject(SubSysOperateService.class);
	}
	
	@OnOpen
	public void onOpen(Session session) {
		logger.info("websocket连接上......");
	}
	
	@OnMessage
	public void onMessage(String message) {
		logger.info("-------------"+entity.getId() +"|||"+ message+"------------");
		if(StringUtils.isBlank(entity.getReturnMessage())){
			entity.setReturnMessage(UnicodeUtils.unicodeToStr(message));
		}else{
			entity.setReturnMessage(entity.getReturnMessage() + "/n"+ UnicodeUtils.unicodeToStr(message));
		}
		if(message.equals("over")){
			entity.setReturnTime(LocalDateTime.now());
			entity.setStatus(CommonConstants.SUB_SYS_STATUS_SUCCESS);
		}else if(message.equals("error")){
			entity.setReturnTime(LocalDateTime.now());
			entity.setStatus(CommonConstants.SUB_SYS_STATUS_ERROR);
		}
		subSysOperateService.update2(entity);

	}
	
	@OnClose
	public void onClose() {
		logger.info("========="+entity.getId() +"====close========");
	}

}
