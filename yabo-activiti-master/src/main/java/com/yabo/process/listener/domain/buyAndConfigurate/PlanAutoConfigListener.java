package com.yabo.process.listener.domain.buyAndConfigurate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.FailedDomainCallbackUtil;
import com.yabo.util.ProcessUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;



/**
 * 自动配置预案
 */
public class PlanAutoConfigListener implements TaskListener {

	private Logger logger = LoggerFactory.getLogger(getClass());
	private boolean isOk = true;
	private boolean isDnsOk = true;
	boolean planResult = false;
	String remark = "";

	@Override
	public void notify(DelegateTask delegateTask) {
		logger.info("======================自动配置预案开始======================");


		String processInstanceId = delegateTask.getProcessInstanceId();
		String taskDefinitionKey = delegateTask.getTaskDefinitionKey();

		String taskId = delegateTask.getId();
		String userName = "流程系统";
		String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
		String taskName = delegateTask.getName();


		//获取域名购买内容：CDN节点
		ActLogService actLogService3 = ApplicationContextUtil.getObject(ActLogService.class);
		List<ActLogEntity> initActLogList3 = actLogService3.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node4");
		ActLogEntity initActLog3 = initActLogList3.get(0);

		List<Object> detailArr3 = JSONObject.parseArray(initActLog3.getDetail());
		logger.info("------- 预案 detailArr:" + detailArr3);


		JSONArray planDataList = new JSONArray();


		String domain = "";
		List<String> prepareTextList = new ArrayList<String>();
		List<String> domainList = new ArrayList<>();
		List<Map<String,Object>> cnameList = new ArrayList<>();


		for(Object detail:detailArr3){
			Map<String,Object> paramForm = JSON.parseObject(detail.toString(),Map.class);
			if(StringUtils.equals("planDomainList" , (String) paramForm.get("id"))){
				domain = paramForm.get("value").toString();
				domainList = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
			}
			if(StringUtils.equals("planTextList" , (String) paramForm.get("id"))){
				prepareTextList =  Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
			}
			//预案数据
			if(StringUtils.equals("planDataList" , (String) paramForm.get("id"))){
				planDataList = JSON.parseArray(paramForm.get("value").toString());
			}
		}

		logger.info("------------------domain" + domain);
		ArrayList<String> failDomainList = new ArrayList<>();
		if(StringUtils.isNotEmpty(domain)) {
			boolean  needPlan = false;
			for(Object planData:planDataList){
				Map<String,Object> paramForm = JSON.parseObject(planData.toString(),Map.class);
				//云盾需要拆分cname
				if(StringUtils.equals("云盾",paramForm.get("cdn_name").toString())){
					Map<String,Object> cnameData = new HashMap<>();
					cnameData.put("domain_name",paramForm.get("domain").toString().substring(paramForm.get("domain").toString().indexOf(".")+1));
					cnameData.put("record",paramForm.get("host"));
					cnameData.put("vendor_list",paramForm.get("vendor_list"));
					logger.info("--------cnameData:{}",cnameData);
					cnameList.add(cnameData);
				}else {//走预案流程
					needPlan = true;
				}
			}
			if(cnameList.size()>0){
				cname(cnameList, domainList,failDomainList);
			}

			logger.info("----------------needPlan:{}",needPlan);
			if(needPlan){
				plan( domain, prepareTextList,failDomainList);
			}

		} else{
			 remark = "没有成功购买的域名，无需预案";
			 isDnsOk = false;
			 isOk = false;
		}

		logger.info("-----isok:{},isdnsOk:{}",isOk,isDnsOk);

		if(isOk && isDnsOk){
			planResult = true;
		} else{
			planResult = false;
		}

		//获取流程任务节点表单
		FormService formServcie = ApplicationContextUtil.getObject(FormService.class);
		FormEntity formEntity = formServcie.findByModelKeyAndNodeId(modelKey, taskDefinitionKey);
		String configuration = formEntity.getConfiguration();
		JSONArray jsonArray = JSON.parseArray(configuration);

		//拼凑act_log详情内容
		List<Map<String, Object>> detail = new ArrayList<Map<String, Object>>();
		Map<String, Object> status = new HashMap<String, Object>();
		status.put("status", taskName);
		detail.add(status);

		for (Object obj : jsonArray) {
			Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
			Object idField = paramForm.get("idField");
			if (ObjectUtils.isEmpty(idField)) {
				return;
			}
			Map<String, Object> param = new HashMap<String, Object>();
			param.put("id", idField.toString());
			param.put("name", paramForm.get("name"));
			if (("planResult").equals(String.valueOf(idField))) {
				param.put("value", planResult);
			} else if (("remark").equals(String.valueOf(idField))) {
				param.put("value", remark);
			}else {
				param.put("value", null);
			}
			detail.add(param);
		}

		//提交任务日志
		ActLogEntity actLogEntity = new ActLogEntity();
		actLogEntity.setUserName(userName);
		actLogEntity.setProcessInstanceId(processInstanceId);
		actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
		actLogEntity.setDetail(JSON.toJSONString(detail));
		actLogEntity.setOperateTime(new Date());
		ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
		actLogService.save(actLogEntity);

		//提交任务节点
		TaskService taskServcie = ApplicationContextUtil.getObject(TaskService.class);
		taskServcie.claim(taskId, userName);
		Map<String, Object> params = new HashMap<String, Object>();
//		params.put("buyOrderNo", buyOrderNo);
		params.put("remark", remark);
		//就算预案不成功，如果有 主配置存在也算成功
		params.put("planResult", true);
		logger.info("-----------------预案cdn配置结果为："+planResult);
		taskServcie.complete(taskId, params);
		logger.info("======================自动配置预案结束======================");
	}

