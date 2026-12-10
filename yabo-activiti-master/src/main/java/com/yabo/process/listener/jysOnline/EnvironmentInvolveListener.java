package com.yabo.process.listener.jysOnline;

import com.yabo.system.entity.CounterSignEntity;
import com.yabo.system.service.CounterSignService;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.repository.Model;
import org.activiti.engine.repository.ProcessDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class EnvironmentInvolveListener implements ExecutionListener {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private Logger logger = LoggerFactory.getLogger(EnvironmentInvolveListener.class);

	public static void main(String[] args) {

	}

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		CounterSignService counterSignService = ApplicationContextUtil.getObject(CounterSignService.class);
		RepositoryService repositoryService = ApplicationContextUtil.getObject(RepositoryService.class);

		VariableInstance environmentVariableInstance = execution.getVariableInstance("environment");//应用类型
		String environment = (String) environmentVariableInstance.getTextValue();
		List<String> groupIds = new ArrayList<String>();

		ExecutionEntity executionEntity = (ExecutionEntity) execution;

		String nodeId = executionEntity.getTransition().getDestination().getId();

		//找到当前流程定义最新的发布版本ID
		ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
				.processDefinitionId(executionEntity.getProcessDefinitionId()).singleResult();
		ProcessDefinition latestProcessDefinition = repositoryService.createProcessDefinitionQuery()
				.processDefinitionKey(processDefinition.getKey()).latestVersion().singleResult();
		logger.info("BIB=========发布环境【{}】", environment);
		if ("预发环境".equals(environment) || "压测环境".equals(environment)) {
			environment = "压测预发环境";
		}
		Model model = repositoryService.createModelQuery().deploymentId(latestProcessDefinition.getDeploymentId())
				.singleResult();
		Optional<CounterSignEntity> counterSignOptional = counterSignService
				.findByNameAndModelKeyAndNodeIdAndLabel("BIB应用发布流程", model.getKey(), nodeId, environment);

		if (counterSignOptional.isPresent()) {
			String[] gids = counterSignOptional.get().getGroupLine().split(",");
			groupIds.addAll(Arrays.asList(gids));
			execution.setVariable("assigneeList", groupIds);
		} else {
			logger.debug("counterSignOptional is not setting.");
		}

	}
}
