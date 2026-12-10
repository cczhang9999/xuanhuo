package com.yabo.process.listener.onlineCmdb.buy;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class SyncCMDBListener implements JavaDelegate {

	private Logger logger = LoggerFactory.getLogger(SyncCMDBListener.class);
	
	@Override
	public void execute(DelegateExecution execution){
			boolean statusResult = (boolean) execution.getVariable("statusResult");
			String nodeId = "node2";
			if (!statusResult){ //运维自动创建失败，走人工创建节点
				nodeId = "node11";
			}
			logger.info("-------nodeId:" + nodeId);
			String processInstanceId = execution.getProcessInstanceId();
			ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
	
			List<ActLogEntity> initActLogList = actLogService.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, nodeId);
			ActLogEntity initActLog = initActLogList.get(0);
			
			List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
		    logger.info("-------detailArr:" + detailArr);
			logger.info("-------statusResult:" + detailArr);
			//AtomicBoolean cmdb = new AtomicBoolean(false);
			@SuppressWarnings("unchecked")
			List<CompletableFuture<Map<String, Object>>> serverOnlineList = detailArr.parallelStream().map(obj->(Map<String, Object>)obj).filter(detail->StringUtils.equals((CharSequence) detail.get("id"), "details") && detail.containsKey("children"))
					.map(detailObj->(List<List<Map<String, Object>>>) detailObj.get("children"))
					.flatMap(List::stream)
					.map(child->CompletableFuture.supplyAsync(()->{
						Map<String, Object> tmp = new HashMap<String, Object>();
						child.forEach(node->{
							if(StringUtils.equals((CharSequence) node.get("id"), "domainName")) {
								tmp.put("domainName", node.get("value"));
							}
							if(StringUtils.equals((CharSequence) node.get("id"), "domainInnerIP")) {
								tmp.put("domainInnerIP", node.get("value"));
							}
							if(StringUtils.equals((CharSequence) node.get("id"), "domainOuterIP")) {
								tmp.put("domainOuterIP", node.get("value"));
							}
							if(StringUtils.equals((CharSequence) node.get("id"), "plateform")) {
								tmp.put("plateform", node.get("value"));
							}
						});
						
						return tmp;
					})).collect(Collectors.toList());


			logger.info("-------serverOnlineList:" + serverOnlineList);
			List<Map<String, Object>> serverOnlines = serverOnlineList.stream().map(CompletableFuture::join).filter(map->map.get("plateform").toString().contains("机房")||map.get("plateform").equals("其他")).collect(Collectors.toList());
			logger.info("-------serverOnlines:" + serverOnlines);
			int count = serverOnlines.size();
			logger.info("-------count:" + count);
			for(Map<String, Object> server:serverOnlines) {
				Map<String, Object> params = new HashMap<String, Object>();
				params.put("hostname", (String) server.get("domainName"));
				params.put("internal_ip", (String) server.get("domainInnerIP"));
				params.put("external_ip", (String) server.get("domainOuterIP"));
				params.put("port", "55888");
				String plateform = "其他".equals((String) server.get("plateform"))?(String) server.get("plateform"):"机房";
				params.put("idc", plateform);
				params.put("region", "");
				params.put("remark", "");
	//			params.put("admin_user", "1");
				params.put("main_maintainer", "");
				params.put("bak_maintainer", "");
				logger.info("-------params:" + params);
				try {
					String result = CMDBUtil.upServer(params);
					JSONObject obj = JSON.parseObject(result);
					logger.info("-------result:" + result);
					logger.info("-------obj:" + obj);
					if(obj.getIntValue("code")==0) {
						count--;
					}
				} catch (Exception e) {
					execution.setVariable("executeResult", false);
					logger.info(e.getMessage());
					logger.info("------" + "服务器上线线调用CMDB异常" + ":" +detailArr);
				}
			}
			
			if(count==0) {//全部同步成功,跳过CMDB同步节点
				logger.info("-------成功:" + count);
				execution.setVariable("executeResult", true);
			}else {
				logger.info("-------失败:" + count);
				execution.setVariable("executeResult", false);
			}
	   
	}

}
