package com.yabo.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.persistence.entity.VariableInstanceEntity;
import org.activiti.engine.impl.variable.BooleanType;
import org.activiti.engine.impl.variable.StringType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ProcessApplyService;

public class NotifyStringUtil {

	private static final Logger logger = LoggerFactory.getLogger(NotifyStringUtil.class);

	/** Vue 自定义表单无 form.configuration 时，用流程变量名回退展示 */
	private static final Map<String, String> FORM_VAR_LABELS = new LinkedHashMap<String, String>();
	static {
		FORM_VAR_LABELS.put("project", "项目");
		FORM_VAR_LABELS.put("projectCycle", "项目");
		FORM_VAR_LABELS.put("realProject", "实例项目");
		FORM_VAR_LABELS.put("department", "所在部门");
		FORM_VAR_LABELS.put("business", "业务");
		FORM_VAR_LABELS.put("toolsOption", "平台");
		FORM_VAR_LABELS.put("environment", "发布环境");
		FORM_VAR_LABELS.put("demand", "需求类别");
		FORM_VAR_LABELS.put("urgency", "紧急度");
		FORM_VAR_LABELS.put("expectDate", "期望时间");
		FORM_VAR_LABELS.put("expectTime", "期望时间");
		FORM_VAR_LABELS.put("releaseTime", "期望完成时间");
		FORM_VAR_LABELS.put("applContent", "需求内容");
		FORM_VAR_LABELS.put("ifUploadJT", "截图审批");
		FORM_VAR_LABELS.put("sourceRemark", "备注");
		FORM_VAR_LABELS.put("remark", "备注");
		FORM_VAR_LABELS.put("remotely", "是否远程");
		FORM_VAR_LABELS.put("email", "账号信息");
		FORM_VAR_LABELS.put("authority", "权限需求");
		FORM_VAR_LABELS.put("domain", "域名");
	}

	public static void appendStr(StringBuilder strBuilder, Map<String, Object> map, String variable, String title) {
		if(variable.equals(map.get("id"))) {
			strBuilder.append(title);
			if(map.get("value")!=null && !"null".equals(map.get("value")))
				strBuilder.append(map.get("value"));
			strBuilder.append("\n");
		}
	}
	
	/**
	 * 拼接字符窜
	 * @param strBuilder
	 * @param instance
	 * @param title
	 */
	public static void appendStr(StringBuilder strBuilder, VariableInstance instance, String title) {
		strBuilder.append(title);
		if(instance!=null) {
			VariableInstanceEntity var = (VariableInstanceEntity)instance;
			if(var.getType() instanceof StringType && !"null".equals(var.getTextValue())) {
				strBuilder.append(var.getTextValue());
			}else if(var.getType() instanceof BooleanType){
				if(var.getLongValue()==1L) {
					strBuilder.append("是");
				}else {
					strBuilder.append("否");
				}
			}
		}
		strBuilder.append("\n");
	}
	
	/**
	 * 拼接字符窜
	 * @param strBuilder
	 * @param instance
	 * @param title
	 */
	public static void appendStrongStr(StringBuilder strBuilder, VariableInstance instance, String title) {
//		strBuilder.append(title);
//		if(instance!=null) {
//			VariableInstanceEntity var = (VariableInstanceEntity)instance;
//			if(var.getType() instanceof StringType && !"null".equals(var.getTextValue())) {
//				strBuilder.append("<b>"+var.getTextValue()+"</b>");
//			}else if(var.getType() instanceof BooleanType){
//				if(var.getLongValue()==1L) {
//					strBuilder.append("<b>是</b>");
//				}else {
//					strBuilder.append("<b>否</b>");
//				}
//			}
//		}
//		strBuilder.append("\n");
		strBuilder.append(title);
		if(instance!=null) {
			VariableInstanceEntity var = (VariableInstanceEntity)instance;
			if(var.getType() instanceof StringType && !"null".equals(var.getTextValue())) {
				strBuilder.append(var.getTextValue());
			}else if(var.getType() instanceof BooleanType){
				if(var.getLongValue()==1L) {
					strBuilder.append("是");
				}else {
					strBuilder.append("否");
				}
			}
		}
		strBuilder.append("\n");
		
	}

