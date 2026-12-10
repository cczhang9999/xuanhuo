package com.yabo.process.entity;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import javax.websocket.ClientEndpoint;
import javax.websocket.OnClose;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.service.ActLogService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;

@ClientEndpoint
public class DomainSyncBean {
	
	private Logger logger = LoggerFactory.getLogger(this.getClass());
	
	private String processInstanceId;
	private Optional<Object> tagOptional;
	
	public DomainSyncBean(String processInstanceId, Optional<Object> tagOptional) {
		this.processInstanceId = processInstanceId;
		this.tagOptional = tagOptional;
	}
	
	@OnOpen
	public void onOpen(Session session) {
		logger.info("websocket连接上......");
	}
	
	@OnMessage
	public void onMessage(String message) {
		ActLogService ActLogService = ApplicationContextUtil.getObject(ActLogService.class);
		logger.info(message);
		
		JSONObject obj = JSONObject.isValid(message)?(JSONObject) JSONObject.parse(message):null;
		if(obj!=null && !StringUtils.isEmpty(obj.getString("domain"))) {
			String domainName = obj.getString("domain");
			
			if(obj.getInteger("code")==1) {//同步成功，打上标签，查询标签ID
				try {
					String queryResult = CMDBUtil.searchDomainByName(domainName);
					Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(queryResult);
					if(String.valueOf(jsonMap.get("code")).equals("0")) {
						JSONArray domainArr = JSON.parseArray(jsonMap.get("data").toString());
						if(domainArr.size()>0) {
							JSONObject domainObject = domainArr.getJSONObject(0);
							String domainId = domainObject.getString("id");
							if(StringUtils.isNotBlank(domainId) && tagOptional.isPresent()) {
								CMDBUtil.updateDomain(domainId, String.valueOf(tagOptional.get()));
							}
						}
					}
				} catch (ParseException e) {
					logger.error("域名标签更新失败。。。");
//					e.printStackTrace();
				} catch (URISyntaxException e) {
					logger.error("域名标签更新失败。。。");
//					e.printStackTrace();
				} catch (IOException e) {
					logger.error("域名标签更新失败。。。");
//					e.printStackTrace();
				}
			}
			
			ActLogEntity actLog = this.getActLog(ActLogService, processInstanceId, 5);
			if(!ObjectUtils.isEmpty(actLog)) {
				String detail = actLog.getDetail();
				JSONArray detailArr = JSONObject.parseArray(detail);
				for(Object det : detailArr) {
					@SuppressWarnings("unchecked")
					Map<String, Object> detMap = (Map<String, Object>)det;
					if(detMap.containsKey("name") && domainName.equals(detMap.get("name"))) {
						detMap.put("value", obj.getString("msg"));
						detMap.put("code", obj.get("code"));
					}
				}
				String newDetailStr = JSON.toJSONString(detailArr);
				actLog.setDetail(newDetailStr);
				ActLogService.saveAndFlush(actLog);
			}
		}
		logger.info(processInstanceId);
	}
	
	@OnClose
	public void onClose() {}
	
	/**
	 * 
	 * @param ActLogService
	 * @param processInstanceId
	 * @return
	 */
	private ActLogEntity getActLog(ActLogService ActLogService, String processInstanceId, int times) {
		ActLogEntity actLog = null;
		int n = 0;
		while(n<times) {
			actLog = ActLogService.findByProcessInstanceIdAndTaskDefinitionKey(processInstanceId, "sync");
			if(actLog==null) {
				try {
					int a = n;
					logger.info("----------------------------------"+n);
					++n;
					logger.info(a+"----------------------------------"+n);
					if(n<times)
						TimeUnit.SECONDS.sleep(times);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}else
				break;
		}
		return actLog;
	}
}
