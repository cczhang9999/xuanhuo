package com.yabo.system.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.persistence.criteria.Predicate;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.system.entity.MessageTemplateEntity;
import com.yabo.system.service.MessageTemplateService;
import com.yabo.system.service.impl.MessageTemplateServiceImpl;
import com.yabo.util.JwtUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.jsonwebtoken.Claims;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "messageTemplate API", tags = "消息模板管理接口")
@RestController
@RequestMapping("/messageTemplate")
public class MessageTemplateController extends BaseController {

	private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");

	/** 预览示例值：按变量名动态填充 */
	private static final Map<String, String> PREVIEW_SAMPLE_VALUES = new LinkedHashMap<>();
	static {
		PREVIEW_SAMPLE_VALUES.put("applyUser", "张三");
		PREVIEW_SAMPLE_VALUES.put("flowName", "工单审批流程");
		PREVIEW_SAMPLE_VALUES.put("starterName", "张三");
		PREVIEW_SAMPLE_VALUES.put("processName", "工单审批流程");
		PREVIEW_SAMPLE_VALUES.put("processTitle", "工单审批通知");
		PREVIEW_SAMPLE_VALUES.put("processInstanceId", "100001234567");
		PREVIEW_SAMPLE_VALUES.put("taskName", "主管审批");
		PREVIEW_SAMPLE_VALUES.put("groupNames", "运维审批组");
		PREVIEW_SAMPLE_VALUES.put("assigneeName", "李四");
		PREVIEW_SAMPLE_VALUES.put("candidates", "@王五,@赵六");
		PREVIEW_SAMPLE_VALUES.put("lastApprover", "张三");
		PREVIEW_SAMPLE_VALUES.put("callBackInfo", "");
		PREVIEW_SAMPLE_VALUES.put("formInfo", "环境：生产\n备注：示例表单信息");
		PREVIEW_SAMPLE_VALUES.put("department", "运维部");
		PREVIEW_SAMPLE_VALUES.put("reason", "示例申请原因");
		PREVIEW_SAMPLE_VALUES.put("result", "同意");
		PREVIEW_SAMPLE_VALUES.put("applyTime", "2026-07-29 10:00:00");
		PREVIEW_SAMPLE_VALUES.put("dateList", "2026-07-30");
	}

	@Autowired
	private MessageTemplateService messageTemplateService;

	@ApiOperation(value = "消息模板分页列表")
	@RequestMapping(value = "/pageList", method = RequestMethod.GET)
	public Result getPageList(MessageTemplateEntity query,
			@PageableDefault(sort = { "updateTime", "createTime" }, size = 10, direction = Direction.DESC) Pageable pageable) {
		Specification<MessageTemplateEntity> spec = buildSpec(query);
		Page<MessageTemplateEntity> page = messageTemplateService.findAll(spec, pageable);
		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}

	@OperLog(operModul = "消息模板-新增", operType = "新增", operDesc = "新增消息模板")
	@ApiOperation(value = "新增消息模板")
	@RequestMapping(value = "/add", method = RequestMethod.PUT)
	public Result add(MessageTemplateEntity template) {
		if (StringUtils.isBlank(template.getName()) || StringUtils.isBlank(template.getContent())) {
			return ResultUtil.error(ResponseCodeEnum.MSG_TEMPLATE_CAN_NOT_EMPTY);
		}
		MessageTemplateEntity exists = messageTemplateService.findByNameAndIsDel(template.getName(),
				ProcessStatusConstant.STATE_UN_DEL);
		if (exists != null) {
			return ResultUtil.error(ResponseCodeEnum.MSG_TEMPLATE_EXISTS);
		}
		if (StringUtils.isBlank(template.getMessageSource())) {
			template.setMessageSource(MessageTemplateServiceImpl.DEFAULT_SOURCE);
		}
		LocalDateTime now = LocalDateTime.now();
		String operatorId = resolveOperatorId();
		template.setIsDel(ProcessStatusConstant.STATE_UN_DEL);
		if (StringUtils.isBlank(template.getIsEnable())) {
			template.setIsEnable(ProcessStatusConstant.STATE_ENABLE);
		}
		template.setCreateTime(now);
		template.setUpdateTime(now);
		template.setCreateUser(operatorId);
		template.setUpdateUser(operatorId);
		messageTemplateService.save(template);
		return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
	}

