package com.yabo.util;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.yabo.system.service.MessageTemplateService;
import com.yabo.system.service.impl.MessageTemplateServiceImpl;

/**
 * 飞机告警消息模板工具：监听器统一由此取模板并渲染
 */
public final class MessageTemplateNotifyUtil {

	private static final Logger log = LoggerFactory.getLogger(MessageTemplateNotifyUtil.class);

	public static final String TICKET_NOTIFY_SOURCE = "玄火工单通知";

	private MessageTemplateNotifyUtil() {
	}

	/**
	 * 本次需求 10 个流程的飞机告警统一短文案。
	 * 【玄火工单通知】
	 * {申请人} 提交了 ：【{流程名-标题}】
	 * 流程编号：【{流程编号}】
	 */
	public static String renderTicketNotify(Map<String, Object> params) {
		Map<String, Object> safeParams = enrichTemplateParams(params, null);
		String applyUser = firstNonBlank(safeParams, "applyUser", "starterName");
		if (StringUtils.isBlank(applyUser)) {
			applyUser = "未知用户";
		}
		String processInstanceId = firstNonBlank(safeParams, "processInstanceId");
		String flowName = resolveFlowDisplayName(safeParams);
		return "【" + TICKET_NOTIFY_SOURCE + "】\n"
				+ applyUser + " 提交了 ：【" + flowName + "】\n"
				+ "流程编号：【"
				+ StringUtils.defaultString(processInstanceId) + "】";
	}

	public static String ticketSourceName() {
		return TICKET_NOTIFY_SOURCE;
	}

	private static String resolveFlowDisplayName(Map<String, Object> params) {
		String processName = firstNonBlank(params, "flowName", "processName");
		String processTitle = firstNonBlank(params, "processTitle");
		if (StringUtils.isBlank(processName)) {
			return StringUtils.defaultString(processTitle);
		}
		if (StringUtils.isBlank(processTitle)) {
			return processName;
		}
		if (processName.endsWith("-" + processTitle) || processName.equals(processTitle)) {
			return processName;
		}
		return processName + "-" + processTitle;
	}

	private static String firstNonBlank(Map<String, Object> params, String... keys) {
		if (params == null || keys == null) {
			return "";
		}
		for (String key : keys) {
			Object val = params.get(key);
			if (val != null && StringUtils.isNotBlank(String.valueOf(val))) {
				return String.valueOf(val).trim();
			}
		}
		return "";
	}

	/**
	 * 用消息模板渲染飞机告警正文；无模板时回退 fallback
	 *
	 * @param modelKey      流程定义 key
	 * @param messageSource 消息来源，默认「审批系统」
	 * @param params        占位符参数
	 * @param fallback      无模板时的原拼接内容
	 */
	public static String renderContent(String modelKey, String messageSource, Map<String, Object> params,
			String fallback) {
		return renderWithTemplate(modelKey, messageSource, params, fallback, false);
	}

	/**
	 * 仅使用流程专属模板渲染；未关联该流程时使用监听器拼好的 fallback（不套用通用模板）
	 */
	public static String renderProcessContent(String modelKey, String messageSource, Map<String, Object> params,
			String fallback) {
		return renderWithTemplate(modelKey, messageSource, params, fallback, true);
	}

	private static String renderWithTemplate(String modelKey, String messageSource, Map<String, Object> params,
			String fallback, boolean processOnly) {
		try {
			MessageTemplateService service = ApplicationContextUtil.getObject(MessageTemplateService.class);
			String source = StringUtils.isNotBlank(messageSource) ? messageSource
					: MessageTemplateServiceImpl.DEFAULT_SOURCE;
			Map<String, Object> safeParams = enrichTemplateParams(params, fallback);
			if (processOnly) {
				return service.renderProcess(modelKey, source, safeParams, fallback);
			}
			return service.render(modelKey, source, safeParams, fallback);
		} catch (Exception e) {
			log.error("消息模板渲染异常, modelKey={}, processOnly={}, 使用原内容兜底: {}",
					modelKey, processOnly, e.getMessage());
			return fallback;
		}
	}

	public static String resolveSourceName(String modelKey, String defaultSource) {
		try {
			MessageTemplateService service = ApplicationContextUtil.getObject(MessageTemplateService.class);
			return service.resolveMessageSource(modelKey,
					StringUtils.isNotBlank(defaultSource) ? defaultSource
							: MessageTemplateServiceImpl.DEFAULT_SOURCE);
		} catch (Exception e) {
			log.error("解析消息来源异常: {}", e.getMessage());
			return StringUtils.isNotBlank(defaultSource) ? defaultSource
					: MessageTemplateServiceImpl.DEFAULT_SOURCE;
		}
	}

	public static String resolveProcessSourceName(String modelKey, String defaultSource) {
		try {
			MessageTemplateService service = ApplicationContextUtil.getObject(MessageTemplateService.class);
			return service.resolveProcessMessageSource(modelKey,
					StringUtils.isNotBlank(defaultSource) ? defaultSource
							: MessageTemplateServiceImpl.DEFAULT_SOURCE);
		} catch (Exception e) {
			log.error("解析流程专属消息来源异常: {}", e.getMessage());
			return StringUtils.isNotBlank(defaultSource) ? defaultSource
					: MessageTemplateServiceImpl.DEFAULT_SOURCE;
		}
	}

	private static Map<String, Object> enrichTemplateParams(Map<String, Object> params, String fallback) {
		Map<String, Object> safeParams = params == null ? new HashMap<String, Object>() : params;
		if (!safeParams.containsKey("content") && StringUtils.isNotBlank(fallback)) {
			safeParams.put("content", fallback);
		}
		// 模板常用别名：applyUser / flowName（以监听器解析出的 starterName/processName 为准，避免被流程变量同名覆盖）
		Object starterName = safeParams.get("starterName");
		if (starterName != null && StringUtils.isNotBlank(String.valueOf(starterName))) {
			safeParams.put("applyUser", starterName);
		} else if (!safeParams.containsKey("applyUser") && safeParams.containsKey("starterName")) {
			safeParams.put("applyUser", starterName);
		}
		Object processName = safeParams.get("processName");
		if (processName != null && StringUtils.isNotBlank(String.valueOf(processName))) {
			safeParams.put("flowName", processName);
		} else if (!safeParams.containsKey("flowName")) {
			if (safeParams.containsKey("processTitle")) {
				safeParams.put("flowName", safeParams.get("processTitle"));
			}
		}
		return safeParams;
	}
}
