//package com.yabo.process.listener.onlineCmdb.buy;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.concurrent.CompletableFuture;
//import java.util.stream.Collectors;
//
//import org.activiti.engine.delegate.DelegateExecution;
//import org.activiti.engine.delegate.JavaDelegate;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.http.Header;
//import org.apache.http.message.BasicHeader;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import com.yabo.process.entity.ActLogEntity;
//import com.yabo.process.service.ActLogService;
//import com.yabo.util.ApplicationContextUtil;
//import com.yabo.util.CMDBUtil;
//import com.yabo.util.HttpClientUtil;
//
//import jline.internal.Log;
//
//public class SyncOnlineCMDBListener implements JavaDelegate {
//
//	private Logger logger = LoggerFactory.getLogger(SyncOnlineCMDBListener.class);
//	
//	private static String aliyun="阿里云";
//	private static String gcp="谷歌云";
//	private static String azure="微软云";
//	private static String tencent="腾讯云";
//	private static String aws="亚马逊云";
//
//	@Override
//	public void execute(DelegateExecution execution) {
//
//		String processInstanceId = execution.getProcessInstanceId();
//		ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
//
//		List<ActLogEntity> initActLogList = actLogService
//				.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node2");
//		ActLogEntity initActLog = initActLogList.get(0);
//		Log.info("节点详细信息:"+initActLog.getDetail());
//		
//		List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
//		List<CompletableFuture<Map<String, Object>>> serverOnlineList = detailArr.parallelStream().map(obj->(Map<String, Object>)obj).filter(detail->StringUtils.equals((CharSequence) detail.get("id"), "details") && detail.containsKey("children"))
//				.map(detailObj->(List<List<Map<String, Object>>>) detailObj.get("children"))
//				.flatMap(List::stream)
//				.map(child->CompletableFuture.supplyAsync(()->{
//					Map<String, Object> tmp = new HashMap<String, Object>();
//					child.forEach(node -> {
//						if (StringUtils.equals((CharSequence) node.get("id"), "account_id")) { //账号id
//							tmp.put("account_id", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "plateform")) { //平台
//							tmp.put("plateform", node.get("value"));
//						}
//						
//						if (StringUtils.equals((CharSequence) node.get("id"), "subscription_id")) { //订阅(前端无)
//							tmp.put("subscription_id", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "region_id")) {//区域
//							tmp.put("region_id", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "zone_id")) {//可用区域
//							tmp.put("zone_id", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "name")) {//主机名
//							tmp.put("name", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "vpc_id")) { //vpc网络
//							tmp.put("vpc_id", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "instance_type")) { //实例类型
//							tmp.put("instance_type", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "security_group")) {//安全组
//							tmp.put("security_group", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "subnet_id")) {//子网
//							tmp.put("subnet_id", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "image")) {//镜像
//							tmp.put("image", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "public_ip")) {//公网ip
//							tmp.put("public_ip", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "root_volume_size")) { //os磁盘大小(G)
//							tmp.put("root_volume_size", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "root_volume_type")) {//os磁盘类型
//							tmp.put("root_volume_type", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "root_volume_name")) {//os磁盘名称
//							tmp.put("root_volume_name", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "ebs_volume_type")) {//磁盘类型
//							tmp.put("ebs_volume_type", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "resource_group_name")) {//资源组
//							tmp.put("resource_group_name", node.get("value"));
//						}
//						
//						if (StringUtils.equals((CharSequence) node.get("id"), "backend_address_pool_id")) {//后端LB池
//							tmp.put("backend_address_pool_id", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "num")) {//创建数量
//							tmp.put("num", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "remark")) {//备注
//							tmp.put("remark", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "start_index")) {//主机名后缀起始值
//							tmp.put("start_index", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "period")) {//aliyun实例主机需要(购买时长)
//							tmp.put("period", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "bandwidth")) {//aliyun实例主机需要
//							tmp.put("bandwidth", node.get("value"));
//						}
//						if (StringUtils.equals((CharSequence) node.get("id"), "auto_renew")) {//aliyun实例主机需要(自动续费)
//							tmp.put("auto_renew", node.get("value"));
//						}
//						
//
//					});
//					return tmp;
//				})).collect(Collectors.toList());
//
//		List<Map<String, Object>> serverOnlines = serverOnlineList.stream().map(CompletableFuture::join).collect(Collectors.toList());
//
//		List dataList = new ArrayList<>();
//		logger.info("机器list长度:"+serverOnlines.size());
//		for (Map<String, Object> server : serverOnlines) {
//			Map<String, Object> params = new HashMap<String, Object>();
//			//阿里云主机参数
//			if (server.get("plateform").equals(aliyun)) {
//				paramAliyun(server, params);
//			}
//			
//			//谷歌云主机参数
//			if (server.get("plateform").equals(gcp)) {
//				paramGcp(server, params);
//				
//			}
//			
//			//微软云主机参数
//			if (server.get("plateform").equals(azure)) {
//				paramAzure(server, params);
//			}
//			
//			//腾讯云主机参数
//			if (server.get("plateform").equals(tencent)) {
//				paramTencent(server, params);
//				
//			}
//			
//			//亚马逊云主机参数
//			if (server.get("plateform").equals(aws)) {
//				paramAws(server, params);
//				
//			}
//			
//			
//			dataList.add(params);
//		}
//		Map<String, Object> paramMap = new HashMap<>();
//		paramMap.put("process_instance_id", processInstanceId);
//		paramMap.put("data", dataList);
//		logger.info("------------->创建机器请求参数:"+JSON.toJSONString(paramMap));
//		try {
//			String result = CMDBUtil.buyFromCloud(paramMap);
//			JSONObject obj = JSON.parseObject(result);
//			logger.info(result);
//			if (obj.getIntValue("code") != 200) {
//				execution.setVariable("executeResult", false);
//				logger.info("------" + "自动创建机器调用混合云异常" + ":" + detailArr);
//			}
//		} catch (Exception e) {
//			execution.setVariable("executeResult", false);
//			logger.info(e.getMessage());
//			logger.info("------" + "自动创建机器调用混合云异常" + ":" + detailArr);
//		}
//
//	}
//
//	private void paramAws(Map<String, Object> server, Map<String, Object> params) {
//		params.put("account_id",server.get("account_id"));
//		params.put("region_id", (String) server.get("region_id"));
//		params.put("zone_id", (String) server.get("zone_id"));
//		params.put("name", (String) server.get("name"));
//		params.put("instance_type", (String) server.get("instance_type"));
//		params.put("image", server.get("image"));
//		params.put("start_index", (String) server.get("start_index"));
//		params.put("num", server.get("num"));
//		params.put("root_volume_type", (String) server.get("root_volume_type"));
//		params.put("root_volume_size",server.get("root_volume_size"));
//		params.put("vpc_id", (String) server.get("vpc_id"));
//		params.put("subnet_id", (String) server.get("subnet_id"));
//		params.put("public_ip", ((String) server.get("public_ip")).equals("是"));
//		params.put("security_group", (String) server.get("security_group"));
//		List volumes = new ArrayList<>();
//		Map<String, Object> volume = new HashMap<String, Object>();
//		volume.put("volume_type", (String) server.get("root_volume_type"));
//		volume.put("size", server.get("root_volume_size"));
//		volume.put("name", (String) server.get("root_volume_name"));
//		volumes.add(volume);
//		params.put("volumes", volumes);
//		params.put("backend_address_pool_id", (String) server.get("backend_address_pool_id"));
//	}
//
//	private void paramTencent(Map<String, Object> server, Map<String, Object> params) {
//		params.put("account_id",server.get("account_id"));
//		params.put("region_id", (String) server.get("region_id"));
//		params.put("zone_id", (String) server.get("zone_id"));
//		params.put("name", (String) server.get("name"));
//		params.put("instance_type", (String) server.get("instance_type"));
//		params.put("image", server.get("image"));
//		params.put("start_index", (String) server.get("start_index"));
//		params.put("num", server.get("num"));
//		params.put("root_volume_type", (String) server.get("root_volume_type"));
//		params.put("root_volume_size",server.get("root_volume_size"));
//		params.put("vpc_id", (String) server.get("vpc_id"));
//		params.put("subnet_id", (String) server.get("subnet_id"));
//		params.put("public_ip", ((String) server.get("public_ip")).equals("是"));
//		params.put("bandwidth", server.get("bandwidth"));
//		params.put("security_group", (String) server.get("security_group"));
//		List volumes = new ArrayList<>();
//		Map<String, Object> volume = new HashMap<String, Object>();
//		volume.put("volume_type", (String) server.get("root_volume_type"));
//		volume.put("size", server.get("root_volume_size"));
//		volume.put("name", (String) server.get("root_volume_name"));
//		volumes.add(volume);
//		params.put("volumes", volumes);
//		params.put("backend_address_pool_id", (String) server.get("backend_address_pool_id"));
//	}
//
//	private void paramGcp(Map<String, Object> server, Map<String, Object> params) {
//		params.put("account_id",server.get("account_id"));
//		params.put("region_id", (String) server.get("region_id"));
//		params.put("zone_id", (String) server.get("zone_id"));
//		params.put("name", (String) server.get("name"));
//		params.put("instance_type", (String) server.get("instance_type"));
//		params.put("image", server.get("image"));
//		params.put("num", server.get("num"));
//		params.put("start_index", (String) server.get("start_index"));
//		params.put("root_volume_type", (String) server.get("root_volume_type"));
//		params.put("root_volume_size",server.get("root_volume_size"));
//		params.put("vpc_id", (String) server.get("vpc_id"));
//		params.put("subnet_id", (String) server.get("subnet_id"));
//		params.put("public_ip", ((String) server.get("public_ip")).equals("是"));
//		List volumes = new ArrayList<>();
//		Map<String, Object> volume = new HashMap<String, Object>();
//		volume.put("volume_type", (String) server.get("root_volume_type"));
//		volume.put("size", server.get("root_volume_size"));
//		volume.put("name", (String) server.get("root_volume_name"));
//		volumes.add(volume);
//		params.put("volumes", volumes);
//		params.put("backend_address_pool_id", (String) server.get("backend_address_pool_id"));
//	}
//
//	private void paramAzure(Map<String, Object> server, Map<String, Object> params) {
//		params.put("account_id",server.get("account_id"));
//		params.put("subscription_id", (String) server.get("subscription_id"));
//		params.put("region_id", (String) server.get("region_id"));
//		params.put("name", (String) server.get("name"));
//		params.put("vpc_id", (String) server.get("vpc_id"));
//		params.put("subnet_id", (String) server.get("subnet_id"));
//		params.put("instance_type", (String) server.get("instance_type"));
//		params.put("security_group", (String) server.get("security_group"));
//		params.put("public_ip", ((String) server.get("public_ip")).equals("是"));
//		params.put("image", server.get("image"));
//		params.put("root_volume_type", (String) server.get("root_volume_type"));
//		params.put("root_volume_size",server.get("root_volume_size"));
//		params.put("resource_group_name", (String) server.get("resource_group_name"));
//		params.put("num", server.get("num"));
//		params.put("start_index", (String) server.get("start_index"));
//		params.put("backend_address_pool_id", (String) server.get("backend_address_pool_id"));
//		List volumes = new ArrayList<>();
//		Map<String, Object> volume = new HashMap<String, Object>();
//		volume.put("volume_type", (String) server.get("root_volume_type"));
//		volume.put("size", server.get("root_volume_size"));
//		volume.put("ebs_device_name", "ebs_device_name(系统默认)");
//		volumes.add(volume);
//		params.put("volumes", volumes);
//	}
//
//	private void paramAliyun(Map<String, Object> server, Map<String, Object> params) {
//		params.put("account_id",server.get("account_id"));
//		params.put("region_id", (String) server.get("region_id"));
//		params.put("image", server.get("image"));
//		params.put("name", (String) server.get("name"));
//		params.put("instance_type", (String) server.get("instance_type"));
//		params.put("root_volume_type", (String) server.get("root_volume_type"));
//		params.put("root_volume_size",server.get("root_volume_size"));
//		
//		List volumes = new ArrayList<>();
//		Map<String, Object> volume = new HashMap<String, Object>();
//		volume.put("volume_type", (String) server.get("root_volume_type"));
//		volume.put("size", server.get("root_volume_size"));
//		
//		volume.put("name", (String) server.get("root_volume_name"));
//		volumes.add(volume);
//		params.put("volumes", volumes);
//		
//		params.put("start_index", (String) server.get("start_index"));
//		params.put("num", server.get("num"));
//		params.put("period", server.get("period"));
//		params.put("vpc_id", (String) server.get("vpc_id"));
//		params.put("subnet_id", (String) server.get("subnet_id"));
//		params.put("public_ip", ((String) server.get("public_ip")).equals("是"));
//		params.put("bandwidth", server.get("bandwidth"));
//		params.put("security_group", (String) server.get("security_group"));
//		params.put("backend_address_pool_id", (String) server.get("backend_address_pool_id"));
//		params.put("auto_renew", server.get("auto_renew"));
//	}
//	
//	
//}
