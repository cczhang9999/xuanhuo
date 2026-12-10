package com.yabo.process.listener.domain.online;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSONArray;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.DomainOnlineEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.DomainOnlineService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;

public class DomainOnlineListener implements ExecutionListener {
	Logger logger = LoggerFactory.getLogger(this.getClass());
	/**
	 * 调用第三方接口获取下线域名所属项目及标签，标签类型，插入数据库，方便展示
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		DomainOnlineService domainOnlineService = ApplicationContextUtil.getObject(DomainOnlineService.class);
		ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
		UserService userService = ApplicationContextUtil.getObject(UserService.class);
		new Thread(() -> {
			try {
				Thread.sleep(7000);//延迟读取
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			String processInstanceId = execution.getProcessInstanceId();
			Map<String, VariableInstance> map = execution.getVariableInstances();
			String userId = map.get("userId") == null ? null : map.get("userId").getTextValue();
			String domainList = "";
			//String remark = map.get("sourceRemark") == null ? "" : map.get("sourceRemark").getTextValue();
			Optional<UserEntity> user = userService.findById(userId);
			ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
			// 设置流程启动表单参数
			String detail = processApplyEntity.getDetail();
			List<Object> detailJson = JSONArray.parseArray(detail);
			if (detailJson.size() == 1) {
				@SuppressWarnings("unchecked")
				List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson.get(0);// 开始节点
				for (Map<String, Object> mapDetail : detailListMap) {
					// 获取发布项目信息
					if ("domainList".equals(mapDetail.get("id"))) {// 获取发布项目信息
						domainList = mapDetail.get("children").toString();
						break;
					}
				}
				List<Object> childrenJson = JSONArray.parseArray(domainList);
				Date date = new Date();// 统一时间
				List<DomainOnlineEntity> domainOnlineList = new ArrayList<DomainOnlineEntity>();
				for (int i = 0; i < childrenJson.size(); i++) {
					@SuppressWarnings("unchecked")
					List<Map<String, Object>> childrenlListMap = (List<Map<String, Object>>) childrenJson.get(i);// 开始节点
					String domainType = "";
					String project = "";
					String tag = "";
					String domain = "";
					for (int j = 0; j < childrenlListMap.size(); j++) {
						String id = childrenlListMap.get(j).get("id").toString();
						if ("domainType".equals(id)) {
							domainType = childrenlListMap.get(j).get("value") == null ? ""
									: childrenlListMap.get(j).get("value").toString();
						}
						if ("domainTagBelong".equals(id)) {
							project = childrenlListMap.get(j).get("label") == null ? ""
									: childrenlListMap.get(j).get("label").toString();
						}
						if ("domainUse".equals(id)) {
							tag = childrenlListMap.get(j).get("label") == null ? ""
									: childrenlListMap.get(j).get("label").toString();
						}
						if ("domainKey".equals(id)) {
							domain = childrenlListMap.get(j).get("value") == null ? ""
									: childrenlListMap.get(j).get("value").toString();
						}
					}
					String[] domains = domain.replaceAll(" ", ",").replaceAll("[\\t\\n\\r]", ",").replaceAll("，", ",")
							.split(",");
					for (String domainStr : domains) {
						if (StringUtils.isNotBlank(domainStr)&&!"all".equals(domainStr)) {
							DomainOnlineEntity domainOnline = new DomainOnlineEntity();
							domainOnline.setDomain(domainStr);
							domainOnline.setDomainType(domainType);
							domainOnline.setOnlineTime(date);
							domainOnline.setProcessInstanceId(processInstanceId);
							domainOnline.setProject(project);
							domainOnline.setRemark("");
							domainOnline.setStatus(ProcessStatusConstant.PROCESSING);
							domainOnline.setTag(tag);
							domainOnline.setUserName(user.map(UserEntity::getName).orElse(""));
							domainOnline.setUserId(userId);
							domainOnlineList.add(domainOnline);
						}
					}
				}

				if (domainOnlineList.size() > 0) {
					domainOnlineService.batchInsert(domainOnlineList);
				}
				domainOnlineList=null;
			}

		}).start();
	}
}
