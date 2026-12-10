package com.yabo.process.listener.database;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.activiti.engine.RepositoryService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.javax.el.PropertyNotFoundException;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.repository.Model;
import org.activiti.engine.repository.ProcessDefinition;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.yabo.system.entity.CounterSignEntity;
import com.yabo.system.service.CounterSignService;
import com.yabo.util.ApplicationContextUtil;

/**
 * DBA 发布等数据库类流程：按表单「项目组」(流程变量 project) 匹配会签用户组，写入 assigneeList。
 */
public class AssignInvolveListener implements ExecutionListener {

	private static final long serialVersionUID = 1L;
	private static final Logger logger = LoggerFactory.getLogger(AssignInvolveListener.class);

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		CounterSignService counterSignService = ApplicationContextUtil.getObject(CounterSignService.class);
		RepositoryService repositoryService = ApplicationContextUtil.getObject(RepositoryService.class);
		VariableInstance variableInstance = execution.getVariableInstance("project");
		if (variableInstance == null || variableInstance.getCachedValue() == null
				|| StringUtils.isBlank(String.valueOf(variableInstance.getCachedValue()))) {
			throw new PropertyNotFoundException("流程启动失败，缺少流程变量 project（项目组）");
		}
		String project = String.valueOf(variableInstance.getCachedValue()).trim();
		List<String> groupIds = new ArrayList<String>();

		ExecutionEntity executionEntity = (ExecutionEntity) execution;
		if (executionEntity.getTransition() == null || executionEntity.getTransition().getDestination() == null) {
			throw new PropertyNotFoundException("流程启动失败，无法解析会签目标节点");
		}

		String nodeId = executionEntity.getTransition().getDestination().getId();

		ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
				.processDefinitionId(executionEntity.getProcessDefinitionId()).singleResult();
		ProcessDefinition latestProcessDefinition = repositoryService.createProcessDefinitionQuery()
				.processDefinitionKey(processDefinition.getKey()).latestVersion().singleResult();

		Model model = repositoryService.createModelQuery()
				.deploymentId(latestProcessDefinition.getDeploymentId()).singleResult();
		if (model == null) {
			throw new PropertyNotFoundException("流程启动失败，未找到流程模型，deploymentId="
					+ latestProcessDefinition.getDeploymentId());
		}

		String modelKey = model.getKey();
		List<CounterSignEntity> counterSigns = counterSignService.findByModelKeyAndNodeId(modelKey, nodeId);
		if (counterSigns == null || counterSigns.isEmpty()) {
			logger.error("会签配置缺失, modelKey={}, nodeId={}, project={}", modelKey, nodeId, project);
			throw new PropertyNotFoundException(
					"流程启动失败，无法指定会签用户组！请在「会签管理」配置 modelKey=" + modelKey + "、nodeId=" + nodeId);
		}

		for (CounterSignEntity counterSign : counterSigns) {
			if (!matchesProject(counterSign, project)) {
				continue;
			}
			if (StringUtils.isBlank(counterSign.getGroupLine())) {
				throw new PropertyNotFoundException(
						"流程启动失败，项目组「" + project + "」会签用户组为空！请在「会签管理」分配用户组。modelKey="
								+ modelKey + "、nodeId=" + nodeId);
			}
			String[] gids = counterSign.getGroupLine().split(",");
			groupIds.addAll(Arrays.asList(gids));
			execution.setVariable("assigneeList", groupIds);
			logger.info("会签分配成功, modelKey={}, nodeId={}, project={}, groupIds={}",
					modelKey, nodeId, project, groupIds);
			return;
		}

		String configured = counterSigns.stream()
				.map(cs -> StringUtils.defaultIfBlank(cs.getName(), "")
						+ (StringUtils.isNotBlank(cs.getLabel()) ? "/" + cs.getLabel() : ""))
				.collect(Collectors.joining(","));
		logger.error("会签未匹配项目组, modelKey={}, nodeId={}, project={}, 已配置={}",
				modelKey, nodeId, project, configured);
		throw new PropertyNotFoundException(
				"流程启动失败，项目组「" + project + "」未配置会签用户组！请在「会签管理」为该项目组新增会签，名称需与下拉值一致。modelKey="
						+ modelKey + "、nodeId=" + nodeId);
	}

	private boolean matchesProject(CounterSignEntity counterSign, String project) {
		if (counterSign == null || StringUtils.isBlank(project)) {
			return false;
		}
		if (project.equals(StringUtils.trimToEmpty(counterSign.getName()))) {
			return true;
		}
		return project.equals(StringUtils.trimToEmpty(counterSign.getLabel()));
	}
}
