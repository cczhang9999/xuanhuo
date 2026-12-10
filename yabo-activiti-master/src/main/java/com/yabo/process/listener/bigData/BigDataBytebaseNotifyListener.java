package com.yabo.process.listener.bigData;

import java.util.ArrayList;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.forest.TelegramRobotClient;
import com.yabo.process.service.FormService;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.MessageTemplateNotifyUtil;
import com.yabo.util.NotifyNodeUtil;
import com.yabo.util.NotifyStringUtil;
import com.yabo.util.TelegramImResolveUtil;

/**
 * 大数据运维权限申请流程飞机告警监听器（参考 {@link com.yabo.process.listener.IdcNotifyListener}，保持独立实现）。
 * 在流程各审批节点 create 事件挂载本类；按表单「所属项目」从配置
 * {@code bigDataByteBaseProcess.telegram.project.map} 动态匹配 im_id / im_name。
 */
public class BigDataBytebaseNotifyListener implements TaskListener {

    private static final long serialVersionUID = 1L;

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final UserService userService = ApplicationContextUtil.getObject(UserService.class);
    private final GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
    private final FormService formService = ApplicationContextUtil.getObject(FormService.class);
    private final UserGroupRelationService userGroupRelationService =
            ApplicationContextUtil.getObject(UserGroupRelationService.class);
    private final HistoryService historyService =
            ProcessEngines.getDefaultProcessEngine().getHistoryService();
    private final TelegramRobotClient telegramRobotClient =
            ApplicationContextUtil.getObject(TelegramRobotClient.class);

    /** 流程设计器字段注入（可选回退） */
    private Expression im_id;
    private Expression im_name;

