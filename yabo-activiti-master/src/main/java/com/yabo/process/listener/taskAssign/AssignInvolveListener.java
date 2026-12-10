package com.yabo.process.listener.taskAssign;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.activiti.engine.impl.javax.el.PropertyNotFoundException;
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

public class AssignInvolveListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		CounterSignService counterSignService = ApplicationContextUtil.getObject(CounterSignService.class);
		RepositoryService repositoryService = ApplicationContextUtil.getObject(RepositoryService.class);
		VariableInstance variableInstance = execution.getVariableInstance("category");
		String category = (String) variableInstance.getCachedValue();
		List<String> groupIds = new ArrayList<String>();
		
		ExecutionEntity executionEntity = (ExecutionEntity)execution;
		
		String nodeId = executionEntity.getTransition().getDestination().getId();
		
		//找到当前流程定义最新的发布版本ID
		ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(executionEntity.getProcessDefinitionId()).singleResult();
		ProcessDefinition latestProcessDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(processDefinition.getKey()).latestVersion().singleResult();
		
		Model model = repositoryService.createModelQuery().deploymentId(latestProcessDefinition.getDeploymentId()).singleResult();
		List<CounterSignEntity> counterSigns = counterSignService.findByModelKeyAndNodeId(model.getKey(), nodeId);
		if(counterSigns.size()==0) {
			throw new PropertyNotFoundException("流程启动失败，无法指定会签用户组！");
		}
		
		counterSigns.forEach(counterSign->{
			if(counterSign.getName().trim().equals(category.trim())) {
				String[] gids = counterSign.getGroupLine().split(",");
				groupIds.addAll(Arrays.asList(gids));
				execution.setVariable("assigneeList",groupIds);
			}
		});
	}
}
