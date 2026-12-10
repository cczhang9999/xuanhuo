package com.yabo.process.listener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.yabo.process.forest.TelegramRobotClient;
import com.yabo.util.*;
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
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.ObjectUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.InlineKeyboardButton;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.response.SendResponse;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.configuration.ScheduledTimer;
import com.yabo.constant.CommonConstants;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.ProcessAllocationHistory;
import com.yabo.process.entity.TelegramTaskEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.FormService;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.ProcessAllocationHistoryService;
import com.yabo.process.service.TelegramTaskService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.BaseInfoEntity;
import com.yabo.system.entity.ConfigurationEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.BaseInfoService;
import com.yabo.system.service.ConfigurationService;
import com.yabo.system.service.UserService;
import com.yabo.vo.RobotApprovalMsg;

public class NotifyListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    UserService userService = ApplicationContextUtil.getObject(UserService.class);
    GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
    FormService formService = ApplicationContextUtil.getObject(FormService.class);
    UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
    HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
    TelegramRobotClient telegramRobotClient = ApplicationContextUtil.getObject(TelegramRobotClient.class);

    //  需要在流程中配置（推荐 im_id / im_name；兼容旧版 robot_id / robot_name 配置项编码）
    private Expression im_id;
    private Expression im_name;
    private Expression robot_id;
    private Expression robot_name;
    private Expression type;
    private Expression chatCode;
    private Expression targetCode;
    private Expression envInfo;

    /**
     *
     */
    private static final long serialVersionUID = 1L;


    @Override
    @SuppressWarnings("unchecked")
    public void notify(DelegateTask delegateTask) {
        try {
            doNotify(delegateTask);
        } catch (Exception e) {
            // 通知失败不应阻断审批流转；NPE.getMessage() 为 null，需打堆栈
            logger.error("NotifyListener 发送审批通知失败, taskId={}, processInstanceId={}",
                    delegateTask == null ? null : delegateTask.getId(),
                    delegateTask == null ? null : delegateTask.getProcessInstanceId(), e);
        }
    }

    private void doNotify(DelegateTask delegateTask) {
        TaskEntity task = (TaskEntity) delegateTask;

        Map<String, Object> msgContent = getMessageContent(task);
        String content = (String) msgContent.get("content");//通知消息
        String processDefinitionKey = (String) msgContent.get("processDefinitionKey");
        @SuppressWarnings("unchecked")
        Map<String, Object> templateParams = (Map<String, Object>) msgContent.get("templateParams");
        // 飞机告警正文取自消息模板
        content = MessageTemplateNotifyUtil.renderContent(processDefinitionKey, "审批系统", templateParams, content);
        String sourceName = MessageTemplateNotifyUtil.resolveSourceName(processDefinitionKey, "审批系统");
        Boolean telegramIsOpen = ConfigurationPrestrain.configurations.containsKey("idc.notify.task.notify.telegram.open")
                ? StringUtils.isBlank(ConfigurationPrestrain.configurations.get("idc.notify.task.notify.telegram.open"))
                ? false : Boolean.valueOf(ConfigurationPrestrain.configurations.get("idc.notify.task.notify.telegram.open")) : false;


        String robotUrl = ConfigurationPrestrain.configurations.get("robot.system.url");
        String robotToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");

        Integer robotId = TelegramImResolveUtil.resolveImId(im_id, delegateTask);
        String robotName = TelegramImResolveUtil.resolveImName(im_name, delegateTask);
        // 兼容旧版：字段注入 robot_id / robot_name 为配置项编码
        if (robotId == null || StringUtils.isBlank(robotName)) {
            String robotIdCode = resolveExpression(robot_id, delegateTask);
            String robotNameCode = resolveExpression(robot_name, delegateTask);
            if (StringUtils.isNotBlank(robotIdCode) && StringUtils.isNotBlank(robotNameCode)) {
                String robotIdStr = ConfigurationPrestrain.configurations.get(robotIdCode);
                String robotNameCfg = ConfigurationPrestrain.configurations.get(robotNameCode);
                if (StringUtils.isNotBlank(robotIdStr) && StringUtils.isNotBlank(robotNameCfg)) {
                    robotId = TelegramImResolveUtil.parseConfigInt(robotIdStr);
                    if (robotId != null) {
                        robotName = robotNameCfg;
                    } else {
                        logger.info("NotifyListener 旧版机器人id非法, robotIdCode={}, robotIdStr={}",
                                robotIdCode, robotIdStr);
                    }
                } else {
                    logger.info("NotifyListener 旧版机器人配置缺失, robotIdCode={}, robotNameCode={}",
                            robotIdCode, robotNameCode);
                }
            }
        }
        if (robotId == null || StringUtils.isBlank(robotName)) {
            logger.info("NotifyListener 跳过飞机发送: im_id/im_name未配置, taskId={}, processInstanceId={}",
                    delegateTask.getId(), delegateTask.getProcessInstanceId());
            return;
        }

        if (telegramIsOpen) {
            Map<String, Object> param = new HashMap<>();
            param.put("im_id", robotId);
            param.put("im_name", robotName);
            param.put("source_name", sourceName);
            param.put("text", content);
            logger.info("NotifyListener 准备调用sendTelegram, im_id={}, im_name={}, source_name={}",
                    robotId, robotName, sourceName);
            try {
                telegramRobotClient.sendTelegram(robotUrl, robotToken, param);
                logger.info("飞机群发送成功！！");
            } catch (Exception e) {
                logger.info("飞机群发送失败！！");
                logger.info(e.getMessage());
            }
        }
    }

    private static String resolveExpression(Expression expression, DelegateTask delegateTask) {
        if (expression == null) {
            return "";
        }
        Object value = expression.getValue(delegateTask);
        if (value == null) {
            return "";
        }
        String text = String.valueOf(value);
        return "null".equals(text) ? "" : text;
    }


    public Map<String, Object> getMessageContent(TaskEntity task) {
        /** 获取可审批的用户信息 **/
        Map<String, Object> result = new HashMap<String, Object>();
        //获取流程定义key
        ExecutionEntity execution = task.getExecution();
        String processDefinitionKey = execution.getProcessDefinitionKey();
        //流程实例的参与者
        List<IdentityLinkEntity> idls = task.getProcessInstance().getIdentityLinks();

        String assignee = task.getAssignee();
        Set<IdentityLink> identitys = task.getCandidates();

        Set<String> cUsers = new HashSet<String>();   //-------------用户的名称集合
//			Set<String> groupNames = new HashSet<String>();
        List<UserEntity> userEntitys = new ArrayList<>(); // ----------用户的对象
        //gids组id
        Set<String> gids = groupService.getAll().parallelStream().map(GroupEntity::getId).collect(Collectors.toSet());
        //用户id
        Set<String> uids = userService.getAll().parallelStream().map(UserEntity::getId).collect(Collectors.toSet());
        Set<String> candidateGroupIds = new HashSet<String>();  //---------------用户组id
        Set<String> taskUserIds = new HashSet<String>();   //------------用户id集合
        for (IdentityLink identity : identitys) {
            //候选人
            if (StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
                Optional<UserEntity> cUser = userService.findById(identity.getUserId());
                //任务可执行人
                taskUserIds.add(identity.getUserId());
                if (cUser.isPresent()) {
                    cUsers.add(cUser.get().getName());
                    userEntitys.add(cUser.get());
                }


            }
            //候选组
            if (StringUtils.isNotEmpty(identity.getGroupId())) {
                String groupId = identity.getGroupId();
                Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
                candidateGroupIds.add(groupId);
//					groupNames = ugs.parallelStream().filter(ug->gids.contains(ug.getGroupId())).map(ug->groupService.findById(ug.getGroupId()).getGroupName()).collect(Collectors.toSet());

                Set<UserEntity> users = ugs.parallelStream().filter(ug -> uids.contains(ug.getUserId())).map(ug -> userService.findById(ug.getUserId()))
                        .filter(user -> user.isPresent())
                        .map(user -> user.get())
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
        /** 获取可审批的用户信息 end   -----   taskUserIds存放用户id，cUsers存放用户名称，userEntitys存放用户对象 **/

        //获取可审批的 组名集合
        Set<String> groupNames = candidateGroupIds.parallelStream()
                .filter(cgid -> gids.contains(cgid))
                .map(gid -> {
                    GroupEntity g = groupService.findById(gid);
                    return g == null ? null : g.getGroupName();
                })
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());
        //获取流程变量
        Map<String, VariableInstance> exeMap = execution.getVariableInstances();

        VariableInstance title = exeMap.get("processTitle");//流程名称
        //流程定义 名字
        ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
        String processName = processDefinition.getName();
        //拼接流程定义名称和流程实例名称
//        if (title != null && StringUtils.isNotBlank(title.getTextValue())) {
//            processName += "-" + title.getTextValue();
//        }
        result.put("processDefinitionKey", processDefinitionKey);
        String gNames = String.join(",", groupNames);

        //  拼接 重要信息
        StringBuilder strBuilder = new StringBuilder();
        String starterName = "";
        String assigneeName = "";
        String lastApprover = "";
        String callBackInfoText = "";
        String processTitle = title != null ? title.getTextValue() : "";
        String candidates = "";
//        StringBuilder strBuilderCustom = new StringBuilder();//服务器下线CMDB消息再次提醒,也可以自定义消息提醒
        //流程驳回标题
        VariableInstance callBackInfo = exeMap.get("callBackInfo");
        if (callBackInfo != null) {
            callBackInfoText = callBackInfo.getTextValue();
            strBuilder.append(callBackInfoText);
            strBuilder.append("\n");
            execution.removeVariable("callBackInfo");
        }


        strBuilder.append("\uD83C\uDD94 流程编号：");
        strBuilder.append(task.getProcessInstanceId());
        strBuilder.append("\n");
        strBuilder.append("\uD83D\uDCD1 流程标题：");
        strBuilder.append(processTitle);
        strBuilder.append("\n");
        strBuilder.append("\uD83D\uDCDD 流程类型：");
        strBuilder.append(processName);
        strBuilder.append("\n");

        //流程申请人
        for (IdentityLinkEntity il : idls) {
            if (il.getType().equals("starter")) {
                String starterId = il.getUserId();
                Optional<UserEntity> startUser = userService.findById(starterId);
                starterName = startUser.map(UserEntity::getName).orElse("");
                strBuilder.append("\uD83D\uDC64 流程申请人：");
                strBuilder.append(starterName);
                strBuilder.append("\n");
            }
        }
        strBuilder.append("\uD83D\uDD17 当前任务节点：");
        if (StringUtils.isNotBlank(gNames)) {
            strBuilder.append(task.getName());
//				strBuilder.append(delegateTask.getName()+"  ("+gNames+")");
        } else {
            strBuilder.append(task.getName());
        }
        strBuilder.append("\n");
        strBuilder.append("\uD83D\uDC65\uD83D\uDC64 当前任务审批组：");
        strBuilder.append(gNames);
        strBuilder.append("\n");
        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");
        if (StringUtils.isNoneBlank(assignee)) {
            strBuilder.append("\uD83D\uDC64 当前任务受理人：");
            Optional<UserEntity> user = userService.findById(assignee);
            assigneeName = user.map(UserEntity::getName).orElse("");
            strBuilder.append("@");
            strBuilder.append(assigneeName);
            strBuilder.append("\n");
        }

        if (identitys.size() > 0)
            strBuilder.append("\u270D\uFE0F  当前任务候选人：");

        if (cUsers.size() > 0) {
            String userStr = StringUtils.join(cUsers, ",@");
            candidates = "@" + userStr;
            strBuilder.append(candidates);
            strBuilder.append("\n");
        }
        strBuilder.append("--------------------------表单信息--------------------------");
        strBuilder.append("\n");
        int formStartIndex = strBuilder.length();
        //------获取前置节点信息
        List<PvmTransition> transitions = execution.getActivity().getIncomingTransitions();

        /** 获取上一个节点审批人 并 推送 **/
        List<HistoricTaskInstance> list = historyService.createHistoricTaskInstanceQuery().processInstanceId(task.getProcessInstanceId()).orderByTaskCreateTime().desc().list();
        //  发布节点忽略
        if (list.size() > 0) {
            HistoricTaskInstance historicTaskInstance = list.get(0);

            //  获取上一个节点的审批人
            if (historicTaskInstance != null) {
                String assigneeLast = historicTaskInstance.getAssignee();
                Optional<UserEntity> startUser = userService.findById(assigneeLast);
                lastApprover = startUser.map(UserEntity::getName).orElse("");
                logger.info("上一节点审批人：" + lastApprover);
                strBuilder.append("\uD83D\uDC64 上一节点审批人：");
                strBuilder.append(lastApprover);
                strBuilder.append("\n");
            } else {
                logger.info("上一节点信息获取失败");
            }
        }

        //可能是用于在工作流中查找某个任务节点的前置节点或源节点
        List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(transitions, exeMap, task.getProcessInstanceId());
        //sources是流程中的节点集合
        for (PvmActivity source : sources) {//开始，调整
            //获取每个节点的表单
            FormEntity form = formService.findByModelKeyAndNodeId(processDefinitionKey, source.getId());
            //如果是会签节点  多实例  会签节点  串行
            if ("sequential".equals(execution.getActivity().getProperty("multiInstance"))) {
                //---如果当前是会签节点的话，查询历史任务表里是否已经有人完成审批了
                List<HistoricTaskInstance> historyTasks = historyService.createHistoricTaskInstanceQuery().processInstanceId(task.getProcessInstanceId()).taskDefinitionKey(task.getTaskDefinitionKey()).orderByTaskCreateTime().desc().list();
                //---如果有人已经审批了
                if (historyTasks.size() > 0) {
                    form = formService.findByModelKeyAndNodeId(processDefinitionKey, task.getTaskDefinitionKey());
                }
            }

            JSONArray arr = form == null || StringUtils.isBlank(form.getConfiguration())
                    ? new JSONArray()
                    : JSONArray.parseArray(form.getConfiguration());
            if (arr == null) {
                arr = new JSONArray();
            }

            Boolean flag = true;
            for (Object obj : arr) {
                JSONObject json = (JSONObject) obj;
                strBuilder.append("\uD83D\uDCBB ");
                if ("upload".equals(((String) json.get("type")))) {//文件上传节点
                    String idField = (String) json.get("idField");
                    VariableInstance uploadInstance = exeMap.get(idField);
                    String uploadPath = !ObjectUtils.isEmpty(uploadInstance) && !"null".equals(uploadInstance.getTextValue()) && StringUtils.isNotBlank(uploadInstance.getTextValue()) ? uploadInstance.getTextValue() : "";
                    result.put("uploadPath", uploadPath);
                    continue;
                } else if ("environment".equals(((String) json.get("idField"))) || "releaseType".equals(((String) json.get("idField"))) || "projectCycle".equals(((String) json.get("idField"))) || "category".equals(((String) json.get("idField")))) {
                    NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get((String) json.get("idField")), (String) json.get("name") + "：");
                    flag = false;
                } else if ("array".equals(((String) json.get("type")))) {
                    String idField = (String) json.get("idField");
                    strBuilder.append((String) json.get("name"));
                    strBuilder.append(":");
//                    strBuilder.append("|");
                    strBuilder.append("\n");
                    strBuilder.append("━━━━━━━━━━━━━━━━━━━━\n");

                    @SuppressWarnings("unchecked")
                    List<Object> fieldArray = (List<Object>) json.get("children");

                    VariableInstance comboInstance = exeMap.get(idField);
                    if (comboInstance != null && !"null".equals(comboInstance.getTextValue()) && StringUtils.isNotBlank(comboInstance.getTextValue())) {
                        JSONArray comboxArr = JSON.parseArray(comboInstance.getTextValue());
                        for (Object cObj : comboxArr) {
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> listMap = (List<Map<String, Object>>) cObj;
                            listMap.stream().forEach(map -> {
                                for (Object fieldObject : fieldArray) {
                                    @SuppressWarnings("unchecked")
                                    Map<String, Object> objMap = (Map<String, Object>) fieldObject;
//                                    NotifyStringUtil.appendStr(strBuilder, map, (String) objMap.get("idField"), (String) objMap.get("name") + "：");
                                    String idField1 = objMap.get("idField").toString();
                                    if ("parameters".equals(idField1)) {
                                        Map<String, String> parametersMap = (Map<String, String>) map.get(idField1);
                                        String commitID = parametersMap.get("check_commitID");
                                        strBuilder.append("check_commitID" + " : " + commitID).append("\n");
                                        String gitBranch = parametersMap.get("gitBranch");
                                        strBuilder.append("git分支" + " : " + gitBranch).append("\n");
                                        String remark = parametersMap.get("remark");
                                        strBuilder.append("备注" + " : " + remark).append("\n");
                                    } else {
                                        String name = objMap.get("name").toString();
                                        String value = map.get(idField1).toString();
                                        strBuilder.append(name + " : " + value).append("\n");
                                    }
                                }
                                strBuilder.append("----------------").append("\n");
                            });
                            strBuilder.append("━━━━━━━━━━━━━━━━━━━━\n");
                        }
                    }

                    strBuilder.append("\n");
                } else {
                    VariableInstance instance = exeMap.get((String) json.get("idField") + "label");
                    if (instance != null) {
                        NotifyStringUtil.appendStr(strBuilder, instance,
                                (String) json.get("name") + "：");
                    } else {
                        NotifyStringUtil.appendStr(strBuilder, exeMap.get((String) json.get("idField")),
                                (String) json.get("name") + "：");
                    }
                }
            }
        }

        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");

        String content = strBuilder.toString();
        String formInfo = formStartIndex < strBuilder.length() ? strBuilder.substring(formStartIndex) : "";
        logger.info(content);
//        String custom = strBuilderCustom.toString();
        result.put("userIds", taskUserIds);
        result.put("content", content);
//        result.put("custom", custom);
        result.put("userEntitys", userEntitys);

        Map<String, Object> templateParams = new HashMap<String, Object>();
        templateParams.put("processInstanceId", task.getProcessInstanceId());
        templateParams.put("processTitle", processTitle);
        templateParams.put("processName", processName);
        templateParams.put("starterName", starterName);
        templateParams.put("taskName", task.getName());
        templateParams.put("groupNames", gNames);
        templateParams.put("assigneeName", assigneeName);
        templateParams.put("candidates", candidates);
        templateParams.put("lastApprover", lastApprover);
        templateParams.put("callBackInfo", callBackInfoText);
        templateParams.put("formInfo", formInfo);
        templateParams.put("content", content);
        // 流程变量一并放入，模板可直接用 {{字段id}}
        for (Map.Entry<String, VariableInstance> entry : exeMap.entrySet()) {
            if (entry.getValue() != null && StringUtils.isNotBlank(entry.getValue().getTextValue())
                    && !"null".equals(entry.getValue().getTextValue())) {
                templateParams.put(entry.getKey(), entry.getValue().getTextValue());
            }
        }
        result.put("templateParams", templateParams);
        return result;
    }

}
