package com.yabo.process.listener.portMapping;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.PortMappingRecordEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.PortMappingRecordService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.JwtUtil;

import io.jsonwebtoken.Claims;

public class PortMappingRecordListener implements ExecutionListener {
	Logger logger = LoggerFactory.getLogger(getClass());

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
		String token = request.getHeader("authorization");
		Claims claims = JwtUtil.verifyJwt(token);
		Map<?, ?> userData = (Map<?, ?>) claims.get("data");
		String operateUserId = String.valueOf(userData.get("user_id"));
		
		String processInstanceId = execution.getProcessInstanceId();
		Map<String, VariableInstance> map = execution.getVariableInstances();
		UserService userService = ApplicationContextUtil.getObject(UserService.class);
		PortMappingRecordService portMappingRecordService = ApplicationContextUtil.getObject(PortMappingRecordService.class);
		ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
		String userId = map.get("userId")==null?null:map.get("userId").getTextValue();
		Optional<UserEntity> user = userService.findById(userId);
		
		ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
		
		Optional<UserEntity> operateUser = userService.findById(operateUserId);
		
		VariableInstance detailVariable = map.get("infos");
		String detailStr = detailVariable.getTextValue();
		JSONArray details = JSON.parseArray(detailStr);
		
		List<PortMappingRecordEntity> portMappingRecordList = details.parallelStream()
		.map(detail->{
			PortMappingRecordEntity portMappingRecord = new PortMappingRecordEntity();
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> detailObject = (List<Map<String, Object>>)detail;
			for(Map<String, Object> detailObj:detailObject){
				if(StringUtils.equals((CharSequence) detailObj.get("id"), "origin_ip")) {
					portMappingRecord.setOriginIp(String.valueOf(detailObj.get("value")));
				}
				if(StringUtils.equals((CharSequence) detailObj.get("id"), "origin_port")) {
					portMappingRecord.setOriginPort(String.valueOf(detailObj.get("value")));
				}
				if(StringUtils.equals((CharSequence) detailObj.get("id"), "remark") && detailObj.get("value")!=null) {
					portMappingRecord.setRemark(String.valueOf(detailObj.get("value")));
				}
				if(StringUtils.equals((CharSequence) detailObj.get("id"), "outterIP")) {
					portMappingRecord.setOuterIp(String.valueOf(detailObj.get("value")));
				}
				if(StringUtils.equals((CharSequence) detailObj.get("id"), "outterPort")) {
					portMappingRecord.setOuterPort(String.valueOf(detailObj.get("value")));
				}
				
				portMappingRecord.setApplyUserId(userId);
				portMappingRecord.setApplyUserName(user.map(UserEntity::getName).orElse(""));
				portMappingRecord.setProcessInstanceId(processInstanceId);
				portMappingRecord.setStatus(ProcessStatusConstant.PROCESSING);
				portMappingRecord.setApplyTime(processApplyEntity.getApplyTime());
				portMappingRecord.setOperateUserId(operateUserId);
				portMappingRecord.setOperateUserName(operateUser.map(UserEntity::getName).orElse(""));
				
			}
			return portMappingRecord;
		})
		.collect(Collectors.toList());
		portMappingRecordList.forEach(obj->{
			portMappingRecordService.save(obj);
		});
	}

}
