package com.yabo.process.listener.onlineCmdb.buy;

import java.util.*;

import com.alibaba.fastjson.JSONArray;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.listener.domain.buy.DomainBuyUtil;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.JobUtil;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.TaskService;
import org.activiti.engine.runtime.Job;
import org.activiti.engine.task.Task;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.activiti.engine.ManagementService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.util.CMDBUtil;
import org.springframework.util.ObjectUtils;


public class OnlineCmdbResultTask {
	public static Logger logger = LoggerFactory.getLogger(OnlineCmdbResultTask.class);

	public final static String onlineAutoCreateResultTask = "process:task:onlie_auto_create_result_task";
	private final static String onlineAutoCreateResultTaskLock = "process:task:onlie_auto_create_result_task:lock";
	private static int runtimes = 1;

	/**
	 * 获取任务锁的key
	 *
	 * @return
	 */
	public static String getDomainAutoBuyResultTaskLock(String taskId) {
		return onlineAutoCreateResultTaskLock.concat(":").concat(taskId);
	}

	/**
	 * 执行服务器自动部署查询结果任务
	 *
	 * @param taskId 任务id
	 * @return 1查询完毕，0查询等待，-1查询异常
	 */
	public static int executeTask(String taskId) {
		Map<String, Object> parmMap = new HashedMap<>();

		String url = "/v1/instances/instance/get_process_instance";
		Map<String,Object> params =  new HashMap<String,Object>();;
		try {
			ProcessEngine processEngine = ApplicationContextUtil.getObject(ProcessEngine.class);
			Task task = processEngine.getTaskService().createTaskQuery().taskId(taskId).singleResult();
			if(ObjectUtils.isEmpty(task)){
				return 0;
			}
			String processInstanceId=task.getProcessInstanceId();
			String taskDefinitionKey=task.getTaskDefinitionKey();
			String userName ="流程系统";
			parmMap.put("process_instance_id", processInstanceId);
			logger.info("------运行次数，runtimes：" + runtimes);
			String result = "";
			try {
				 result = CMDBUtil.executeApiRequest("cloud", url, "GET", parmMap);
			} catch (Exception e) {
				logger.info("------runtimes" + runtimes);
				logger.info("------" + "查询自动创建机器调用混合云结果异常3");
				if (runtimes >=3) {
					runtimes = 0;
					actLogSave(processInstanceId,taskDefinitionKey,task,params,false,"调用接口异常，超过最大查询次数(3次)，结束定时任务");
					executeJobFail(processInstanceId);
					return 1;
				}
				runtimes ++;
			}
			JSONObject jsonObject = JSON.parseObject(result);
			JSONArray jsonArray = JSON.parseArray(jsonObject.getString("result"));
			logger.info("------行服务器自动部署查询结果任务，jsonObject：" + jsonObject);
			boolean isEnd = true;
			boolean isSuccess = false;

			params = OnlineCmdbUtil.getServerOnlineSuccessResultMap(result);
			TaskService taskServcie= ApplicationContextUtil.getObject(TaskService.class);
			if (jsonObject.getIntValue("code") == 200) {
				for(Object obj:jsonArray){
					Map<String,Object> paramForm = JSON.parseObject(obj.toString(),Map.class);
					logger.info("------paramForm：" + paramForm.get("state"));
					String state = paramForm.get("state").toString();
					if(StringUtils.equals(state,"pending")) { //有创建中的服务器,定时任务还不能结束
						isEnd = false;
					}
					if(StringUtils.equals(state,"success")) { //有创建成功的服务器，就走成功流程
						isSuccess = true;
					}
				}
				if (isEnd){ //没有创建中的服务器
					actLogSave(processInstanceId,taskDefinitionKey,task,params,true,"");
					if(isSuccess) { //有创建成功的服务器，可以走成功流程，结束任务
						taskServcie.claim(taskId,userName);
						taskServcie.setVariable(taskId,"statusResult", true);
						taskServcie.complete(taskId,params);
						return 1;
					} else {  //全部创建失败，可以走失败流程，结束任务
						executeJobFail(processInstanceId);
						taskServcie.setVariable(taskId,"statusResult", false);
					}
				}
			} else if (jsonObject.getIntValue("code") == 400) { //不存在关联流程(查询流程号错误)，直接当成失败处理
				actLogSave(processInstanceId,taskDefinitionKey,task,params,false,"不存在关联流程(查询流程号错误)");
				taskServcie.setVariable(taskId,"statusResult", false);
				executeJobFail(processInstanceId);
			} else{ //调用接口返回数据异常，最多查询3次
				if (runtimes >3) {
					actLogSave(processInstanceId,taskDefinitionKey,task,params,false,"接口返回数据异常");
					executeJobFail(processInstanceId);
					taskServcie.setVariable(taskId,"statusResult", false);
				}
			}


		} catch (Exception e) {
			logger.info(e.getMessage());
			logger.info("------" + "查询自动创建机器调用混合云结果异常2");
			e.getStackTrace();
		}
		return 0;
	}

