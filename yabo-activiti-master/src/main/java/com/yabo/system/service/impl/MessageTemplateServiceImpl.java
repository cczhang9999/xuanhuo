package com.yabo.system.service.impl;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.system.entity.MessageTemplateEntity;
import com.yabo.system.repository.MessageTemplateRepository;
import com.yabo.system.service.MessageTemplateService;

@Service
public class MessageTemplateServiceImpl extends BaseServiceImpl<MessageTemplateEntity>
		implements MessageTemplateService {

	private static final Logger log = LoggerFactory.getLogger(MessageTemplateServiceImpl.class);

	private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");

	/** 飞机告警默认消息来源 */
	public static final String DEFAULT_SOURCE = "审批系统";

	@Autowired
	private MessageTemplateRepository messageTemplateRepository;

	@Override
	public MessageTemplateEntity findByNameAndIsDel(String name, String isDel) {
		return messageTemplateRepository.findByNameAndIsDel(name, isDel);
	}

	@Override
	public MessageTemplateEntity findEnabledByModelKeyAndSource(String modelKey, String messageSource) {
		if (StringUtils.isBlank(modelKey) || StringUtils.isBlank(messageSource)) {
			return null;
		}
		// 精确匹配（兼容历史单流程）
		MessageTemplateEntity exact = messageTemplateRepository
				.findFirstByModelKeyAndMessageSourceAndIsEnableAndIsDelOrderByUpdateTimeDesc(modelKey, messageSource,
						ProcessStatusConstant.STATE_ENABLE, ProcessStatusConstant.STATE_UN_DEL);
		if (exact != null) {
			return exact;
		}
		// 多流程：model_key 为逗号分隔，命中其中任一 key 即可
		List<MessageTemplateEntity> list = messageTemplateRepository
				.findByMessageSourceAndIsEnableAndIsDelOrderByUpdateTimeDesc(messageSource,
						ProcessStatusConstant.STATE_ENABLE, ProcessStatusConstant.STATE_UN_DEL);
		if (list == null || list.isEmpty()) {
			return null;
		}
		for (MessageTemplateEntity tpl : list) {
			if (StringUtils.isBlank(tpl.getModelKey())) {
				continue;
			}
			String[] keys = tpl.getModelKey().split("[,;|]");
			for (String key : keys) {
				if (modelKey.equals(key.trim())) {
					return tpl;
				}
			}
		}
		return null;
	}

	@Override
	public MessageTemplateEntity findEnabledGeneralBySource(String messageSource) {
		if (StringUtils.isBlank(messageSource)) {
			return null;
		}
		List<MessageTemplateEntity> list = messageTemplateRepository
				.findByMessageSourceAndIsEnableAndIsDelOrderByUpdateTimeDesc(messageSource,
						ProcessStatusConstant.STATE_ENABLE, ProcessStatusConstant.STATE_UN_DEL);
		if (list == null || list.isEmpty()) {
			return null;
		}
		for (MessageTemplateEntity tpl : list) {
			if (StringUtils.isBlank(tpl.getModelKey())) {
				return tpl;
			}
		}
		return null;
	}

	@Override
	public String render(String modelKey, String messageSource, Map<String, Object> params, String fallback) {
		String source = StringUtils.isNotBlank(messageSource) ? messageSource : DEFAULT_SOURCE;
		MessageTemplateEntity tpl = findEnabledByModelKeyAndSource(modelKey, source);
		if (tpl == null) {
			tpl = findEnabledGeneralBySource(source);
		}
		return renderTemplate(tpl, modelKey, source, params, fallback, "通用或流程");
	}

	@Override
	public String renderProcess(String modelKey, String messageSource, Map<String, Object> params, String fallback) {
		String source = StringUtils.isNotBlank(messageSource) ? messageSource : DEFAULT_SOURCE;
		MessageTemplateEntity tpl = findEnabledByModelKeyAndSource(modelKey, source);
		return renderTemplate(tpl, modelKey, source, params, fallback, "流程专属");
	}

	private String renderTemplate(MessageTemplateEntity tpl, String modelKey, String source,
			Map<String, Object> params, String fallback, String templateType) {
		if (tpl == null || StringUtils.isBlank(tpl.getContent())) {
			log.info("未找到{}消息模板, modelKey={}, messageSource={}, 使用监听器默认内容",
					templateType, modelKey, source);
			return fallback;
		}
		String rendered = replacePlaceholders(tpl.getContent(), params);
		log.info("消息模板渲染成功, templateType={}, templateId={}, name={}, modelKey={}",
				templateType, tpl.getId(), tpl.getName(), modelKey);
		return rendered;
	}

	@Override
	public String resolveMessageSource(String modelKey, String defaultSource) {
		String source = StringUtils.isNotBlank(defaultSource) ? defaultSource : DEFAULT_SOURCE;
		MessageTemplateEntity tpl = findEnabledByModelKeyAndSource(modelKey, source);
		if (tpl == null) {
			tpl = findEnabledGeneralBySource(source);
		}
		if (tpl != null && StringUtils.isNotBlank(tpl.getMessageSource())) {
			return tpl.getMessageSource();
		}
		return source;
	}

	@Override
	public String resolveProcessMessageSource(String modelKey, String defaultSource) {
		String source = StringUtils.isNotBlank(defaultSource) ? defaultSource : DEFAULT_SOURCE;
		MessageTemplateEntity tpl = findEnabledByModelKeyAndSource(modelKey, source);
		if (tpl != null && StringUtils.isNotBlank(tpl.getMessageSource())) {
			return tpl.getMessageSource();
		}
		return source;
	}

	static String replacePlaceholders(String content, Map<String, Object> params) {
		if (StringUtils.isBlank(content)) {
			return "";
		}
		if (params == null || params.isEmpty()) {
			return content;
		}
		Matcher matcher = PLACEHOLDER_PATTERN.matcher(content);
		StringBuffer sb = new StringBuffer();
		while (matcher.find()) {
			String key = matcher.group(1).trim();
			Object val = params.get(key);
			String replacement = val == null ? "" : String.valueOf(val);
			matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
		}
		matcher.appendTail(sb);
		return sb.toString();
	}
}
