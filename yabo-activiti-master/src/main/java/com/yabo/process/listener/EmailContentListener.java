package com.yabo.process.listener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.PvmActivity;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ObjectUtils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.EmailContentEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.EmailContentService;
import com.yabo.process.service.FormService;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.MailService;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.EmailHtmlUtil;
import com.yabo.util.NotifyNodeUtil;

public class EmailContentListener implements ExecutionListener {
	ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
	FormService formService = ApplicationContextUtil.getObject(FormService.class);
	GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
	UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
	UserService userService = ApplicationContextUtil.getObject(UserService.class);
	MailService mailService = ApplicationContextUtil.getObject(MailService.class);
	EmailContentService emailContentService = ApplicationContextUtil.getObject(EmailContentService.class);
	HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		ExecutionEntity exe = (ExecutionEntity)execution;
		String processInstanceId = execution.getProcessInstanceId();
		List<ActLogEntity> actLogs = actLogService.findByProcessInstanceIdOrderByOperateTimeAsc(processInstanceId);
		
		StringBuilder emailContentBuilder = new StringBuilder("<html>");
		emailContentBuilder.append("<table border=\"1\" style=\"width:100%;border-collapse:collapse;font-size:14px;\">");
		emailContentBuilder.append("<tbody>");
		
		ProcessDefinitionImpl processDefinition = exe.getProcessDefinition();
		String processName = processDefinition.getName();
		
		Set<String> userEmails = new HashSet<String>();
		List<GroupEntity> groups = groupService.findByModelKey(exe.getProcessDefinitionKey());
		//添加流程审批人邮箱
		if(groups.size()>0) {
			userEmails = groups.parallelStream().map(g->userGroupRelationService.findByGroupId(g.getId()))
					.flatMap(ugs->ugs.stream().map(ug->userService.findById(ug.getUserId()))).filter(u->u.isPresent())
					.map(u->u.get())
					.map(UserEntity::getEmail).filter(email->StringUtils.isNotBlank(email)).collect(Collectors.toSet());
		}
		
		Map<String, VariableInstance> exeMap = execution.getVariableInstances();
		VariableInstance title = exeMap.get("processTitle");//流程名称
		EmailHtmlUtil.oneCell(emailContentBuilder, processName);
		if(title!=null && StringUtils.isNotBlank(title.getTextValue())) {
			EmailHtmlUtil.twoCell(emailContentBuilder, "流程标题", title.getTextValue());
		}
		EmailHtmlUtil.twoCell(emailContentBuilder, "流程编号", processInstanceId);
		for(ActLogEntity actLog: actLogs) {
			FormEntity form = formService.findByModelKeyAndNodeId(exe.getProcessDefinitionKey(),actLog.getTaskDefinitionKey());
			JSONArray arr = JSONObject.parseArray(actLog.getDetail());
			for(Object obj: arr) {
				JSONObject map = (JSONObject)obj;
				if(map.containsKey("status")) {
					Optional<UserEntity> user = userService.findById(actLog.getUserId());
					if(user.isPresent()) {
						userEmails.add(user.get().getEmail());//添加申请者邮件地址
						
						EmailHtmlUtil.oneRedCell(emailContentBuilder, map.getString("status"));
						if(StringUtils.equals(map.getString("status"), "开始")) {
							EmailHtmlUtil.twoCell(emailContentBuilder, "任务申请人", user.get().getName());
						}else {
							EmailHtmlUtil.twoCell(emailContentBuilder, "任务审批人", user.get().getName());
						}
					}
				}
			}
			
			JSONArray formArr = form==null?new JSONArray():JSONArray.parseArray(form.getConfiguration());
			int n = 0;
			String tempTitle = "";
			String tempValue = "";
			for(Object obj: formArr) {
				n++;
				JSONObject json = (JSONObject)obj;
				
				if(json.getBooleanValue("textarea")) {//如果是文本域，占用一行，文本域之前有孤立单位，点四格一行
					if(StringUtils.isNotBlank(tempTitle) && tempValue!=null) {
						EmailHtmlUtil.fourCell(emailContentBuilder, tempTitle, tempValue, "", "");
					}
					EmailHtmlUtil.twoCell(emailContentBuilder, (String) json.get("name"), searchValueInArray(arr, (String) json.get("idField")));
					tempTitle = "";
					tempValue = null;
				}else if("upload".equals(json.get("type")) ||"attachFile".equals(json.get("type"))){//忽略
					continue;
				}else {//如果是非文本元素，两个占用一行
					if(StringUtils.isNotBlank(tempTitle) && tempValue!=null) {//满两行
						EmailHtmlUtil.fourCell(emailContentBuilder, tempTitle, tempValue, (String) json.get("name"), searchValueInArray(arr, (String) json.get("idField")));
						tempTitle = "";
						tempValue = null;
					}else {//不满两行
						if(n==arr.size()) {
							EmailHtmlUtil.fourCell(emailContentBuilder, tempTitle, tempValue, (String) json.get("name"), searchValueInArray(arr, (String) json.get("idField")));
						}else {
							tempTitle = (String) json.get("name");
							tempValue = searchValueInArray(arr, (String) json.get("idField"));
						}
					}
				}
			}
		}
		
