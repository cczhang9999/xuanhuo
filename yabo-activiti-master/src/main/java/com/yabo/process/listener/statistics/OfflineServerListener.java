package com.yabo.process.listener.statistics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.entity.ServerOfflineEntity;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.service.ServerOfflineService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;

public class OfflineServerListener implements ExecutionListener {
	Logger logger = LoggerFactory.getLogger(this.getClass());
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		String processInstanceId = execution.getProcessInstanceId();
		Map<String, VariableInstance> map = execution.getVariableInstances();
		ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
		UserService userService = ApplicationContextUtil.getObject(UserService.class);
		ServerOfflineService serverOfflineService = ApplicationContextUtil.getObject(ServerOfflineService.class);
		ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(processInstanceId);
		String userId = map.get("userId")==null?null:map.get("userId").getTextValue();
		Optional<UserEntity> user = userService.findById(userId);
		String details = processApply==null?null:processApply.getDetail();
		JSONArray jsonArr = details==null?null:JSONObject.parseArray(details);
		
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) jsonArr.get(0);
		
		@SuppressWarnings("unchecked")
		List<CompletableFuture<ServerOfflineEntity>> serverOfflineList = detailListMap.parallelStream()
				.filter(detailObject->StringUtils.equals((CharSequence) detailObject.get("id"), "details") && detailObject.containsKey("children"))
				.map(detailMap->(List<List<Map<String, Object>>>)detailMap.get("children"))
				.flatMap(List::stream)
				.map(child->CompletableFuture.supplyAsync(()->{
					Map<String, Object> tmp = new HashMap<String, Object>();
					for(Map<String, Object> detailObj:child){
						if(StringUtils.equals((CharSequence) detailObj.get("id"), "domainName")) {
							tmp.put("domainName", detailObj.get("value"));
						}
						if(StringUtils.equals((CharSequence) detailObj.get("id"), "innerIP")) {
							tmp.put("innerIP", detailObj.get("value"));
						}
						if(StringUtils.equals((CharSequence) detailObj.get("id"), "outerIP")) {
							tmp.put("outerIP", detailObj.get("value"));
						}
					}
					return tmp;
				})
				.thenCombine(CompletableFuture.supplyAsync(()->{
					Optional<String> applyTime = detailListMap.parallelStream().filter(detailObject->StringUtils.equals((CharSequence) detailObject.get("id"), "offlineTime")).map(detailObject->(String) detailObject.get("value")).findAny();
					DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
					LocalDateTime d = LocalDateTime.parse(applyTime.get(), dateTimeFormatter);
					return d;
				}), (obj, datetime)->new ServerOfflineEntity(userId, processInstanceId, user.map(UserEntity::getName).orElse(""), (String)obj.get("domainName"), (String)obj.get("innerIP"), (String)obj.get("outerIP"), datetime, ProcessStatusConstant.PROCESSING)))
				.collect(Collectors.toList());
		List<ServerOfflineEntity> serverOfflines = serverOfflineList.stream().map(CompletableFuture::join).collect(Collectors.toList());
		serverOfflines.forEach(obj->{
			serverOfflineService.save(obj);
		});
	}
}
