package com.yabo.util;

import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.CommonConstants;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ProcessAllocationHistory;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ProcessAllocationHistoryService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.UserEntity;
import com.yabo.vo.AutobotUserVo;
import com.yabo.vo.Result;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;

import java.util.Comparator;
import java.util.HashMap;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * activiti 流程工具类
 * 
 * @author piking
 */
@Slf4j
public class ProcessUtil {
	/**
	 * 获取所有节点中的参数
	 * 
	 * @param processInstanceId 流程实例id
	 * @return
	 */
	public static Map<String, Object> getProcessParams(String processInstanceId) {
		ProcessEngine processEngine = ApplicationContextUtil.getObject(ProcessEngine.class);
		List<HistoricVariableInstance> listparam = processEngine.getHistoryService()
				.createHistoricVariableInstanceQuery().processInstanceId(processInstanceId).list();

		Map<String, Object> mapParam = new HashMap<String, Object>();
		listparam.forEach(param -> {
			mapParam.put(param.getVariableName(), param.getValue());
		});
		return mapParam;
	}

	/**
	 * 判断流程是否已经被审批
	 *

	 * @return
	 */

	public static boolean withdrawFlag(ProcessApplyEntity processApplyEntity) {
		try {
			if (ProcessStatusConstant.APPLY_BEING.equals(processApplyEntity.getProcessStatus())) {
				return false;
			}
			HistoryService historyService = ApplicationContextUtil.getObject(HistoryService.class);
			List<HistoricTaskInstance> list = historyService.createHistoricTaskInstanceQuery()
					.processInstanceId(processApplyEntity.getProcessInstanceId()).orderByHistoricTaskInstanceEndTime()
					.desc().list();
			if (list != null && list.size() == 1) {
				return true;
			}

		} catch (Exception e) {
			return false;
		}

		return false;
	}

