package com.yabo.aspect;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.pengrad.telegrambot.TelegramBot;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessAllocationHistory;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.entity.TelegramTaskEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessAllocationHistoryService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.service.TelegramTaskService;
import com.yabo.system.entity.UserEntity;

import com.yabo.system.service.UserService;
import com.yabo.util.CMDBUtil;
import com.yabo.util.DateFormateUtil;
import com.yabo.util.TelegramBotUtil;
import com.yabo.vo.Result;

//import jline.internal.Log;

@Slf4j
@Aspect
@Component
public class ActLogAspect {
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private ActLogService actLogService;
	
	@Autowired
	private TelegramTaskService telegramTaskService;
	
	@Autowired
	private TaskService taskService;
	
    @Autowired
    private ProcessApplyService processApplyService;
	
	
	@Autowired
	private ProcessAllocationHistoryService processAllocationHistoryService;
	
	private static String aliyun="阿里云";
	private static String gcp="谷歌云";
	private static String azure="微软云";
	private static String tencent="腾讯云";
	private static String aws="亚马逊云";
	
	@AfterReturning(returning = "result", pointcut="execution(public * com.yabo.process.controller.TaskController.start*(..))")
	public void afterStartReturning(JoinPoint joinPoint, Object result) throws Throwable {
		Object[] obj = joinPoint.getArgs();
		ProcessApplyEntity processApplyEntity = (ProcessApplyEntity) obj[1];
		@SuppressWarnings("unchecked")
		Map<String, Object> ret = (Map<String, Object>)((Result)result).getObject();
		String processInstanceId = (String) ret.get("processInstanceId");
		String taskDefinitionKey = (String) ret.get("taskDefinitionKey");
		
		Optional<UserEntity> user = userService.findById(processApplyEntity.getUserId());
		ActLogEntity actLog = new ActLogEntity();
		actLog.setUserId(processApplyEntity.getUserId());
		actLog.setUserName(user.isPresent()?user.get().getName():"");
		actLog.setProcessInstanceId(processInstanceId);
		actLog.setTaskDefinitionKey(taskDefinitionKey);
		
		String detail = processApplyEntity.getDetail();
		List<Object> detailJson = JSONArray.parseArray(detail);
		
		if(detailJson.size()==1) 
			actLog.setDetail(JSONObject.toJSONString(detailJson.get(0)));
		actLog.setOperateTime(new Date());
		actLogService.save(actLog);
	}
	
