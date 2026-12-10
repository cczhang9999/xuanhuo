package com.yabo.process.listener.server.online;

import java.util.List;


import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;

import com.yabo.process.entity.GroupEntity;
import com.yabo.process.service.GroupService;
import com.yabo.util.ApplicationContextUtil;

public class ProjectGroupAssigneeListener implements ExecutionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		ExecutionEntity exe = (ExecutionEntity)execution;
		VariableInstance variableInstance = execution.getVariableInstance("project");
		String  processBusinessKey=exe.getProcessDefinitionKey();
		String  project = (String) variableInstance.getTextValue();
		String assigneeGroup=getProessBusinessId(processBusinessKey,project.trim());
		execution.setVariable("assigneeGroup", assigneeGroup);
//		switch (project.trim()) {
//		case "亚博":
//			execution.setVariable("assigneeGroup", "8a74808a6f8ec216016fa874696e0131");//运维部-业务运维-亚博运维组
//			break;
//		case "欧宝":
//			execution.setVariable("assigneeGroup", "8a74808a6f8ec216016fa87515780132");//运维部-业务运维-3号平台运维组
//			break;
//		case "包网":
//			execution.setVariable("assigneeGroup", "8a74808a6f8ec216016fa8758f680133");//运维部-业务运维-包网运维组
//			break;
//		}
		
	}

	
	public String getProessBusinessId(String modelKey,String project) {
		GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
		List<GroupEntity> list= groupService.findByModelKeyAndDescriptionAndLabel(modelKey, "未启用", project);
		if(list!=null&&list.size()>0) {
			return list.get(0).getId();
		}
		return "";
	}

}
