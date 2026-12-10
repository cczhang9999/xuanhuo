package com.yabo.process.listener.server.online;

import java.util.Map;
import java.time.LocalDateTime;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.yabo.system.entity.ServiceOrderRecordEntity;
import com.yabo.system.service.ServiceOrderRecordService;
import com.yabo.util.ApplicationContextUtil;

public class ServiceOrderListener implements JavaDelegate {

	private Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Override
	public void execute(DelegateExecution execution) throws Exception {
		Map<String, VariableInstance> map = execution.getVariableInstances();
		ServiceOrderRecordService serviceOrderRecordService = ApplicationContextUtil.getObject(ServiceOrderRecordService.class);
		
		VariableInstance orderVariable = map.get("order");
		
		if(orderVariable!=null && !"null".equals(orderVariable.getTextValue()) && StringUtils.isNotBlank(orderVariable.getTextValue())) {
			ServiceOrderRecordEntity serviceOrderRecord = new ServiceOrderRecordEntity(execution.getProcessInstanceId(), orderVariable.getTextValue(), LocalDateTime.now());
			serviceOrderRecordService.save(serviceOrderRecord);
			logger.debug(orderVariable.getTextValue());
		}
		
//		if(isPrivateVariable!=null) {
//			boolean flag = isPrivateVariable.getLongValue()==1L?true:false;
//			if(flag) {
//				VariableInstance contentVariable = map.get("content");
//				VariableInstance projectVariable = map.get("project");
//				VariableInstance userIdVariable = map.get("userId");
//				UserService userService = ApplicationContextUtil.getObject(UserService.class);
//				ServiceOrderRecordService serviceOrderRecordService = ApplicationContextUtil.getObject(ServiceOrderRecordService.class);
//				
//				if(contentVariable!=null && !"null".equals(contentVariable.getTextValue()) && StringUtils.isNotBlank(contentVariable.getTextValue())) {
//					JSON.parseArray(contentVariable.getTextValue()).parallelStream().map(config->(List<Map<String, Object>>)config)
//					.forEach(obj->{
//						Map<String, Object> params = new HashMap<String, Object>();
//						for(Map<String, Object> m: obj) {
//							if("region".equals(m.get("id"))) {
//								params.put("region", m.get("value"));
//							}
//							if("cpu".equals(m.get("id"))) {
//								params.put("cpu", m.get("value"));
//							}
//							if("ram".equals(m.get("id"))) {
//								params.put("ram", m.get("value"));
//							}
//							if("intranet".equals(m.get("id"))) {
//								params.put("intranet", m.get("value"));
//							}
//							if("teu".equals(m.get("id"))) {
//								params.put("teu", m.get("value"));
//							}
//							if("network".equals(m.get("id"))) {
//								params.put("network", m.get("value"));
//							}
//							if("mirror".equals(m.get("id"))) {
//								params.put("mirror", m.get("value"));
//							}
//							if("storage".equals(m.get("id"))) {
//								params.put("storage", m.get("value"));
//							}
//							if("period".equals(m.get("id"))) {
//								params.put("period", m.get("value"));
//							}
//							if("storage_cap".equals(m.get("id"))) {
//								params.put("storage_cap", m.get("value"));
//							}
//							if("is_ipv6".equals(m.get("id"))) {
//								params.put("is_ipv6", m.get("value"));
//							}
//							if("number".equals(m.get("id"))) {
//								params.put("number", m.get("value"));
//							}
//							if("user".equals(m.get("id"))) {
//								params.put("user", m.get("value"));
//							}
//							if(userIdVariable!=null && !"null".equals(userIdVariable.getTextValue()) && StringUtils.isNotBlank(userIdVariable.getTextValue())){
//								UserEntity user = userService.findById(userIdVariable.getTextValue());
//								params.put("user", user.getName());
//							}
//							
//							params.put("depart", (projectVariable!=null && !"null".equals(projectVariable.getTextValue()) && StringUtils.isNotBlank(projectVariable.getTextValue()))?projectVariable.getTextValue():"");
//						}
//						try {
//							String result = CMDBUtil.getServerPrice(params);
//							
//							if(true) {
//								ServiceOrderRecordEntity serviceOrderRecord = new ServiceOrderRecordEntity(execution.getProcessInstanceId(), "", LocalDateTime.now());
//								serviceOrderRecordService.save(serviceOrderRecord);
//							}
//							
//							logger.debug(result);
//						} catch (Exception e) {
//							e.printStackTrace();
//						}
//					});
//				}
//			}
//		}
	}

}
