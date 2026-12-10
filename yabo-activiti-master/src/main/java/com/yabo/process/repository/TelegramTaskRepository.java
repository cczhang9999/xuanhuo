package com.yabo.process.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.TelegramTaskEntity;

@Repository
public interface TelegramTaskRepository extends JpaRepository<TelegramTaskEntity, String>, JpaSpecificationExecutor<TelegramTaskEntity> {

	TelegramTaskEntity findByTaskId(String taskId);

	List<TelegramTaskEntity> findByProcessInstanceIdAndStatus(String processInstanceId, String status);

	List<TelegramTaskEntity> findByProcessInstanceIdAndTaskIdAndStatus(String processInstanceId, String taskId,
			String status);

	List<TelegramTaskEntity> findByProcessInstanceIdAndChatIdOrderByCreateTimeDesc(String processInstanceId,
			long chatId);

}
