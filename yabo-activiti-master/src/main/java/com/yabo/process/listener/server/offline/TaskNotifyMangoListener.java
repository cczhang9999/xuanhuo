package com.yabo.process.listener.server.offline;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.pengrad.telegrambot.TelegramBot;
import com.yabo.util.TelegramBotUtil;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.activiti.engine.task.IdentityLink;
import org.apache.commons.lang3.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;


import com.yabo.configuration.ConfigurationPrestrain;


import com.yabo.process.entity.UserGroupRelationEntity;

import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;

import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.NotifyStringUtil;


public class TaskNotifyMangoListener implements TaskListener {

    private Expression targetCode;


    /**
     *
     */
    private static final long serialVersionUID = 1L;

    @Override
    public void notify(DelegateTask delegateTask) {
        Boolean mongoIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.mongo.open") ? StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.mongo.open")) ? false : Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.mongo.open")) : false;
        if (mongoIsOpen) {

            UserService userService = ApplicationContextUtil.getObject(UserService.class);
            UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);

            String targetCodeValue = targetCode == null ? "" : (String) targetCode.getValue(delegateTask);

            TaskEntity task = (TaskEntity) delegateTask;
            ExecutionEntity execution = task.getProcessInstance();
            List<IdentityLinkEntity> idls = execution.getIdentityLinks();

            Set<String> userEmails = new HashSet<String>();

            String assignee = delegateTask.getAssignee();
            Set<IdentityLink> identitys = delegateTask.getCandidates();

            Set<String> cUsers = new HashSet<String>();
            for (IdentityLink identity : identitys) {
                if (StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
                    Optional<UserEntity> cUser = userService.findById(identity.getUserId());
                    if (cUser.isPresent()) {
                        cUsers.add(cUser.get().getName());
                        if (!userEmails.contains(cUser.get().getEmail()) && StringUtils.isNotBlank(cUser.get().getEmail())) {
                            userEmails.add(cUser.get().getEmail());
                        }
                    }

                }
                if (StringUtils.isNotEmpty(identity.getGroupId())) {
                    String groupId = identity.getGroupId();
                    Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
                    Set<UserEntity> users = ugs.parallelStream().map(ug -> userService.findById(ug.getUserId())).filter(user -> user.isPresent()).map(user -> user.get()).collect(Collectors.toSet());
                    users.forEach(user -> {
                        if (!StringUtils.equals(user.getId(), assignee))
                            cUsers.add(user.getName());
                        if (!userEmails.contains(user.getEmail()) && StringUtils.isNotBlank(user.getEmail())) {
                            userEmails.add(user.getEmail());
                        }
                    });
                }
            }

            Map<String, VariableInstance> exeMap = execution.getVariableInstances();
            VariableInstance title = exeMap.get("processTitle");//流程名称
            ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
            String processName = processDefinition.getName();
            if (title != null && StringUtils.isNotBlank(title.getTextValue()))
                processName += "-" + title.getTextValue();
            StringBuilder strBuilder = new StringBuilder();
            for (IdentityLinkEntity il : idls) {
                if (il.getType().equals("starter")) {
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
            strBuilder.append("流程编号：");
            strBuilder.append(delegateTask.getProcessInstanceId());
            strBuilder.append("\n");
            strBuilder.append("当前任务节点：");
            strBuilder.append(delegateTask.getName());
            strBuilder.append("\n");
            strBuilder.append("-----------------------------------------------------------------");
            strBuilder.append("\n");
            if (StringUtils.isNoneBlank(assignee)) {
                strBuilder.append("当前任务受理人：");
                Optional<UserEntity> user = userService.findById(assignee);
                if (user.isPresent()) {
                    if (!userEmails.contains(user.get().getEmail()) && StringUtils.isNotBlank(user.get().getEmail())) {
                        userEmails.add(user.get().getEmail());
                    }
                    strBuilder.append("@");
                    strBuilder.append(user.get().getName());
                }

                strBuilder.append("\n");
            }

            if (identitys.size() > 0)
                strBuilder.append("当前任务候选人：");

            if (cUsers.size() > 0) {
                String userStr = StringUtils.join(cUsers, ",@");
                strBuilder.append("@");
                strBuilder.append(userStr);
                strBuilder.append("\n");
            }
            strBuilder.append("--------------------------表单信息--------------------------");
            strBuilder.append("\n");
            VariableInstance details = exeMap.get("details");//机器列表
            VariableInstance offlineTime = exeMap.get("offlineTime");//服务器下线时间
            VariableInstance isOuter = exeMap.get("isOuter");//是否走外部审批
            VariableInstance isRoom = exeMap.get("isRoom");//是否是机房机器
            VariableInstance project = exeMap.get("project");//所属项目
            VariableInstance remark = exeMap.get("sourceRemark");//备注

            strBuilder.append("机器列表：");
            strBuilder.append("|");
            strBuilder.append("\n");
            if (details != null && !"null".equals(details.getTextValue()) && StringUtils.isNotBlank(details.getTextValue())) {
                JSONArray arr = JSON.parseArray(details.getTextValue());
                for (Object obj : arr) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> listMap = (List<Map<String, Object>>) obj;
                    listMap.stream().forEach(map -> {
                        NotifyStringUtil.appendStr(strBuilder, map, "domainName", "服务器主机名：");
                        NotifyStringUtil.appendStr(strBuilder, map, "innerIP", "服务器内网IP：");
                        NotifyStringUtil.appendStr(strBuilder, map, "outerIP", "服务器外网IP：");
                        NotifyStringUtil.appendStr(strBuilder, map, "remark", "备注：");
                    });
                    strBuilder.append("************\n");
                }
            }

            strBuilder.append("|");
            NotifyStringUtil.appendStr(strBuilder, project, "所属项目：");
            NotifyStringUtil.appendStr(strBuilder, isOuter, "是否走外部审批：");
            NotifyStringUtil.appendStr(strBuilder, offlineTime, "服务器下线时间：");
            NotifyStringUtil.appendStr(strBuilder, isRoom, "是否是机房机器：");
            NotifyStringUtil.appendStr(strBuilder, remark, "备注：");
            strBuilder.append("\n");
            strBuilder.append("-----------------------------------------------------------------");
            strBuilder.append("\n");


            String notifyUrl = ConfigurationPrestrain.configurations.get("task.notify.url") + "?processInstanceId=" + delegateTask.getProcessInstanceId();
//		strBuilder.append("<a href=\""+notifyUrl+"\">任务审批链接</a>");
            String contents = strBuilder.toString();
//
            Boolean telegramIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.telegram.open") ? StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.telegram.open")) ? false : Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.telegram.open")) : false;

//		if(mongoIsOpen) {
//			String msg = contents + "审批链接:"+notifyUrl;
//			String tc_str =targetCodeValue;
//
//
//			if(StringUtils.isEmpty(tc_str)) throw new RuntimeException(targetCodeValue+"配置值未设置！");
//			String[] tc_Array=tc_str.split(",");//可能同时发送消息到多个群中，如果多个群，id用逗号隔开
//			for(String tc:tc_Array) {
//				//屏蔽mango
////				MongoUtil.sendMsg(msg, tc, "2");
//			}
        }
        //飞机号
//		String telegramToken = ConfigurationPrestrain.configurations.get("telegram.bot.token")==null?"": ConfigurationPrestrain.configurations.get("telegram.bot.token");
//		long chatId = ConfigurationPrestrain.configurations.get("app.online.yabo.task.telegram.bot.chatId")==null?0L:Long.valueOf(ConfigurationPrestrain.configurations.get("app.online.yabo.task.telegram.bot.chatId"));
//		TelegramBot bot = TelegramBotUtil.getBot(telegramToken);
//
//		if(telegramIsOpen){
//			String msg = contents + "审批链接:"+notifyUrl;
//			TelegramBotUtil.sendMessage(bot, chatId, msg);
//		}

    }


}