	@AfterReturning(returning = "result", pointcut="execution(public * com.yabo.process.controller.TaskController.executeTask(..))" )
	public void afterTaskReturning(JoinPoint joinPoint, Result result) throws Throwable {
		Object[] obj = joinPoint.getArgs();
		String taskId = (String) obj[0];
		String userId = (String) obj[1];
		String params = (String) obj[2];
		
		if(result.getCode()==ResponseCodeEnum.EXECUTE_SUCCESS.getCode()) {
			@SuppressWarnings("unchecked")
			Map<String, Object> map = (Map<String, Object>)result.getObject();
			String processInstanceId = (String) map.get("processInstanceId");
			String taskDefinitionKey = (String) map.get("taskDefinitionKey");
			
			ActLogEntity actLog = new ActLogEntity();
			actLog.setUserId(userId);
			Optional<UserEntity> user = userService.findById(userId);
			actLog.setUserName(user.isPresent()?user.get().getName():"");
			actLog.setProcessInstanceId(processInstanceId);
			actLog.setTaskDefinitionKey(taskDefinitionKey);
			actLog.setDetail(params);
			actLog.setOperateTime(new Date());
			actLogService.save(actLog);
			
			//更新流程排版操作记录表
			List<ProcessAllocationHistory> processAllocationHistoryList=processAllocationHistoryService.findByProcessInstanceIdAndTaskDefinitionKeyOrderByAllocateTimeDesc(processInstanceId,taskDefinitionKey);
			
			if(processAllocationHistoryList!=null&&processAllocationHistoryList.size()>0) {
				ProcessAllocationHistory processAllocationHistory=processAllocationHistoryList.get(0);
				processAllocationHistory.setHandlerTime(DateFormateUtil.getLocalDateNow());
				processAllocationHistory.setHandlerId(userId);
				processAllocationHistory.setHandlerName(user.isPresent()?user.get().getName():"");
				processAllocationHistory.setDefinitionKeyStatus(ProcessStatusConstant.TELEGRAM_TASK_COMPLETE);//已经执行1
				processAllocationHistoryService.save(processAllocationHistory);
			}
			
			
			List<TelegramTaskEntity> telegramNotices = telegramTaskService.findByProcessInstanceIdAndTaskIdAndStatus(processInstanceId, taskId, ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
			
			List<Task> tasks = taskService.createTaskQuery().processInstanceId(processInstanceId).active().list();
			
			TelegramBot bot = null;
			//PC审批之后同步小飞机消息
			//审批成功，更改所有消息的记录
    		for(TelegramTaskEntity notice: telegramNotices) {
//    			bot = ObjectUtils.isEmpty(bot)?TelegramBotUtil.getBot(notice.getToken()):bot;
    			StringBuilder strBuilder = new StringBuilder(StringUtils.replace(notice.getContent(), "任务审批链接", ""));
	    		strBuilder.append("\n");
	    		strBuilder.append("审批成功！");
	    		strBuilder.append("\n");
	    		strBuilder.append("审批人：");
	    		strBuilder.append(user.isPresent()?user.get().getName():"");
	    		strBuilder.append("\n");
	    		strBuilder.append("-----------------------------------------------------------------");
	    		strBuilder.append("\n");
	    		strBuilder.append("审批流程进入下一节点：");
	    		strBuilder.append(tasks.size()>0?StringUtils.join(tasks.stream().map(Task::getName).collect(Collectors.toList()), ","):"");
	    		
				notice.setStatus(ProcessStatusConstant.TELEGRAM_TASK_COMPLETE);
				telegramTaskService.update(notice);
//				TelegramBotUtil.editMessage(bot, notice.getChatId(), notice.getMessageId(), strBuilder.toString());
    		}
    		
    		ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(processInstanceId);
    		if (taskDefinitionKey.equals("node2")&& (processApply.getType().equals("serverOnlineProcess2") || processApply.getType().equals("serverOnlineProcess3"))) { //混合云创建机器,从原有的serverOnlineProcess2复制了一个serverOnlineProcess3，完善了后续的流程
    			cloudCreateMachine(result, params, processInstanceId);
			}
    		
    		
		}
	}

	private void cloudCreateMachine(Result result, String params, String processInstanceId) {
		log.info("节点详细信息:"+params);
		List<Object> detailArr = JSONObject.parseArray(params);
		List<CompletableFuture<Map<String, Object>>> serverOnlineList = detailArr.parallelStream().map(obj1->(Map<String, Object>)obj1).filter(detail->StringUtils.equals((CharSequence) detail.get("id"), "details") && detail.containsKey("children"))
				.map(detailObj->(List<List<Map<String, Object>>>) detailObj.get("children"))
				.flatMap(List::stream)
				.map(child->CompletableFuture.supplyAsync(()->{
					Map<String, Object> tmp = new HashMap<String, Object>();
					child.forEach(node -> {
						if (StringUtils.equals((CharSequence) node.get("id"), "account_id")) { //账号id
							tmp.put("account_id", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "plateform")) { //平台
							tmp.put("plateform", node.get("value"));
						}
						
						if (StringUtils.equals((CharSequence) node.get("id"), "subscription_id")) { //订阅(前端无)
							tmp.put("subscription_id", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "region_id")) {//区域
							tmp.put("region_id", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "zone_id")) {//可用区域
							tmp.put("zone_id", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "name")) {//主机名
							tmp.put("name", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "vpc_id")) { //vpc网络
							tmp.put("vpc_id", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "instance_type")) { //实例类型
							tmp.put("instance_type", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "security_group")) {//安全组
							tmp.put("security_group", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "subnet_id")) {//子网
							tmp.put("subnet_id", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "image")) {//镜像
							tmp.put("image", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "public_ip")) {//公网ip
							tmp.put("public_ip", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "root_volume_size")) { //os磁盘大小(G)
							tmp.put("root_volume_size", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "root_volume_type")) {//os磁盘类型
							tmp.put("root_volume_type", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "root_volume_name")) {//os磁盘名称
							tmp.put("root_volume_name", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "ebs_volume_type")) {//磁盘类型
							tmp.put("ebs_volume_type", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "resource_group_name")) {//资源组
							tmp.put("resource_group_name", node.get("value"));
						}
						
						if (StringUtils.equals((CharSequence) node.get("id"), "backend_address_pool_id")) {//后端LB池
							tmp.put("backend_address_pool_id", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "num")) {//创建数量
							tmp.put("num", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "remark")) {//备注
							tmp.put("remark", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "start_index")) {//主机名后缀起始值
							tmp.put("start_index", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "period")) {//aliyun实例主机需要(购买时长)
							tmp.put("period", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "bandwidth")) {//aliyun实例主机需要
							tmp.put("bandwidth", node.get("value"));
						}
						if (StringUtils.equals((CharSequence) node.get("id"), "auto_renew")) {//aliyun实例主机需要(自动续费)
							tmp.put("auto_renew", node.get("value"));
						}
						

					});
					return tmp;
				})).collect(Collectors.toList());

		List<Map<String, Object>> serverOnlines = serverOnlineList.stream().map(CompletableFuture::join).collect(Collectors.toList());

		List dataList = new ArrayList<>();
		log.info("机器list长度:"+serverOnlines.size());
		for (Map<String, Object> server : serverOnlines) {
			Map<String, Object> paramsMap = new HashMap<String, Object>();
			//阿里云主机参数
			if (server.get("plateform").equals(aliyun)) {
				paramAliyun(server, paramsMap);
			}
			
			//谷歌云主机参数
			if (server.get("plateform").equals(gcp)) {
				paramGcp(server, paramsMap);
				
			}
			
			//微软云主机参数
			if (server.get("plateform").equals(azure)) {
				paramAzure(server, paramsMap);
			}
			
			//腾讯云主机参数
			if (server.get("plateform").equals(tencent)) {
				paramTencent(server, paramsMap);
				
			}
			
			//亚马逊云主机参数
			if (server.get("plateform").equals(aws)) {
				paramAws(server, paramsMap);
				
			}
			
			
			dataList.add(paramsMap);
		}
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("process_instance_id", processInstanceId);
		paramMap.put("data", dataList);
		log.info("------------->创建机器请求参数:"+JSON.toJSONString(paramMap));
		try {
			String context = CMDBUtil.buyFromCloud(paramMap);
			JSONObject contextJson = JSON.parseObject(context);
			log.info("------自动创建机器调用混合返回值:" + result);
			if (contextJson.getIntValue("code") != 200) {
				log.info("------" + "自动创建机器调用混合云异常" + ":" + detailArr);
			}
		} catch (Exception e) {
			log.info(e.getMessage());
			log.info("------" + "自动创建机器调用混合云异常" + ":" + detailArr);
		}
	}
	
	private void paramAws(Map<String, Object> server, Map<String, Object> params) {
		params.put("account_id",server.get("account_id"));
		params.put("region_id", (String) server.get("region_id"));
		params.put("zone_id", (String) server.get("zone_id"));
		params.put("name", (String) server.get("name"));
		params.put("instance_type", (String) server.get("instance_type"));
		params.put("image", server.get("image"));
		params.put("start_index", (String) server.get("start_index"));
		params.put("num", server.get("num"));
		params.put("root_volume_type", (String) server.get("root_volume_type"));
		params.put("root_volume_size",server.get("root_volume_size"));
		params.put("vpc_id", (String) server.get("vpc_id"));
		params.put("subnet_id", (String) server.get("subnet_id"));
		params.put("public_ip", ((String) server.get("public_ip")).equals("是"));
		params.put("security_group", (String) server.get("security_group"));
		List volumes = new ArrayList<>();
		Map<String, Object> volume = new HashMap<String, Object>();
		volume.put("volume_type", (String) server.get("root_volume_type"));
		volume.put("size", server.get("root_volume_size"));
		volume.put("name", (String) server.get("root_volume_name"));
		volumes.add(volume);
		params.put("volumes", volumes);
		params.put("backend_address_pool_id", (String) server.get("backend_address_pool_id"));
	}

	private void paramTencent(Map<String, Object> server, Map<String, Object> params) {
		params.put("account_id",server.get("account_id"));
		params.put("region_id", (String) server.get("region_id"));
		params.put("zone_id", (String) server.get("zone_id"));
		params.put("name", (String) server.get("name"));
		params.put("instance_type", (String) server.get("instance_type"));
		params.put("image", server.get("image"));
		params.put("start_index", (String) server.get("start_index"));
		params.put("num", server.get("num"));
		params.put("root_volume_type", (String) server.get("root_volume_type"));
		params.put("root_volume_size",server.get("root_volume_size"));
		params.put("vpc_id", (String) server.get("vpc_id"));
		params.put("subnet_id", (String) server.get("subnet_id"));
		params.put("public_ip", ((String) server.get("public_ip")).equals("是"));
		params.put("bandwidth", server.get("bandwidth"));
		params.put("security_group", (String) server.get("security_group"));
		List volumes = new ArrayList<>();
		Map<String, Object> volume = new HashMap<String, Object>();
		volume.put("volume_type", (String) server.get("root_volume_type"));
		volume.put("size", server.get("root_volume_size"));
		volume.put("name", (String) server.get("root_volume_name"));
		volumes.add(volume);
		params.put("volumes", volumes);
		params.put("backend_address_pool_id", (String) server.get("backend_address_pool_id"));
	}

	private void paramGcp(Map<String, Object> server, Map<String, Object> params) {
		params.put("account_id",server.get("account_id"));
		params.put("region_id", (String) server.get("region_id"));
		params.put("zone_id", (String) server.get("zone_id"));
		params.put("name", (String) server.get("name"));
		params.put("instance_type", (String) server.get("instance_type"));
		params.put("image", server.get("image"));
		params.put("num", server.get("num"));
		params.put("start_index", (String) server.get("start_index"));
		params.put("root_volume_type", (String) server.get("root_volume_type"));
		params.put("root_volume_size",server.get("root_volume_size"));
		params.put("vpc_id", (String) server.get("vpc_id"));
		params.put("subnet_id", (String) server.get("subnet_id"));
		params.put("public_ip", ((String) server.get("public_ip")).equals("是"));
		List volumes = new ArrayList<>();
		Map<String, Object> volume = new HashMap<String, Object>();
		volume.put("volume_type", (String) server.get("root_volume_type"));
		volume.put("size", server.get("root_volume_size"));
		volume.put("name", (String) server.get("root_volume_name"));
		volumes.add(volume);
		params.put("volumes", volumes);
		params.put("backend_address_pool_id", (String) server.get("backend_address_pool_id"));
	}

	private void paramAzure(Map<String, Object> server, Map<String, Object> params) {
		params.put("account_id",server.get("account_id"));
		params.put("subscription_id", (String) server.get("subscription_id"));
		params.put("region_id", (String) server.get("region_id"));
		params.put("name", (String) server.get("name"));
		params.put("vpc_id", (String) server.get("vpc_id"));
		params.put("subnet_id", (String) server.get("subnet_id"));
		params.put("instance_type", (String) server.get("instance_type"));
		params.put("security_group", (String) server.get("security_group"));
		params.put("public_ip", ((String) server.get("public_ip")).equals("是"));
		params.put("image", server.get("image"));
		params.put("root_volume_type", (String) server.get("root_volume_type"));
		params.put("root_volume_size",server.get("root_volume_size"));
		params.put("resource_group_name", (String) server.get("resource_group_name"));
		params.put("num", server.get("num"));
		params.put("start_index", (String) server.get("start_index"));
		params.put("backend_address_pool_id", (String) server.get("backend_address_pool_id"));
		List volumes = new ArrayList<>();
		Map<String, Object> volume = new HashMap<String, Object>();
		volume.put("volume_type", (String) server.get("root_volume_type"));
		volume.put("size", server.get("root_volume_size"));
		volume.put("ebs_device_name", "ebs_device_name(系统默认)");
		volumes.add(volume);
		params.put("volumes", volumes);
	}

	private void paramAliyun(Map<String, Object> server, Map<String, Object> params) {
		params.put("account_id",server.get("account_id"));
		params.put("region_id", (String) server.get("region_id"));
		params.put("image", server.get("image"));
		params.put("name", (String) server.get("name"));
		params.put("instance_type", (String) server.get("instance_type"));
		params.put("root_volume_type", (String) server.get("root_volume_type"));
		params.put("root_volume_size",server.get("root_volume_size"));
		
		List volumes = new ArrayList<>();
		Map<String, Object> volume = new HashMap<String, Object>();
		volume.put("volume_type", (String) server.get("root_volume_type"));
		volume.put("size", server.get("root_volume_size"));
		
		volume.put("name", (String) server.get("root_volume_name"));
		volumes.add(volume);
		params.put("volumes", volumes);
		
		params.put("start_index", (String) server.get("start_index"));
		params.put("num", server.get("num"));
		params.put("period", server.get("period"));
		params.put("vpc_id", (String) server.get("vpc_id"));
		params.put("subnet_id", (String) server.get("subnet_id"));
		params.put("public_ip", ((String) server.get("public_ip")).equals("是"));
		params.put("bandwidth", server.get("bandwidth"));
		params.put("security_group", (String) server.get("security_group"));
		params.put("backend_address_pool_id", (String) server.get("backend_address_pool_id"));
		params.put("auto_renew", server.get("auto_renew"));
	}
}