	private void plan(String domain,List<String> prepareTextList,List<String> failDomainList){

		Map<String, Object> parmMap = new HashedMap<>();
		parmMap.put("search",domain);
		String url = "/v2/domains/";
		String result = "";
		List<String> domainIdList = new ArrayList<String>();
		try {
			result = CMDBUtil.executeApiRequest("domain2", url, "GET", parmMap);
			JSONObject jsonObject = JSON.parseObject(result);
			JSONArray resultArray2 = JSON.parseArray(jsonObject.getString("data"));
			String[] domainId = new String[resultArray2.size()];
			for(int i = 0 ; i<resultArray2.size();i ++){
				Map<String,Object> paramForm = JSON.parseObject(resultArray2.get(i).toString(),Map.class);
				domainIdList.add(paramForm.get("id").toString());
				domainId[i] = paramForm.get("id").toString();
			}
			logger.info("------------------plan domainIdList" + domainIdList);
		} catch (Exception e) {
			logger.info("------" + "查询自动创建机器调用混合云结果异常3");
		}
		String questMethod = "POST";
		url = "/v2/cdn_prepares_batch/";
		Map<String, Object> paramMap2 = new HashedMap<>();
		paramMap2.put("lines",prepareTextList);
		paramMap2.put("cover","1");
		paramMap2.put("domain_id_list",domainIdList);
		logger.info("------预案参数 paramMap:" + paramMap2);
		try {
			result = CMDBUtil.executeApiRequest("domain2", url, questMethod, paramMap2);
//				result = "{\"failed\":[],\"succsess\":[{\"line\":\"td76p80x.com kbsjd.td76p80x.com kbsj 227f8f5afc9g.td76p80x.com.greycdn.net\",\"message\":\"添加成功\"}]}";
		} catch (Exception e) {
			isDnsOk = false;
			logger.info("------" + "查询自动创建机器调用混合云结果异常3");
		}
		logger.info("======================plan result======================" + result);
		JSONObject jsonObject = JSON.parseObject(result);
		if (jsonObject.getIntValue("code") == 0) {
			JSONObject resultObject = JSON.parseObject(jsonObject.getString("data"));
			JSONArray objArray = JSON.parseArray(resultObject.getString("succsess"));
			for(Object obj:objArray){
				Map<String,Object> paramForm = JSON.parseObject(obj.toString(),Map.class);
				if(StringUtils.equals("添加成功",paramForm.get("message").toString())){
					planResult = true;
				}
				remark += "| " +  paramForm.get("message");
			}
			if(objArray.size() ==0){
				JSONArray objArray2 = JSON.parseArray(resultObject.getString("failed"));
				for(Object obj:objArray2){
					Map<String,Object> paramForm = JSON.parseObject(obj.toString(),Map.class);
					remark += "| " + paramForm.get("message");
				}
				isDnsOk = false;
				failDomainList.addAll(domainIdList);
			}
			logger.info("------行服务器自动部署查询结果任务，resultObject：" + resultObject);
		} else {
			isDnsOk = false;
			failDomainList.addAll(domainIdList);
			remark += "| "+ jsonObject.getString("msg");
		}
	}

