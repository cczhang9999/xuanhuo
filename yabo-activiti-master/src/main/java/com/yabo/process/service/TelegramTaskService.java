package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.TelegramTaskEntity;

public interface TelegramTaskService extends BaseService<TelegramTaskEntity> {

	TelegramTaskEntity findByTaskId(String taskId);
	
	List<TelegramTaskEntity> findByProcessInstanceIdAndStatus(String processInstanceId, String status);

	List<TelegramTaskEntity> findByProcessInstanceIdAndTaskIdAndStatus(String processInstanceId, String taskId, String status);
	
	List<TelegramTaskEntity> findByProcessInstanceIdAndChatIdOrderByCreateTimeDesc(String processInstanceId, long chatId);
}
