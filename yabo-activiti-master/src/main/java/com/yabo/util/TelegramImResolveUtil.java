package com.yabo.util;

import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.VariableScope;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.system.service.ConfigurationService;
import com.yabo.util.ApplicationContextUtil;

/**
 * 飞机机器人 im_id / im_name 解析。
 * <p>
 * 项目映射供 {@code BigDataBytebaseNotifyListener}、{@code BigDataPublishNotifyListener}、
 * {@code YanFaGongDanNotifyListener}、{@code DbaPublishNotifyListener} 等专用监听器使用：
 * 配置 code = {modelKey}.telegram.project.map。
 * 通用解析：两参数版未配置返回 null；三参数版回退默认值。
 */
public final class TelegramImResolveUtil {

	private static final Logger log = LoggerFactory.getLogger(TelegramImResolveUtil.class);

	/** 配置 code：{modelKey}.telegram.project.map */
	public static final String PROJECT_MAP_CODE_SUFFIX = ".telegram.project.map";

	/** 配置 code：{modelKey}.telegram.department.map */
	public static final String DEPARTMENT_MAP_CODE_SUFFIX = ".telegram.department.map";

	/** 配置 code：{modelKey}.telegram.business.map */
	public static final String BUSINESS_MAP_CODE_SUFFIX = ".telegram.business.map";

	/** 业务值为「其他」时不推送 Telegram */
	public static final String BUSINESS_SKIP_NOTIFY_VALUE = "其他";

	private TelegramImResolveUtil() {
	}

	/**
	 * 按流程 modelKey + 所属项目解析配置中的 im_id / im_name。
	 * 配置 code = {modelKey}.telegram.project.map，value 为 JSON：
	 * {"DC-风控":{"im_id":10,"im_name":"群名"},...}
	 *
	 * @return 命中返回配置；未配置/解析失败/无该项目返回 null
	 */
	public static ProjectImConfig resolveByProject(String modelKey, String project) {
		return resolveByLookupKey(modelKey, project, PROJECT_MAP_CODE_SUFFIX);
	}

	/**
	 * 按流程 modelKey + 所在部门解析配置中的 im_id / im_name。
	 * 配置 code = {modelKey}.telegram.department.map
	 */
	public static ProjectImConfig resolveByDepartment(String modelKey, String department) {
		return resolveByLookupKey(modelKey, department, DEPARTMENT_MAP_CODE_SUFFIX);
	}

	/**
	 * 按流程 modelKey + 业务解析配置中的 im_id / im_name。
	 * 配置 code = {modelKey}.telegram.business.map
	 */
	public static ProjectImConfig resolveByBusiness(String modelKey, String business) {
		return resolveByLookupKey(modelKey, business, BUSINESS_MAP_CODE_SUFFIX);
	}

	/** 业务为「其他」或未选择时不推送 */
	public static boolean shouldSkipBusinessNotify(String business) {
		if (StringUtils.isBlank(business)) {
			return true;
		}
		return BUSINESS_SKIP_NOTIFY_VALUE.equals(business.trim());
	}

	private static ProjectImConfig resolveByLookupKey(String modelKey, String lookupKey, String configSuffix) {
		if (StringUtils.isBlank(modelKey) || StringUtils.isBlank(lookupKey)) {
			return null;
		}
		String key = lookupKey.trim();
		String code = modelKey.trim() + configSuffix;
		ProjectImConfig hit = resolveFromRaw(code, key, loadConfigurationValue(code, false));
		if (hit != null) {
			return hit;
		}
		return resolveFromRaw(code, key, loadConfigurationValue(code, true));
	}

	private static ProjectImConfig resolveFromRaw(String code, String projectKey, String raw) {
		if (StringUtils.isBlank(raw)) {
			log.info("Telegram 项目映射未配置, code={}, project={}", code, projectKey);
			return null;
		}
		try {
			JSONObject map = JSON.parseObject(raw);
			if (map == null || map.isEmpty()) {
				log.info("Telegram 项目映射为空, code={}, project={}, rawLength={}",
						code, projectKey, raw.length());
				return null;
			}
			JSONObject node = findProjectNode(map, projectKey);
			if (node == null) {
				log.info("Telegram 项目映射未命中, code={}, project={}, keys={}",
						code, projectKey, map.keySet());
				return null;
			}
			Integer imId = parseImId(node.get("im_id"));
			String imName = asNonBlankString(node.get("im_name"));
			if (imId == null || imName == null) {
				log.warn("Telegram 项目映射缺少 im_id 或 im_name, code={}, project={}, node={}",
						code, projectKey, node);
				return null;
			}
			log.info("Telegram 项目映射命中, code={}, project={}, im_id={}, im_name={}",
					code, projectKey, imId, imName);
			return new ProjectImConfig(imId, imName);
		} catch (Exception e) {
			log.warn("Telegram 项目映射解析失败, code={}, project={}, rawLength={}, err={}",
					code, projectKey, raw.length(), e.getMessage());
			return null;
		}
	}

