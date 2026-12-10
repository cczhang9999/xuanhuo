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
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;


/**
 * 自动配置CDN
 */
public class CertificateAutoBuyListener implements TaskListener {

	private Logger logger = LoggerFactory.getLogger(getClass());
	private Map<String,String> hostMap = new HashMap<>();
	private Map<String,String> cnameMap = new HashMap<>();


	@Override
	public void notify(DelegateTask delegateTask) {
		logger.info("======================自动购买证书开始======================");
		String processInstanceId = delegateTask.getProcessInstanceId();
		String taskDefinitionKey = delegateTask.getTaskDefinitionKey();

		String taskId = delegateTask.getId();
		String userName = "流程系统";
		String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
		String taskName = delegateTask.getName();
		List<String> resultList = new ArrayList<>();
		TaskEntity task = (TaskEntity)delegateTask;

		Map<String,Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
		logger.info("-------全局变量mapParam:"+mapParam);

		String certAccount = ""; //证书账号
		String certPid = ""; //证书产品
		String certPeriod = "";//证书时期
		String certGroupId = ""; //证书分组
		String certSelect = ""; //证书是否收费

		Object domainList = mapParam.get("domainList");
		logger.info("-----domainList:"+domainList);

		JSONArray resultArray = JSON.parseArray(domainList.toString());

		for(Object result:resultArray){
			JSONArray objArray = JSON.parseArray(result.toString());
			for(Object obj:objArray){
				Map<String,Object> paramForm = JSON.parseObject(obj.toString(),Map.class);
				//证书账号
				if(StringUtils.equals("certAccount",paramForm.get("id").toString())){
					certAccount= paramForm.get("vid").toString();
				}
				//证书产品
				if(StringUtils.equals("certPid",paramForm.get("id").toString())){
					certPid= paramForm.get("vid").toString();
				}
				//证书时期
				if(StringUtils.equals("certPeriod",paramForm.get("id").toString())){
					certPeriod= paramForm.get("vid").toString();
				}
				//证书分组
				if(StringUtils.equals("certGroupId",paramForm.get("id").toString())){
					certGroupId= paramForm.get("vid").toString();
				}
				//证书是否收费 -- 0免费 1收费
				if(StringUtils.equals("certSelect",paramForm.get("id").toString())){
					certSelect= paramForm.get("value").toString();
				}

			}
		}



		boolean buyCertificateResult = false;
		String remark = "";
		String buyOrderNo = "";//写死，方便测试
		List<String> listDomain = new ArrayList<String>();

		//调用接口购买证书
		try{
			//获取域名购买内容
			ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
			List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "sid-F2CE48C5-28AD-4864-B811-28C5976F03E4");
			ActLogEntity initActLog = initActLogList.get(0);

			List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
			logger.info("---------------证书购买 detailArr:{}",detailArr);
			for(Object detail:detailArr){
				Map<String,Object> paramForm = JSON.parseObject(detail.toString(),Map.class);
				if(StringUtils.equals("hostDomainList" , (String) paramForm.get("id"))){
					listDomain= Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
				}
			}
			logger.info("---------------------listDomain:{}",listDomain);

			//收费证书传入参数
			Map<String,Object> paramMap = new HashMap<>();
			if (StringUtils.equals("1",certSelect)){
				paramMap.put("vendor_id",certAccount);
				paramMap.put("pid",certPid);
				paramMap.put("period",certPeriod);
				paramMap.put("group_id",certGroupId);
				paramMap.put("retry",1);
				paramMap.put("interval",10);
			}
			//免费证书传入参数
			if (StringUtils.equals("0",certSelect)){
				paramMap.put("group_id",certGroupId);
				paramMap.put("retry",1);
				paramMap.put("interval",10);
			}

			for(String domain:listDomain){
				List<String> tmpList = new ArrayList<>();
				tmpList.add(domain);
				paramMap.put("domains",tmpList);
				logger.info("----------------------证书购买参数：{}",paramMap);
//				String result ="{\"code\":0,\"msg\":\"\\u521b\\u5efa\\u6210\\u529f\",\"data\":{\"id\":49}}";
				logger.info("---------------证书类型是否收费："+certSelect);
				//判断正式是否收费    -----    1 收费  0 免费
				String result = "";
				if(StringUtils.equals("1",certSelect)){
					result = CMDBUtil.executeApiRequest("cert", "/v1/to_order/", "POST", paramMap);
				}
				if (StringUtils.equals("0",certSelect)){
					result = CMDBUtil.executeApiRequest("cert", "/v1/encrypt_order/", "POST", paramMap);
				}

				logger.info("---------------------result:{}",result);
				JSONObject jsonObject = JSON.parseObject(result);

				logger.info("---------------------jsonObject:{}",jsonObject);
				if (jsonObject.getIntValue("code") == 0) {
					JSONObject resultObject = JSON.parseObject(jsonObject.getString("data"));
					if(StringUtils.isNotEmpty(resultObject.getString("id"))) {
						buyCertificateResult = true;
						if(StringUtils.isEmpty(buyOrderNo)){
							buyOrderNo = resultObject.getString("id");
						}else{
							buyOrderNo += "," +  resultObject.getString("id");
						}

					}
					if(StringUtils.isEmpty(remark)){
						remark = jsonObject.getString("msg");
					}else{
						remark += " | " + jsonObject.getString("msg");
 					}

					logger.info("------行服务器自动部署查询结果任务，resultObject：" + resultObject);

				} else {
					buyCertificateResult = false;
					if(StringUtils.isEmpty(remark)){
						remark = jsonObject.getString("msg");
					}else{
						remark += " | " + jsonObject.getString("msg");
					}
				}
			}

		}catch (Exception e){
			e.printStackTrace();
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
			if (("buyCertificateResult").equals(String.valueOf(idField))) {
				param.put("value", buyCertificateResult);
			}else if (("remark").equals(String.valueOf(idField))) {
				param.put("value", remark);
			}else if (("buyOrderNo").equals(String.valueOf(idField))) {
				param.put("value", buyOrderNo);
			}else{
				param.put("value", null);
			}
			param.put("id",idField.toString());
			param.put("name",paramForm.get("name"));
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
		params.put("remark", remark);
		params.put("buyCertificateResult", buyCertificateResult);
		taskServcie.complete(taskId, params);
		logger.info("======================自动购买证书结束======================");
	}




}