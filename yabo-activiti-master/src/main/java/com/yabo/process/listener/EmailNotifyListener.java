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
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.PvmActivity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.activiti.engine.task.IdentityLink;
import org.apache.commons.lang3.StringUtils;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.EmailContentEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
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

public class EmailNotifyListener implements TaskListener {
//	private Logger logger = LoggerFactory.getLogger(this.getClass());
	
	GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
	UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
	UserService userService = ApplicationContextUtil.getObject(UserService.class);
	FormService formService = ApplicationContextUtil.getObject(FormService.class);
	EmailContentService emailContentService = ApplicationContextUtil.getObject(EmailContentService.class);
	MailService mailService = ApplicationContextUtil.getObject(MailService.class);
	HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask) {
		
		
		TaskEntity task = (TaskEntity)delegateTask;
		
		ExecutionEntity execution = task.getExecution();
		String processDefinitionKey = execution.getProcessDefinitionKey();
		
		List<IdentityLinkEntity> idls= task.getProcessInstance().getIdentityLinks();
		
		Set<String> userEmails = new HashSet<String>();
		
		String assignee = delegateTask.getAssignee();
		Set<IdentityLink> identitys = delegateTask.getCandidates();
		
		List<GroupEntity> groups = groupService.findByModelKey(processDefinitionKey);
		if(groups.size()>0) {
			userEmails = groups.parallelStream().map(g->userGroupRelationService.findByGroupId(g.getId())).flatMap(ugs->ugs.stream().map(ug->userService.findById(ug.getUserId())))
					.filter(user->user.isPresent()).map(user->user.get())
					.map(UserEntity::getEmail).filter(email->StringUtils.isNotBlank(email)).collect(Collectors.toSet());
		}
		
		Set<String> cUsers = new HashSet<String>();
		Set<String> groupNames = new HashSet<String>();
		for(IdentityLink identity:identitys) {
			if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
				Optional<UserEntity> cUser = userService.findById(identity.getUserId());
				if(cUser.isPresent()) cUsers.add(cUser.get().getName());
			}
			if(StringUtils.isNotEmpty(identity.getGroupId())) {
				String groupId = identity.getGroupId();
				Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
				Set<String> gids = groupService.getAll().parallelStream().map(GroupEntity::getId).collect(Collectors.toSet());
				groupNames = ugs.parallelStream().filter(ug->gids.contains(ug.getGroupId())).map(ug->groupService.findById(ug.getGroupId()).getGroupName()).collect(Collectors.toSet());
				Set<String> uids = userService.getAll().parallelStream().map(UserEntity::getId).collect(Collectors.toSet());
				Set<UserEntity> users = ugs.parallelStream().filter(ug->uids.contains(ug.getUserId()))
						.map(ug->userService.findById(ug.getUserId())).filter(user->user.isPresent()).map(user->user.get()).collect(Collectors.toSet());
				
				users.forEach(user->{
					if(!StringUtils.equals(user.getId(), assignee))
						cUsers.add(user.getName());
				});
			}
		}
		EmailContentEntity email = new EmailContentEntity();
		email.setProcessInstanceId(delegateTask.getProcessInstanceId());
		email.setNodeId(delegateTask.getTaskDefinitionKey());
		StringBuilder emailContentBuilder = new StringBuilder("<html>");
		
		emailContentBuilder.append("<table border=\"1\" style=\"width:100%;border-collapse:collapse;font-size:14px;\">");
		emailContentBuilder.append("<tbody>");
		
		Map<String, VariableInstance> exeMap = execution.getVariableInstances();
		VariableInstance title = exeMap.get("processTitle");//流程名称
		ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
		String processName = processDefinition.getName();
		
		List<PvmTransition> transitions = execution.getActivity().getIncomingTransitions();
		
		String lastEmailContent = "";
		
		List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(transitions, exeMap, delegateTask.getProcessInstanceId());
		
		for(PvmActivity source: sources) {//开始，调整
			//查询最后发送的节点内容为上一级审批邮件内容（如果存在）
			
			boolean flag = false;//判断是否第一次进入会签节点
			FormEntity form = formService.findByModelKeyAndNodeId(processDefinitionKey,source.getId());
			
			List<EmailContentEntity> emailContents = emailContentService.findByProcessInstanceIdAndNodeIdOrderByCreateTimeDesc(delegateTask.getProcessInstanceId(), source.getId());
			if(emailContents.size()>0) lastEmailContent = emailContents.get(0).getContent();//最新那条记录
			List<HistoricTaskInstance> historyTasks = historyService.createHistoricTaskInstanceQuery().processInstanceId(delegateTask.getProcessInstanceId()).taskDefinitionKey(source.getId()).orderByTaskCreateTime().desc().list();
			
			if("sequential".equals(execution.getActivity().getProperty("multiInstance"))) {//当前会签节点,获取当前自己节点已发送的邮件
				List<EmailContentEntity> emailContentsq = emailContentService.findByProcessInstanceIdAndNodeIdOrderByCreateTimeDesc(delegateTask.getProcessInstanceId(), task.getTaskDefinitionKey());
				historyTasks = historyService.createHistoricTaskInstanceQuery().processInstanceId(delegateTask.getProcessInstanceId()).taskDefinitionKey(task.getTaskDefinitionKey()).orderByTaskCreateTime().desc().list();
				if(emailContentsq.size()>0) {
					lastEmailContent = emailContentsq.get(0).getContent();//最新那条记录
					form = formService.findByModelKeyAndNodeId(processDefinitionKey, task.getTaskDefinitionKey());
				}else {
					flag = true;
				}
			}
			
			String gNames = String.join(",", groupNames);
			
			if("startEvent".equals(source.getProperty("type")) && flag) {//第一次进入会签节点，且上一次节点是开始节点|注意：排除调整申请
				emailContentBuilder = EmailHtmlUtil.oneCell(emailContentBuilder, processName);
				
				if(title!=null && StringUtils.isNotBlank(title.getTextValue())) {
					emailContentBuilder = EmailHtmlUtil.twoCell(emailContentBuilder, "流程标题", title.getTextValue());
				}
				
				for(IdentityLinkEntity il: idls) {
					if(il.getType().equals("starter")) {
						String starterId = il.getUserId();
						Optional<UserEntity> startUser = userService.findById(starterId);
						
						emailContentBuilder = EmailHtmlUtil.twoCell(emailContentBuilder, "流程申请人", startUser.map(UserEntity::getName).orElse(""));
					}
				}
				
				emailContentBuilder = EmailHtmlUtil.fourCell(emailContentBuilder, "流程编号", delegateTask.getProcessInstanceId(), "当前任务节点", delegateTask.getName());
				
				if(StringUtils.isNotBlank(gNames)) {
					emailContentBuilder = EmailHtmlUtil.twoCell(emailContentBuilder, "审批任务组", gNames);
				}
				
				if(StringUtils.isNoneBlank(assignee)) {
					Optional<UserEntity> user = userService.findById(assignee);
					if(user.isPresent() && !userEmails.contains(user.get().getEmail()) && StringUtils.isNotBlank(user.get().getEmail())) {
						userEmails.add(user.get().getEmail());
					}
					
					emailContentBuilder = EmailHtmlUtil.twoCell(emailContentBuilder, "当前任务受理人", user.map(UserEntity::getName).orElse(""));
				}
				
				if(cUsers.size()>0) {
					emailContentBuilder = EmailHtmlUtil.twoCell(emailContentBuilder, "当前任务候选人", StringUtils.join(cUsers, ","));
				}
				
				EmailHtmlUtil.oneRedCell(emailContentBuilder, "流程表单内容");
			}else {
				emailContentBuilder = EmailHtmlUtil.fourCell(emailContentBuilder, "流程编号", delegateTask.getProcessInstanceId(), "当前任务节点", delegateTask.getName());
				
				if(StringUtils.isNotBlank(gNames)) {
					emailContentBuilder = EmailHtmlUtil.twoCell(emailContentBuilder, "审批任务组", gNames);
				}
				
				if(StringUtils.isNoneBlank(assignee)) {
					Optional<UserEntity> user = userService.findById(assignee);
					if(user.isPresent() && !userEmails.contains(user.get().getEmail()) && StringUtils.isNotBlank(user.get().getEmail())) {
						userEmails.add(user.get().getEmail());
					}
					
					emailContentBuilder = EmailHtmlUtil.twoCell(emailContentBuilder, "当前任务受理人", user.map(UserEntity::getName).orElse(""));
				}
				
				if(cUsers.size()>0) {
					emailContentBuilder = EmailHtmlUtil.twoCell(emailContentBuilder, "当前任务候选人", StringUtils.join(cUsers, ","));
				}
				
				EmailHtmlUtil.oneRedCell(emailContentBuilder, "上一环节审批信息");
				if(historyTasks.size()>0) {
					String userId = historyTasks.get(0).getAssignee();
					Optional<UserEntity> user = userService.findById(userId);
					String userName = user.map(UserEntity::getName).orElse("");
					EmailHtmlUtil.twoCell(emailContentBuilder, "上一环节任务审批人", userName);
				}
			}
			
			
			JSONArray arr = form==null?new JSONArray():JSONArray.parseArray(form.getConfiguration());
			String tempTitle = "";
			VariableInstance tempValue = null;
			int n = 0;
			for(Object obj: arr) {
				n++;
				JSONObject json = (JSONObject)obj;
				
				if(json.getBooleanValue("textarea")) {//如果是文本域，占用一行，文本域之前有孤立单位，点四格一行
					if(StringUtils.isNotBlank(tempTitle) && tempValue!=null) {
						emailContentBuilder = EmailHtmlUtil.fourCell(emailContentBuilder, tempTitle, tempValue, "", null);
					}
					emailContentBuilder = EmailHtmlUtil.twoCell(emailContentBuilder, (String) json.get("name"), exeMap.get((String) json.get("idField")));
					tempTitle = "";
					tempValue = null;
				}else if("upload".equals(json.get("type")) || "attachFile".equals(json.get("type"))){//忽略
					continue;
				}else {//如果是非文本元素，两个占用一行
					if(StringUtils.isNotBlank(tempTitle) && tempValue!=null) {//满两行
						emailContentBuilder = EmailHtmlUtil.fourCell(emailContentBuilder, tempTitle, tempValue, (String) json.get("name"), exeMap.get((String) json.get("idField")));
						tempTitle = "";
						tempValue = null;
					}else {//不满两行
						if(n==arr.size()) {
							emailContentBuilder = EmailHtmlUtil.fourCell(emailContentBuilder, tempTitle, tempValue, (String) json.get("name"), exeMap.get((String) json.get("idField")));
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
		try {
			
			String sendEmailContent = StringUtils.isBlank(lastEmailContent)?emailContentBuilder.toString():lastEmailContent+"\n    \n"+emailContentBuilder.toString();
//			VariableInstance uploadInstance = exeMap.containsKey("upload")?exeMap.get("upload"):null;
//			String filePath = null==uploadInstance || "null".equals(uploadInstance.getTextValue())?"":uploadInstance.getTextValue();
//			if(StringUtils.isNotBlank(filePath)) {
//				mailService.sendAttachmentsMail(processName+"-"+title.getTextValue(), sendEmailContent, filePath, to);
//			}else {
				mailService.sendHtmlMail(to, processName+"-"+title.getTextValue(), sendEmailContent);
//			}
			
			email.setContent(sendEmailContent);
			email.setSuccess(true);
		}catch(Exception e) {
			email.setSuccess(false);
			email.setException(e.getMessage());
		}
		email.setCreateTime(LocalDateTime.now());
		emailContentService.save(email);//保存发送出去的邮件实体
	}

}