	/**
	 * 获取最新审批节点
	 * 
	 * @param processInstanceId
	 * @return
	 */
	public static HistoricTaskInstance findPreviousTask(String processInstanceId) {
		HistoryService historyService = ApplicationContextUtil.getObject(HistoryService.class);
		return historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId)
				.orderByHistoricTaskInstanceEndTime().desc().list().get(0);
	}

	/**
	 * 流程更新状态
	 * 
	 * @param processInstanceId
	 * @param processStatus
	 * @return
	 */
	public static Result processLock(String processInstanceId, String processStatus) {
		try {
			synchronized (processInstanceId) {
				ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
				ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
				if (ProcessStatusConstant.APPLY.equals(processStatus)) {
					if (processApplyEntity.getProcessStatus().equals(ProcessStatusConstant.EDIT_BEING)) {
						return ResultUtil.success(ResponseCodeEnum.TASK_EDIT_ALREADY);
					}
					processApplyEntity.setProcessStatus(ProcessStatusConstant.APPLY_BEING);
					processApplyService.save(processApplyEntity);
					ResultUtil.success(ResponseCodeEnum.SUCCESS);
				} else if (ProcessStatusConstant.EDIT.equals(processStatus)) {
					if (processApplyEntity.getProcessStatus().equals(ProcessStatusConstant.APPLY_BEING)) {
						return ResultUtil.success(ResponseCodeEnum.TASK_APPOVAL_ALREADY);
					}
					processApplyEntity.setProcessStatus(ProcessStatusConstant.EDIT_BEING);
					processApplyService.save(processApplyEntity);
					ResultUtil.success(ResponseCodeEnum.SUCCESS);
				}

			}
			return ResultUtil.success(ResponseCodeEnum.SUCCESS);

		} catch (Exception e) {
			return ResultUtil.success(ResponseCodeEnum.TASK_ALREADY_LOCKED);
		}

	}

	/**
	 * 根据在值班流程审批人列表获取分配审批人id
	 * 
	 *  审批人id列表 ,type 运维工单或者dba工单
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public static ProcessAllocationHistory getAllocateApprover(Set<UserEntity> ywList,String type) {
		ProcessAllocationHistoryService processAllocationHistoryService = ApplicationContextUtil
				.getObject(ProcessAllocationHistoryService.class);
		// 查看私发信息人列表是否在值班
		String userNames=""; //请求cmdb入参
		List<String> respNames = new ArrayList<String>(); //接收cmdb后解析
		for (Iterator iterator = ywList.iterator(); iterator.hasNext();) {
			UserEntity user = (UserEntity) iterator.next();
			userNames = userNames.concat(user.getName()).concat(",");

		}
		String code =CommonConstants.PUBLISH_SDYW;
		try {
			String response = CMDBUtil.getApiValue(code, "/autobot/checkUsers?users=" + userNames);
			log.info("返回信息:" + response);
			JSONObject jb = JSONObject.parseObject(response);
			List<AutobotUserVo> voList = new ArrayList<AutobotUserVo>();
			if (jb.get("code").equals("200") && !ObjectUtils.isEmpty(jb.get("data"))) {
				String data = JSON.toJSONString(jb.get("data"));
				voList = JSON.parseArray(data, AutobotUserVo.class);
				for (Iterator iterator = voList.iterator(); iterator.hasNext(); ) {
					AutobotUserVo autobotUserVo = (AutobotUserVo) iterator.next();
					respNames.add(autobotUserVo.getUsr());
				}
			}
			log.info("--------------respNames.size():" + respNames.size());
			log.info("-------------------------type:" + type);
		} catch (Exception e) {
			log.error("-------------------------e:{}" + e);
		}
		// 调用排班系统
		ProcessAllocationHistory entity = new ProcessAllocationHistory();
		String mangoDutyNo =null;
		String mangoDutyName =null;
		if (type.equals(ProcessStatusConstant.YAN_FA_GONG_DAN_SHEN_PI)) {
			mangoDutyNo = ConfigurationPrestrain.configurations.get("mango.duty.no.ywzb")==null?"":ConfigurationPrestrain.configurations.get("mango.duty.no.ywzb");
			mangoDutyName ="运维值班号";
//		}else if (type.equals(ProcessStatusConstant.DBA_ZHU_GONG_DAN_SHEN_PI)){
////			mangoDutyNo = ConfigurationPrestrain.configurations.get("mango.duty.no.dbazb")==null?"":ConfigurationPrestrain.configurations.get("mango.duty.no.dbazb");
////			mangoDutyName ="DBA值班号";
//			mangoDutyNo = ""; 
//			mangoDutyName ="";
		}else {
			mangoDutyNo = ""; 
			mangoDutyName ="";
		}
		if (respNames.size() < 1) {
			// 发给值班号
			entity.setUserId(mangoDutyNo);
			entity.setUserName(mangoDutyName);
			entity.setIsDutyNo(CommonConstants.STATUS_YES);
		} else {
			// 查询在班人员最近一次分配时间
			String sendName;
			List<ProcessAllocationHistory> historyList = processAllocationHistoryService.findUserByUserArr(respNames);
			if (ObjectUtils.isEmpty(historyList)) { //都没任何分配记录
				entity.setUserName(respNames.get(0));
				entity.setUserId(getSendUserId(ywList,respNames.get(0)));
				entity.setIsDutyNo(CommonConstants.STATUS_NO);
			}else {
				sendName = getSendUserName(respNames, historyList); //找到没有分配记录的
				if (StringUtils.isEmpty(sendName)) {//假如都有分配记录
					sendName = getSendUserName(historyList);//找上次分配时间离当前时间最远的分配
				}
				entity.setUserId(getSendUserId(ywList,sendName));
				entity.setUserName(sendName);
				entity.setIsDutyNo(CommonConstants.STATUS_NO);
			}
			
			
		}
		log.info("-----------sendName:"+entity.getUserName());
		return entity;
	}

	private static String getSendUserName(List<String> userNames, List<ProcessAllocationHistory> userHistorys) {
		List<String> historys = new ArrayList<>();
		for (ProcessAllocationHistory h : userHistorys) {
			historys.add(h.getUserName());
		}
		for (String name : userNames) {
			if (!historys.contains(name)) {
				return name;
			}
		}
		return null;
	}

	public static String getSendUserName(List<ProcessAllocationHistory> userHistorys) {
		userHistorys.sort(Comparator.comparing(ProcessAllocationHistory::getAllocateTime));
		return userHistorys.get(0).getUserName();
	}
	
	public static String getSendUserId(Set<UserEntity> ywList,String name) {
		for (Iterator iterator = ywList.iterator(); iterator.hasNext();) {
			UserEntity userEntity = (UserEntity) iterator.next();
			if (userEntity.getName().equals(name)) {
				return userEntity.getId();
			}
			
		}
		return null;
	}
	/**
	 * 终止流程，修改排班消息推送状态
	 * @param user
	 * @param processInstanceId
	 */
	public static void deleteProcessAllocationHistory(UserEntity user,String processInstanceId) {
		ProcessAllocationHistoryService processAllocationHistoryService = ApplicationContextUtil
				.getObject(ProcessAllocationHistoryService.class);
		//更新流程排版操作记录表
		List<ProcessAllocationHistory> processAllocationHistoryList=processAllocationHistoryService.findByProcessInstanceIdOrderByAllocateTimeDesc(processInstanceId);
		if(processAllocationHistoryList!=null&&processAllocationHistoryList.size()>0) {
			ProcessAllocationHistory processAllocationHistory=processAllocationHistoryList.get(0);
			processAllocationHistory.setHandlerTime(DateFormateUtil.getLocalDateNow());
			processAllocationHistory.setHandlerId(user.getId());
			processAllocationHistory.setHandlerName(user.getName());
			processAllocationHistory.setDefinitionKeyStatus(ProcessStatusConstant.FINISH_PROCESS_FORCE);//终止流程2
			processAllocationHistoryService.save(processAllocationHistory);
		}
	}
	
}
