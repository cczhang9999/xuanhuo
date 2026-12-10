package com.yabo.process.listener.workOrder;

import com.yabo.process.entity.WorkOrderEntity;
import com.yabo.process.service.WorkOrderService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.DateFormateUtil;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

/**
 * 监听工单响应信息
 */
public class TaskWorkOrderResponseListener implements TaskListener {

	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask)  {
		String processInstanceId = delegateTask.getProcessInstanceId();
		WorkOrderService workOrderService = ApplicationContextUtil.getObject(WorkOrderService.class);
		UserService userService = ApplicationContextUtil.getObject(UserService.class);
		Map<String, VariableInstance> map = delegateTask.getVariableInstances();
		//设置工单验收完成时间
		WorkOrderEntity workOrderEntity = new WorkOrderEntity();
		//获取节点处理人
		String userId = delegateTask.getAssignee();
		Optional<UserEntity> user = userService.findById(userId);
		String userName = user.map(UserEntity::getName).orElse("");
		//设置期望完成时间
		VariableInstance releaseTimeVariableInstance = map.get("releaseTime");
		if(releaseTimeVariableInstance != null){
			workOrderEntity.setReleaseTime(DateFormateUtil.parseStringToLocalDateTime(releaseTimeVariableInstance.getTextValue()));
		}
		//判断是否需要设置 预计完成时间
		VariableInstance dateTimeVariableInstance = map.get("dateTime");
		if(dateTimeVariableInstance != null){
			workOrderEntity.setPlanTime(DateFormateUtil.parseStringToLocalDateTime(dateTimeVariableInstance.getTextValue()));
		}
		workOrderEntity.setProcessInstanceId(processInstanceId);
		workOrderEntity.setResponseUser(userName);
		workOrderEntity.setResponseTime(LocalDateTime.now());
		//防止出现多次主管审批（流程异常）
		WorkOrderEntity workOrderEntityOld = workOrderService.findByProcessInstanceId(processInstanceId);
		if(workOrderEntityOld == null){
			workOrderService.save(workOrderEntity);
		}else{
			workOrderEntity.setId(workOrderEntityOld.getId());
			workOrderService.update(workOrderEntity);
		}

	}

}
