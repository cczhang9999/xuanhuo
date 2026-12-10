package com.yabo.system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.yabo.system.entity.MessageTemplateEntity;

@Repository
public interface MessageTemplateRepository
		extends JpaRepository<MessageTemplateEntity, String>, JpaSpecificationExecutor<MessageTemplateEntity> {

	MessageTemplateEntity findByNameAndIsDel(String name, String isDel);

	MessageTemplateEntity findFirstByModelKeyAndMessageSourceAndIsEnableAndIsDelOrderByUpdateTimeDesc(
			String modelKey, String messageSource, String isEnable, String isDel);

	List<MessageTemplateEntity> findByMessageSourceAndIsEnableAndIsDelOrderByUpdateTimeDesc(
			String messageSource, String isEnable, String isDel);
}
