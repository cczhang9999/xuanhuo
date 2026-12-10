package com.yabo.process.listener.server.online;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSON;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ServerOnlineEntity;
import com.yabo.process.service.ServerOnlineService;
import com.yabo.system.entity.ServiceOrderRecordEntity;
import com.yabo.system.service.ServiceOrderRecordService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;

public class OnlineStatusListener implements ExecutionListener {
	private Logger logger = LoggerFactory.getLogger(this.getClass());
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		String processInstanceId = execution.getProcessInstanceId();
		ServerOnlineService serverOnlineService = ApplicationContextUtil.getObject(ServerOnlineService.class);
		List<ServerOnlineEntity> serverOnlines = serverOnlineService.findByProcessInstanceId(processInstanceId);
		serverOnlines.forEach(serverOnline->{
			serverOnline.setStatus(ProcessStatusConstant.FINISH_PROCESS);
			serverOnlineService.update(serverOnline);
		});

		ServiceOrderRecordService serviceOrderRecordService = ApplicationContextUtil.getObject(ServiceOrderRecordService.class);
		ServiceOrderRecordEntity serviceOrderRecord = serviceOrderRecordService.findByProcessInstanceId(execution.getProcessInstanceId());
		if(serviceOrderRecord!=null) {
			String order_no = serviceOrderRecord.getOrderNo();
			String url = ConfigurationPrestrain.configurations.get("cmdb.base.url")+"/api/rds/api/ecs/order/clinch/";
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("order", order_no);
			String result = CMDBUtil.changServerOrderStatus(url, map);
			@SuppressWarnings("unchecked")
			Map<String, Object> mapResult = (Map<String, Object>) JSON.parse(result);
			if((int)mapResult.get("code")==20000) {
				logger.debug(result);
			}
			
		}
	}

}