    @Override
    public void notify(DelegateTask delegateTask) {
        String processInstanceId = null;
        String taskId = null;
        try {
            TaskEntity task = (TaskEntity) delegateTask;
            processInstanceId = delegateTask.getProcessInstanceId();
            taskId = delegateTask.getId();
            ExecutionEntity execution = task.getExecution();
            String proDefKey = execution.getProcessDefinitionKey();
            logger.info("大数据权限监听器 流程类型：{}, taskId={}, processInstanceId={}, taskName={}",
                    proDefKey, taskId, processInstanceId, task.getName());

            Map<String, Object> msgContent = getMessageContent(task);
            String content = (String) msgContent.get("content");
            String processDefinitionKey = (String) msgContent.get("processDefinitionKey");
            @SuppressWarnings("unchecked")
            Map<String, Object> templateParams = (Map<String, Object>) msgContent.get("templateParams");

            content = MessageTemplateNotifyUtil.renderTicketNotify(templateParams);
            String sourceName = MessageTemplateNotifyUtil.ticketSourceName();
            logger.info("大数据权限监听器 模板渲染完成, processDefinitionKey={}, sourceName={}, contentLength={}",
                    processDefinitionKey, sourceName, content == null ? -1 : content.length());

            Boolean telegramIsOpen = ConfigurationPrestrain.configurations
                    .containsKey("idc.notify.task.notify.telegram.open")
                    ? StringUtils.isBlank(ConfigurationPrestrain.configurations
                            .get("idc.notify.task.notify.telegram.open"))
                            ? false
                            : Boolean.valueOf(ConfigurationPrestrain.configurations
                                    .get("idc.notify.task.notify.telegram.open"))
                    : false;

            String robotUrl = ConfigurationPrestrain.configurations.get("robot.system.url");
            String robotToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
            logger.info("大数据权限监听器 飞机开关 telegramIsOpen={}, robotUrl为空={}, robotToken为空={}",
                    telegramIsOpen, StringUtils.isBlank(robotUrl), StringUtils.isBlank(robotToken));

            if (!telegramIsOpen) {
                logger.warn("大数据权限监听器跳过飞机发送: telegram 未开启, taskId={}, processInstanceId={}",
                        taskId, processInstanceId);
                return;
            }

            String project = TelegramImResolveUtil.readProjectVariable(delegateTask);
            String configCode = proDefKey + TelegramImResolveUtil.PROJECT_MAP_CODE_SUFFIX;
            logger.info("大数据权限监听器 解析项目映射, modelKey={}, configCode={}, project={}",
                    proDefKey, configCode, project);
            TelegramImResolveUtil.ProjectImConfig projectIm =
                    TelegramImResolveUtil.resolveByProject(proDefKey, project);

            Integer resolvedImId = null;
            String resolvedImName = null;
            if (projectIm != null) {
                resolvedImId = projectIm.getImId();
                resolvedImName = projectIm.getImName();
                logger.info("大数据权限监听器 使用项目映射, modelKey={}, project={}, im_id={}, im_name={}",
                        processDefinitionKey, project, resolvedImId, resolvedImName);
            } else {
                logger.info("大数据权限监听器跳过飞机发送: 项目映射未命中(AI/DV等不推送), taskId={}, processInstanceId={}, project={}",
                        taskId, processInstanceId, project);
                return;
            }
            if (resolvedImId == null || StringUtils.isBlank(resolvedImName)) {
                logger.info("大数据权限监听器跳过飞机发送: im_id/im_name未配置, taskId={}, processInstanceId={}, project={}",
                        taskId, processInstanceId, project);
                return;
            }

            Map<String, Object> param = new HashMap<>();
            param.put("im_id", resolvedImId);
            param.put("im_name", resolvedImName);
            param.put("source_name", sourceName);
            param.put("text", content);
            logger.info("大数据权限监听器 准备调用sendTelegram, im_id={}, im_name={}, source_name={}, textLength={}",
                    resolvedImId, resolvedImName, sourceName, content == null ? -1 : content.length());
            try {
                @SuppressWarnings("rawtypes")
                Map sendResult = telegramRobotClient.sendTelegram(robotUrl, robotToken, param);
                logger.info("大数据权限飞机群调用网关完成, response={}", sendResult);
                if (sendResult != null) {
                    Object code = sendResult.get("code");
                    Object msg = sendResult.get("msg") != null
                            ? sendResult.get("msg") : sendResult.get("message");
                    Object success = sendResult.get("success");
                    boolean bizOk = (code == null && success == null)
                            || Boolean.TRUE.equals(success)
                            || "0".equals(String.valueOf(code))
                            || "200".equals(String.valueOf(code))
                            || Integer.valueOf(0).equals(code)
                            || Integer.valueOf(200).equals(code);
                    if (bizOk) {
                        logger.info("大数据权限飞机群发送成功！！");
                    } else {
                        logger.error("大数据权限飞机群业务发送失败！！ code={}, msg={}, response={}",
                                code, msg, sendResult);
                    }
                } else {
                    logger.warn("大数据权限飞机群网关返回为空，请到机器人后台核对发送状态");
                }
            } catch (Exception e) {
                logger.error("大数据权限飞机群发送失败！！", e);
            }
            logger.info("大数据权限监听器 notify结束, taskId={}, processInstanceId={}",
                    taskId, processInstanceId);
        } catch (Exception e) {
            // 通知失败不阻断审批
            logger.error("大数据权限监听器 notify异常, taskId={}, processInstanceId={}, msg={}",
                    taskId, processInstanceId, e.getMessage(), e);
        }
    }

