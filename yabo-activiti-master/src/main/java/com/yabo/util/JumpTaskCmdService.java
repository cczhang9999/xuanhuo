package com.yabo.util;

import com.alibaba.fastjson.JSON;
import org.activiti.engine.impl.context.Context;

import org.activiti.engine.impl.interceptor.Command;

import org.activiti.engine.impl.interceptor.CommandContext;

import org.activiti.engine.impl.persistence.entity.ExecutionEntity;

import org.activiti.engine.impl.persistence.entity.TaskEntity;

import org.activiti.engine.impl.pvm.process.ActivityImpl;

import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;

import org.activiti.engine.task.Comment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

 

@Service("JumpTaskCmd")
public class JumpTaskCmdService implements Command<Comment> {

    private Logger logger = LoggerFactory.getLogger(getClass());

    protected String executionId;  //当前任务的executionID

    protected String activityId;  //跳转目标activityID

     

    public JumpTaskCmdService() {

 

    }

       

    public JumpTaskCmdService(String executionId, String activityId) {

        this.executionId = executionId; 

        this.activityId = activityId;


    } 

       

    public Comment execute(CommandContext commandContext) { 

        for (TaskEntity taskEntity : Context.getCommandContext().getTaskEntityManager().findTasksByExecutionId(executionId)) {
            Context.getCommandContext().getTaskEntityManager().deleteTask(taskEntity, "jump", false); 

        } 

        ExecutionEntity executionEntity = Context.getCommandContext().getExecutionEntityManager().findExecutionById(executionId); 

        ProcessDefinitionImpl processDefinition = executionEntity.getProcessDefinition();
        logger.info("---------------结束流程 execute processDefinition:{}", processDefinition);

        ActivityImpl activity = processDefinition.findActivity(activityId);
        logger.info("---------------结束流程 execute activity:{}", activity);
        executionEntity.executeActivity(activity); 

        return null; 

    } 

   

}

