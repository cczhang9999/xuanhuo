package com.yabo.process.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.TelegramTaskEntity;
import com.yabo.process.repository.TelegramTaskRepository;
import com.yabo.process.service.TelegramTaskService;

@Transactional(propagation=Propagation.REQUIRED,isolation=Isolation.DEFAULT,timeout=60)
@Service
public class TelegramTaskServiceImpl extends BaseServiceImpl<TelegramTaskEntity> implements TelegramTaskService {

	@Autowired
	private TelegramTaskRepository telegramTaskRepository;
	
	@Override
	public TelegramTaskEntity findByTaskId(String taskId) {
		return telegramTaskRepository.findByTaskId(taskId);
	}

	@Override
	public List<TelegramTaskEntity> findByProcessInstanceIdAndStatus(String processInstanceId, String status) {
		return telegramTaskRepository.findByProcessInstanceIdAndStatus(processInstanceId, status);
	}

	@Override
	public List<TelegramTaskEntity> findByProcessInstanceIdAndTaskIdAndStatus(String processInstanceId, String taskId,
			String status) {
		return telegramTaskRepository.findByProcessInstanceIdAndTaskIdAndStatus(processInstanceId, taskId, status);
	}

	@Override
	public List<TelegramTaskEntity> findByProcessInstanceIdAndChatIdOrderByCreateTimeDesc(String processInstanceId,
			long chatId) {
		return telegramTaskRepository.findByProcessInstanceIdAndChatIdOrderByCreateTimeDesc(processInstanceId, chatId);
	}

}