	//定时任务设置超时失败
	public static void executeJobFail(String processInstanceId) {
		ManagementService managementService= ApplicationContextUtil.getObject(ManagementService.class);
		Job job = managementService.createJobQuery().processInstanceId(processInstanceId).singleResult();
		logger.info("------job.id" + job.getId());
		logger.info("------设置过期时间前：job.dueDate" + job.getDuedate());
		logger.info("------手动设置过期时间" + new Date());
		JobUtil jobUtil= ApplicationContextUtil.getObject(JobUtil.class);
		jobUtil.modifyDueDate(job,new Date()); //设置当前时间过期
		logger.info("------设置过期时间后：job.dueDate2" + job.getDuedate());
	}
	//保存日志
	private static void actLogSave(String processInstanceId,String taskDefinitionKey,Task task,Map<String,Object> params,boolean isOverTime,String remark){
		String modelKey = task.getProcessDefinitionId().split(":")[0];
		String taskName = task.getName();

		//获取流程任务节点表单
		FormService formServcie= ApplicationContextUtil.getObject(FormService.class);
		FormEntity formEntity = formServcie.findByModelKeyAndNodeId(modelKey,taskDefinitionKey);
		String configuration=formEntity.getConfiguration();
		JSONArray confArray= JSON.parseArray(configuration);

		//拼凑act_log详情内容
		List<Map<String,Object>> detail = new ArrayList<Map<String,Object>>();
		Map<String,Object> status = new HashMap<String,Object>();
		status.put("status",taskName);
		detail.add(status);;
		try{
			for(Object obj:confArray){
				Map<String,Object> paramForm = JSON.parseObject(obj.toString(),Map.class);
				Object idField = paramForm.get("idField");
				if(ObjectUtils.isEmpty(idField)){
					continue;
				}
				Map<String,Object> param = new HashMap<String,Object>();
				param.put("id",idField.toString());
				param.put("name",paramForm.get("name"));
				if (StringUtils.equals(idField.toString(),"details")) {
					param.put("children",params.get("children"));
				} else {
					param.put("value",params.get(idField.toString()));
				}
				if (!isOverTime) {
					if (StringUtils.equals(idField.toString(),"remark")) {
						param.put("value",remark);
					}
				}
				detail.add(param);
			}
		} catch (Exception e) {
			logger.info(e.getMessage());
			logger.info("------" + "actLogSave异常");
			e.getStackTrace();
		}
		//提交任务日志
		ActLogEntity actLogEntity= new ActLogEntity();
		actLogEntity.setUserName("流程系统");
		actLogEntity.setProcessInstanceId(processInstanceId);
		actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
		actLogEntity.setDetail(JSON.toJSONString(detail));
		actLogEntity.setOperateTime(new Date());
		ActLogService actLogService =ApplicationContextUtil.getObject(ActLogService.class);
		actLogService.save(actLogEntity);

	}

}