	@OperLog(operModul = "消息模板-修改", operType = "修改", operDesc = "修改消息模板")
	@ApiOperation(value = "更新消息模板")
	@RequestMapping(value = "/update", method = RequestMethod.POST)
	public Result update(MessageTemplateEntity template) {
		if (StringUtils.isBlank(template.getId())) {
			return ResultUtil.error(ResponseCodeEnum.MSG_TEMPLATE_ID_CAN_NOT_EMPTY);
		}
		MessageTemplateEntity entity = messageTemplateService.findById(template.getId());
		if (entity == null || ProcessStatusConstant.STATE_DEL.equals(entity.getIsDel())) {
			return ResultUtil.error(ResponseCodeEnum.MSG_TEMPLATE_NOT_FOUND);
		}
		if (StringUtils.isNotBlank(template.getName()) && !template.getName().equals(entity.getName())) {
			MessageTemplateEntity exists = messageTemplateService.findByNameAndIsDel(template.getName(),
					ProcessStatusConstant.STATE_UN_DEL);
			if (exists != null && !exists.getId().equals(entity.getId())) {
				return ResultUtil.error(ResponseCodeEnum.MSG_TEMPLATE_EXISTS);
			}
			entity.setName(template.getName());
		}
		if (StringUtils.isNotBlank(template.getMessageSource())) {
			entity.setMessageSource(template.getMessageSource());
		}
		if (template.getModelKey() != null) {
			entity.setModelKey(template.getModelKey());
		}
		if (template.getModelName() != null) {
			entity.setModelName(template.getModelName());
		}
		if (StringUtils.isNotBlank(template.getContent())) {
			entity.setContent(template.getContent());
		}
		if (StringUtils.isNotBlank(template.getIsEnable())) {
			entity.setIsEnable(template.getIsEnable());
		}
		entity.setUpdateTime(LocalDateTime.now());
		entity.setUpdateUser(resolveOperatorId());
		messageTemplateService.update(entity);
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}

	@OperLog(operModul = "消息模板-删除", operType = "删除", operDesc = "逻辑删除消息模板")
	@ApiOperation(value = "逻辑删除消息模板")
	@RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
	public Result delete(@PathVariable(required = true) String id) {
		MessageTemplateEntity entity = messageTemplateService.findById(id);
		if (entity == null || ProcessStatusConstant.STATE_DEL.equals(entity.getIsDel())) {
			return ResultUtil.error(ResponseCodeEnum.MSG_TEMPLATE_NOT_FOUND);
		}
		entity.setIsDel(ProcessStatusConstant.STATE_DEL);
		entity.setUpdateTime(LocalDateTime.now());
		entity.setUpdateUser(resolveOperatorId());
		messageTemplateService.update(entity);
		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}

