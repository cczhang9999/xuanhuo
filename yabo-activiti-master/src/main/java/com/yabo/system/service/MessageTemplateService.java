package com.yabo.system.service;

import java.util.Map;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.MessageTemplateEntity;

public interface MessageTemplateService extends BaseService<MessageTemplateEntity> {

	MessageTemplateEntity findByNameAndIsDel(String name, String isDel);

	/**
	 * 按关联流程 + 消息来源查找启用中的模板（未删除）
	 */
	MessageTemplateEntity findEnabledByModelKeyAndSource(String modelKey, String messageSource);

	/**
	 * 按消息来源查找通用模板（modelKey 为空）
	 */
	MessageTemplateEntity findEnabledGeneralBySource(String messageSource);

	/**
	 * 渲染模板：用 params 替换 {{key}}；无模板时返回 fallback
	 */
	String render(String modelKey, String messageSource, Map<String, Object> params, String fallback);

	/**
	 * 仅使用流程专属模板；未关联该流程时直接返回 fallback（不套用通用模板）
	 */
	String renderProcess(String modelKey, String messageSource, Map<String, Object> params, String fallback);

	/**
	 * 解析实际使用的消息来源（用于 source_name）
	 */
	String resolveMessageSource(String modelKey, String defaultSource);

	/**
	 * 解析流程专属模板的消息来源；无专属模板时返回 defaultSource
	 */
	String resolveProcessMessageSource(String modelKey, String defaultSource);
}