		//拼接最后一个接点的消息
		ExecutionEntity exec = (ExecutionEntity)execution;
		List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(exec.getActivity().getIncomingTransitions(), exeMap, processInstanceId);
		
		for(PvmActivity source: sources) {
			List<HistoricTaskInstance> historyTasks = historyService.createHistoricTaskInstanceQuery().processInstanceId(exec.getProcessInstanceId()).taskDefinitionKey(source.getId()).orderByTaskCreateTime().desc().list();
			String userId = historyTasks.get(0).getAssignee();
			Optional<UserEntity> user = userService.findById(userId);
			String userName = user.map(UserEntity::getName).orElse("");
			
			EmailHtmlUtil.oneRedCell(emailContentBuilder, (String)source.getProperty("name"));
			EmailHtmlUtil.twoCell(emailContentBuilder, "任务审批人", userName);
			FormEntity form = formService.findByModelKeyAndNodeId(processDefinition.getKey(),source.getId());
			JSONArray arr = form==null?new JSONArray():JSONArray.parseArray(form.getConfiguration());
			String tempTitle = "";
			VariableInstance tempValue = null;
			int n = 0;
			for(Object obj: arr) {
				n++;
				JSONObject json = (JSONObject)obj;
				
				if(json.getBooleanValue("textarea")) {//如果是文本域，占用一行，文本域之前有孤立单位，点四格一行
					if(StringUtils.isNotBlank(tempTitle) && tempValue!=null) {
						EmailHtmlUtil.fourCell(emailContentBuilder, tempTitle, tempValue, "", null);
					}
					EmailHtmlUtil.twoCell(emailContentBuilder, (String) json.get("name"), exeMap.get((String) json.get("idField")));
					tempTitle = "";
					tempValue = null;
				}else if("upload".equals(json.get("type")) ||"attachFile".equals(json.get("type"))){//忽略
					continue;
				}else {//如果是非文本元素，两个占用一行
					if(StringUtils.isNotBlank(tempTitle) && tempValue!=null) {//满两行
						EmailHtmlUtil.fourCell(emailContentBuilder, tempTitle, tempValue, (String) json.get("name"), exeMap.get((String) json.get("idField")));
						tempTitle = "";
						tempValue = null;
					}else {//不满两行
						if(n==arr.size()) {
							EmailHtmlUtil.fourCell(emailContentBuilder, tempTitle, tempValue, (String) json.get("name"), exeMap.get((String) json.get("idField")));
						}else {
							tempTitle = (String) json.get("name");
							tempValue = exeMap.get((String) json.get("idField"));
						}
					}
				}
			}
		}
		
		emailContentBuilder.append("</tbody>");
		emailContentBuilder.append("</table>");
		
		emailContentBuilder.append("</html>");
		
		String[] to = userEmails.toArray(new String[userEmails.size()]);
		EmailContentEntity email = new EmailContentEntity();
		email.setProcessInstanceId(processInstanceId);
		email.setNodeId("total");
		try {
//			VariableInstance uploadInstance = exeMap.containsKey("upload")?exeMap.get("upload"):null;
//			String filePath = null==uploadInstance || "null".equals(uploadInstance.getTextValue())?"":uploadInstance.getTextValue();
//			if(StringUtils.isNotBlank(filePath)) {
//				mailService.sendAttachmentsMail(processName+"-"+title.getTextValue(), sendEmailContent, filePath, to);
//			}else {
				mailService.sendHtmlMail(to, processName+"-"+title.getTextValue(), emailContentBuilder.toString());
//			}
			
			email.setContent(emailContentBuilder.toString());
			email.setSuccess(true);
		}catch(Exception e) {
			email.setSuccess(false);
			email.setException(e.getMessage());
		}
		email.setCreateTime(LocalDateTime.now());
		emailContentService.save(email);//保存发送出去的邮件实体
	}
	
	private String searchValueInArray(JSONArray arr, String name) {
		for(Object obj: arr) {
			JSONObject map = (JSONObject)obj;
			if(StringUtils.equals((String) map.get("id"), name) && (StringUtils.equals("upload", name) || StringUtils.equals("attachFile", name))) {
				return ObjectUtils.isEmpty(map.get("link"))?"":(String) map.get("link");
			}else if(StringUtils.equals((String) map.get("id"), name)) {
				return ObjectUtils.isEmpty(map.get("value"))?"":StringUtils.equals("true", String.valueOf(map.get("value")))?"是":StringUtils.equals("false", String.valueOf(map.get("value")))?"否":String.valueOf(map.get("value"));
			}
		}
		return "";
	}

}
