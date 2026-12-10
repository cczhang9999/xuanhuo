package com.yabo.process.listener.onlineCmdb.buy;

import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.DateFormateUtil;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class AnQiShiProtectionListener implements   TaskListener {

	private Logger logger = LoggerFactory.getLogger(AnQiShiProtectionListener.class);


	@Override
	public void notify(DelegateTask delegateTask) {
		logger.info("-------安骑士加固开始:",delegateTask.getVariable("statusResult"));
		boolean statusResult = (boolean) delegateTask.getVariable("statusResult");
		if (statusResult) { //自动创建成功，跳过CMDB节点，直接到应用部署节点
			logger.info("-------跳过CMDB节点");
			delegateTask.setVariable("needCMDB",false);
		} else { //自动创建失败，走CMDB节点
			logger.info("-------走CMDB节点");
			delegateTask.setVariable("needCMDB",true);
		}
//		String nodeId = "node2";
//		if (!statusResult){ //运维自动创建失败，走人工创建节点
//			nodeId = "node11";
//			logger.info("-------time:" + DateFormateUtil.getLocalDateNow());
//			// 休眠1.2秒，等待node11写入
//			try{
//				Thread.sleep(1200);
//			} catch (Exception e){
//				e.printStackTrace();
//			}
//
//		}
//		logger.info("-------time2:" + DateFormateUtil.getLocalDateNow());
//		logger.info("-------nodeId:" + nodeId);
//		String processInstanceId=delegateTask.getProcessInstanceId();
//		ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
//		List<ActLogEntity> initActLogList = actLogService.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, nodeId);
//		ActLogEntity initActLog = initActLogList.get(0);
//
//		List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
//		logger.info("-------detailArr:" + detailArr);
//		logger.info("-------statusResult:" + delegateTask.getVariable("statusResult"));
//		List<CompletableFuture<Map<String, Object>>> serverOnlineList = detailArr.parallelStream().map(obj->(Map<String, Object>)obj).filter(detail->StringUtils.equals((CharSequence) detail.get("id"), "details") && detail.containsKey("children"))
//				.map(detailObj->(List<List<Map<String, Object>>>) detailObj.get("children"))
//				.flatMap(List::stream)
//				.map(child->CompletableFuture.supplyAsync(()->{
//					Map<String, Object> tmp = new HashMap<String, Object>();
//					child.forEach(node->{
//						if(StringUtils.equals((CharSequence) node.get("id"), "domainName")) {
//							tmp.put("domainName", node.get("value"));
//						}
//						if(StringUtils.equals((CharSequence) node.get("id"), "domainInnerIP")) {
//							tmp.put("domainInnerIP", node.get("value"));
//						}
//						if(StringUtils.equals((CharSequence) node.get("id"), "domainOuterIP")) {
//							tmp.put("domainOuterIP", node.get("value"));
//						}
//						if(StringUtils.equals((CharSequence) node.get("id"), "plateform")) {
//							tmp.put("plateform", node.get("value"));
//
//						}
//
//					});
//
//					return tmp;
//				})).collect(Collectors.toList());
//
//
//		boolean cmdb = serverOnlineList.stream().map(CompletableFuture::join).filter(map->map.get("plateform").toString().contains("机房")).findAny().isPresent();
//
//		if (cmdb) { //有机房主机，走CMDB节点
//			delegateTask.setVariable("needCMDB",true);
//		} else { //如果都是云主机，跳过CMDB节点，直接到应用部署节点
//			delegateTask.setVariable("needCMDB",false);
//		}

	}

}
