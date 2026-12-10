package com.yabo.process.listener;


import com.alibaba.fastjson.JSON;
import com.pengrad.telegrambot.TelegramBot;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.service.RotaChangeService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.ConfigurationService;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import com.yabo.util.MessageTemplateNotifyUtil;
import com.yabo.util.TelegramBotUtil;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.activiti.engine.repository.ProcessDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Array;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public class RotaMessageSendListener implements ExecutionListener {

    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);
    UserService userService = ApplicationContextUtil.getObject(UserService.class);
    ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
    ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
    HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
    RepositoryService repositoryService = ProcessEngines.getDefaultProcessEngine().getRepositoryService();
    ConfigurationService configurationService = ApplicationContextUtil.getObject(ConfigurationService.class);


    @Override
    public void notify(DelegateExecution delegateExecution) {
        StringBuilder strBuilder = new StringBuilder();

        String processInstanceId = delegateExecution.getProcessInstanceId();  //流程编号
        String processDefinitionId = delegateExecution.getProcessDefinitionId();
        ProcessApplyEntity entity = processApplyService.findByProcessInstanceId(processInstanceId);

        //获取流程名称
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(processDefinitionId).singleResult();
        String processName = processDefinition.getName();

        //  申请内容
        String message = "";
        //  请假原因
        String reason = "";
        //  所属部门
        String department = "";
        String detail1 = entity.getDetail();
        List obeList = (List) JSON.parse(detail1);
        List<Map<String, Object>> mapList = (List<Map<String, Object>>) obeList.get(0);
        for (Map<String, Object> map : mapList) {
            String id = (String) map.get("id");
            if ("dateList".equals(id)){
                message = (String) map.get("value");
            }
            if ("department".equals(id)){
                department = (String) map.get("value");
            }
            if ("reason".equals(id)){
                reason = (String) map.get("value");
            }

        }


        //  申请时间
        LocalDateTime applyTime = entity.getApplyTime();  // 申请时间
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String applyTimeStr = formatter.format(applyTime);
        //  流程审批人
        HistoricTaskInstance node = historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId).taskDefinitionKey("node1").singleResult();
        String assignee = node.getAssignee();  // 审批人信息
        String assigneeName = userService.findById(assignee).get().getName();
        //  申请结果
        //获取流程变量
        String result = "";
//        TaskEntity task = (TaskEntity)delegateTask;
//        ExecutionEntity execution = task.getExecution();
        Map<String, VariableInstance> exeMap = delegateExecution.getVariableInstances();
        Long agree = exeMap.get("agree").getLongValue();
        if (agree == 1){
            result = "同意";
        }else {
            result = "不同意";
        }

        //  推送消息拼接
        strBuilder.append("          " + processName).append("\n");
        strBuilder.append("-------------------------------------------").append("\n");
        strBuilder.append("流程名称：").append(entity.getTitle()).append("\n");
        strBuilder.append("流程编号：").append(processInstanceId).append("\n");
        strBuilder.append("流程申请人：").append(entity.getUserName()).append("\n");
        strBuilder.append("所属部门：").append(department).append("\n");
        strBuilder.append("申请时间：").append(applyTimeStr).append("\n");
        strBuilder.append("审批人：").append(assigneeName).append("\n");
        strBuilder.append("------------------申请内容------------------").append("\n");
        String[] split = message.split(",");
        List<String> list = Arrays.asList(split);
        for (String mess : list) {
            strBuilder.append(mess).append("\n");
        }
        strBuilder.append("原因：").append(reason).append("\n");
        strBuilder.append("------------------申请结果------------------").append("\n");
        strBuilder.append("                   " + result).append("\n");
        strBuilder.append("-------------------------------------------");

        logger.info(strBuilder.toString());
        String fallback = strBuilder.toString();
        String modelKey = processDefinition.getKey();
        Map<String, Object> templateParams = new HashMap<String, Object>();
        templateParams.put("processInstanceId", processInstanceId);
        templateParams.put("processName", processName);
        templateParams.put("processTitle", entity.getTitle());
        templateParams.put("starterName", entity.getUserName());
        templateParams.put("department", department);
        templateParams.put("applyTime", applyTimeStr);
        templateParams.put("assigneeName", assigneeName);
        templateParams.put("dateList", message);
        templateParams.put("reason", reason);
        templateParams.put("result", result);
        templateParams.put("content", fallback);
        String content = MessageTemplateNotifyUtil.renderContent(modelKey, "审批系统", templateParams, fallback);
        //  消息发送
//        TelegramBotUtil.sendMessage();
        String telegramToken = configurationService.getValueByCode("rota.telegram.token");
        String telegramChatId = configurationService.getValueByCode("rota.telegram.chatId");
        TelegramBot bot = TelegramBotUtil.getBot(telegramToken);
        long chatId = Long.valueOf(telegramChatId);
        TelegramBotUtil.sendMessage(bot, chatId, content);

    }


}
