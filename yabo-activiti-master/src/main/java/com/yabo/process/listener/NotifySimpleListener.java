package com.yabo.process.listener;


import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.PvmActivity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.activiti.engine.task.IdentityLink;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.ObjectUtils;




import com.yabo.configuration.ConfigurationPrestrain;


import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.FormService;
import com.yabo.process.service.GroupService;

import com.yabo.process.service.UserGroupRelationService;

import com.yabo.system.entity.ConfigurationEntity;
import com.yabo.system.entity.UserEntity;

import com.yabo.system.service.ConfigurationService;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.MongoUtil;
import com.yabo.util.NotifyNodeUtil;
import com.yabo.util.NotifyStringUtil;


public class NotifySimpleListener implements TaskListener {

	private Logger logger = LoggerFactory.getLogger(getClass());

	UserService userService = ApplicationContextUtil.getObject(UserService.class);
	GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
	FormService formService = ApplicationContextUtil.getObject(FormService.class);
	StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
	UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
	HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
	ConfigurationService configurationService = ApplicationContextUtil.getObject(ConfigurationService.class);


	private Expression targetCode;


	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask) {
//		//	String typeV = type==null?"":(String) type.getValue(delegateTask);
//		//	String chatCodeValue = chatCode==null?"":(String) chatCode.getValue(delegateTask);
//		String targetCodeValue = targetCode==null?"":(String) targetCode.getValue(delegateTask);
//		//logger.info("------" + "typeV" + ":" +typeV);
//		//logger.info("------" + "chatCodeValue" + ":" +chatCodeValue);
//		logger.info("------" + "targetCodeValue" + ":" +targetCodeValue);
//
//
//		Boolean mongoIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.mongo.open")?StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.mongo.open"))?false:Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.mongo.open")):false;
//
//
//		TaskEntity task = (TaskEntity)delegateTask;
//
//		Map<String, Object> msgContent = getMessageContent(task);
//
//		String notifyUrl = ConfigurationPrestrain.configurations.get("task.notify.url")+"?processInstanceId="+delegateTask.getProcessInstanceId();
//
//		String content = (String) msgContent.get("content");//通知消息
//
//		String uploadPath = msgContent.containsKey("uploadPath")?ObjectUtils.isEmpty(msgContent.get("uploadPath"))?"":(String) msgContent.get("uploadPath"):"";
//
//
//		//	logger.info("------" + "mongoIsOpen" + ":" +mongoIsOpen);
//		if(mongoIsOpen) {
//			String msg = content + "审批链接:"+notifyUrl;
//			String tc_str = ConfigurationPrestrain.configurations.get(targetCodeValue);
//
//			if(StringUtils.isEmpty(tc_str)) {
//				tc_str=getMangoValue(targetCodeValue);
//			}
//			logger.info("------" + "tc_str" + ":" +tc_str);
//			if(StringUtils.isEmpty(tc_str)) throw new RuntimeException(targetCodeValue+"配置值未设置！");
//			String[] tc_Array=tc_str.split(",");//可能同时发送消息到多个群中，如果多个群，id用逗号隔开
//			for(String tc:tc_Array) {
//				MongoUtil.sendMsg(msg, tc, "2");
//				if(StringUtils.isNotBlank(uploadPath)) {
//					String[] filePaths = uploadPath.split(",");
//					for(String filePath: filePaths) {
//						if(filePath.toLowerCase().endsWith(".jpg") || filePath.toLowerCase().endsWith(".jpeg") || filePath.toLowerCase().endsWith(".png") || filePath.toLowerCase().endsWith(".gif")) {
//							MongoUtil.sendPic(filePath, tc, "2");
//						}else {
//							MongoUtil.sendDoc(filePath, tc, "2");
//						}
//					}
//
//				}
//			}
//		}


	}

	/**
	 * 获取消息发送内容
	 * @param delegateTask
	 * @return
	 */
	public Map<String, Object> getMessageContent(TaskEntity task) {
		Map<String, Object> result = new HashMap<String, Object>();

		ExecutionEntity execution = task.getExecution();

		List<IdentityLinkEntity> idls= task.getProcessInstance().getIdentityLinks();

		String assignee = task.getAssignee();
		Set<IdentityLink> identitys = task.getCandidates();

		Set<String> cUsers = new HashSet<String>();
		Set<String> gids = groupService.getAll().parallelStream().map(GroupEntity::getId).collect(Collectors.toSet());
		Set<String> uids = userService.getAll().parallelStream().map(UserEntity::getId).collect(Collectors.toSet());
		Set<String> candidateGroupIds = new HashSet<String>();
		Set<String> taskUserIds = new HashSet<String>();
		for(IdentityLink identity:identitys) {
			if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
				Optional<UserEntity> cUser = userService.findById(identity.getUserId());
				taskUserIds.add(identity.getUserId());
				if(cUser.isPresent()) cUsers.add(cUser.get().getName());
			}
			if(StringUtils.isNotEmpty(identity.getGroupId())) {
				String groupId = identity.getGroupId();
				Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
				candidateGroupIds.add(groupId);
//					groupNames = ugs.parallelStream().filter(ug->gids.contains(ug.getGroupId())).map(ug->groupService.findById(ug.getGroupId()).getGroupName()).collect(Collectors.toSet());

				Set<UserEntity> users = ugs.parallelStream().filter(ug->uids.contains(ug.getUserId())).map(ug->userService.findById(ug.getUserId()))
						.filter(user->user.isPresent())
						.map(user->user.get())
						.collect(Collectors.toSet());
				users.forEach(user->{
					if(!StringUtils.equals(user.getId(), assignee)) {
						taskUserIds.add(user.getId());
						cUsers.add(user.getName());
					}
				});
			}
		}
		Set<String> groupNames = candidateGroupIds.parallelStream().filter(cgid->gids.contains(cgid)).map(gid->groupService.findById(gid).getGroupName()).collect(Collectors.toSet());
		Map<String, VariableInstance> exeMap = execution.getVariableInstances();
		VariableInstance title = exeMap.get("processTitle");//流程名称
		ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
		String processName = processDefinition.getName();

		if(title!=null && StringUtils.isNotBlank(title.getTextValue())) {
			processName+="-"+title.getTextValue();
		}
		String gNames = String.join(",", groupNames);
		StringBuilder strBuilder = new StringBuilder();
		for(IdentityLinkEntity il: idls) {
			if(il.getType().equals("starter")) {
				String starterId = il.getUserId();
				Optional<UserEntity> startUser = userService.findById(starterId);
				strBuilder.append("流程申请人：");
				strBuilder.append(startUser.map(UserEntity::getName).orElse(""));
				strBuilder.append("\n");
			}
		}

		strBuilder.append("流程名称：");
		strBuilder.append(processName);

		strBuilder.append("\n");
		strBuilder.append("当前任务节点：");
		if(StringUtils.isNotBlank(gNames)) {
			strBuilder.append(task.getName());
//				strBuilder.append(delegateTask.getName()+"  ("+gNames+")");
		}else {
			strBuilder.append(task.getName());
		}
		strBuilder.append("\n");

		List<PvmTransition> transitions = execution.getActivity().getIncomingTransitions();
		List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(transitions, exeMap, task.getProcessInstanceId());

		for(PvmActivity source: sources) {//开始，调整

			if(exeMap.containsKey("category")) {
				NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("category"), "平台：");
			}

		}

		strBuilder.append("-----------------------------------------------------------------");
		strBuilder.append("\n");

		String content = strBuilder.toString();

		result.put("userIds", taskUserIds);
		result.put("content", content);
		return result;
	}

	private String getMangoValue(String targetCodeValue) {
		ConfigurationEntity configurationEntity=configurationService.findByCode(targetCodeValue);
		if(configurationEntity!=null) {
			return  configurationEntity.getValue();
		}
		return null;
	}
}
