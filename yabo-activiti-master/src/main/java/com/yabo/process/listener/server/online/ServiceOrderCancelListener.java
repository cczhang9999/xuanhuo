package com.yabo.process.listener.server.online;

import java.util.HashMap;
import java.util.Map;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;

import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.system.entity.ServiceOrderRecordEntity;
import com.yabo.system.service.ServiceOrderRecordService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;

public class ServiceOrderCancelListener implements JavaDelegate {

	@Override
	public void execute(DelegateExecution execution) throws Exception {
		ServiceOrderRecordService serviceOrderRecordService = ApplicationContextUtil.getObject(ServiceOrderRecordService.class);
		ServiceOrderRecordEntity serviceOrderRecord = serviceOrderRecordService.findByProcessInstanceId(execution.getProcessInstanceId());
		if(serviceOrderRecord!=null) {
			String order_no = serviceOrderRecord.getOrderNo();

			String url = ConfigurationPrestrain.configurations.get("cmdb.base.url")+"/api/rds/api/ecs/order/cancel/";
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("order", order_no);
			CMDBUtil.changServerOrderStatus(url, map);
		}
	}

}
