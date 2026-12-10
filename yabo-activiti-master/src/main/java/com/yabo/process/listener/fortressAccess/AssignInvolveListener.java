package com.yabo.process.listener.fortressAccess;

import com.yabo.process.entity.GroupEntity;
import com.yabo.process.service.GroupService;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;

import java.util.List;

public class AssignInvolveListener implements ExecutionListener {

    /**
     *
     */
    private static final long serialVersionUID = 1L;

    @Override
    public void notify(DelegateExecution execution) throws Exception {
//        CustomAssigneeService customAssigneeService = ApplicationContextUtil.getObject(CustomAssigneeService.class);
//        ExecutionEntity exe = (ExecutionEntity) execution;
//
//        VariableInstance projectInstance = execution.getVariableInstance("project");
//        String project = (String) projectInstance.getTextValue().trim();
//
//        CustomAssigneeEntity departmentHead = customAssigneeService.findByProcessKeyAndName(exe.getProcessDefinitionKey(), project + " - 直属领导");
//        execution.setVariable("departmentHead", departmentHead.getGroupId());
//
//        CustomAssigneeEntity opsGroupLeader = customAssigneeService.findByProcessKeyAndName(exe.getProcessDefinitionKey(), project + " - 运维组长");
//        execution.setVariable("opsGroupLeader", opsGroupLeader.getGroupId());
//
//        CustomAssigneeEntity executiveStaff = customAssigneeService.findByProcessKeyAndName(exe.getProcessDefinitionKey(), project + " - 作业人员");
//        execution.setVariable("executiveStaff", executiveStaff.getGroupId());


		GroupService GroupService = ApplicationContextUtil.getObject(GroupService.class);
		ExecutionEntity exe = (ExecutionEntity) execution;

		VariableInstance projectInstance = execution.getVariableInstance("project");
		String project = (String) projectInstance.getTextValue().trim();

		List<GroupEntity> departmentHead = GroupService.findByModelKeyAndNodeIdAndLabel(exe.getProcessDefinitionKey(), "sid-937A9024-AC0E-489E-9526-C5D6C77C2DC5", project);
		if(departmentHead.size()==1){
            execution.setVariable("departmentHead", departmentHead.get(0).getId());
        }

        List<GroupEntity> opsGroupLeader = GroupService.findByModelKeyAndNodeIdAndLabel(exe.getProcessDefinitionKey(), "sid-4CE96774-1B2C-41B8-9441-77565EB5D863", project);
        if(opsGroupLeader.size()==1){
            execution.setVariable("opsGroupLeader", opsGroupLeader.get(0).getId());
        }

        List<GroupEntity> executiveStaff = GroupService.findByModelKeyAndNodeIdAndLabel(exe.getProcessDefinitionKey(), "sid-794A0D93-991A-4549-A12F-6CE931D6CBB8", project);
        if(executiveStaff.size()==1){
            execution.setVariable("executiveStaff", executiveStaff.get(0).getId());
        }

    }
}
