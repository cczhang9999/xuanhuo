package com.yabo.process.listener.bastion;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.util.CMDBUtil;

public class BastionAccountCreateListener implements JavaDelegate {

	private Logger logger = LoggerFactory.getLogger(BastionAccountCreateListener.class);
	
	@Override
	public void execute(DelegateExecution execution) throws Exception {
		execution.setVariable("executeResult", false);
		VariableInstance loginName = execution.getVariableInstance("loginName");//	
		VariableInstance userName = execution.getVariableInstance("userName");//
		VariableInstance email = execution.getVariableInstance("email");//	
		VariableInstance department = execution.getVariableInstance("department");//	
		VariableInstance role = execution.getVariableInstance("role");//
		VariableInstance usergroups = execution.getVariableInstance("usergroups");//
		VariableInstance startTime = execution.getVariableInstance("startTime");//
		VariableInstance closeTime = execution.getVariableInstance("closeTime");//
		VariableInstance phoneNumber = execution.getVariableInstance("phoneNumber");//
		VariableInstance ensurePassword = execution.getVariableInstance("ensurePassword");//	
		VariableInstance loginModifyPwd = execution.getVariableInstance("loginModifyPwd");//
		VariableInstance password = execution.getVariableInstance("password");//
		VariableInstance authInfo = execution.getVariableInstance("authInfo");//
		VariableInstance belong = execution.getVariableInstance("belong");//
		VariableInstance authType = execution.getVariableInstance("authType");//
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("loginName", loginName.getTextValue());
		params.put("userName", userName.getTextValue());
		params.put("authType", authType.getTextValue());
		params.put("authInfo", authInfo.getTextValue());
		params.put("password", password.getTextValue());
		params.put("ensurePassword", ensurePassword.getTextValue());
		params.put("loginModifyPwd", loginModifyPwd.getLongValue());
		params.put("phoneNumber", phoneNumber==null||"null".equals(phoneNumber.getTextValue())||StringUtils.isBlank(phoneNumber.getTextValue())?null:phoneNumber.getTextValue());
		params.put("email", email==null||"null".equals(email.getTextValue())||StringUtils.isBlank(email.getTextValue())?null:email.getTextValue());
		params.put("belong", belong==null||"null".equals(belong.getTextValue())||StringUtils.isBlank(belong.getTextValue())?null:"亚博".equals(belong.getTextValue())?"yb":"包网".equals(belong.getTextValue())?"bw":"");
		
		params.put("department", department==null||"null".equals(department.getTextValue())||StringUtils.isBlank(department.getTextValue())?null:department.getTextValue());
		
		if(!StringUtils.isBlank(usergroups.getTextValue()) && !usergroups.getTextValue().contains("null")) {
			Set<String> groups = new HashSet<String>(Arrays.asList(usergroups.getTextValue().split(",")));
			params.put("usergroups", groups);
		}
		params.put("role", role==null||"null".equals(role.getTextValue())||StringUtils.isBlank(role.getTextValue())?null:role.getTextValue());
		
		if(startTime!=null && !"null".equals(startTime.getTextValue()) && !StringUtils.isBlank(startTime.getTextValue()) && closeTime!=null && !"null".equals(closeTime.getTextValue()) && !StringUtils.isBlank(closeTime.getTextValue())) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			
			Date stime = sdf.parse(startTime.getTextValue());
			params.put("validFrom", sdf.format(stime));
			
			Date time = sdf.parse(closeTime.getTextValue());
			params.put("validTo", sdf.format(time));
		}
		
//		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
//	    String closeTimeStr = sdf2.format(time);
//		
//		execution.setVariable("closeTime", closeTimeStr);
		
		String result = CMDBUtil.bastionAccountCreate(params);
		JSONObject obj = JSON.parseObject(result);
		if(obj.getIntValue("code")==20000) {
			execution.setVariable("executeResult", true);
		}else {
			logger.info(obj.getString("msg"));
		}
	}

}
