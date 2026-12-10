package com.yabo.process.listener.domain.online;

import java.net.URI;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.websocket.Session;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.utils.URIBuilder;
import org.apache.tomcat.websocket.WsWebSocketContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.ObjectUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.DomainSyncBean;
import com.yabo.process.service.ActLogService;
import com.yabo.util.ApplicationContextUtil;

public class DNSResolveListener implements JavaDelegate {

	//private Logger logger = LoggerFactory.getLogger(DNSResolveListener.class);
	
	//WsWebSocketContainer wsWebSocketContainer = new WsWebSocketContainer();
	
//	@Override
//	public void execute(DelegateExecution execution) throws Exception {
//	//	String string=" ��t([[[{\"name\":\"域名类型\",\"id\":\"domainType\",\"tag\":true,\"value\":\"普通域名\"},{\"name\":\"加白区域\",\"disabled\":true,\"id\":\"safeArea\",\"tag\":false,\"ip_list\":[],\"value\":\"\"},{\"name\":\"域名项目\",\"id\":\"domainTagBelong\",\"label\":\"环球\",\"tag\":true,\"value\":6},{\"name\":\"域名标签\",\"id\":\"domainUse\",\"label\":\"b01-8-代理跳转\",\"tag\":true,\"value\":25,\"group\":[{\"updated_at\":\"2020-12-20 17:33:35\",\"project_id\":6,\"name\":\"b01-8-导航页域名\",\"created_at\":\"2020-12-20 17:33:35\",\"project\":\"环球\",\"id\":554,\"sort\":0},{\"updated_at\":\"2020-12-15 17:51:30\",\"project_id\":6,\"name\":\"b01-8-代理跳转\",\"created_at\":\"2020-07-20 22:24:14\",\"project\":\"环球\",\"id\":25,\"sort\":10},{\"updated_at\":\"2020-12-15 17:59:39\",\"project_id\":6,\"name\":\"b01-8-官网域名\",\"created_at\":\"2020-07-21 02:16:38\",\"project\":\"环球\",\"id\":51,\"sort\":10},{\"updated_at\":\"2020-12-15 17:59:54\",\"project_id\":6,\"name\":\"b01-8-h5域名\",\"created_at\":\"2020-07-21 02:16:50\",\"project\":\"环球\",\"id\":52,\"sort\":10},{\"updated_at\":\"2020-07-21 02:16:59\",\"project_id\":6,\"name\":\"环球-API域名\",\"created_at\":\"2020-07-21 02:16:59\",\"project\":\"环球\",\"id\":53,\"sort\":10},{\"updated_at\":\"2020-12-15 18:00:07\",\"project_id\":6,\"name\":\"b01-8-下载页-全站\",\"created_at\":\"2020-07-21 02:17:07\",\"project\":\"环球\",\"id\":54,\"sort\":10},{\"updated_at\":\"2020-12-15 18:00:17\",\"project_id\":6,\"name\":\"b01-8-下载页-体育\",\"created_at\":\"2020-07-21 02:17:14\",\"project\":\"环球\",\"id\":55,\"sort\":10},{\"updated_at\":\"2020-12-15 18:06:49\",\"project_id\":6,\"name\":\"b01-8-三方场馆游戏\",\"created_at\":\"2020-07-21 02:17:21\",\"project\":\"环球\",\"id\":56,\"sort\":10},{\"updated_at\":\"2020-12-15 18:00:28\",\"project_id\":6,\"name\":\"b01-8-代理后台\",\"created_at\":\"2020-07-21 02:17:35\",\"project\":\"环球\",\"id\":57,\"sort\":10},{\"updated_at\":\"2020-12-15 18:03:06\",\"project_id\":6,\"name\":\"b01-8-劫持页\",\"created_at\":\"2020-07-21 02:17:42\",\"project\":\"环球\",\"id\":58,\"sort\":10},{\"updated_at\":\"2020-12-15 18:00:55\",\"project_id\":6,\"name\":\"b01-8-站点邮箱\",\"created_at\":\"2020-07-21 02:17:50\",\"project\":\"环球\",\"id\":59,\"sort\":10},{\"updated_at\":\"2020-12-15 18:00:37\",\"project_id\":6,\"name\":\"b01-8-站点后台\",\"created_at\":\"2020-07-21 02:17:56\",\"project\":\"环球\",\"id\":60,\"sort\":10},{\"updated_at\":\"2020-12-15 18:02:24\",\"project_id\":6,\"name\":\"b01-8-已下线域名\",\"created_at\":\"2020-07-21 17:12:27\",\"project\":\"环球\",\"id\":122,\"sort\":10},{\"updated_at\":\"2020-12-15 18:01:06\",\"project_id\":6,\"name\":\"b01-8-被墙域名\",\"created_at\":\"2020-07-21 17:12:33\",\"project\":\"环球\",\"id\":123,\"sort\":10},{\"updated_at\":\"2020-12-15 18:01:18\",\"project_id\":6,\"name\":\"b01-8-污染域名\",\"created_at\":\"2020-07-21 17:12:40\",\"project\":\"环球\",\"id\":124,\"sort\":10},{\"updated_at\":\"2020-12-15 18:01:29\",\"project_id\":6,\"name\":\"b01-8-在线客服\",\"created_at\":\"2020-07-22 15:33:15\",\"project\":\"环球\",\"id\":153,\"sort\":10},{\"updated_at\":\"2020-12-15 18:02:07\",\"project_id\":6,\"name\":\"b01-8-下载页-棋牌\",\"created_at\":\"2020-07-23 14:59:42\",\"project\":\"环球\",\"id\":184,\"sort\":10},{\"updated_at\":\"2020-12-15 18:05:59\",\"project_id\":6,\"name\":\"b01-8-内嵌页-棋牌\",\"created_at\":\"2020-08-05 20:55:53\",\"project\":\"环球\",\"id\":264,\"sort\":10},{\"updated_at\":\"2020-12-15 18:01:47\",\"project_id\":6,\"name\":\"b01-8-官网跳转\",\"created_at\":\"2020-09-21 17:13:46\",\"project\":\"环球\",\"id\":387,\"sort\":10},{\"updated_at\":\"2020-12-15 18:01:38\",\"project_id\":6,\"name\":\"b01-8-下载页-代理app\",\"created_at\":\"2020-09-21 17:30:20\",\"project\":\"环球\",\"id\":388,\"sort\":10},{\"updated_at\":\"2020-12-15 18:07:33\",\"project_id\":6,\"name\":\"b01-8-api域名-新-预埋\",\"created_at\":\"2020-12-15 18:07:33\",\"project\":\"环球\",\"id\":518,\"sort\":10},{\"updated_at\":\"2020-12-15 18:07:49\",\"project_id\":6,\"name\":\"b01-8-api域名-新-下发\",\"created_at\":\"2020-12-15 18:07:49\",\"project\":\"环球\",\"id\":519,\"sort\":10},{\"updated_at\":\"2020-12-15 18:08:02\",\"project_id\":6,\"name\":\"b01-8-api域名-旧\",\"created_at\":\"2020-12-15 18:08:02\",\"project\":\"环球\",\"id\":520,\"sort\":10},{\"updated_at\":\"2020-12-15 18:08:40\",\"project_id\":6,\"name\":\"b01-8-三方场馆回调\",\"created_at\":\"2020-12-15 18:08:40\",\"project\":\"环球\",\"id\":521,\"sort\":10},{\"updated_at\":\"2020-12-15 18:09:15\",\"project_id\":6,\"name\":\"b01-8-下载页-电竞\",\"created_at\":\"2020-12-15 18:09:15\",\"project\":\"环球\",\"id\":522,\"sort\":10},{\"updated_at\":\"2020-12-15 18:09:33\",\"project_id\":6,\"name\":\"b01-8-下载页-彩票\",\"created_at\":\"2020-12-15 18:09:33\",\"project\":\"环球\",\"id\":523,\"sort\":10}]},{\"arr\":[\"云盾\"],\"CNN_status\":false,\"name\":\"CDN厂商\",\"id\":\"CDNFactory\",\"value\":\"云盾\"},{\"name\":\"域名列表\",\"disabled\":false,\"id\":\"domainKey\",\"tag\":true,\"value\":\"all\"},{\"name\":\"回源地址(主)\",\"disabled\":false,\"id\":\"originIP\",\"tag\":true,\"value\":\"gcpslb.bwproxy1.com.\\n\"},{\"name\":\"回源地址(备)\",\"disabled\":false,\"id\":\"originIP_spare\",\"value\":\"\"},{\"name\":\"回源协议\",\"disabled\":false,\"id\":\"originProtocol\",\"tag\":true,\"value\":\"协议跟随\"},{\"name\":\"回源端口\",\"disabled\":true,\"id\":\"originPort\",\"tag\":false,\"value\":\"\"},{\"name\":\"归属账号\",\"id\":\"belongAccount\",\"label\":\"dns@5278486862934022.onaliyun.com\",\"tag\":true,\"value\":8},{\"name\":\"域名分组\",\"id\":\"domainGroup\",\"label\":\"包网-环球-域名\",\"value\":366,\"group\":[{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"57cde3c2d05644ca93b00a2e9b951415\",\"group_name\":\"公共-项目-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":346,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"23d7f7bdb21d465eac948454eb6126fe\",\"group_name\":\"财务-支付-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":347,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"7aac724d67a241e981baf2958d63a5e0\",\"group_name\":\"亚博-子平台-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":350,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"d6b690a6e9e24178b7d1058e5304ce13\",\"group_name\":\"包网-公用-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":351,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"7995513f9e384b7da16ad13b7b0e66d4\",\"group_name\":\"包网-火狐-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":353,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"bdf9f6d55dd94f639e2f9a4601a84f8c\",\"group_name\":\"包网-亿博-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":356,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"2d222f3de96144bab5d4b4f4d207d891\",\"group_name\":\"包网-AOA-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":361,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"cc27b8edd9ce456fa00d5f9666ea992b\",\"group_name\":\"包网-欧宝-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":362,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"5da62a5753574b6b8be3268adfe2e18f\",\"group_name\":\"包网-KOK-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":363,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"9e10de3136334b428fb92dd623a40509\",\"group_name\":\"包网-环球-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":366,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"1af7b5a9465143da838bc26823be5e56\",\"group_name\":\"亚博-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":368,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"90a5d3ec22de439f96c0d903dc819816\",\"group_name\":\"NS域名-勿动\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":375,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"d11d3fa523dd4a41bc08e479428d52e0\",\"group_name\":\"比分网-斗球-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-30 03:00:41\",\"id\":385,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"3db0785ab9f8435fbecad6a5d00eaf1a\",\"group_name\":\"包网-凤凰-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-08-19 15:03:26\",\"id\":398,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"faddc6d909e04eb2b859770aacf60bc1\",\"group_name\":\"yibonew-10\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-09-18 17:06:49\",\"id\":400,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"6fa5c964e41e4bb4af16abb808b1d043\",\"group_name\":\"包网二期-公共-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-11-14 16:35:34\",\"id\":404,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"57bedd9442444aceb1646ca2034beaf9\",\"group_name\":\"platform-a-项目-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-11-24 16:42:45\",\"id\":405,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"c39cdced685243ffa55e261dcc679c0d\",\"group_name\":\"platform-b-项目-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-11-25 23:14:13\",\"id\":406,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"58b81b316f5e4e09a518eca5811fb20b\",\"group_name\":\"platform-c-项目-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-11-28 19:02:51\",\"id\":407,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"3f0250b8e49f4905b1b894ddc1e78659\",\"group_name\":\"网安部\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-12-26 18:06:36\",\"id\":408,\"account\":\"dns@5278486862934022.onaliyun.com\"}]},{\"name\":\"开启强制HTTPS\",\"id\":\"httpToHttps\",\"value\":true},{\"name\":\"是否接入/移除 WAF\",\"id\":\"connectWAF\",\"value\":false},{\"name\":\"需要证书\",\"id\":\"needCert\",\"value\":true},{\"name\":\"证书类别\",\"disabled\":false,\"id\":\"certType\",\"value\":\"多域名\"},{\"name\":\"备注\",\"id\":\"remark\",\"value\":\"\"}]]";
//		StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
//		ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
//		
//		VariableInstance instance = execution.getVariableInstance("details");
//		
//		Optional<VariableInstance> detailsOptional = Optional.ofNullable(instance);
//		
//		String detailStr = detailsOptional.isPresent()?StringUtils.isBlank(detailsOptional.get().getTextValue())?new String(detailsOptional.get().getBytes(), Charset.forName("utf8")).trim():detailsOptional.get().getTextValue():"";
//		
//		detailStr = detailStr.substring(detailStr.indexOf("["));//保存字符串前面有默认乱码字符，修剪掉
//		
//		logger.info(detailStr);
//		
//		if(!isJson(detailStr)) {//字符串异常
//			detailStr = detailStr.substring(1, detailStr.length());
//		}
//		
//		List<Object> detailArr =  StringUtils.isNotBlank(detailStr)?JSONObject.parseArray(detailStr):new ArrayList<Object>();
//		
//		Set<String> domainCollections = new HashSet<String>();
//		
////		VariableInstance tagInstance = execution.getVariableInstance("domainUse");
////		Optional<VariableInstance> tagOptional = Optional.ofNullable(tagInstance);
////		Optional<Object> tagId = tagOptional.map(VariableInstance::getTextValue).isPresent()?tagOptional.map(VariableInstance::getTextValue):tagOptional.map(VariableInstance::getLongValue).isPresent()?tagOptional.map(VariableInstance::getLongValue):Optional.empty();
//		Optional<Object> tagId = null;
//		for (Object object : detailArr) {
//			@SuppressWarnings("unchecked")
//			List<Map<String, Object>> listMap = (List<Map<String, Object>>)object;
//			
//			Map<String, Object> params = new HashMap<String, Object>();
//			Map<String, Object> reqparams = new HashMap<String, Object>();
//			for(Map<String, Object> mapObj: listMap) {
//				if(mapObj!=null && "domainKey".equals(mapObj.get("id")) && !"null".equals(mapObj.get("value")) && !ObjectUtils.isEmpty(mapObj.get("value"))) {
//					String domainKey=mapObj.get("value").toString().replaceAll(" ",",").replaceAll("[\\t\\n\\r]", ",");//将空格换成,;
//					params.put("domainKey", mapObj.get("value"));
//					reqparams.put("domains", domainKey);
//					domainCollections.addAll(Arrays.asList(mapObj.get("value").toString().split(",")));
//				}
//				if("originIP".equals(mapObj.get("id"))) params.put("originIP", mapObj.get("value"));
//				if("originProtocol".equals(mapObj.get("id"))) params.put("originProtocol", mapObj.get("value"));
//				if("originPort".equals(mapObj.get("id"))) params.put("originPort", mapObj.get("value"));
//				if("belongAccount".equals(mapObj.get("id"))) {
//					params.put("belongAccount", mapObj.get("value"));
//					reqparams.put("hoster_id", mapObj.get("value"));
//				}
//				if("domainGroup".equals(mapObj.get("id"))) {
//					reqparams.put("group_id", mapObj.get("value"));
//				}
//				if("domainUse".equals(mapObj.get("id"))) {
//					 tagId = Optional.ofNullable(mapObj.get("value"));
//				}
//				
//			}
//			try {
//				reqparams.put("token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"));
//				URI path = new URIBuilder()
//						.setScheme("wss")
//						.setHost(ConfigurationPrestrain.configurations.get("cmdb.base.domain"))
//						.setPath("/api/domain2/v2/bulk_domain/")
//						.build();
//				
////				URI path = new URIBuilder()
////						.setScheme("ws")
////						.setHost("172.18.3.209:8002")
////						.setPath("/v2/bulk_domain/")
////						.build();
//				
//				Session session = wsWebSocketContainer.connectToServer(new DomainSyncBean(execution.getProcessInstanceId(), tagId), path);
//				session.getBasicRemote().sendText(JSON.toJSONString(reqparams));
//				
//			} catch (Exception e) {
//				logger.error("DNS自动解析异常"+JSON.toJSONString(reqparams));
//				logger.error("DNS自动解析异常"+JSON.toJSONString(params));
//				logger.error(e.getMessage());
//			}
//		}
//		
//		String logStr = "[{\"status\":\"执行结果\"}";
//		
//		List<String> syncStr = domainCollections.parallelStream().map(domain->{
//			String key = execution.getProcessInstanceId()+":"+domain;
//			Map<String, String> result = new HashMap<String, String>();
//			result.put("name", domain);
//			result.put("value", StringUtils.isBlank(redisTemplate.opsForValue().get(key))?"此域名同步进行中，请稍候...":redisTemplate.opsForValue().get(key));
//			return JSON.toJSONString(result);
//		}).collect(Collectors.toList());
//		if(syncStr.size()>0) logStr+=",";
//		logStr+=StringUtils.join(syncStr,",");
////		Executor executor = Executors.newFixedThreadPool(Math.min(domainCollections.size(), 100), new ThreadFactory() {
////			public Thread newThread(Runnable r) {
////				Thread t = new Thread(r);
////				t.setDaemon(true);
////				return t;
////			}
////		});
////		
////		List<CompletableFuture<Map<String, Object>>> resultFutures = domainCollections.stream().map(domain -> CompletableFuture.supplyAsync(() -> {
////			Map<String, Object> result = new HashMap<String, Object>();
////			String message = getCacheValue(execution.getProcessInstanceId(), domain);
////			message = message.replace("domain", "name");
////			message = message.replace("msg", "value");
////			
////			result.put("message", message);
////			JSONObject obj = (JSONObject) JSONObject.parse(message);
////			if(1==obj.getIntValue("code")) {
////				result.put("success", true);
////			}else
////				result.put("success", false);
////			return result;
////		}, executor)).collect(Collectors.toList());
////		
////		List<Map<String, Object>> resultMap = resultFutures.stream().map(CompletableFuture::join).collect(Collectors.toList());
////		
////		boolean allSuccess = resultMap.stream().allMatch(ret->(boolean)ret.get("success"));//是否全部成功
////		
////		List<String> logMessages = resultMap.stream().map(ret->(String) ret.get("message")).collect(Collectors.toList());
////		logStr += StringUtils.join(logMessages, ",");
//		logStr+="]";
//		
//		ActLogEntity actLog = new ActLogEntity();
//		actLog.setUserId("");
//		actLog.setUserName("自动同步");
//		actLog.setProcessInstanceId(execution.getProcessInstanceId());
//		actLog.setDetail(logStr);
//		actLog.setOperateTime(new Date());
//		actLog.setTaskDefinitionKey("sync");
//		
//    	actLogService.save(actLog);
////    	Thread.currentThread().sleep(30*1000);
////		execution.setVariable("success", allSuccess);
//	}
	
