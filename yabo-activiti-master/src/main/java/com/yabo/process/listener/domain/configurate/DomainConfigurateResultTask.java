package com.yabo.process.listener.domain.configurate;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.ProcessEngine;

import org.activiti.engine.RepositoryService;

import org.activiti.engine.repository.Model;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.Execution;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.util.ObjectUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.exception.BusinessException;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.ProcessUtil;

import cn.hutool.json.JSONUtil;

public class DomainConfigurateResultTask {

	public static Logger logger = LoggerFactory.getLogger(DomainConfigurateResultTask.class);

	public final static String domainConfigurateResultTask = "process:task:domain_configurate_result_task";
	private final static String domainConfigurateResultTaskLock = "process:task:domain_configurate_result_task:lock";
	public final static String domainConfTaskNodeId = "domainConfigurationResolveProccess_domainConfTaskNodeId";
	public final static String domainConfShowTaskNodeId = "domainConfigurationResolveProccess_domainConfShowTaskNodeId";

	/**
	 * 获取任务锁的key
	 * 
	 * @return
	 */
	public static String getDomainAutoBuyResultTaskLock(String taskId) {
		return domainConfigurateResultTaskLock.concat(":").concat(taskId);
	}

	/**
	 * 域名配置解析查询结果任务
	 * 
	 * @param taskId 任务id
	 * @return 1查询完毕，0查询等待，-1查询异常
	 */
	public static int executeTask(String processInstanceId) {

		try {
			ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
			ProcessEngine processEngine = ApplicationContextUtil.getObject(ProcessEngine.class);

			ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
			RepositoryService repositoryService = ApplicationContextUtil.getObject(RepositoryService.class);
            if(processApplyEntity==null) {
            	return 1;
            }
			// 找到当前流程定义最新的发布版本ID
			ProcessDefinition latestProcessDefinition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey(processApplyEntity.getType()).latestVersion().singleResult();
			Model model = repositoryService.createModelQuery().deploymentId(latestProcessDefinition.getDeploymentId())
					.singleResult();// 只有最新发布的才能找到model
			String modelKey = model.getKey();
			String userName = "流程系统";
			// 节点数据
			Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
			if(mapParam.get("confOrderNo")==null) {
				return 1;
			}
			String confOrderNo = mapParam.get("confOrderNo").toString();
			String queryResult = doResultQuery(confOrderNo);
			// 不建议使用hutool转，泛型list转JSON会为空
			DomainConfigurateResponse<DomainConfigurateResult> res = JSONObject.parseObject(queryResult,
					new com.alibaba.fastjson.TypeReference<DomainConfigurateResponse<DomainConfigurateResult>>() {
					});
			if (res.getCode() != 0) {
				// 任务结果查询失败
				throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_CONFIGURATE_FAIL);
			}
			if (res.getData().getStatus().getStatus() == 1) {
				// 结果查询进行中
				return 0;
			}
			Execution execution1 = processEngine.getRuntimeService().createExecutionQuery()// 创建执行对象查询
					.processInstanceId(processInstanceId)// 使用流程实例ID查询
					.activityId(domainConfShowTaskNodeId)// 当前活动的id，对应receiveTask.bpmn文件中的活动节点的id的属性值
					.singleResult();
			/** 向后执行一步，如果流程处于等待状态，使得流程继续执行 */
			if (execution1 != null) {
				processEngine.getRuntimeService().signal(execution1.getId());
			} else {
				return 1;
			}
			claimTask(modelKey, domainConfTaskNodeId, userName, processInstanceId, res);
			return 1;
		} catch (BusinessException e) {
			e.printStackTrace();
		}
		return 0;
	}

	/**
	 * 查询成功
	 * 
	 * @param modelKey
	 * @param taskId
	 * @param taskName
	 * @param taskDefinitionKey
	 * @param userName
	 * @param processInstanceId
	 * @param res
	 */

	private static void claimTask(String modelKey, String taskDefinitionKey, String userName, String processInstanceId,
			DomainConfigurateResponse<DomainConfigurateResult> res) {
		try {
			FormService formServcie = ApplicationContextUtil.getObject(FormService.class);
			FormEntity formEntity = formServcie.findByModelKeyAndNodeId(modelKey, taskDefinitionKey);
			String configuration = formEntity.getConfiguration();
			JSONArray jsonArray = JSON.parseArray(configuration);
			// 拼凑act_log详情内容
			List<Map<String, Object>> detail = new ArrayList<Map<String, Object>>();
			Map<String, Object> status = new HashMap<String, Object>();
			status.put("status", "查询配置结果");
			detail.add(status);
			Map<String, Object> params = new HashMap<String, Object>();
			for (Object obj : jsonArray) {
				Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
				Object idField = paramForm.get("idField");
				if (ObjectUtils.isEmpty(idField)) {
					return;
				}
				Map<String, Object> param = new HashMap<String, Object>();
				param.put("id", idField.toString());
				param.put("name", paramForm.get("name"));
				// 成功处理
				if ("msg".equals(String.valueOf(idField))) {
					logger.debug("set msg {}", res.getData().getStatus().getMsg());
					param.put("value", res.getData().getStatus().getMsg());
					params.put("msg", res.getData().getStatus().getMsg());
				} else if ("domainsNSOk".equals(String.valueOf(idField))) {
					logger.debug("set domainsNSOk {}", res.getData().getDomainNsOk());
					param.put("value", res.getData().getDomainNsOk());
					params.put("domainsNSOk", res.getData().getDomainNsOk());
				} else if ("domainsNSFail".equals(String.valueOf(idField))) {
					logger.debug("set domainsNSFail {}", res.getData().getDomainNsFail());
					param.put("value", res.getData().getDomainNsFail());
					params.put("domainsNSFail", res.getData().getDomainNsFail());

				} else if ("domainsAddOk".equals(String.valueOf(idField))) {
					logger.debug("set domainsAddOk {}", res.getData().getDomainAddOk());
					param.put("value", res.getData().getDomainAddOk());
					params.put("domainsAddOk", res.getData().getDomainAddOk());
				} else if ("domainsAddFail".equals(String.valueOf(idField))) {
					logger.debug("set domainsAddFail {}", res.getData().getDomainAddFail());
					param.put("value", res.getData().getDomainAddFail());
					params.put("domainsAddFail", res.getData().getDomainAddFail());
				} else if ("domainsTSOk".equals(String.valueOf(idField))) {
					logger.debug("set domainsTSOk {}", res.getData().getDomainTsOk());
					param.put("value", res.getData().getDomainTsOk());
					params.put("domainsTSOk", res.getData().getDomainTsOk());
				} else if ("domainsTSFail".equals(String.valueOf(idField))) {
					logger.debug("set domainsTSFail {}", res.getData().getDomainTsFail());
					param.put("value", res.getData().getDomainTsFail());
					params.put("domainsTSFail", res.getData().getDomainTsFail());
				}

				else if ("domainsFail".equals(String.valueOf(idField))) {
					logger.debug("set domainsFail {}", res.getData().getDomainFail());
					param.put("value", res.getData().getDomainFail());
					params.put("domainsFail", res.getData().getDomainFail());
				} else if ("domainsOk".equals(String.valueOf(idField))) {
					logger.debug("set domainsOk {}", res.getData().getDomainOk());
					param.put("value", res.getData().getDomainOk());
					params.put("domainsOk", res.getData().getDomainOk());
				} else if ("domainsNotIn".equals(String.valueOf(idField))) {
					logger.debug("set domainsNotIn {}", res.getData().getDomainNotIn());
					param.put("value", res.getData().getDomainNotIn());
					params.put("domainsNotIn", res.getData().getDomainNotIn());
				} else if ("domainsAdd".equals(String.valueOf(idField))) {
					logger.debug("set domainsAdd {}", res.getData().getDomainAdd());
					param.put("value", res.getData().getDomainAdd());
					params.put("domainsAdd", res.getData().getDomainAdd());
				} else if ("domainsNotAdd".equals(String.valueOf(idField))) {
					logger.debug("set domainsNotAdd {}", res.getData().getDomainNotAdd());
					param.put("value", res.getData().getDomainNotAdd());
					params.put("domainsNotAdd", res.getData().getDomainNotAdd());
				} else {
					logger.debug("set {} to null", idField);
					param.put("value", null);
				}

				detail.add(param);
			}
			// 提交任务日志
			ActLogEntity actLogEntity = new ActLogEntity();
			actLogEntity.setUserName(userName);
			actLogEntity.setProcessInstanceId(processInstanceId);
			actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
			actLogEntity.setDetail(JSON.toJSONString(detail));
			actLogEntity.setOperateTime(new Date());
			ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
			actLogService.save(actLogEntity);
			// 提交任务节点

			logger.debug("claim task with data {}", JSONUtil.toJsonStr(detail));

		} catch (Exception ex) {
			logger.debug("claim domain config task error for {}", ex);
		} finally {

		}
	}
/**
 * 调用接口查询
 * @param taskId
 * @return
 */
	private static String doResultQuery(String taskId) {
		try {
			return CMDBUtil.getApiValue("domain2", "/v2" + "/get_batch_config_resolve_task_info?task_id=" + taskId);
		} catch (BusinessException e) {
			throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_FAIL);
		}
	}

}