    public Map<String, Object> getMessageContent(TaskEntity task) {
        Map<String, Object> result = new HashMap<String, Object>();
        ExecutionEntity execution = task.getExecution();
        String processDefinitionKey = execution.getProcessDefinitionKey();
        logger.info("大数据权限 getMessageContent start, processDefinitionKey={}, taskId={}, nodeId={}",
                processDefinitionKey, task.getId(), task.getTaskDefinitionKey());

        List<IdentityLinkEntity> idls = task.getProcessInstance().getIdentityLinks();
        String assignee = task.getAssignee();
        Set<IdentityLink> identitys = task.getCandidates();

        Set<String> cUsers = new HashSet<String>();
        List<UserEntity> userEntitys = new ArrayList<>();
        Set<String> gids = groupService.getAll().parallelStream()
                .map(GroupEntity::getId).collect(Collectors.toSet());
        Set<String> uids = userService.getAll().parallelStream()
                .map(UserEntity::getId).collect(Collectors.toSet());
        Set<String> candidateGroupIds = new HashSet<String>();
        Set<String> taskUserIds = new HashSet<String>();

        for (IdentityLink identity : identitys) {
            if (StringUtils.isEmpty(identity.getGroupId())
                    && StringUtils.isNotEmpty(identity.getUserId())
                    && !StringUtils.equals(assignee, identity.getUserId())) {
                Optional<UserEntity> cUser = userService.findById(identity.getUserId());
                taskUserIds.add(identity.getUserId());
                if (cUser.isPresent()) {
                    cUsers.add(cUser.get().getName());
                    userEntitys.add(cUser.get());
                }
            }
            if (StringUtils.isNotEmpty(identity.getGroupId())) {
                String groupId = identity.getGroupId();
                Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
                candidateGroupIds.add(groupId);
                Set<UserEntity> users = ugs.parallelStream()
                        .filter(ug -> uids.contains(ug.getUserId()))
                        .map(ug -> userService.findById(ug.getUserId()))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .collect(Collectors.toSet());
                users.forEach(user -> {
                    if (!StringUtils.equals(user.getId(), assignee)) {
                        taskUserIds.add(user.getId());
                        cUsers.add(user.getName());
                        userEntitys.add(user);
                    }
                });
            }
        }

        Set<String> groupNames = candidateGroupIds.parallelStream()
                .filter(gids::contains)
                .map(gid -> groupService.findById(gid).getGroupName())
                .collect(Collectors.toSet());
        Map<String, VariableInstance> exeMap = execution.getVariableInstances();

        VariableInstance title = exeMap.get("processTitle");
        ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
        String processName = processDefinition.getName();
        if (title != null && StringUtils.isNotBlank(title.getTextValue())) {
            processName += "-" + title.getTextValue();
        }
        result.put("processDefinitionKey", processDefinitionKey);
        String gNames = String.join(",", groupNames);
        String starterName = "";
        String assigneeName = "";
        String candidates = "";
        String lastApprover = "";

        StringBuilder strBuilder = new StringBuilder();
        VariableInstance callBackInfo = exeMap.get("callBackInfo");
        if (callBackInfo != null) {
            strBuilder.append(callBackInfo.getTextValue());
            strBuilder.append("\n");
            execution.removeVariable("callBackInfo");
        }

        for (IdentityLinkEntity il : idls) {
            if (il.getType().equals("starter")) {
                Optional<UserEntity> startUser = userService.findById(il.getUserId());
                strBuilder.append("流程申请人：");
                starterName = startUser.map(UserEntity::getName).orElse("");
                strBuilder.append(starterName);
                strBuilder.append("\n");
            }
        }

        strBuilder.append("流程名称：");
        strBuilder.append(processName);
        strBuilder.append("\n");
        strBuilder.append("流程编号：");
        strBuilder.append(task.getProcessInstanceId());
        strBuilder.append("\n");
        strBuilder.append("当前任务节点：");
        strBuilder.append(task.getName());
        strBuilder.append("\n");
        strBuilder.append("当前任务审批组：");
        strBuilder.append(gNames);
        strBuilder.append("\n");
        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");
        if (StringUtils.isNoneBlank(assignee)) {
            strBuilder.append("当前任务受理人：");
            Optional<UserEntity> user = userService.findById(assignee);
            strBuilder.append("@");
            assigneeName = user.map(UserEntity::getName).orElse("");
            strBuilder.append(assigneeName);
            strBuilder.append("\n");
        }

        if (cUsers.size() > 0) {
            if (identitys.size() > 0) {
                strBuilder.append("当前任务候选人：");
            }
            String userStr = StringUtils.join(cUsers, ",@");
            candidates = "@" + userStr;
            strBuilder.append("@");
            strBuilder.append(userStr);
            strBuilder.append("\n");
        }
        strBuilder.append("--------------------------表单信息--------------------------");
        strBuilder.append("\n");

        List<PvmTransition> transitions = execution.getActivity().getIncomingTransitions();
        List<HistoricTaskInstance> list = historyService.createHistoricTaskInstanceQuery()
                .processInstanceId(task.getProcessInstanceId())
                .orderByTaskCreateTime().desc().list();
        if (list.size() > 0) {
            HistoricTaskInstance historicTaskInstance = list.get(0);
            if (historicTaskInstance != null) {
                String assigneeLast = historicTaskInstance.getAssignee();
                if (StringUtils.isNotBlank(assigneeLast)) {
                    Optional<UserEntity> startUser = userService.findById(assigneeLast);
                    lastApprover = startUser.map(UserEntity::getName).orElse("");
                    logger.info("上一节点审批人：" + lastApprover);
                    strBuilder.append("上一节点审批人：");
                    strBuilder.append(lastApprover);
                    strBuilder.append("\n");
                }
            }
        }

        int formStartIndex = strBuilder.length();
        List<PvmActivity> allSources = NotifyNodeUtil.findSourceNodes(
                transitions, exeMap, task.getProcessInstanceId());
        // 优先展示上一审批节点表单；首个审批节点无前置 userTask 时，回退展示发起表单
        List<PvmActivity> sources = allSources.stream()
                .filter(source -> "userTask".equals(source.getProperty("type")))
                .collect(Collectors.toList());
        if (sources.isEmpty()) {
            sources = allSources.stream()
                    .filter(source -> "startEvent".equals(source.getProperty("type")))
                    .collect(Collectors.toList());
            logger.info("大数据权限 getMessageContent 无前置审批节点，使用发起表单, sourceCount={}",
                    sources.size());
        }

        for (PvmActivity source : sources) {
            FormEntity form = formService.findByModelKeyAndNodeId(
                    processDefinitionKey, source.getId());
            if ("sequential".equals(execution.getActivity().getProperty("multiInstance"))) {
                List<HistoricTaskInstance> historyTasks = historyService
                        .createHistoricTaskInstanceQuery()
                        .processInstanceId(task.getProcessInstanceId())
                        .taskDefinitionKey(task.getTaskDefinitionKey())
                        .orderByTaskCreateTime().desc().list();
                if (historyTasks.size() > 0) {
                    form = formService.findByModelKeyAndNodeId(
                            processDefinitionKey, task.getTaskDefinitionKey());
                }
            }

            JSONArray arr = NotifyStringUtil.parseFormConfiguration(
                    form == null ? null : form.getConfiguration());
            for (Object obj : arr) {
                JSONObject json = (JSONObject) obj;
                if ("upload".equals(((String) json.get("type")))) {
                    String idField = (String) json.get("idField");
                    VariableInstance uploadInstance = exeMap.get(idField);
                    String uploadPath = !ObjectUtils.isEmpty(uploadInstance)
                            && !"null".equals(uploadInstance.getTextValue())
                            && StringUtils.isNotBlank(uploadInstance.getTextValue())
                            ? uploadInstance.getTextValue() : "";
                    result.put("uploadPath", uploadPath);
                    continue;
                } else if ("environment".equals(((String) json.get("idField")))
                        || "releaseType".equals(((String) json.get("idField")))
                        || "projectCycle".equals(((String) json.get("idField")))
                        || "category".equals(((String) json.get("idField")))) {
                    NotifyStringUtil.appendStrongStr(strBuilder,
                            exeMap.get((String) json.get("idField")),
                            (String) json.get("name") + "：");
                } else if ("array".equals(((String) json.get("type")))) {
                    String idField = (String) json.get("idField");
                    strBuilder.append((String) json.get("name"));
                    strBuilder.append(":");
                    strBuilder.append("|");
                    strBuilder.append("\n");
                    @SuppressWarnings("unchecked")
                    List<Object> fieldArray = (List<Object>) json.get("children");
                    VariableInstance comboInstance = exeMap.get(idField);
                    if (comboInstance != null
                            && !"null".equals(comboInstance.getTextValue())
                            && StringUtils.isNotBlank(comboInstance.getTextValue())) {
                        JSONArray comboxArr = JSON.parseArray(comboInstance.getTextValue());
                        for (Object cObj : comboxArr) {
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> listMap = (List<Map<String, Object>>) cObj;
                            listMap.forEach(map -> {
                                for (Object fieldObject : fieldArray) {
                                    @SuppressWarnings("unchecked")
                                    Map<String, Object> objMap = (Map<String, Object>) fieldObject;
                                    NotifyStringUtil.appendStr(strBuilder, map,
                                            (String) objMap.get("idField"),
                                            (String) objMap.get("name") + "：");
                                }
                            });
                            strBuilder.append("*************\n");
                        }
                    }
                    strBuilder.append("|");
                    strBuilder.append("\n");
                } else {
                    VariableInstance instance = exeMap.get((String) json.get("idField") + "label");
                    if (instance != null) {
                        NotifyStringUtil.appendStr(strBuilder, instance,
                                (String) json.get("name") + "：");
                    } else {
                        NotifyStringUtil.appendStr(strBuilder,
                                exeMap.get((String) json.get("idField")),
                                (String) json.get("name") + "：");
                    }
                }
            }
        }

        if (strBuilder.length() == formStartIndex) {
            logger.info("大数据权限 getMessageContent 节点表单配置为空，回退申请详情/流程变量");
            int fallbackCount = NotifyStringUtil.appendVueFormFallback(
                    strBuilder, task.getProcessInstanceId(),
                    execution.getProcessBusinessKey(), exeMap);
            logger.info("大数据权限 getMessageContent 回退表单字段数={}", fallbackCount);
        }

        String formInfo = formStartIndex < strBuilder.length()
                ? strBuilder.substring(formStartIndex) : "";
        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");

        String content = strBuilder.toString();
        logger.info("大数据权限 getMessageContent 组装完成, contentLength={}", content.length());
        logger.info(content);
        result.put("userIds", taskUserIds);
        result.put("content", content);
        result.put("userEntitys", userEntitys);

        Map<String, Object> templateParams = new HashMap<String, Object>();
        for (Map.Entry<String, VariableInstance> entry : exeMap.entrySet()) {
            if (entry.getValue() != null
                    && StringUtils.isNotBlank(entry.getValue().getTextValue())
                    && !"null".equals(entry.getValue().getTextValue())) {
                templateParams.put(entry.getKey(), entry.getValue().getTextValue());
            }
        }
        templateParams.put("processInstanceId", task.getProcessInstanceId());
        templateParams.put("processName", processName);
        templateParams.put("flowName", processName);
        templateParams.put("taskName", task.getName());
        templateParams.put("groupNames", gNames);
        templateParams.put("starterName", starterName);
        templateParams.put("applyUser", starterName);
        templateParams.put("assigneeName", assigneeName);
        templateParams.put("candidates", candidates);
        templateParams.put("lastApprover", lastApprover);
        templateParams.put("formInfo", formInfo);
        templateParams.put("content", content);
        if (title != null && StringUtils.isNotBlank(title.getTextValue())) {
            templateParams.put("processTitle", title.getTextValue());
        }
        result.put("templateParams", templateParams);
        return result;
    }
}
