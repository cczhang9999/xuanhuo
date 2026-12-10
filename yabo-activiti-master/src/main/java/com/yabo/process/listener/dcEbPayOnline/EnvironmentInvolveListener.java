package com.yabo.process.listener.dcEbPayOnline;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.activiti.engine.RepositoryService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.repository.Model;
import org.activiti.engine.repository.ProcessDefinition;
import com.yabo.system.entity.CounterSignEntity;
import com.yabo.system.service.CounterSignService;
import com.yabo.util.ApplicationContextUtil;

public class EnvironmentInvolveListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		CounterSignService counterSignService = ApplicationContextUtil.getObject(CounterSignService.class);
		RepositoryService repositoryService = ApplicationContextUtil.getObject(RepositoryService.class);
		
		VariableInstance environmentVariableInstance = execution.getVariableInstance("environment");//应用类型
		String environment = (String) environmentVariableInstance.getTextValue();
		System.out.println("------------environment: "+environment);
		if ("预发灰度".equals(environment)) {
			environment = "预发环境";
		}
		if ("生产灰度".equals(environment)) {
			environment = "生产环境";
		}
		System.out.println("------------environment2: "+environment);
		List<String> groupIds = new ArrayList<String>();
		
		ExecutionEntity executionEntity = (ExecutionEntity)execution;
		
		String nodeId = executionEntity.getTransition().getDestination().getId();
		
		//找到当前流程定义最新的发布版本ID
		ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(executionEntity.getProcessDefinitionId()).singleResult();
		ProcessDefinition latestProcessDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(processDefinition.getKey()).latestVersion().singleResult();
		
		Model model = repositoryService.createModelQuery().deploymentId(latestProcessDefinition.getDeploymentId()).singleResult();
		Optional<CounterSignEntity> counterSignOptional = counterSignService.findByNameAndModelKeyAndNodeIdAndLabel("DC-Ebpay应用发布", model.getKey(), nodeId, environment);
		
		if(counterSignOptional.isPresent()) {
			String[] gids = counterSignOptional.get().getGroupLine().split(",");
			groupIds.addAll(Arrays.asList(gids));
			execution.setVariable("assigneeList",groupIds);
		}
		
	}
}
