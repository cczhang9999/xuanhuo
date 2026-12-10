package com.yabo.process.listener.workOrder;

import com.yabo.process.entity.WorkOrderEntity;
import com.yabo.process.service.WorkOrderService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.DateFormateUtil;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

/**
 * 监听工单预计完成时间信息
 */
public class TaskWorkOrderPlanListener implements TaskListener {

	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask)  {
		String processInstanceId = delegateTask.getProcessInstanceId();
		WorkOrderService workOrderService = ApplicationContextUtil.getObject(WorkOrderService.class);
		Map<String, VariableInstance> map = delegateTask.getVariableInstances();
		//判断是否需要设置 预计完成时间
		VariableInstance dateTimeVariableInstance = map.get("dateTime");
		if(dateTimeVariableInstance != null){
			WorkOrderEntity workOrderEntity = workOrderService.findByProcessInstanceId(processInstanceId);
			workOrderEntity.setPlanTime(DateFormateUtil.parseStringToLocalDateTime(dateTimeVariableInstance.getTextValue()));
			workOrderService.update(workOrderEntity);
		}
	}
}