	@Override
	public void execute(DelegateExecution execution) throws Exception {
	//	String string=" ��t([[[{\"name\":\"域名类型\",\"id\":\"domainType\",\"tag\":true,\"value\":\"普通域名\"},{\"name\":\"加白区域\",\"disabled\":true,\"id\":\"safeArea\",\"tag\":false,\"ip_list\":[],\"value\":\"\"},{\"name\":\"域名项目\",\"id\":\"domainTagBelong\",\"label\":\"环球\",\"tag\":true,\"value\":6},{\"name\":\"域名标签\",\"id\":\"domainUse\",\"label\":\"b01-8-代理跳转\",\"tag\":true,\"value\":25,\"group\":[{\"updated_at\":\"2020-12-20 17:33:35\",\"project_id\":6,\"name\":\"b01-8-导航页域名\",\"created_at\":\"2020-12-20 17:33:35\",\"project\":\"环球\",\"id\":554,\"sort\":0},{\"updated_at\":\"2020-12-15 17:51:30\",\"project_id\":6,\"name\":\"b01-8-代理跳转\",\"created_at\":\"2020-07-20 22:24:14\",\"project\":\"环球\",\"id\":25,\"sort\":10},{\"updated_at\":\"2020-12-15 17:59:39\",\"project_id\":6,\"name\":\"b01-8-官网域名\",\"created_at\":\"2020-07-21 02:16:38\",\"project\":\"环球\",\"id\":51,\"sort\":10},{\"updated_at\":\"2020-12-15 17:59:54\",\"project_id\":6,\"name\":\"b01-8-h5域名\",\"created_at\":\"2020-07-21 02:16:50\",\"project\":\"环球\",\"id\":52,\"sort\":10},{\"updated_at\":\"2020-07-21 02:16:59\",\"project_id\":6,\"name\":\"环球-API域名\",\"created_at\":\"2020-07-21 02:16:59\",\"project\":\"环球\",\"id\":53,\"sort\":10},{\"updated_at\":\"2020-12-15 18:00:07\",\"project_id\":6,\"name\":\"b01-8-下载页-全站\",\"created_at\":\"2020-07-21 02:17:07\",\"project\":\"环球\",\"id\":54,\"sort\":10},{\"updated_at\":\"2020-12-15 18:00:17\",\"project_id\":6,\"name\":\"b01-8-下载页-体育\",\"created_at\":\"2020-07-21 02:17:14\",\"project\":\"环球\",\"id\":55,\"sort\":10},{\"updated_at\":\"2020-12-15 18:06:49\",\"project_id\":6,\"name\":\"b01-8-三方场馆游戏\",\"created_at\":\"2020-07-21 02:17:21\",\"project\":\"环球\",\"id\":56,\"sort\":10},{\"updated_at\":\"2020-12-15 18:00:28\",\"project_id\":6,\"name\":\"b01-8-代理后台\",\"created_at\":\"2020-07-21 02:17:35\",\"project\":\"环球\",\"id\":57,\"sort\":10},{\"updated_at\":\"2020-12-15 18:03:06\",\"project_id\":6,\"name\":\"b01-8-劫持页\",\"created_at\":\"2020-07-21 02:17:42\",\"project\":\"环球\",\"id\":58,\"sort\":10},{\"updated_at\":\"2020-12-15 18:00:55\",\"project_id\":6,\"name\":\"b01-8-站点邮箱\",\"created_at\":\"2020-07-21 02:17:50\",\"project\":\"环球\",\"id\":59,\"sort\":10},{\"updated_at\":\"2020-12-15 18:00:37\",\"project_id\":6,\"name\":\"b01-8-站点后台\",\"created_at\":\"2020-07-21 02:17:56\",\"project\":\"环球\",\"id\":60,\"sort\":10},{\"updated_at\":\"2020-12-15 18:02:24\",\"project_id\":6,\"name\":\"b01-8-已下线域名\",\"created_at\":\"2020-07-21 17:12:27\",\"project\":\"环球\",\"id\":122,\"sort\":10},{\"updated_at\":\"2020-12-15 18:01:06\",\"project_id\":6,\"name\":\"b01-8-被墙域名\",\"created_at\":\"2020-07-21 17:12:33\",\"project\":\"环球\",\"id\":123,\"sort\":10},{\"updated_at\":\"2020-12-15 18:01:18\",\"project_id\":6,\"name\":\"b01-8-污染域名\",\"created_at\":\"2020-07-21 17:12:40\",\"project\":\"环球\",\"id\":124,\"sort\":10},{\"updated_at\":\"2020-12-15 18:01:29\",\"project_id\":6,\"name\":\"b01-8-在线客服\",\"created_at\":\"2020-07-22 15:33:15\",\"project\":\"环球\",\"id\":153,\"sort\":10},{\"updated_at\":\"2020-12-15 18:02:07\",\"project_id\":6,\"name\":\"b01-8-下载页-棋牌\",\"created_at\":\"2020-07-23 14:59:42\",\"project\":\"环球\",\"id\":184,\"sort\":10},{\"updated_at\":\"2020-12-15 18:05:59\",\"project_id\":6,\"name\":\"b01-8-内嵌页-棋牌\",\"created_at\":\"2020-08-05 20:55:53\",\"project\":\"环球\",\"id\":264,\"sort\":10},{\"updated_at\":\"2020-12-15 18:01:47\",\"project_id\":6,\"name\":\"b01-8-官网跳转\",\"created_at\":\"2020-09-21 17:13:46\",\"project\":\"环球\",\"id\":387,\"sort\":10},{\"updated_at\":\"2020-12-15 18:01:38\",\"project_id\":6,\"name\":\"b01-8-下载页-代理app\",\"created_at\":\"2020-09-21 17:30:20\",\"project\":\"环球\",\"id\":388,\"sort\":10},{\"updated_at\":\"2020-12-15 18:07:33\",\"project_id\":6,\"name\":\"b01-8-api域名-新-预埋\",\"created_at\":\"2020-12-15 18:07:33\",\"project\":\"环球\",\"id\":518,\"sort\":10},{\"updated_at\":\"2020-12-15 18:07:49\",\"project_id\":6,\"name\":\"b01-8-api域名-新-下发\",\"created_at\":\"2020-12-15 18:07:49\",\"project\":\"环球\",\"id\":519,\"sort\":10},{\"updated_at\":\"2020-12-15 18:08:02\",\"project_id\":6,\"name\":\"b01-8-api域名-旧\",\"created_at\":\"2020-12-15 18:08:02\",\"project\":\"环球\",\"id\":520,\"sort\":10},{\"updated_at\":\"2020-12-15 18:08:40\",\"project_id\":6,\"name\":\"b01-8-三方场馆回调\",\"created_at\":\"2020-12-15 18:08:40\",\"project\":\"环球\",\"id\":521,\"sort\":10},{\"updated_at\":\"2020-12-15 18:09:15\",\"project_id\":6,\"name\":\"b01-8-下载页-电竞\",\"created_at\":\"2020-12-15 18:09:15\",\"project\":\"环球\",\"id\":522,\"sort\":10},{\"updated_at\":\"2020-12-15 18:09:33\",\"project_id\":6,\"name\":\"b01-8-下载页-彩票\",\"created_at\":\"2020-12-15 18:09:33\",\"project\":\"环球\",\"id\":523,\"sort\":10}]},{\"arr\":[\"云盾\"],\"CNN_status\":false,\"name\":\"CDN厂商\",\"id\":\"CDNFactory\",\"value\":\"云盾\"},{\"name\":\"域名列表\",\"disabled\":false,\"id\":\"domainKey\",\"tag\":true,\"value\":\"all\"},{\"name\":\"回源地址(主)\",\"disabled\":false,\"id\":\"originIP\",\"tag\":true,\"value\":\"gcpslb.bwproxy1.com.\\n\"},{\"name\":\"回源地址(备)\",\"disabled\":false,\"id\":\"originIP_spare\",\"value\":\"\"},{\"name\":\"回源协议\",\"disabled\":false,\"id\":\"originProtocol\",\"tag\":true,\"value\":\"协议跟随\"},{\"name\":\"回源端口\",\"disabled\":true,\"id\":\"originPort\",\"tag\":false,\"value\":\"\"},{\"name\":\"归属账号\",\"id\":\"belongAccount\",\"label\":\"dns@5278486862934022.onaliyun.com\",\"tag\":true,\"value\":8},{\"name\":\"域名分组\",\"id\":\"domainGroup\",\"label\":\"包网-环球-域名\",\"value\":366,\"group\":[{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"57cde3c2d05644ca93b00a2e9b951415\",\"group_name\":\"公共-项目-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":346,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"23d7f7bdb21d465eac948454eb6126fe\",\"group_name\":\"财务-支付-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":347,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"7aac724d67a241e981baf2958d63a5e0\",\"group_name\":\"亚博-子平台-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":350,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"d6b690a6e9e24178b7d1058e5304ce13\",\"group_name\":\"包网-公用-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":351,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"7995513f9e384b7da16ad13b7b0e66d4\",\"group_name\":\"包网-火狐-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":353,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"bdf9f6d55dd94f639e2f9a4601a84f8c\",\"group_name\":\"包网-亿博-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":356,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"2d222f3de96144bab5d4b4f4d207d891\",\"group_name\":\"包网-AOA-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":361,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"cc27b8edd9ce456fa00d5f9666ea992b\",\"group_name\":\"包网-欧宝-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":362,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"5da62a5753574b6b8be3268adfe2e18f\",\"group_name\":\"包网-KOK-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":363,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"9e10de3136334b428fb92dd623a40509\",\"group_name\":\"包网-环球-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":366,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"1af7b5a9465143da838bc26823be5e56\",\"group_name\":\"亚博-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":368,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"90a5d3ec22de439f96c0d903dc819816\",\"group_name\":\"NS域名-勿动\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-19 16:02:46\",\"id\":375,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"d11d3fa523dd4a41bc08e479428d52e0\",\"group_name\":\"比分网-斗球-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-07-30 03:00:41\",\"id\":385,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"3db0785ab9f8435fbecad6a5d00eaf1a\",\"group_name\":\"包网-凤凰-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-08-19 15:03:26\",\"id\":398,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"faddc6d909e04eb2b859770aacf60bc1\",\"group_name\":\"yibonew-10\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-09-18 17:06:49\",\"id\":400,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"6fa5c964e41e4bb4af16abb808b1d043\",\"group_name\":\"包网二期-公共-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-11-14 16:35:34\",\"id\":404,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"57bedd9442444aceb1646ca2034beaf9\",\"group_name\":\"platform-a-项目-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-11-24 16:42:45\",\"id\":405,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"c39cdced685243ffa55e261dcc679c0d\",\"group_name\":\"platform-b-项目-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-11-25 23:14:13\",\"id\":406,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"58b81b316f5e4e09a518eca5811fb20b\",\"group_name\":\"platform-c-项目-域名\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-11-28 19:02:51\",\"id\":407,\"account\":\"dns@5278486862934022.onaliyun.com\"},{\"updated_at\":\"2021-01-25 23:08:32\",\"group_id\":\"3f0250b8e49f4905b1b894ddc1e78659\",\"group_name\":\"网安部\",\"hoster_id\":8,\"hoster_name\":\"aliyun\",\"created_at\":\"2020-12-26 18:06:36\",\"id\":408,\"account\":\"dns@5278486862934022.onaliyun.com\"}]},{\"name\":\"开启强制HTTPS\",\"id\":\"httpToHttps\",\"value\":true},{\"name\":\"是否接入/移除 WAF\",\"id\":\"connectWAF\",\"value\":false},{\"name\":\"需要证书\",\"id\":\"needCert\",\"value\":true},{\"name\":\"证书类别\",\"disabled\":false,\"id\":\"certType\",\"value\":\"多域名\"},{\"name\":\"备注\",\"id\":\"remark\",\"value\":\"\"}]]";
	/*
		StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
		ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
		
		Map<String, VariableInstance> exeMap = execution.getVariableInstances();
		VariableInstance domainKeyV = exeMap.get("domainKey");
		VariableInstance originIPV = exeMap.get("originIP");
		VariableInstance originProtocolV = exeMap.get("originProtocol");
		VariableInstance originPortV = exeMap.get("originPort");
		VariableInstance belongAccountV = exeMap.get("belongAccount");
		VariableInstance domainGroupV = exeMap.get("domainGroup");
		VariableInstance domainUseV = exeMap.get("domainUse");
	
		Set<String> domainCollections = new HashSet<String>();
		
		Optional<Object> tagId = null;
	
			
			Map<String, Object> params = new HashMap<String, Object>();
			Map<String, Object> reqparams = new HashMap<String, Object>();
		
				//if(mapObj!=null && "domainKey".equals(mapObj.get("id")) && !"null".equals(mapObj.get("value")) && !ObjectUtils.isEmpty(mapObj.get("value"))) {
					String domainKey=domainKeyV.getTextValue()==null?"":domainKeyV.getTextValue().replaceAll(" ",",").replaceAll("[\\t\\n\\r]", ",");//将空格换成,;
					params.put("domainKey", domainKey);
					reqparams.put("domains", domainKey);
					domainCollections.addAll(Arrays.asList(domainKey.split(",")));
				//}
				//if("originIP".equals(mapObj.get("id")))
					params.put("originIP", originIPV.getTextValue());
			//	if("originProtocol".equals(mapObj.get("id")))
					params.put("originProtocol", originProtocolV.getTextValue());
			//	if("originPort".equals(mapObj.get("id")))
					params.put("originPort", originPortV.getTextValue());
			//	if("belongAccount".equals(mapObj.get("id"))) {
					params.put("belongAccount", belongAccountV.getTextValue());
					reqparams.put("hoster_id", belongAccountV.getTextValue());
			//	}
			//	if("domainGroup".equals(mapObj.get("id"))) {
					reqparams.put("group_id", domainGroupV.getTextValue());
			//	}
				//if("domainUse".equals(mapObj.get("id"))) {
					 tagId = Optional.ofNullable(domainUseV.getTextValue());
			//	}
				
			
			try {
				reqparams.put("token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"));
				URI path = new URIBuilder()
						.setScheme("ws")
						.setHost(ConfigurationPrestrain.configurations.get("cmdb.base.domain"))
						.setPath("/v2/bulk_domain/")
						.build();
				
//				URI path = new URIBuilder()
//						.setScheme("ws")
//						.setHost("172.18.3.209:8002")
//						.setPath("/v2/bulk_domain/")
//						.build();
				Session session = wsWebSocketContainer.connectToServer(new DomainSyncBean(execution.getProcessInstanceId(), tagId), path);
				session.getBasicRemote().sendText(JSON.toJSONString(reqparams));
			} catch (Exception e) {
				logger.error("DNS自动解析异常"+JSON.toJSONString(reqparams));
				logger.error("DNS自动解析异常"+JSON.toJSONString(params));
				logger.error(e.getMessage());
			}
		
		
		String logStr = "[{\"status\":\"执行结果\"}";
		
		List<String> syncStr = domainCollections.parallelStream().map(domain->{
			String key = execution.getProcessInstanceId()+":"+domain;
			Map<String, String> result = new HashMap<String, String>();
			result.put("name", domain);
			result.put("value", StringUtils.isBlank(redisTemplate.opsForValue().get(key))?"此域名同步进行中，请稍候...":redisTemplate.opsForValue().get(key));
			return JSON.toJSONString(result);
		}).collect(Collectors.toList());
		if(syncStr.size()>0) logStr+=",";
		logStr+=StringUtils.join(syncStr,",");
//		Executor executor = Executors.newFixedThreadPool(Math.min(domainCollections.size(), 100), new ThreadFactory() {
//			public Thread newThread(Runnable r) {
//				Thread t = new Thread(r);
//				t.setDaemon(true);
//				return t;
//			}
//		});
//		
//		List<CompletableFuture<Map<String, Object>>> resultFutures = domainCollections.stream().map(domain -> CompletableFuture.supplyAsync(() -> {
//			Map<String, Object> result = new HashMap<String, Object>();
//			String message = getCacheValue(execution.getProcessInstanceId(), domain);
//			message = message.replace("domain", "name");
//			message = message.replace("msg", "value");
//			
//			result.put("message", message);
//			JSONObject obj = (JSONObject) JSONObject.parse(message);
//			if(1==obj.getIntValue("code")) {
//				result.put("success", true);
//			}else
//				result.put("success", false);
//			return result;
//		}, executor)).collect(Collectors.toList());
//		
//		List<Map<String, Object>> resultMap = resultFutures.stream().map(CompletableFuture::join).collect(Collectors.toList());
//		
//		boolean allSuccess = resultMap.stream().allMatch(ret->(boolean)ret.get("success"));//是否全部成功
//		
//		List<String> logMessages = resultMap.stream().map(ret->(String) ret.get("message")).collect(Collectors.toList());
//		logStr += StringUtils.join(logMessages, ",");
		logStr+="]";
		
		ActLogEntity actLog = new ActLogEntity();
		actLog.setUserId("");
		actLog.setUserName("自动同步");
		actLog.setProcessInstanceId(execution.getProcessInstanceId());
		actLog.setDetail(logStr);
		actLog.setOperateTime(new Date());
		actLog.setTaskDefinitionKey("sync");
		
    	actLogService.save(actLog);
//    	Thread.currentThread().sleep(30*1000);
//		execution.setVariable("success", allSuccess);
 * 
 */
	}
	
