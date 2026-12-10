package com.yabo.configuration;

import com.yabo.util.CMDBUtil;
import com.yabo.util.DateUtils;
import com.yabo.util.MongoUtil;
import com.yabo.vo.ReportStattisticsByProjectExcelVo;

import cn.hutool.json.JSONUtil;
import jline.internal.Log;

import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ReportTimer {
	@Autowired
	private RepositoryService repositoryService;
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Async
	@Scheduled(cron = "0 0 18 * * ? ")
	public void executeGetRepayTask() {
//
//		logger.info("==========Start Send Massage============");
//		Boolean mongoIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.mongo.open")
//				? StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.mongo.open")) ? false
//				: Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.mongo.open"))
//				: false;
//
//		if (mongoIsOpen) {
//			// 时间为昨天的所有
//			String start = DateUtils.getYesterTime(" 18:00:00");
//			String end = DateUtils.getTodayTime(" 17:59:59");
////			String start = "2022-09-21 00:00:00";
////			String end =  "2022-09-21 23:59:59";
//			String url = "/publish/rollback/oa/getReportTimerData?beginDate="+start+"&endDate="+end;
//			String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
//			logger.info("=========resultMsg:"+resultMsg);
//			cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(resultMsg);
//			int code = (Integer) jsonObject.get("code");
//			List<ReportStattisticsByProjectExcelVo> dtos = new ArrayList<ReportStattisticsByProjectExcelVo>();
//			if (code == 0) {
//				cn.hutool.json.JSONArray voList = (cn.hutool.json.JSONArray) jsonObject.get("data");
//
//				dtos = com.alibaba.fastjson.JSONObject.parseArray(voList.toString(), ReportStattisticsByProjectExcelVo.class);
//
//			}
//			if (null != dtos && dtos.size() > 0) {
//				for (int i = 0; i < dtos.size(); i++) {
//					String tc = ConfigurationPrestrain.configurations.get(dtos.get(i).getProcessType()+"_mangoNo");
//					logger.info("TC===========："+tc);
//					Map<String, Object> msgContent = getMessageContent(dtos.get(i));
//					String msg = (String) msgContent.get("content");
//					sendMangoMsg(null, msgContent, null, msg,tc, "2");
//				}
//			}
//		}
//		logger.info("==========End Send Massage============");
	}

	/**
	 * 获取消息发送内容
	 *
	 * @param delegateTask
	 * @return
	 */
	public Map<String, Object> getMessageContent(ReportStattisticsByProjectExcelVo vo) {
		Map<String, Object> result = new HashMap<String, Object>();
		ProcessDefinition definition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(vo.getProcessType())
				.latestVersion().singleResult();
		StringBuilder strBuilder = new StringBuilder();
		StringBuilder strBuilderCustom = new StringBuilder();
		strBuilder.append("各位老板好!");
		strBuilder.append("\n");
		strBuilder.append("今日[" + definition.getName() + "]发布回滚情况如下:");
		strBuilder.append("\n");
		strBuilder.append("发布操作数:" + vo.getDeployTotal());
		strBuilder.append("\n");
		strBuilder.append("预发环境总数:" + vo.getUatTotal());
		strBuilder.append("\n");
		strBuilder.append("预发占比:" + vo.getUatPercent());
		strBuilder.append("\n");
		strBuilder.append("生产环境总数:" + vo.getPrdTotal());
		strBuilder.append("\n");
		strBuilder.append("生产占比:" + vo.getPrdPercent());
		strBuilder.append("\n");
		strBuilder.append("回滚操作数:" + vo.getRollbackTotal());
		strBuilder.append("\n");
		strBuilder.append("回滚占比:" + vo.getRollbackPercent());
		strBuilder.append("\n");
		strBuilder.append("前端总数:" + vo.getFrontTotal());
		strBuilder.append("\n");
		strBuilder.append("前端占比:" + vo.getFrontPercent());
		strBuilder.append("\n");
		strBuilder.append("后端总数:" + vo.getBackTotal());
		strBuilder.append("\n");
		strBuilder.append("后端占比:" + vo.getBackPercent());
		strBuilder.append("\n");
		strBuilderCustom.append(strBuilder.toString());
		strBuilder.append("--------------------------------");
		strBuilder.append("\n");

		String content = strBuilder.toString();
		String custom = strBuilderCustom.toString();
		result.put("content", content);
		result.put("custom", custom);
		return result;
	}

	private synchronized void sendMangoMsg(String customCodeValue, Map<String, Object> msgContent, String uploadPath,
										   String msg, String tc, String tag) {
		// 发送自定义消息

		if (StringUtils.isNotBlank(customCodeValue)) {
			String customMessage = (String) msgContent.get("custom") + customCodeValue;
			MongoUtil.sendMsg(customMessage, tc, tag);
		}
		MongoUtil.sendMsg(msg, tc, tag);
		if (StringUtils.isNotBlank(uploadPath)) {
			String[] filePaths = uploadPath.split(",");
			for (String filePath : filePaths) {
				if (filePath.toLowerCase().endsWith(".jpg") || filePath.toLowerCase().endsWith(".jpeg")
						|| filePath.toLowerCase().endsWith(".png") || filePath.toLowerCase().endsWith(".gif")) {
					MongoUtil.sendPic(filePath, tc, tag);
				} else {
					MongoUtil.sendDoc(filePath, tc, tag);
				}
			}

		}
	}

}
