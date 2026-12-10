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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

/**
 * 监听工单处理信息
 */
public class TaskWorkOrderProcessListener implements TaskListener {

	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask)  {
		String processInstanceId = delegateTask.getProcessInstanceId();
		WorkOrderService workOrderService = ApplicationContextUtil.getObject(WorkOrderService.class);
		UserService userService = ApplicationContextUtil.getObject(UserService.class);
		//获取节点处理人
		String userId = delegateTask.getAssignee();
		if(StringUtils.isNotBlank(userId)){
			Optional<UserEntity> user = userService.findById(userId);
			String userName = user.map(UserEntity::getName).orElse("");
			WorkOrderEntity workOrderEntity = workOrderService.findByProcessInstanceId(processInstanceId);
			workOrderEntity.setProcessUser(userName);
			workOrderService.update(workOrderEntity);
		}
	}

}