	/** 先读内存缓存；forceDb=true 时跳过缓存直接读 DB 并回写 */
	private static String loadConfigurationValue(String code, boolean forceDb) {
		if (!forceDb && ConfigurationPrestrain.configurations != null) {
			String cached = ConfigurationPrestrain.configurations.get(code);
			if (StringUtils.isNotBlank(cached)) {
				return cached.trim();
			}
		}
		try {
			ConfigurationService configurationService =
					ApplicationContextUtil.getObject(ConfigurationService.class);
			String raw = configurationService.getValueByCode(code);
			if (StringUtils.isNotBlank(raw) && ConfigurationPrestrain.configurations != null) {
				ConfigurationPrestrain.configurations.put(code, raw);
				log.info("Telegram 项目映射从 DB 加载并回写缓存, code={}, forceDb={}, valueLength={}",
						code, forceDb, raw.length());
			}
			return StringUtils.isBlank(raw) ? null : raw.trim();
		} catch (Exception e) {
			log.warn("Telegram 项目映射读取 DB 失败, code={}, err={}", code, e.getMessage());
			return null;
		}
	}

	private static JSONObject findProjectNode(JSONObject map, String projectKey) {
		Object direct = map.get(projectKey);
		if (direct instanceof JSONObject) {
			return (JSONObject) direct;
		}
		for (String key : map.keySet()) {
			if (projectKey.equals(StringUtils.trim(key))) {
				Object nodeObj = map.get(key);
				if (nodeObj instanceof JSONObject) {
					return (JSONObject) nodeObj;
				}
			}
		}
		return null;
	}

	/**
	 * 从流程变量读取所属项目（字段 id 一般为 project）
	 */
	public static String readProjectVariable(VariableScope scope) {
		return readProcessVariable(scope, "project");
	}

	/**
	 * 从流程变量读取所在部门（运维需求工单等流程字段 id 为 department）
	 */
	public static String readDepartmentVariable(VariableScope scope) {
		return readProcessVariable(scope, "department");
	}

	/**
	 * 从流程变量读取业务（运维需求工单等流程字段 id 为 business）
	 */
	public static String readBusinessVariable(VariableScope scope) {
		return readProcessVariable(scope, "business");
	}

	/**
	 * 从流程变量读取平台/项目（运维需求工单等流程字段 id 为 projectName，多选时用「、」拼接）
	 */
	public static String readProjectNameVariable(VariableScope scope) {
		return readProcessVariable(scope, "projectName");
	}

	public static String readProcessVariable(VariableScope scope, String variableId) {
		if (scope == null || StringUtils.isBlank(variableId)) {
			return null;
		}
		return asNonBlankString(scope.getVariable(variableId.trim()));
	}

	/**
	 * 按 modelKey + projectName 解析映射；支持多选值「A、B、C」：先整串匹配，再按「、」拆分逐个匹配，取首个命中。
	 */
	public static ProjectImConfig resolveByProjectName(String modelKey, String projectNameValue) {
		if (StringUtils.isBlank(modelKey) || StringUtils.isBlank(projectNameValue)) {
			return null;
		}
		String trimmed = projectNameValue.trim();
		ProjectImConfig hit = resolveByProject(modelKey, trimmed);
		if (hit != null) {
			return hit;
		}
		if (trimmed.contains("、")) {
			for (String part : trimmed.split("、")) {
				if (StringUtils.isBlank(part)) {
					continue;
				}
				hit = resolveByProject(modelKey, part.trim());
				if (hit != null) {
					log.info("Telegram 项目映射多选命中, modelKey={}, projectName={}, matchedPart={}",
							modelKey, trimmed, part.trim());
					return hit;
				}
			}
		}
		return null;
	}