	//拆分cname
	private void cname(List<Map<String,Object>> cnameList,List<String> domainList ,ArrayList<String> failDomainList){

		String cnameUrl = "/v2/hy_waf/batch_cname/";
		Map<String,Object> cnameMap = new HashMap<>();
		cnameMap.put("batch_cname_data",cnameList);
		logger.info("------------------cname拆分参数:{}",cnameMap);
		String result = CMDBUtil.executeApiRequest("domain2", cnameUrl,"POST", cnameMap);
		logger.info("------------------cname拆分参数 result:{}",result);
		JSONObject resultObject = JSON.parseObject(result);
		String cnameId = "";
		if(resultObject.getIntValue("code") == 0){
			cnameId = resultObject.getString("data");
			try{
				boolean searchFlag = true;
				int searchTime = 1;
				//查询拆分情况
				while(searchFlag){
					if(searchTime>10){
						logger.info("-------------超过最大查询次数，结束查询：{}",searchTime);
						searchFlag = false;
					}
					Thread.sleep(5000);
					String searchResult = CMDBUtil.getApiValue("domain2","/v2/hy_waf/batch_cname/?task_id=" + cnameId);
					logger.info("---------searchResult:{}",searchResult);
					searchTime++;
					JSONObject searchObject = JSON.parseObject(searchResult);
					JSONObject dataObject = JSON.parseObject(searchObject.getString("data"));
					if(searchObject.getIntValue("code") == 0){
						if(dataObject.getIntValue("status") == 0){//未完成，继续查询
							continue;
						}
						if(dataObject.getIntValue("status") == 1){//已完成
							JSONObject successObject = JSON.parseObject(dataObject.getString("success"));
							for(String domainStr:domainList){
								String domain = domainStr.substring(domainStr.indexOf(".")+1);
								logger.info("------------------plan domain:{}",domain);
								JSONObject domainObject = JSON.parseObject(successObject.getString(domain));
								logger.info("------domainObject:{},domain:{}",domainObject,domainStr);
								if(domainObject == null){
									remark = "拆分cname失败,返回数据为空";
									logger.info("-------------------拆分cname失败,返回数据为空");
									planResult = false;
									isOk = false;
									failDomainList.add(domain);
									if(StringUtils.isEmpty(remark)){
										remark = "拆分cname失败,返回数据为空";
									}else{
										remark += "拆分cname失败,返回数据为空";
									}
								}else {
									JSONArray successArray = JSON.parseArray(domainObject.getString("success"));
									JSONArray failArray = JSON.parseArray(domainObject.getString("fail"));
									if(failArray.size() == 0 && successArray.size() >0){//没有失败的
										planResult = true;
										remark = "拆分cname成功";
										if(StringUtils.isEmpty(remark)){
											remark = "拆分cname成功";
										}else{
											remark += "拆分cname成功";
										}
									}else{
										planResult = false;
										isOk = false;
										failDomainList.add(domain);
										//remark = "拆分cname失败 ";
										if(StringUtils.isEmpty(remark)){
											remark = "拆分cname失败";
										}else{
											remark += "拆分cname失败";
										}
									}
								}
							}
							break;
						}
					}else {
						planResult = false;
						isOk = false;
					}
				}
			}catch (Exception e){
				planResult = false;
				isOk = false;
//				remark = e.getMessage();
				if(StringUtils.isEmpty(remark)){
					remark = e.getMessage();
				}else{
					remark += e.getMessage();
				}
			}
		}
	}

}