	/**
	 * 获取域名请求结果
	 * @param processInstanceId
	 * @param domainName
	 * @return
	 */
//	private String getCacheValue(String processInstanceId, String domainName) {
//		StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
//		String msg = "";
//		int n = 0;
//		while(n<8) {
//			String key = processInstanceId+":"+domainName;
//			msg = redisTemplate.opsForValue().get(key);
//			if(StringUtils.isEmpty(msg)) {
//				try {
//					++n;
//					if(n<8)
//						TimeUnit.SECONDS.sleep(10000*n*n);
//				} catch (InterruptedException e) {
//					e.printStackTrace();
//				}
//			}else
//				break;
//		}
//		try {
//			Thread.sleep(60*1000L);
//		} catch (InterruptedException e) {
//			e.printStackTrace();
//		}
//		return StringUtils.isEmpty(msg)?"{\"domain\":\"+key+\",\"msg\":\"等待结果超过二十分钟，无法获取结果\",\"code\":0}":msg;
		
//	}
	
//	public static boolean isJson(String content) {
//		if(StringUtils.isEmpty(content)){
//			return false;
//		}
//		boolean isJsonArray = true;
//		try {
//			JSONObject.parseArray(content);
//		} catch (Exception e) {
//			isJsonArray = false;
//		}
//		if(!isJsonArray){ //不是json格式
//			return false;
//		}
//		return true;
//	}
}