	@ApiOperation(value = "消息模板详情")
	@RequestMapping(value = "/detail/{id}", method = RequestMethod.GET)
	public Result detail(@PathVariable(required = true) String id) {
		MessageTemplateEntity entity = messageTemplateService.findById(id);
		if (entity == null || ProcessStatusConstant.STATE_DEL.equals(entity.getIsDel())) {
			return ResultUtil.error(ResponseCodeEnum.MSG_TEMPLATE_NOT_FOUND);
		}
		return ResultUtil.success(entity, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "消息模板预览（动态提取变量并填充示例值，如 applyUser/flowName）")
	@RequestMapping(value = "/preview/{id}", method = RequestMethod.GET)
	public Result preview(@PathVariable(required = true) String id) {
		MessageTemplateEntity entity = messageTemplateService.findById(id);
		if (entity == null || ProcessStatusConstant.STATE_DEL.equals(entity.getIsDel())) {
			return ResultUtil.error(ResponseCodeEnum.MSG_TEMPLATE_NOT_FOUND);
		}
		Map<String, String> variables = extractVariables(entity.getContent());
		Map<String, Object> result = new HashMap<>();
		result.put("id", entity.getId());
		result.put("name", entity.getName());
		result.put("messageSource", entity.getMessageSource());
		result.put("modelKey", entity.getModelKey());
		result.put("modelName", entity.getModelName());
		result.put("content", entity.getContent());
		result.put("variables", variables);
		result.put("previewContent", renderPreview(entity.getContent(), variables));
		return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
	}

	private String resolveOperatorId() {
		try {
			HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
					.getRequest();
			String token = request.getHeader("authorization");
			if (StringUtils.isBlank(token)) {
				return null;
			}
			Claims claims = JwtUtil.verifyJwt(token);
			if (claims == null) {
				return null;
			}
			Map<?, ?> userData = (Map<?, ?>) claims.get("data");
			if (userData == null || userData.get("user_id") == null) {
				return null;
			}
			return String.valueOf(userData.get("user_id"));
		} catch (Exception e) {
			return null;
		}
	}

	private Specification<MessageTemplateEntity> buildSpec(MessageTemplateEntity query) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();
			predicates.add(criteriaBuilder.equal(root.get("isDel"), ProcessStatusConstant.STATE_UN_DEL));
			if (StringUtils.isNoneBlank(query.getKeyword())) {
				String like = "%" + query.getKeyword() + "%";
				predicates.add(criteriaBuilder.or(
						criteriaBuilder.like(root.get("name").as(String.class), like),
						criteriaBuilder.like(root.get("modelName").as(String.class), like),
						criteriaBuilder.like(root.get("modelKey").as(String.class), like)));
			}
			if (StringUtils.isNoneBlank(query.getName())) {
				predicates.add(criteriaBuilder.like(root.get("name").as(String.class), "%" + query.getName() + "%"));
			}
			if (StringUtils.isNoneBlank(query.getModelKey())) {
				// 多选存储为逗号分隔，支持按单个流程 key 模糊匹配
				predicates.add(criteriaBuilder.like(root.get("modelKey").as(String.class),
						"%" + query.getModelKey() + "%"));
			}
			if (StringUtils.isNoneBlank(query.getIsEnable())) {
				predicates.add(criteriaBuilder.equal(root.get("isEnable"), query.getIsEnable()));
			}
			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
	}

	/** 动态提取模板中的 {{变量}}，并给出预览填充值 */
	private Map<String, String> extractVariables(String content) {
		Map<String, String> vars = new LinkedHashMap<>();
		if (StringUtils.isBlank(content)) {
			return vars;
		}
		Matcher matcher = PLACEHOLDER_PATTERN.matcher(content);
		while (matcher.find()) {
			String key = matcher.group(1).trim();
			if (!vars.containsKey(key)) {
				vars.put(key, resolveSampleValue(key));
			}
		}
		return vars;
	}

	private String resolveSampleValue(String key) {
		if (PREVIEW_SAMPLE_VALUES.containsKey(key)) {
			return PREVIEW_SAMPLE_VALUES.get(key);
		}
		// 常见别名兼容
		if ("申请人".equals(key) || "applyUserName".equals(key)) {
			return PREVIEW_SAMPLE_VALUES.get("applyUser");
		}
		if ("流程名称".equals(key) || "flow_name".equals(key)) {
			return PREVIEW_SAMPLE_VALUES.get("flowName");
		}
		return "示例" + key;
	}

	/** 将 {{变量}} 替换为动态示例值（如 applyUser→张三，flowName→工单审批流程） */
	private String renderPreview(String content, Map<String, String> variables) {
		if (StringUtils.isBlank(content)) {
			return "";
		}
		Matcher matcher = PLACEHOLDER_PATTERN.matcher(content);
		StringBuffer sb = new StringBuffer();
		while (matcher.find()) {
			String key = matcher.group(1).trim();
			String value = variables != null && variables.containsKey(key) ? variables.get(key)
					: resolveSampleValue(key);
			matcher.appendReplacement(sb, Matcher.quoteReplacement(value == null ? "" : value));
		}
		matcher.appendTail(sb);
		return sb.toString();
	}
}
