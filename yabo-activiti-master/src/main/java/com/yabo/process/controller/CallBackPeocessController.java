package com.yabo.process.controller;


import com.yabo.base.controller.BaseController;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessAllocationHistory;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.pagemodel.TaskModel;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessAllocationHistoryService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.DateFormateUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.*;
import org.activiti.engine.history.HistoricActivityInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.RepositoryServiceImpl;
import org.activiti.engine.impl.interceptor.Command;
import org.activiti.engine.impl.persistence.entity.HistoricActivityInstanceEntity;
import org.activiti.engine.impl.persistence.entity.HistoricActivityInstanceEntityManager;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.pvm.PvmActivity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.activiti.engine.impl.pvm.process.TransitionImpl;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.Execution;
import org.activiti.engine.runtime.ExecutionQuery;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.runtime.ProcessInstanceQuery;
import org.activiti.engine.task.NativeTaskQuery;
import org.activiti.engine.task.Task;
import org.activiti.engine.task.TaskQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Api(value = "activiti API", tags = "任务驳回等接口")
@RestController
@RequestMapping("/callBackPeocess")
public class CallBackPeocessController extends BaseController{
	
	
	@Autowired
	private TaskService taskService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private HistoryService historyService;

	@Autowired
	private RuntimeService runtimeService;
	
	@Autowired
	private ManagementService managementService;
	
    @Autowired
    private ProcessApplyService processApplyService;
    
    @Autowired
    private ActLogService actLogService;
    
    @Autowired
    private ProcessEngine processEngine;
    

	@Autowired
	private ProcessAllocationHistoryService processAllocationHistoryService;
    
	/**
     * 通过任务id跳转到上一步任务
     * @param taskId 任务id
     * @return
     */
	/**
	 * 流程撤回操作
	 * 
	 * @param taskId
	 * @return
	 */
    @OperLog(operModul = "审批流程-流程撤回操作",operType = "流程撤回操作",operDesc = "流程撤回操作")
	@ApiOperation("流程撤回操作")
	@RequestMapping(value = "/cbTaskTo", method = RequestMethod.POST)
    public Result executeAndJumpOneTask(String taskId) {
        try {
        	//判断是否能撤回
        	if(!withdrawFlag(taskId)) {
        		StringBuilder strBuilder = new StringBuilder("该任务已被下一个节点审批，不能撤回");
	    		return ResultUtil.error(ResponseCodeEnum.TASK_ALREADY_COMPLETE, strBuilder.toString());
        	}
            /** 取得当前需要撤回的任务 ***/
            HistoricTaskInstance currTask = historyService
                    .createHistoricTaskInstanceQuery().taskId(taskId)
                    .singleResult();

            /** 获取当前任务所属流程定义，进而获取流程定义key **/
           // ProcessDefinition processDefinition = repositoryService.getProcessDefinition(currTask.getProcessDefinitionId());

            /** 获取当前任务的前一个任务id **/
          //  String taskHisId = getPrevTaskByCurrentTaskId(processDefinition.getKey(),currTask.getProcessInstanceId(),taskId);
            
            HistoricTaskInstance historicTaskInstance=findPreviousTask(currTask.getProcessInstanceId());
            
            Map<String, Object> variables = new HashMap<String, Object>();
            
            String callBackInfo = "流程撤回节点："+currTask.getName();
            variables.put("callBackInfo", callBackInfo);
            
            /** 取回流程节点 taskId当前任务id，taskHisId需要取回的任务的id***/
            callBackProcess(taskId,historicTaskInstance.getId(),variables);
            //删除历史流程走向记录
            historyService.deleteHistoricTaskInstance(currTask.getId());
            historyService.deleteHistoricTaskInstance(historicTaskInstance.getId());
            deleteHistoricActivityInstance(historicTaskInstance);
            //删除审批记录信息
	    	ActLogEntity actLogEntity=actLogService.findByProcessInstanceIdAndTaskDefinitionKey(currTask.getProcessInstanceId(), historicTaskInstance.getTaskDefinitionKey());
        	actLogService.delete(actLogEntity);
           
        } catch (Exception e) {
        	 log.error("----cbTaskTo Error------"+e.getMessage());
        	 return ResultUtil.success(ResponseCodeEnum.ERROR);
        }

        return ResultUtil.success(ResponseCodeEnum.EXECUTE_SUCCESS);
    }
	

