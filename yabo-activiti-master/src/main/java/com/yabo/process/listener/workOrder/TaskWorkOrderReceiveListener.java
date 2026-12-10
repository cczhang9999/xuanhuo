package com.yabo.process.listener.workOrder;

import com.yabo.process.entity.WorkOrderEntity;
import com.yabo.process.service.WorkOrderService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.DateFormateUtil;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 监听工单验收完成时间信息
 */
public class TaskWorkOrderReceiveListener implements TaskListener {

	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask)  {
		String processInstanceId = delegateTask.getProcessInstanceId();
		WorkOrderService workOrderService = ApplicationContextUtil.getObject(WorkOrderService.class);
		//设置工单验收完成时间
		WorkOrderEntity workOrderEntity = workOrderService.findByProcessInstanceId(processInstanceId);
		workOrderEntity.setProcessDoneTime(LocalDateTime.now());
		workOrderService.update(workOrderEntity);
	}
}
