package com.yabo.process.listener.fortressAccess;

import com.alibaba.fastjson.JSON;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.InlineKeyboardButton;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.response.SendResponse;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.TelegramTaskEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.TelegramTaskService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.MailService;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.NotifyStringUtil;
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

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class TaskNotifyListener implements TaskListener {

    private Expression notifyType;

    private static final long serialVersionUID = 1L;

    @Override
    public void notify(DelegateTask delegateTask) {

        String typeV = notifyType == null ? "" : (String) notifyType.getValue(delegateTask);

        UserService userService = ApplicationContextUtil.getObject(UserService.class);
        UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);

        String token = ConfigurationPrestrain.configurations.get("telegram.bot.token") == null ? "" : ConfigurationPrestrain.configurations.get("telegram.bot.token");
        long chatId = ConfigurationPrestrain.configurations.get("FortressAccessService.telegram.bot.chatId") == null ? 0L : Long.valueOf(ConfigurationPrestrain.configurations.get("FortressAccessService.telegram.bot.chatId"));
//        TelegramBot bot = TelegramBotUtil.getBot(token);

        TelegramTaskEntity telegramTaskEntity = new TelegramTaskEntity();
        telegramTaskEntity.setToken(token);
        telegramTaskEntity.setChatId(chatId);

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
                if(cUser.isPresent()) {
                	cUsers.add(cUser.get().getName());
                    if (!userEmails.contains(cUser.get().getEmail()) && StringUtils.isNotBlank(cUser.get().getEmail())) {
                        userEmails.add(cUser.get().getEmail());
                    }
                }
                
            }
            if (StringUtils.isNotEmpty(identity.getGroupId())) {
                String groupId = identity.getGroupId();
                Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
                Set<UserEntity> users = ugs.parallelStream().map(ug -> userService.findById(ug.getUserId())).filter(user->user.isPresent()).map(user->user.get()).collect(Collectors.toSet());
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
        if (title != null && StringUtils.isNotBlank(title.getTextValue())) processName += "-" + title.getTextValue();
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
        strBuilder.append(delegateTask.getProcessInstanceId().substring(1,6));
        strBuilder.append("\n");
        strBuilder.append("当前任务节点：");
        strBuilder.append(delegateTask.getName());
        strBuilder.append("\n");
        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");
        if (StringUtils.isNoneBlank(assignee)) {
            strBuilder.append("当前任务受理人：");
            Optional<UserEntity> user = userService.findById(assignee);
            if(user.isPresent()) {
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

        VariableInstance email = exeMap.get("email");//申请人邮件
        VariableInstance department = exeMap.get("department");//申请人部门
        VariableInstance project = exeMap.get("project");//堡垒机归属项目
        VariableInstance hosts = exeMap.get("hosts");//需授权主机
        VariableInstance env = exeMap.get("env"); //需授权主机所处环境
        VariableInstance comment = exeMap.get("comment"); // 其他需求

        NotifyStringUtil.appendStr(strBuilder, email, "申请人邮件：");
        NotifyStringUtil.appendStr(strBuilder, department, "申请人部门：");
        NotifyStringUtil.appendStr(strBuilder, project, "堡垒机归属项目：");
        NotifyStringUtil.appendStr(strBuilder, hosts, "需授权主机：");
        NotifyStringUtil.appendStr(strBuilder, env, "需授权主机所处环境：");
        if(StringUtils.isNotBlank(comment.getTextValue()) && !StringUtils.equals("null",comment.getTextValue())){
            NotifyStringUtil.appendStr(strBuilder, comment, "其他需求：");
        }
        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");

        telegramTaskEntity.setContent(strBuilder.toString());

        String notifyUrl = ConfigurationPrestrain.configurations.get("task.notify.url") + "?processInstanceId=" + delegateTask.getProcessInstanceId();
//		strBuilder.append("<a href=\""+notifyUrl+"\">任务审批链接</a>");
        String content = strBuilder.toString();

        Map<String, Object> agreeMap = new HashMap<String, Object>();
        agreeMap.put("taskId", delegateTask.getId());
        agreeMap.put("agree", true);
        String agreeStr = JSON.toJSONString(agreeMap);

        Map<String, Object> disAgreeMap = new HashMap<String, Object>();
        disAgreeMap.put("taskId", delegateTask.getId());
        disAgreeMap.put("agree", false);
        String disAgreeStr = JSON.toJSONString(disAgreeMap);

        InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
                new InlineKeyboardButton("网页审批").url(notifyUrl),
                new InlineKeyboardButton("审批通过").callbackData(agreeStr),
                new InlineKeyboardButton("审批不通过").callbackData(disAgreeStr)
        });

        if ("examine".equals(typeV)) {
//            TelegramTaskService telegramTaskService = ApplicationContextUtil.getObject(TelegramTaskService.class);
//
//            SendResponse sendResponse = TelegramBotUtil.sendMessage(bot, chatId, content, inlineKeyboard);
//            telegramTaskEntity.setProcessInstanceId(delegateTask.getProcessInstanceId());
//            telegramTaskEntity.setTaskId(delegateTask.getId());
//            telegramTaskEntity.setMessageId(sendResponse.message().messageId());
//            telegramTaskEntity.setStatus(ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
//            telegramTaskEntity.setCreateTime(LocalDateTime.now());
//            telegramTaskService.save(telegramTaskEntity);
        } else if ("email".equals(typeV)) {
            String[] to = userEmails.toArray(new String[userEmails.size()]);
            try {
                MailService mailService = ApplicationContextUtil.getObject(MailService.class);
                mailService.sendSimpleMail(to, "堡垒机权限申请流程 任务通知", content);
            } catch (Exception e) {
//                long chat_Id = 916199244;
//                try {
//                    InetAddress address = InetAddress.getLocalHost();
//                    TelegramBotUtil.sendMessage(bot, chat_Id, e.getMessage() + address.getHostAddress());
//                } catch (UnknownHostException e1) {
//                    e1.printStackTrace();
//                }
//
//                TelegramBotUtil.sendMessage(bot, chatId, "任务审批成功,任务邮件通知失败！");
            }
        } else {
//            inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
//                    new InlineKeyboardButton("网页审批").url(notifyUrl)
//            });
//            TelegramBotUtil.sendMessage(bot, chatId, content, inlineKeyboard);
        }
    }

}