	/**
	 * 流程驳回操作
	 * 
	 * @param taskId
	 * @return
	 */
    @OperLog(operModul = "我的申请-流程驳回操作",operType = "流程驳回操作",operDesc = "流程驳回操作")
	@ApiOperation("流程驳回操作")
	@RequestMapping(value = "/cbTaskToAny", method = RequestMethod.POST)
    public Result executeAndJumpAnyTask(String taskId,String taskIdAny,String remark) {
        try {
        	
        	//判断任务是否执行
        	Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
			HistoricTaskInstance historicTask = historyService.createHistoricTaskInstanceQuery().taskId(taskId).singleResult();
			
			if(ObjectUtils.isEmpty(task)) {
				if(!ObjectUtils.isEmpty(historicTask)) {
					StringBuilder strBuilder = new StringBuilder("该任务已被");
		    		Optional<UserEntity> completeUser = userService.findById(historicTask.getAssignee());
		    		strBuilder.append(completeUser.map(UserEntity::getName).orElse(""));
		    		strBuilder.append("审批！");
		    		return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, strBuilder.toString());
				}else {
					return ResultUtil.error(ResponseCodeEnum.TASK_NOT_EXISTS);
				}
			}
			
			//如果没有执行，才可以驳回
			
            /** 取得当前需要撤回的任务 ***/
            HistoricTaskInstance currTask = historyService
                    .createHistoricTaskInstanceQuery().taskId(taskId)
                    .singleResult();

            /** 获取当前任务所属流程定义，进而获取流程定义key **/
           // ProcessDefinition processDefinition = repositoryService.getProcessDefinition(currTask.getProcessDefinitionId());

            /** 获取当前任务的前一个任务id **/
          //  String taskHisId = getPrevTaskByCurrentTaskId(processDefinition.getKey(),currTask.getProcessInstanceId(),taskId);
            
          //  HistoricTaskInstance historicTaskInstance=findPreviousTask(currTask.getProcessInstanceId());
            
            HistoricTaskInstance historicTaskInstance = historyService
                    .createHistoricTaskInstanceQuery().taskId(taskIdAny)
                    .singleResult();
         
            
            /** 取回流程节点 taskId当前任务id，taskHisId需要取回的任务的id***/
            Map<String, Object> variables = new HashMap<String, Object>();
            String callBackInfo = "流程驳回节点："+currTask.getName()+"\\n"+"驳回理由："+remark;
            variables.put("callBackInfo", callBackInfo);
            callBackProcess(taskId,historicTaskInstance.getId(),variables);
            //删除历史流程走向记录
            //删除历史任务
            List<HistoricTaskInstance>  htList=historyService.createHistoricTaskInstanceQuery().processInstanceId(historicTaskInstance.getProcessInstanceId()).list();
            
            for(HistoricTaskInstance ht:htList) {
            	
            	if(historicTaskInstance.getStartTime().before(ht.getStartTime())) {
            		if(!historicTaskInstance.getTaskDefinitionKey().equals(ht.getTaskDefinitionKey())) {
            		  historyService.deleteHistoricTaskInstance(ht.getId());
            		}
            	}else {
            		if(historicTaskInstance.getTaskDefinitionKey().equals(ht.getTaskDefinitionKey())) {
              		  historyService.deleteHistoricTaskInstance(ht.getId());
              		}
            	}
            }
           //删除连线
            deleteHistoricActivityInstance(historicTaskInstance);
            //删除审批记录信息
	    	String params = "[{\"status\":\""+currTask.getName()+"[驳回]\"},{\"id\":\"remark\",\"name\":\"驳回理由\",\"value\":\""+remark+"\"}]";
	    	Optional<UserEntity> user = getUser();
	    	ActLogEntity actLog = new ActLogEntity();
			actLog.setUserId(user.get().getId());
			actLog.setUserName(user.isPresent()?user.get().getName():"");
			actLog.setProcessInstanceId(currTask.getProcessInstanceId());
			actLog.setTaskDefinitionKey(currTask.getTaskDefinitionKey());
			actLog.setDetail(params);
			actLog.setOperateTime(new Date());
			actLogService.save(actLog);
			
			//更新流程排版操作记录表
			List<ProcessAllocationHistory> processAllocationHistoryList=processAllocationHistoryService.findByProcessInstanceIdAndTaskDefinitionKeyOrderByAllocateTimeDesc(currTask.getProcessInstanceId(),currTask.getTaskDefinitionKey());
			if(processAllocationHistoryList!=null&&processAllocationHistoryList.size()>0) {
				ProcessAllocationHistory processAllocationHistory=processAllocationHistoryList.get(0);
				processAllocationHistory.setHandlerTime(DateFormateUtil.getLocalDateNow());
				processAllocationHistory.setHandlerId(user.get().getId());
				processAllocationHistory.setHandlerName(user.isPresent()?user.get().getName():"");
				processAllocationHistory.setDefinitionKeyStatus(ProcessStatusConstant.TELEGRAM_TASK_COMPLETE);//已经执行1
				processAllocationHistoryService.save(processAllocationHistory);
			}
			
           
        } catch (Exception e) {
        	 return ResultUtil.success(ResponseCodeEnum.ERROR);
        }

