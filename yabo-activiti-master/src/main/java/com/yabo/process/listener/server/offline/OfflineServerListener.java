package com.yabo.process.listener.server.offline;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.constant.ProcessStatusConstant;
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
		logger.info("------------offlineServerListener begin");
		String processInstanceId = execution.getProcessInstanceId();
		Map<String, VariableInstance> map = execution.getVariableInstances();
		ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
		UserService userService = ApplicationContextUtil.getObject(UserService.class);
		ServerOfflineService serverOfflineService = ApplicationContextUtil.getObject(ServerOfflineService.class);
		processApplyService.findByProcessInstanceId(processInstanceId);
		String userId = map.get("userId")==null?null:map.get("userId").getTextValue();
		Optional<UserEntity> user = userService.findById(userId);

		VariableInstance detailVariable = map.get("details");
		logger.info("------------offlineServerListener details：{}",detailVariable);
		if(detailVariable!=null) {

			String detailStr = detailVariable.getTextValue();
			if(detailStr == null){
				 detailStr =  new String(detailVariable.getBytes()).substring(7);
			}
			logger.info("------------offlineServerListener detailStr：{}",detailStr);
			JSONArray details = JSON.parseArray(detailStr);
			VariableInstance offlineTimeVariable = map.get("offlineTime");
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			LocalDateTime offlineTime = (offlineTimeVariable==null||"null".equals(offlineTimeVariable.getTextValue())||StringUtils.isBlank(offlineTimeVariable.getTextValue()))?LocalDateTime.now():LocalDateTime.parse(offlineTimeVariable.getTextValue(), dateTimeFormatter);

			@SuppressWarnings({ "unchecked" })
			List<ServerOfflineEntity> serverOfflineList = details==null?new ArrayList<ServerOfflineEntity>():details.parallelStream()
			.map(detail->{
				ServerOfflineEntity serverOffline = new ServerOfflineEntity();
				List<Map<String, Object>> detailObject = (List<Map<String, Object>>)detail;
				for(Map<String, Object> detailObj:detailObject){
					if(StringUtils.equals((CharSequence) detailObj.get("id"), "domainName")) {
						serverOffline.setServerName(String.valueOf(detailObj.get("value")));
					}
					if(StringUtils.equals((CharSequence) detailObj.get("id"), "innerIP")) {
						serverOffline.setServerInnerIp(String.valueOf(detailObj.get("value")));
					}
					if(StringUtils.equals((CharSequence) detailObj.get("id"), "outerIP")) {
						serverOffline.setServerOuterIp(String.valueOf(detailObj.get("value")));
					}
					serverOffline.setUserId(userId);
					serverOffline.setProcessInstanceId(processInstanceId);
					serverOffline.setUserName(user.map(UserEntity::getName).orElse(""));
					serverOffline.setStatus(ProcessStatusConstant.PROCESSING);
					serverOffline.setApplyTime(offlineTime);
				}
				return serverOffline;
			})
			.collect(Collectors.toList());
			serverOfflineList.forEach(obj->{
				serverOfflineService.save(obj);
			});
		}
	}
}
