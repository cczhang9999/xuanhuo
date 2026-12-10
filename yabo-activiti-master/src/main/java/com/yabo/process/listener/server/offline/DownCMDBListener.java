package com.yabo.process.listener.server.offline;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ServerOfflineEntity;
import com.yabo.process.service.ServerOfflineService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;

public class DownCMDBListener implements JavaDelegate {

	private Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Override
	public void execute(DelegateExecution execution) {
			String processInstanceId = execution.getProcessInstanceId();
			this.setOfflineSavenFlag(processInstanceId);
			ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
			ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(processInstanceId);
			
			String details = processApply==null?null:processApply.getDetail();
			JSONArray jsonArr = details==null?null:JSONObject.parseArray(details);
			
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) jsonArr.get(0);
			
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> serverOfflineList = detailListMap.parallelStream()
					.filter(detailObject->StringUtils.equals((CharSequence) detailObject.get("id"), "details") && detailObject.containsKey("children"))
					.map(detailMap->(List<List<Map<String, Object>>>)detailMap.get("children"))
					.flatMap(List::stream)
					.map(child->CompletableFuture.supplyAsync(()->{
						Map<String, Object> tmp = new HashMap<String, Object>();
						for(Map<String, Object> detailObj:child){
							if(StringUtils.equals((CharSequence) detailObj.get("id"), "domainName")) {
								tmp.put("domainName", detailObj.get("value"));
							}
							if(StringUtils.equals((CharSequence) detailObj.get("id"), "innerIP")) {
								tmp.put("innerIP", detailObj.get("value"));
							}
							if(StringUtils.equals((CharSequence) detailObj.get("id"), "outerIP")) {
								tmp.put("outerIP", detailObj.get("value"));
							}
						}
						return tmp;
					})).map(CompletableFuture::join).collect(Collectors.toList());
			
			int count = serverOfflineList.size();
			
			for(Map<String, Object> server:serverOfflineList) {
				try {
					String content = CMDBUtil.searchServerByInfo((String) server.get("domainName"),null, (String) server.get("outerIP"));
					if(StringUtils.isNoneBlank(content)) {
						JSONObject obj = JSON.parseObject(content);
						if(obj.getIntValue("code")==0) {
							@SuppressWarnings("unchecked")
							List<Map<String, Object>> serverList = obj.getObject("data", ArrayList.class);
							List<String> id_list = serverList.parallelStream().map(se->se.get("id").toString()).collect(Collectors.toList());
							try {
								if(id_list.size()>0) {
									String result = CMDBUtil.deleteServerById(id_list);
									JSONObject ret = JSON.parseObject(result);
									if(ret.getIntValue("code")==0) {
										count--;
									}
								}else {
									count--;
								}
							} catch (Exception e) {
								execution.setVariable("executeResult", false);
								logger.info("------" + "服务器下线调用CMDB异常" + ":" +processApply);
								logger.info(e.getMessage());
							}
							
						}
					}
				} catch (Exception e) {
					logger.info(e.getMessage());
				}
			}
			
			if(count==0) {//全部同步成功,跳过CMDB同步节点
				execution.setVariable("executeResult", true);
			}else {
				execution.setVariable("executeResult", false);
			}
	
	}

	/**
	 * 更新服务器下线七天的标识
	 * @param processInstanceId
	 */
	public void setOfflineSavenFlag(String processInstanceId){
		ServerOfflineService serverOfflineService = ApplicationContextUtil.getObject(ServerOfflineService.class);
		List<ServerOfflineEntity> serverOfflines = serverOfflineService.findByProcessInstanceId(processInstanceId);
		serverOfflines.forEach(serverOffline->{
			serverOffline.setSevenFlag(ProcessStatusConstant.SAVEN_FLAG_Y);
			serverOfflineService.update(serverOffline);
		});
	}

}
