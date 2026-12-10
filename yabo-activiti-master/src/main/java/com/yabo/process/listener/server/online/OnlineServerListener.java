package com.yabo.process.listener.server.online;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.persistence.entity.VariableInstanceEntity;
import org.activiti.engine.impl.variable.LongStringType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ServerOnlineEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ServerOnlineService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;

public class OnlineServerListener implements ExecutionListener {
	Logger logger = LoggerFactory.getLogger(this.getClass());
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@SuppressWarnings("unchecked")
	@Override
	public void notify(DelegateExecution execution) throws Exception {
		String processInstanceId = execution.getProcessInstanceId();
		Map<String, VariableInstance> map = execution.getVariableInstances();
		UserService userService = ApplicationContextUtil.getObject(UserService.class);
		ServerOnlineService serverOnlineService = ApplicationContextUtil.getObject(ServerOnlineService.class);
		ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
		String userId = map.get("userId")==null?null:map.get("userId").getTextValue();
		Optional<UserEntity> user = userService.findById(userId);
		
		VariableInstance dv = map.get("details");
		
		if(dv!=null) {
			VariableInstanceEntity detailVariable = (VariableInstanceEntity)dv;
			String detailStr = null;
			if(detailVariable.getType() instanceof LongStringType) {
				detailStr = (String) detailVariable.getValue();
			}else {
				detailStr = detailVariable.getTextValue();
			}
			if(StringUtils.isNotBlank(detailStr)) {
				JSONArray details = JSON.parseArray(detailStr);
				
				if(details.size()>0) {
					ActLogEntity startActLog = actLogService.findByProcessInstanceIdAndTaskDefinitionKey(processInstanceId, "startEvent");
					JSONArray arr = JSONObject.parseArray(startActLog.getDetail());
					
					List<CompletableFuture<ServerOnlineEntity>> serverOnlineList = details.parallelStream().map(detail->CompletableFuture.supplyAsync(()->{
						Map<String, Object> tmp = new HashMap<String, Object>();
						List<Map<String, Object>> detailObject = (List<Map<String, Object>>)detail;
						for(Map<String, Object> detailObj:detailObject){
							if(StringUtils.equals((CharSequence) detailObj.get("id"), "domainName")) {
								tmp.put("domainName", detailObj.get("value"));
							}
							if(StringUtils.equals((CharSequence) detailObj.get("id"), "domainInnerIP")) {
								tmp.put("domainInnerIP", detailObj.get("value"));
							}
							if(StringUtils.equals((CharSequence) detailObj.get("id"), "domainOuterIP")) {
								tmp.put("domainOuterIP", detailObj.get("value"));
							}
						}
						return tmp;
					}).thenCombine(CompletableFuture.supplyAsync(()->{
						Optional<String> applyTime = arr.parallelStream().map(obj->(Map<String, Object>)obj).filter(currentNode->StringUtils.equals((CharSequence) currentNode.get("id"), "applyTime")).map(currentNode->(String) currentNode.get("value")).findAny();
						DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
						LocalDateTime datetime = LocalDateTime.parse(applyTime.get(), dateTimeFormatter);
						return datetime;
					}), (obj, datetime)->new ServerOnlineEntity(userId, processInstanceId, user.map(UserEntity::getName).orElse(""), (String)obj.get("domainName"), (String)obj.get("domainInnerIP"), (String)obj.get("domainOuterIP"), datetime, ProcessStatusConstant.PROCESSING)))
					.collect(Collectors.toList());
					
					List<ServerOnlineEntity> serverOnlines = serverOnlineList.stream().map(CompletableFuture::join).collect(Collectors.toList());
					serverOnlines.forEach(obj->{
						serverOnlineService.save(obj);
					});
				}
			}
		}
	}

}