	/**
	 * Vue 自定义表单的 configuration 往往是组件名而非字段 JSON，解析失败时返回空数组。
	 */
	public static JSONArray parseFormConfiguration(String configuration) {
		if (StringUtils.isBlank(configuration)) {
			return new JSONArray();
		}
		String trimmed = configuration.trim();
		if (!trimmed.startsWith("[")) {
			return new JSONArray();
		}
		try {
			JSONArray arr = JSONArray.parseArray(trimmed);
			return arr == null ? new JSONArray() : arr;
		} catch (Exception e) {
			logger.warn("解析节点表单 configuration 失败, 将回退申请详情: {}", e.getMessage());
			return new JSONArray();
		}
	}

	/**
	 * 节点 form 配置拿不到字段时：优先用申请表 detail（启动瞬间用 businessKey 即可查到），
	 * 再回退流程变量。
	 */
	public static int appendVueFormFallback(StringBuilder strBuilder, String processInstanceId,
			String businessKey, Map<String, VariableInstance> exeMap) {
		int count = appendFormFromApplyDetail(strBuilder, processInstanceId, businessKey);
		if (count > 0) {
			return count;
		}
		return appendFormFromVariables(strBuilder, exeMap);
	}

	public static int appendFormFromApplyDetail(StringBuilder strBuilder, String processInstanceId,
			String businessKey) {
		try {
			ProcessApplyService applyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
			if (applyService == null) {
				return 0;
			}
			ProcessApplyEntity apply = null;
			if (StringUtils.isNotBlank(processInstanceId)) {
				apply = applyService.findByProcessInstanceId(processInstanceId);
			}
			if (apply == null && StringUtils.isNotBlank(businessKey)) {
				apply = applyService.findById(businessKey);
			}
			if (apply == null || StringUtils.isBlank(apply.getDetail())) {
				logger.info("申请详情为空, processInstanceId={}, businessKey={}", processInstanceId, businessKey);
				return 0;
			}
			List<JSONObject> items = extractApplyDetailItems(apply.getDetail());
			int count = 0;
			for (JSONObject item : items) {
				if (item == null) {
					continue;
				}
				String id = item.getString("id");
				if (StringUtils.isBlank(id) || "status".equals(id)) {
					continue;
				}
				String name = item.getString("name");
				if (StringUtils.isBlank(name)) {
					name = FORM_VAR_LABELS.get(id);
				}
				if (StringUtils.isBlank(name)) {
					continue;
				}
				String text = resolveFormItemText(item);
				if (StringUtils.isBlank(text)) {
					continue;
				}
				strBuilder.append(name);
				strBuilder.append("：");
				strBuilder.append(text);
				strBuilder.append("\n");
				count++;
			}
			logger.info("从申请详情拼接表单字段数={}, processInstanceId={}, businessKey={}",
					count, processInstanceId, businessKey);
			return count;
		} catch (Exception e) {
			logger.warn("从申请详情拼接表单失败, processInstanceId={}, businessKey={}, msg={}",
					processInstanceId, businessKey, e.getMessage());
			return 0;
		}
	}

	public static int appendFormFromVariables(StringBuilder strBuilder, Map<String, VariableInstance> exeMap) {
		if (exeMap == null || exeMap.isEmpty()) {
			return 0;
		}
		int count = 0;
		for (Map.Entry<String, String> entry : FORM_VAR_LABELS.entrySet()) {
			VariableInstance instance = exeMap.get(entry.getKey());
			if (instance == null) {
				continue;
			}
			String text = readVariableText(instance);
			if (StringUtils.isBlank(text) || "null".equals(text)) {
				continue;
			}
			strBuilder.append(entry.getValue());
			strBuilder.append("：");
			strBuilder.append(text);
			strBuilder.append("\n");
			count++;
		}
		logger.info("从流程变量拼接表单字段数={}", count);
		return count;
	}

