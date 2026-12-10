package com.yabo.process.listener.emailSendOut;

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

public class EmailSendOutNotifyListener implements TaskListener {

    private Expression notifyType;

    private static final long serialVersionUID = 1L;

    @Override
    public void notify(DelegateTask delegateTask) {

        String taskNotifyType = notifyType == null ? "" : (String) notifyType.getValue(delegateTask);

        UserService userService = ApplicationContextUtil.getObject(UserService.class);
        UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);

        String token = ConfigurationPrestrain.configurations.get("telegram.bot.token") == null ? "" : ConfigurationPrestrain.configurations.get("telegram.bot.token");
        long chatId = ConfigurationPrestrain.configurations.get("email.sendout.task.telegram.bot.chatId") == null ? 0L : Long.valueOf(ConfigurationPrestrain.configurations.get("email.sendout.task.telegram.bot.chatId"));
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

        Map<String, VariableInstance> variableInstances = execution.getVariableInstances();
        VariableInstance title = variableInstances.get("processTitle");
        ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
        String processName = processDefinition.getName();
        if (title != null && StringUtils.isNotBlank(title.getTextValue())) processName += "-" + title.getTextValue();
        StringBuilder strBuilder = new StringBuilder();
        for (IdentityLinkEntity il : idls) {
            if (il.getType().equals("starter")) {
                String starterId = il.getUserId();
                Optional<UserEntity> startUser = userService.findById(starterId);
                strBuilder.append("流程申请人:  " + startUser.map(UserEntity::getName).orElse("") + "\n");
            }
        }
        strBuilder.append("流程名称:  " + processName + "\n");
        strBuilder.append("流程编号:  " + delegateTask.getProcessInstanceId() + "\n");
        strBuilder.append("当前任务节点:  " + delegateTask.getName() + "\n");
        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");

        if (StringUtils.isNoneBlank(assignee)) {
            strBuilder.append("审批人员:  ");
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
            strBuilder.append("审批人员:  ");

        if (cUsers.size() > 0) {
            String userStr = StringUtils.join(cUsers, ",@");
            strBuilder.append("@");
            strBuilder.append(userStr);
            strBuilder.append("\n");
        }

        strBuilder.append("--------------------------申请信息--------------------------");
        strBuilder.append("\n");

        String email = variableInstances.get("email").getTextValue();
        String sendTo = variableInstances.get("sendTo").getTextValue();
        String reason = variableInstances.get("reason").getTextValue();
        String deadLine = variableInstances.get("deadLine").getTextValue();
        String startDate = variableInstances.get("startDate").getTextValue().split(" ")[0];
        String endDate = variableInstances.get("endDate").getTextValue().split(" ")[0];
        String comment = variableInstances.get("comment").getTextValue();

        if (StringUtils.isNotBlank(email)) {
            strBuilder.append("邮件地址:  " + email + "\n");
        }
        if (StringUtils.isNotBlank(sendTo)) {
            strBuilder.append("目标邮件:  " + sendTo + "\n");
        }
        if (StringUtils.isNotBlank(reason)) {
            strBuilder.append("外发原因:  " + reason + "\n");
        }
        if (StringUtils.isNotBlank(deadLine)) {
            strBuilder.append("使用周期:  " + deadLine + "\n");
        }
        // 短期使用,不显示使用起始时间
        if (StringUtils.isNotBlank(deadLine) && StringUtils.equals("短期", deadLine)) {
            strBuilder.append("开始使用时间:  " + startDate + "\n");
            strBuilder.append("结束使用时间:  " + endDate + "\n");
        }
        if (StringUtils.isNotBlank(comment)) {
            strBuilder.append("备注:  " + comment + "\n");
        }

        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");

        telegramTaskEntity.setContent(strBuilder.toString());

        String content = strBuilder.toString();

        String notifyUrl = ConfigurationPrestrain.configurations.get("task.notify.url")+"?processInstanceId="+delegateTask.getProcessInstanceId();

        Map<String, Object> agreeMap = new HashMap<String, Object>();
        agreeMap.put("taskId", delegateTask.getId());
        agreeMap.put("agree", true);
        String agreeStr = JSON.toJSONString(agreeMap);

        Map<String, Object> disAgreeMap = new HashMap<String, Object>();
        disAgreeMap.put("taskId", delegateTask.getId());
        disAgreeMap.put("agree", false);
        String disAgreeStr = JSON.toJSONString(disAgreeMap);

//        InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
//                new InlineKeyboardButton("网页审批").url(notifyUrl),
//                new InlineKeyboardButton("审批通过").callbackData(agreeStr),
//                new InlineKeyboardButton("审批不通过").callbackData(disAgreeStr)
//        });

        if("examine".equals(taskNotifyType)) {
//            TelegramTaskService telegramTaskService = ApplicationContextUtil.getObject(TelegramTaskService.class);
//
//            SendResponse sendResponse = TelegramBotUtil.sendMessage(bot, chatId, content, inlineKeyboard);
//            telegramTaskEntity.setProcessInstanceId(delegateTask.getProcessInstanceId());
//            telegramTaskEntity.setTaskId(delegateTask.getId());
//            telegramTaskEntity.setMessageId(sendResponse.message().messageId());
//            telegramTaskEntity.setStatus(ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
//            telegramTaskEntity.setCreateTime(LocalDateTime.now());
//            telegramTaskService.save(telegramTaskEntity);
        }else if("email".equals(taskNotifyType)){
            String[] to = userEmails.toArray(new String[userEmails.size()]);
            try {
                MailService mailService = ApplicationContextUtil.getObject(MailService.class);
                mailService.sendSimpleMail(to, "邮件外发申请任务通知", content);
            }catch(Exception e) {
//                long chat_Id = 916199244;
//                try {
//                    InetAddress address = InetAddress.getLocalHost();
//                    TelegramBotUtil.sendMessage(bot, chat_Id, e.getMessage()+address.getHostAddress());
//                } catch (UnknownHostException e1) {
//                    e1.printStackTrace();
//                }
//
//                TelegramBotUtil.sendMessage(bot, chatId, "任务审批成功,任务邮件通知失败！");
            }
        }else {
//            inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
//                    new InlineKeyboardButton("网页审批").url(notifyUrl)
//            });
//            TelegramBotUtil.sendMessage(bot, chatId, content,inlineKeyboard);
        }
    }
}