	/**
	 * 字段注入 &gt; 流程变量；未配置返回 null（由调用方打日志并跳过发送）
	 */
	public static Integer resolveImId(Expression imIdExpr, VariableScope scope) {
		Integer resolved = findImId(imIdExpr, scope);
		if (resolved == null) {
			log.info("Telegram im_id 未配置（字段注入/流程变量均无）");
		}
		return resolved;
	}

	/**
	 * 字段注入 &gt; 流程变量 &gt; 默认值（供仍使用默认机器人的监听器）
	 */
	public static int resolveImId(Expression imIdExpr, VariableScope scope, int defaultImId) {
		Integer resolved = findImId(imIdExpr, scope);
		return resolved != null ? resolved : defaultImId;
	}

	/**
	 * 字段注入 &gt; 流程变量；未配置返回 null（由调用方打日志并跳过发送）
	 */
	public static String resolveImName(Expression imNameExpr, VariableScope scope) {
		String resolved = findImName(imNameExpr, scope);
		if (resolved == null) {
			log.info("Telegram im_name 未配置（字段注入/流程变量均无）");
		}
		return resolved;
	}

	/**
	 * 字段注入 &gt; 流程变量 &gt; 默认值（供仍使用默认机器人的监听器）
	 */
	public static String resolveImName(Expression imNameExpr, VariableScope scope, String defaultImName) {
		String resolved = findImName(imNameExpr, scope);
		return resolved != null ? resolved : defaultImName;
	}

	private static Integer findImId(Expression imIdExpr, VariableScope scope) {
		Integer fromInjection = parseImId(evalExpression(imIdExpr, scope));
		if (fromInjection != null) {
			return fromInjection;
		}
		if (scope != null) {
			return parseImId(scope.getVariable("im_id"));
		}
		return null;
	}

	private static String findImName(Expression imNameExpr, VariableScope scope) {
		String fromInjection = asNonBlankString(evalExpression(imNameExpr, scope));
		if (fromInjection != null) {
			return fromInjection;
		}
		if (scope != null) {
			return asNonBlankString(scope.getVariable("im_name"));
		}
		return null;
	}

	public static Object evalExpression(Expression expression, VariableScope scope) {
		if (expression == null || scope == null) {
			return null;
		}
		try {
			return expression.getValue(scope);
		} catch (Exception e) {
			log.warn("解析监听器字段注入失败: {}", e.getMessage());
			return null;
		}
	}

	public static Integer parseImId(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number) {
			return ((Number) raw).intValue();
		}
		String text = String.valueOf(raw).trim();
		if (StringUtils.isBlank(text) || "null".equalsIgnoreCase(text)) {
			return null;
		}
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			log.warn("im_id 非法，忽略该值: {}", text);
			return null;
		}
	}

	/** 配置项安全转 int；缺失或非法时返回 null（勿直接 Integer.parseInt(null)） */
	public static Integer parseConfigInt(String raw) {
		return parseImId(raw);
	}

	/** 配置项安全转 long；缺失或非法时返回 null */
	public static Long parseConfigLong(String raw) {
		String text = asNonBlankString(raw);
		if (text == null) {
			return null;
		}
		try {
			return Long.parseLong(text);
		} catch (NumberFormatException e) {
			log.warn("long 配置非法，忽略该值: {}", text);
			return null;
		}
	}

	public static int parseConfigIntOrDefault(String raw, int defaultValue) {
		Integer parsed = parseConfigInt(raw);
		return parsed != null ? parsed : defaultValue;
	}

	public static long parseConfigLongOrDefault(String raw, long defaultValue) {
		Long parsed = parseConfigLong(raw);
		return parsed != null ? parsed : defaultValue;
	}

	public static String asNonBlankString(Object raw) {
		if (raw == null) {
			return null;
		}
		String text = String.valueOf(raw).trim();
		if (StringUtils.isBlank(text) || "null".equalsIgnoreCase(text)) {
			return null;
		}
		return text;
	}

	/** 项目映射命中结果 */
	public static final class ProjectImConfig {
		private final int imId;
		private final String imName;

		public ProjectImConfig(int imId, String imName) {
			this.imId = imId;
			this.imName = imName;
		}

		public int getImId() {
			return imId;
		}

		public String getImName() {
			return imName;
		}
	}
}