	private static List<JSONObject> extractApplyDetailItems(String detail) {
		List<JSONObject> items = new ArrayList<JSONObject>();
		try {
			Object parsed = JSON.parse(detail);
			collectDetailItems(parsed, items);
		} catch (Exception e) {
			logger.warn("解析申请详情 JSON 失败: {}", e.getMessage());
		}
		return items;
	}

	private static void collectDetailItems(Object node, List<JSONObject> items) {
		if (node == null) {
			return;
		}
		if (node instanceof JSONArray) {
			JSONArray arr = (JSONArray) node;
			for (int i = 0; i < arr.size(); i++) {
				collectDetailItems(arr.get(i), items);
			}
			return;
		}
		if (node instanceof List) {
			for (Object child : (List<?>) node) {
				collectDetailItems(child, items);
			}
			return;
		}
		if (node instanceof JSONObject) {
			JSONObject obj = (JSONObject) node;
			if (obj.containsKey("id") || obj.containsKey("name")) {
				items.add(obj);
			}
			return;
		}
		if (node instanceof Map) {
			@SuppressWarnings("unchecked")
			JSONObject obj = new JSONObject((Map<String, Object>) node);
			if (obj.containsKey("id") || obj.containsKey("name")) {
				items.add(obj);
			}
		}
	}

	private static String resolveFormItemText(JSONObject item) {
		String type = item.getString("type");
		if ("upload".equals(type) || item.get("files") != null) {
			JSONArray files = item.getJSONArray("files");
			if (files != null && !files.isEmpty()) {
				List<String> names = new ArrayList<String>();
				for (int i = 0; i < files.size(); i++) {
					Object fileObj = files.get(i);
					if (!(fileObj instanceof JSONObject) && !(fileObj instanceof Map)) {
						continue;
					}
					JSONObject file;
					if (fileObj instanceof JSONObject) {
						file = (JSONObject) fileObj;
					} else {
						@SuppressWarnings("unchecked")
						Map<String, Object> fileMap = (Map<String, Object>) fileObj;
						file = new JSONObject(fileMap);
					}
					String name = file.getString("value");
					if (StringUtils.isBlank(name)) {
						name = file.getString("fileName");
					}
					if (StringUtils.isBlank(name)) {
						name = file.getString("name");
					}
					if (StringUtils.isBlank(name)) {
						name = file.getString("link");
					}
					if (StringUtils.isNotBlank(name)) {
						names.add(name);
					}
				}
				if (!names.isEmpty()) {
					return StringUtils.join(names, ",");
				}
			}
		}
		Object value = item.get("value");
		if (value == null || "null".equals(String.valueOf(value))) {
			return "";
		}
		if (value instanceof Boolean) {
			return ((Boolean) value) ? "是" : "否";
		}
		String text = String.valueOf(value).trim();
		if ("true".equalsIgnoreCase(text)) {
			return "是";
		}
		if ("false".equalsIgnoreCase(text)) {
			return "否";
		}
		return text;
	}

	private static String readVariableText(VariableInstance instance) {
		if (instance == null) {
			return "";
		}
		VariableInstanceEntity var = (VariableInstanceEntity) instance;
		if (var.getType() instanceof BooleanType) {
			return var.getLongValue() == 1L ? "是" : "否";
		}
		if (var.getType() instanceof StringType) {
			return var.getTextValue() == null ? "" : var.getTextValue();
		}
		if (StringUtils.isNotBlank(var.getTextValue()) && !"null".equals(var.getTextValue())) {
			return var.getTextValue();
		}
		if (var.getLongValue() != null) {
			return String.valueOf(var.getLongValue());
		}
		if (var.getDoubleValue() != null) {
			return String.valueOf(var.getDoubleValue());
		}
		return "";
	}
}
