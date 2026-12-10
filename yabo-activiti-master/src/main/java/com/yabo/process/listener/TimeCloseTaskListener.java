package com.yabo.process.listener;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.task.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.text.ParseException;
import java.util.Date;
import java.util.Optional;

/**
 * 超时系统自动验收
 * 
 * @author haaland
 *
 */
public class TimeCloseTaskListener implements ExecutionListener {

	private static final long serialVersionUID = 1L;

	private Logger logger = LoggerFactory.getLogger(getClass());

	private UserService userService = ApplicationContextUtil.getObject(UserService.class);

	private ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
	
	private ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);

	@Override
	public void notify(DelegateExecution execution) throws ParseException {
		ExecutionEntity exe = (ExecutionEntity) execution;
		ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();
		//获取当前活跃的审批节点
		Task task = processEngine.getTaskService().createTaskQuery().processInstanceId(execution.getProcessInstanceId())
				.active().singleResult();
		if (ObjectUtils.isEmpty(task)) {
			return;
		}
		try {
			String assignee = task.getAssignee();
			String processInstanceId = task.getProcessInstanceId();
			String taskDefinitionKey = task.getTaskDefinitionKey();
			String params = "[{\"status\":\""+exe.getCurrentActivityName()+"\"},{\"id\":\"remark\",\"name\":\"描述\",\"value\":\"系统定时自动验收\"}]";
			// 下面是添加日志记录
			ActLogEntity actLog = new ActLogEntity();
			actLog.setUserId(assignee);
			Optional<UserEntity> user = userService.findById(assignee);
			actLog.setUserName(user.isPresent() ? user.get().getName() : "");
			actLog.setProcessInstanceId(processInstanceId);
			actLog.setTaskDefinitionKey(taskDefinitionKey);
			actLog.setDetail(params);
			actLog.setOperateTime(new Date());
			actLogService.save(actLog);
			//更新流程结束方式
			ProcessApplyEntity processApplyEntity=processApplyService.findByProcessInstanceId(processInstanceId);
			processApplyEntity.setEndType(ProcessStatusConstant.FINISH_PROCESS_AUTO);
			processApplyService.save(processApplyEntity);
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("系统定时审批验收失败" + task);
		}

	}
}