        return ResultUtil.success(ResponseCodeEnum.EXECUTE_SUCCESS);
    }
	
    @OperLog(operModul = "获取可以撤回的审批流程",operType = "获取可以撤回的审批流程",operDesc = "获取可以撤回的审批流程",operFlag=false)
	@ApiOperation("获取可以撤回的审批流程")
	@RequestMapping(value = "/alreadyApprove", method = RequestMethod.GET)
	public Result alreadyApprove(@RequestParam(name = "processInstanceId", required = false) String processInstanceId, 
			@RequestParam(name = "content", required = false) String content,
			@RequestParam(required = false) String processDefinitionKey,
			@RequestParam(required = false, defaultValue = "") String title,
			@RequestParam(required = false)Date startTime, 
            @RequestParam(required = false)Date endTime,
            @RequestParam(required = false)String userName, 
            @RequestParam(required = false)String detail,
            @PageableDefault(sort = {"createTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
		
		List<TaskModel> taskModels = new ArrayList<TaskModel>();
		Optional<UserEntity> user1 = getUser();
		Map<String,Object> parameters = new HashMap<>();
		parameters.put("userId", user1.get().getId());
		StringBuffer sbtotal=new StringBuffer("SELECT count(1)  FROM  ACT_RU_TASK a  inner join process_apply d ON a.PROC_INST_ID_=d.process_instance_id WHERE a.PROC_INST_ID_ IN ( SELECT  distinct PROC_INST_ID_ FROM ACT_HI_TASKINST " +
				"WHERE end_time_ IS NOT NULL AND  assignee_ = #{userId} )");
		StringBuffer strSql = new StringBuffer("SELECT a.*  FROM  ACT_RU_TASK a  inner join process_apply d ON a.PROC_INST_ID_=d.process_instance_id WHERE a.PROC_INST_ID_ IN ( SELECT  distinct PROC_INST_ID_ FROM ACT_HI_TASKINST " +
				"WHERE end_time_ IS NOT NULL AND  assignee_ = #{userId} )");
		if(StringUtils.isNotBlank(processInstanceId)) {
			strSql.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
			sbtotal.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
			parameters.put("processInstanceId", "%"+processInstanceId+"%");
		}
		if(!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
			String startTimeStr = DateFormateUtil.parseDateToStr(DateFormateUtil.YYYY_MM_DD_HH_MM_SS, startTime);
			String endTimeStr = DateFormateUtil.parseDateToStr(DateFormateUtil.YYYY_MM_DD_HH_MM_SS, endTime);
			strSql.append("and d.apply_time BETWEEN #{startTimeStr} and #{endTimeStr} ");
			sbtotal.append("and d.apply_time BETWEEN #{startTimeStr} and #{endTimeStr} ");
			parameters.put("startTimeStr", startTimeStr);
			parameters.put("endTimeStr", endTimeStr);
		}else if(StringUtils.isNotBlank(content)){
			LocalDateTime localDateTime = LocalDateTime.now();
			DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			String endTimeStr = df.format(localDateTime);
			String startTimeStr = df.format(localDateTime.minusMonths(3));
			strSql.append("and d.apply_time BETWEEN #{startTimeStr} and #{endTimeStr} ");
			sbtotal.append("and d.apply_time BETWEEN #{startTimeStr} and #{endTimeStr} ");
			parameters.put("startTimeStr", startTimeStr);
			parameters.put("endTimeStr", endTimeStr);
		}
		if(StringUtils.isNotBlank(content)){
			strSql.append(" and d.detail like #{content}");
			sbtotal.append(" and d.detail like #{content}");
			parameters.put("content", "%"+content+"%");
		}
		if(StringUtils.isNotBlank(title)) {
			strSql.append(" and d.title like #{title}");
			sbtotal.append(" and d.title like #{title}");
			parameters.put("title", "%"+title+"%");
		}
		if(StringUtils.isNotBlank(userName)) {
			strSql.append(" and d.user_name like #{userName}");
			sbtotal.append(" and d.user_name like #{userName}");
			parameters.put("userName", "%"+userName+"%");
		}
		if(StringUtils.isNotBlank(detail)) {
			strSql.append(" and d.key_word like #{detail}");
			sbtotal.append(" and d.key_word like #{detail}");
			parameters.put("detail", "%"+detail+"%");
		}

		strSql.append(" order by a.CREATE_TIME_ desc ");
		NativeTaskQuery countQuery = taskService.createNativeTaskQuery().sql(sbtotal.toString());
		NativeTaskQuery query = taskService.createNativeTaskQuery().sql(strSql.toString());
		for (String parameterName : parameters.keySet()) {
			query.parameter(parameterName, parameters.get(parameterName));
			countQuery.parameter(parameterName, parameters.get(parameterName));
		}
		long count = countQuery.count();
	
		List<Task> tasks = query.listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());
		
		for(Task task: tasks) {
			TaskModel taskModel = new TaskModel();
			taskModel.setId(task.getId());
			taskModel.setAssignee(task.getAssignee());
			taskModel.setName(task.getName());
			taskModel.setExecutionId(task.getExecutionId());
			taskModel.setProcessDefinitionId(task.getProcessDefinitionId());
			taskModel.setProcessInstanceId(task.getProcessInstanceId());
			taskModel.setTaskDefinitionKey(task.getTaskDefinitionKey());
			taskModel.setCreateTime(task.getCreateTime());
			taskModel.setDueDate(task.getDueDate());
			ProcessDefinition processDefinition = repositoryService.getProcessDefinition(task.getProcessDefinitionId());
			taskModel.setType(processDefinition.getName());
			
			ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(task.getProcessInstanceId());
			if(processApply!=null) {
				taskModel.setProcessApply(processApply);
			}
			
			taskModels.add(taskModel);
		}

		Page<TaskModel> taskPage = new PageImpl<TaskModel>(taskModels, pageable, count);
		return ResultUtil.success(taskPage, ResponseCodeEnum.GET_SUCCESS);
	}
	
	  
	
	/**
	 * 是否显示撤回
	 * 
	 * @param taskId
	 * @return
	 */
	@ApiOperation("是否显示撤回")
	@RequestMapping(value = "/withdrawFlag", method = RequestMethod.GET)
    public boolean withdrawFlag(String taskId) {
        try {
            /** 取得当前需要撤回的任务 ***/
            HistoricTaskInstance currTask = historyService
                    .createHistoricTaskInstanceQuery().taskId(taskId)
                    .singleResult();
            HistoricTaskInstance historicTaskInstance=findPreviousTask(currTask.getProcessInstanceId());
            Optional<UserEntity> user=getUser();
            //如果是自己审批的，有撤回的权限
            if(historicTaskInstance!=null&&historicTaskInstance.getAssignee().equals(user.get().getId())) {
            	return true;
            }
           
        } catch (Exception e) {
        	 return false;
        }

        return false;
    }
		
	/**
	 * 显示驳回的任务节点
	 * 
	 * @param processInstanceId
	 * @return
	 */
	@ApiOperation("显示驳回的任务节点")
	@RequestMapping(value = "/historicTask", method = RequestMethod.GET)
    public Result historicTask(String processInstanceId) {
		 List<HistoricTaskInstance>  htList=historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId).orderByTaskCreateTime().desc().list();
		 htList.remove(0);
		 return ResultUtil.success(htList, ResponseCodeEnum.GET_SUCCESS);
    }
		
		
	public void deleteHistoricActivityInstance(HistoricTaskInstance historicTaskInstance) {
	      List<HistoricActivityInstance> historicActivityInstances = ProcessEngines.getDefaultProcessEngine().getHistoryService().createHistoricActivityInstanceQuery().processInstanceId(historicTaskInstance.getProcessInstanceId()).orderByHistoricActivityInstanceStartTime().asc().list();
	      

	      // 定义一个历史活动节点集合，完成任务后删除历史活动节点
	        List<HistoricActivityInstanceEntity> deleteHistoricTaskActivityInstanceList = new ArrayList<>();
	        for (int i = 0; i < historicActivityInstances.size(); i++) {
	            HistoricActivityInstance historicActivityInstance = historicActivityInstances.get(i);
	            
	               //保存撤回节点之前的
	                if (historicActivityInstance.getStartTime().before(historicTaskInstance.getStartTime())) {
	                  // 遍历中的活动节点对应的任务ID小于等于目标任务ID则将记录该任务信息
	                	if(!historicActivityInstance.getActivityId().equals(historicTaskInstance.getTaskDefinitionKey())) {
	                      deleteHistoricTaskActivityInstanceList.add((HistoricActivityInstanceEntity) historicActivityInstance);
	                	}
	                }else if(historicActivityInstance.getActivityId().equals(historicTaskInstance.getTaskDefinitionKey())&&StringUtils.isEmpty(historicActivityInstance.getAssignee())){
	                	  deleteHistoricTaskActivityInstanceList.add((HistoricActivityInstanceEntity) historicActivityInstance);
	                }
	        }
	     
	        managementService.executeCommand(
	                (Command<List<HistoricActivityInstanceEntity>>) commandContext -> {
	                    // 获取历史活动节点实例管理器
	                    HistoricActivityInstanceEntityManager historicActivityInstanceEntityManager =
	                            commandContext.getHistoricActivityInstanceEntityManager();
	                    // 根据流程实例编号删除所有的历史活动节点
	                    historicActivityInstanceEntityManager
	                            .deleteHistoricActivityInstancesByProcessInstanceId(historicTaskInstance.getProcessInstanceId());
	                    // 提交到数据库
	                    commandContext.getDbSqlSession().flush();
	                    // 添加历史活动节点到ACT_HI_ACTINST表
	                    for (HistoricActivityInstanceEntity historicActivityInstance : deleteHistoricTaskActivityInstanceList) {
	                        historicActivityInstanceEntityManager.insertHistoricActivityInstance(historicActivityInstance);
	                    }
	                    // 提交到数据库
	                    commandContext.getDbSqlSession().flush();
	                    return null;
	                });
	
	}

	//在结束日期之前订购任务，并获取最新的
	public HistoricTaskInstance findPreviousTask(String processInstanceId){
		return historyService.createHistoricTaskInstanceQuery(). 
		processInstanceId(processInstanceId).orderByHistoricTaskInstanceEndTime().desc().list().get(0); 
	} 


    /**
     * 取回流程中当前任务的上一个任务
     * @param taskId 当前任务ID
     * @param activityId 取回节点ID （这里不一定是上一个流程节点id）
     * @throws Exception
     */
    public void callBackProcess(String taskId, String activityId,Map<String, Object> variables) throws Exception {
        if (StringUtils.isEmpty(activityId)) {
            throw new Exception("目标节点ID为空！");
        }
        //通过任务id获取流程实例id
        String processInstanceId = findProcessInstanceByTaskId(taskId).getId();

        //通过任务id获取任务定义key
        String taskDefinitionKey = findTaskById(taskId).getTaskDefinitionKey();

        // 查找所有并行任务节点，同时取回
        List<Task> taskList = findTaskListByKey(processInstanceId, taskDefinitionKey);
        for (Task task : taskList) {
            commitProcess(task.getId(), variables, activityId);
        }
    }


    /**  
     * 提交流程/流程转向 
     * @param taskId 当前任务ID  
     * @param variables 流程变量  
     * @param activityId 流程转向执行任务节点ID,此参数为空，默认为提交操作  
     * @throws Exception  
     */
    private void commitProcess(String taskId, Map<String, Object> variables,
                               String activityId) throws Exception {
        if (variables == null) {
            variables = new HashMap<String, Object>();
        }
        // 跳转节点为空，默认提交操作
        if (StringUtils.isEmpty(activityId)) {
            taskService.complete(taskId, variables);
        } else {
            // 流程转向操作    
            turnTransition(taskId, activityId, variables);
        }
    }

    /**
     * 流程转向操作
     * @param taskId  当前任务ID
     * @param activityId 目标节点任务ID
     * @param variables 流程变量
     * @throws Exception
     */
    private void turnTransition(String taskId, String activityId, Map<String, Object> variables) throws Exception {
        // 当前节点
        ActivityImpl currActivity = findActivitiImpl(taskId, null);
        // 清空当前流向
        List<PvmTransition> oriPvmTransitionList = clearTransition(currActivity);
        // 创建新流向,即将当前节点的流向指向需要跳转的节点流向
        TransitionImpl newTransition = currActivity.createOutgoingTransition();
        // 目标任务的活动节点
        ActivityImpl pointActivity = findActivitiImpl(taskId, activityId);
        // 设置新流向的目标节点，将当前节点指向需要跳转的节点
        newTransition.setDestination(pointActivity);
        
        /** 取得当前需要撤回的任务 ***/
        /** 执行转向任务 这种方法转向执行任务获取到的任务id将不再是原来的任务id ***/
        // todo 这里需要将撤回操作的操作人定义为当前登录操作的用户（即撤回用户）？？？？ ***/
        //fixme 算法待修改
        taskService.complete(taskId, variables);

        /** 任务执行完需要将任务还原 ***/
        // 删除目标节点新流入
        pointActivity.getIncomingTransitions().remove(newTransition);
        // 还原以前流向
        restoreTransition(currActivity, oriPvmTransitionList);
    }

    /**
     * 还原指定活动节点流向
     * @param activityImpl 活动节点
     * @param oriPvmTransitionList  原有节点流向集合
     */
    private void restoreTransition(ActivityImpl activityImpl, List<PvmTransition> oriPvmTransitionList) {
        // 清空现有流向
        List<PvmTransition> pvmTransitionList = activityImpl .getOutgoingTransitions();
        pvmTransitionList.clear();
        // 还原以前流向
        for (PvmTransition pvmTransition : oriPvmTransitionList) {
            pvmTransitionList.add(pvmTransition);
        }
    }


    /**
     * 根据任务ID和目标节点ID获取活动节点
     * @param taskId  任务ID
     * @param activityId 活动节点ID，如果为null或""，则默认查询当前活动节点 如果为"end"，则查询结束节点
     * @return
     * @throws Exception
     */
    private ActivityImpl findActivitiImpl(String taskId, String activityId) throws Exception {
        /** 通过当前任务id，取得流程定义 **/
        ProcessDefinitionEntity processDefinition = findProcessDefinitionEntityByTaskId(taskId);

        /** 获取当前活动节点ID，如果目标节点为空，获取当前活动节点 ，不为空，获取目标节点**/
        if (StringUtils.isEmpty(activityId)) {
            activityId = findTaskById(taskId).getTaskDefinitionKey();
        }else{
            HistoricTaskInstance currTask = historyService.createHistoricTaskInstanceQuery().taskId(activityId) .singleResult();
            activityId = currTask.getTaskDefinitionKey();
        }

        /** 根据流程定义，获取该流程实例的结束节点 **/
        if (activityId.toUpperCase().equals("END")) {
            for (ActivityImpl activityImpl : processDefinition.getActivities()) {
                /** 获取所有当前活动节点的输出节点 **/
                List<PvmTransition> pvmTransitionList = activityImpl .getOutgoingTransitions();

                /** 如果当前节点没有输出路径了，那么当前节点为结束节点 **/
                if (pvmTransitionList.isEmpty()) {
                    return activityImpl;
                }
            }
        }

        /** 根据节点ID，获取对应的活动节点 **/
        ActivityImpl activityImpl = ((ProcessDefinitionImpl)processDefinition).findActivity(activityId);
        return activityImpl;
    }

    /**
     * 清空指定活动节点流向
     * @param activityImpl 活动节点
     * @return 节点流向集合
     */
    private List<PvmTransition> clearTransition(ActivityImpl activityImpl) {
        // 存储当前节点所有流向临时变量
        List<PvmTransition> oriPvmTransitionList = new ArrayList<PvmTransition>();
        // 获取当前节点所有流向，存储到临时变量，然后清空
        List<PvmTransition> pvmTransitionList = activityImpl .getOutgoingTransitions();
        for (PvmTransition pvmTransition : pvmTransitionList) {
            oriPvmTransitionList.add(pvmTransition);
        }
        pvmTransitionList.clear();
        return oriPvmTransitionList;
    }

    /**
     * 根据任务ID获取流程定义
     * @param taskId  任务ID
     * @return 流程定义实体
     * @throws Exception
     */
    public ProcessDefinitionEntity findProcessDefinitionEntityByTaskId( String taskId) throws Exception {
        // 取得流程定义
        ProcessDefinitionEntity processDefinition = (ProcessDefinitionEntity) ((RepositoryServiceImpl) repositoryService) .getDeployedProcessDefinition(findTaskById(taskId) .getProcessDefinitionId());
        if (processDefinition == null) {
            throw new Exception("流程定义未找到!");
        }
        return processDefinition;
    }


    /**
     * 根据任务ID获得任务实例
     * @param taskId 任务ID
     * @return 任务实例
     * @throws Exception
     */
    private TaskEntity findTaskById(String taskId) throws Exception {
        TaskEntity task = (TaskEntity) taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task == null) {
            throw new Exception("任务实例未找到!");
        }
        return task;
    }

    /**
     * 根据流程实例ID和任务key值查询所有同级任务集合
     * @param processInstanceId  流程实例id
     * @param key 任务定义key
     * @return
     * */
    private List<Task> findTaskListByKey(String processInstanceId, String key) {
        return taskService.createTaskQuery().processInstanceId(processInstanceId).taskDefinitionKey(key).list();
    }

    /**
     * 根据任务ID获取对应的流程实例
     * @param taskId 任务ID
     * @return
     * @throws Exception
     */
    public ProcessInstance findProcessInstanceByTaskId(String taskId) throws Exception {
        // 找到流程实例
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId( findTaskById(taskId).getProcessInstanceId()) .singleResult();
        if (processInstance == null) {
            throw new Exception("流程实例未找到!");
        }
        return processInstance;
    }


    /**
     * 通过流程定义key和当前任务id来获取流程图中，当前任务所处节点的上一个节点信息
     * @param dkey
     * @param currentTaskId
     *  1.通过taskId获得executionid
     *  2.通过executionId获得currentActivityId
     *  3.通过currentActivityId获得ActivityImpl对象
     *  4.通过ActivityImpl对象获得incomingTransitions()
     *  5.通过transitionImpl对象获得source（ActivityImpl类型）
     *  6.通过ActivityImpl获得activityId
     *  7.通过activityId（这个activityId就是当前任务所在节点的前一个节点了）在流程历史里查询对应的task。
     * @return
     */
    public List<String> getPrevActivitiByCurrentTaskId(String dkey,String currentTaskId){
        /** 用于存储当前节点的所有上一个节点id **/
        List<String>  preTaskIds = new ArrayList<>();
        //任务查询条件
        TaskQuery taskQuery = taskService.createTaskQuery();
        //流程实力查询条件
        ExecutionQuery executionQuery = runtimeService.createExecutionQuery();

        //获取当前任务
        Task task = taskQuery.taskId(currentTaskId).singleResult();
        if(task != null){
            //获取当前流程任务的执行路线id
            String executionId = task.getExecutionId();

            //获取运行时流程执行实例
            Execution execution = executionQuery.executionId(executionId).singleResult();

          //  当前流程节点Id信息
            String activityId = execution.getActivityId();

            /** 根据流程定义的key获取流程定义所有的activity模型时期对象，即获取待所有的流程组件对象信息 ***/
            List<ActivityImpl> allActivities = getAllActivities(dkey);
            for(ActivityImpl activity : allActivities){

                /** 当获取到当前节点的时候，才执行之后的操作，主要需要通过当前节点来获取指向该节点的上一个节点 **/
                String id = activity.getId();
                if(!id.equals(activityId)){
                    continue;
                }

                /** PVM
                 PVM:Process Virtal Machine,流程虚拟机API暴露了流程虚拟机的POJO核心，
                 流程虚拟机API描述了一个工作流流程必备的组件，这些组件包括：
                 PvmProcessDefinition：流程的定义，形象点说就是用户画的那个图。静态含义。
                 PvmProcessInstance：流程实例，用户发起的某个PvmProcessDefinition的一个实例，动态含义。
                 PvmActivity：流程中的一个节点
                 PvmTransition：衔接各个节点之间的路径，形象点说就是图中各个节点之间的连接线。
                 PvmEvent：流程执行过程中触发的事件 **/
                /** 这里获取 当前活动的所有入口 ,首先获取指向该节点的所有路径**/
                List<PvmTransition> incomingTransitions = activity.getIncomingTransitions();

                /** 遍历路径，获取路径的源节点， 然后通过远点获取源节点的id，保存到集合中**/
                for(PvmTransition transition : incomingTransitions){
                    //获取路径源节点
                    PvmActivity source = transition.getSource();
                    //源节点id
                    String preTaskId = source.getId();
                    //加入集合
                    preTaskIds.add(preTaskId);
                }
            }
        }
        return preTaskIds;
    }


    /**
     * 通过当前任务id获取前一个任务
     * @param dkey 流程定义key
     * @param processInstanceId 流程实例id
     * @param taskId 当前任务id
     * @return 离当当前任务最近的上一个任务
     */
    public String getPrevTaskByCurrentTaskId(String dkey,String processInstanceId,String taskId){
        HistoricTaskInstance historicTaskInstance = null;

        /** 这里是获取当前流程定义所对应流程图中指向当前节点的所有上一个节点id **/
        List<String> prevTaskIds = getPrevActivitiByCurrentTaskId(dkey, taskId);

        if(prevTaskIds != null && prevTaskIds.size() > 0){
            /** 用于存放当前任务的历史节点信息，在后面进行时间比较，获取最新的上一个节点 **/
            Map<String,HistoricActivityInstance> instanceMap = new HashMap<>();

            /** 遍历当前节点的所有指向当前节点的源节点。判断最新的节点是哪个 **/
            for(String preact : prevTaskIds){
                /** 根据当前流程实例id获取 HistoricActivityInstance ，HistoricActivityInstance包含一个活动(流程上的节点)的执行信息 **/
                HistoricActivityInstance activityInstance = historyService.createHistoricActivityInstanceQuery()
                        .processInstanceId(processInstanceId).activityId(preact).singleResult();

                if(activityInstance == null){
                    continue;
                }

                /** 获取当前节点实例的结束时间 ***/
                Date endTime = activityInstance.getEndTime();

                /** 这里首先获取上一个遍历存放的历史节点信息**/
                HistoricActivityInstance activityInstance1 = instanceMap.get(taskId);

                /** 如果已存放上一个节点信息，那么，进行时间比较，放入最近的时间的历史节点信息，反之加入集合，用于下一个循环比较 **/
                if(activityInstance1 != null){
                    Date endTime1 = activityInstance1.getEndTime();
                    if(endTime1.after(endTime)){
                        continue;
                    }
                    instanceMap.put(taskId,activityInstance1);
                }else{
                    instanceMap.put(taskId,activityInstance);
                }

            }

            /** 获取前一步通过时间比较获取的结束时间最近的当前任务节点的上一个节点 **/
            HistoricActivityInstance activityInstance = instanceMap.get(taskId);

            /** 获取挂接在当前历史节点下的当前任务的上一个任务 **/
            if(activityInstance != null){
                String hisTaskId = activityInstance.getTaskId();
                historicTaskInstance = historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId).taskId(hisTaskId).singleResult();
            }
        }

        return historicTaskInstance.getId();
    }


    /**
     * activity 是模型时期对象
     *
     * @params: [dkey 流程定义的key]
     * @return:
     * @描述: 根据流程定义的key获取流程定义所有的activity
     *
     * 释义：在设计流程时每一个组件在Activiti中都可以称之为——Activity，
     *       部署流程时引擎把XML文件保存到数据库；
     *       当启动流程、完成任务时会从数据库读取XML并转换为Java对象，
     *       如果想在处理任务时获取任务的一些配置，
     *       例如某个任务配置了哪些监听器或者条件Flow配置了什么条件表达式，
     *       可以获取具体的Activity。
     */
    public List<ActivityImpl> getAllActivities(String dkey) {
        List<ActivityImpl> activities = new ArrayList<>();

        /** 根据流程定义的key获取流程定义对象 **/
        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(dkey).orderByProcessDefinitionVersion().desc().list().get(0);
        ProcessDefinitionEntity processDefinition = (ProcessDefinitionEntity) ((RepositoryServiceImpl) repositoryService)
                .getDeployedProcessDefinition(definition.getId());

        /** 获取所有的activity -- 即获取所有节点信息**/
        activities = processDefinition.getActivities();

        return activities;
    }
    public boolean isEnd(String pid){
		RuntimeService runtimeService = processEngine.getRuntimeService();
		ProcessInstanceQuery createProcessInstanceQuery = runtimeService.createProcessInstanceQuery();
		ProcessInstanceQuery processInstanceId = createProcessInstanceQuery.processInstanceId(pid);
		ProcessInstance singleResult = processInstanceId.singleResult();
		if(singleResult==null){
			return true;
		}else{
			return false;
		}
	}
}
