package com.yabo.process.listener.common;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.FormService;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.MongoUtil;
import com.yabo.util.NotifyNodeUtil;
import com.yabo.util.NotifyStringUtil;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngine;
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
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.IdentityLink;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 流程同步线程，消息通知
 */
public class SynSendMessageListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());
    private String line = "\n";
    UserService userService = ApplicationContextUtil.getObject(UserService.class);
    GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
    FormService formService = ApplicationContextUtil.getObject(FormService.class);
    UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
    ProcessEngine processEngine = ApplicationContextUtil.getObject(ProcessEngine.class);
    private Expression targetCode;


    @Override
    public void notify(DelegateTask delegateTask) {
//        Boolean mongoIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.mongo.open")?StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.mongo.open"))?false:Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.mongo.open")):false;
//        if(!mongoIsOpen){
//            return;
//        }
//        TaskEntity task = (TaskEntity)delegateTask;
//        String msg = getSendMessage(task);
//        String targetCodeValue = ObjectUtils.isEmpty(targetCode)?"":targetCode.getValue(delegateTask).toString();
//        if(StringUtils.isBlank(targetCodeValue)) {
//            throw new RuntimeException("域名自动购买流程，mango配置值未设置！");
//        }
//        String tc_str = ConfigurationPrestrain.configurations.get(targetCodeValue);
//        if(StringUtils.isBlank(tc_str)){
//            throw new RuntimeException("域名自动购买流程，mango配置值未设置！");
//        }
//        if(StringUtils.isNotBlank(tc_str)){
//            String[] tc_Array=tc_str.split(",");//可能同时发送消息到多个群中，如果多个群，id用逗号隔开
//            for(String tc:tc_Array) {
//                MongoUtil.sendMsg(msg, tc, "2");
//            }
//        }
    }


    /**
     * 获取任务消息内容
     * @param task
     * @return
     */
    public String getSendMessage(TaskEntity task){

        ProcessEngine processEngine = ApplicationContextUtil.getObject(ProcessEngine.class);
        ProcessDefinition processDefinition = processEngine.getRepositoryService().createProcessDefinitionQuery().processDefinitionId(task.getProcessDefinitionId()).singleResult();
        List<IdentityLinkEntity> listIdentityLink= task.getProcessInstance().getIdentityLinks();
        List<IdentityLinkEntity> listTaskIdentityLink =task.getIdentityLinks();
        Map<String, VariableInstance> exeMap = task.getExecution().getVariableInstances();

        String processInstanceId = task.getProcessInstanceId();
        String processDefinitionKey = task.getProcessInstance().getProcessDefinitionKey();
        String processName = processDefinition.getName();
        String taskName = task.getName();
        String starterId = "";
        String starterName = "";
        String processTitle = !ObjectUtils.isEmpty(exeMap.get("processTitle"))&&StringUtils.isNotBlank(exeMap.get("processTitle").getTextValue())?exeMap.get("processTitle").getTextValue():"";

        for(IdentityLinkEntity identityLink: listIdentityLink) {
            if("starter".equals(identityLink.getType())) {
                starterId = identityLink.getUserId();
                if(StringUtils.isNotBlank(starterId)){
                    Optional<UserEntity>  starter = userService.findById(identityLink.getUserId());
                    if(!ObjectUtils.isEmpty(starter)){
                        starterName = starter.map(UserEntity::getName).orElse("");
                    }

                }
            }
        }
        List<String> listCandidateGroupId = new ArrayList<String>();
        List<String> listCandidateId = new ArrayList<String>();
        for(IdentityLinkEntity identityLinkEntity:listTaskIdentityLink){
            if(StringUtils.isNotBlank(identityLinkEntity.getGroupId())){
                if(!listCandidateGroupId.contains(identityLinkEntity.getGroupId())){
                    listCandidateGroupId.add(identityLinkEntity.getGroupId());
                }
            }
            if(StringUtils.isNotBlank(identityLinkEntity.getUserId())){
                if(!listCandidateId.contains(identityLinkEntity.getUserId())){
                    listCandidateId.add(identityLinkEntity.getUserId());
                }
            }
        }
        List<String> listCandidateGroupName = listCandidateGroupId.parallelStream().map(groupId->groupService.findById(groupId).getGroupName()).collect(Collectors.toList());
        String candidateGroupNames = StringUtils.join(listCandidateGroupName, ",");
        for(String groupId:listCandidateGroupId){
            Set<UserGroupRelationEntity> userGroupRelations= userGroupRelationService.findByGroupId(groupId);
            for(UserGroupRelationEntity userGroupRelation:userGroupRelations){
                if(StringUtils.isNotBlank(userGroupRelation.getUserId())){
                    if(!listCandidateId.contains(userGroupRelation.getUserId())){
                        listCandidateId.add(userGroupRelation.getUserId());
                    }
                }
            }
        }
        List<String> listCandidateUserName = listCandidateId.parallelStream().map(userId->userService.findById(userId).get().getName()).collect(Collectors.toList());
        String candidateUserNames =  StringUtils.join(listCandidateUserName, ",@");

        StringBuffer formParams = new StringBuffer();
        List<PvmTransition> transitions = task.getExecution().getActivity().getIncomingTransitions();
        List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(transitions, exeMap, task.getProcessInstanceId());
        for(PvmActivity pvmActivity:sources) {
            FormEntity formEntity = formService.findByModelKeyAndNodeId(processDefinitionKey, pvmActivity.getId());
            if (!ObjectUtils.isEmpty(formEntity)) {
                String configuration = formEntity.getConfiguration();
                if (StringUtils.isNotBlank(configuration)) {
                    for (Map<String, String> param : JSON.parseArray(configuration, Map.class)) {
                        String name = param.get("name");
                        String key = param.get("idField");
                        Object value = "";
                        VariableInstance variableInstance = exeMap.get(key);
                        if (!ObjectUtils.isEmpty(variableInstance)) {
                            value = variableInstance.getValue();
                            if("boolean".equals(variableInstance.getTypeName())){
                                value=variableInstance.getLongValue()==1?"是":"否";
                            }else if("serializable".equals(variableInstance.getTypeName())){
                                value=StringUtils.join(JSON.parseArray(value.toString(),String.class), ",");
                            }
                            if("null".equals(value)){
                                value="";
                            }
                        }
                        formParams.append(name).append("：").append(value).append(line);
                    }
                }
            }
        }
        String approveLinkUrl = ConfigurationPrestrain.configurations.get("task.notify.url")+"?processInstanceId="+task.getProcessInstanceId();

        StringBuffer msg = new StringBuffer();
        msg.append("流程申请人：").append(starterName).append(line);
        msg.append("流程名称：").append(processName).append("-").append(processTitle).append(line);
        msg.append("流程编号：").append(processInstanceId).append(line);
        msg.append("当前任务节点：").append(taskName).append(line);
        msg.append("当前任务审批组：").append(candidateGroupNames).append(line);
        msg.append("-----------------------------------------------------------------").append(line);
        msg.append("当前任务候选人：").append("@").append(candidateUserNames).append(line);
        msg.append("--------------------------表单信息--------------------------").append(line);
        msg.append(formParams.toString());
        msg.append("-----------------------------------------------------------------").append(line);
        msg.append("审批链接:").append(approveLinkUrl);
        return msg.toString();
    }




    public Map<String, Object> getMessageContent(TaskEntity task) {
        Map<String, Object> result = new HashMap<String, Object>();

        ExecutionEntity execution = task.getExecution();
        String processDefinitionKey = execution.getProcessDefinitionKey();
        List<IdentityLinkEntity> idls= task.getProcessInstance().getIdentityLinks();

        String assignee = task.getAssignee();
        Set<IdentityLink> identitys = task.getCandidates();

        Set<String> cUsers = new HashSet<String>();
//			Set<String> groupNames = new HashSet<String>();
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
        //流程驳回标题
        VariableInstance callBackInfo=exeMap.get("callBackInfo");
        if(callBackInfo!=null) {
            strBuilder.append(callBackInfo.getTextValue());
            strBuilder.append("\n");
            execution.removeVariable("callBackInfo");
        }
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
        strBuilder.append("流程编号：");
        strBuilder.append(task.getProcessInstanceId());
        strBuilder.append("\n");
        strBuilder.append("当前任务节点：");
        if(StringUtils.isNotBlank(gNames)) {
            strBuilder.append(task.getName());
//				strBuilder.append(delegateTask.getName()+"  ("+gNames+")");
        }else {
            strBuilder.append(task.getName());
        }
        strBuilder.append("\n");
        strBuilder.append("当前任务审批组：");
        strBuilder.append(gNames);
        strBuilder.append("\n");
        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");
        if(StringUtils.isNoneBlank(assignee)) {
            strBuilder.append("当前任务受理人：");
            Optional<UserEntity> user = userService.findById(assignee);
            strBuilder.append("@");
            strBuilder.append(user.map(UserEntity::getName).orElse(""));
            strBuilder.append("\n");
        }

        if(identitys.size()>0)
            strBuilder.append("当前任务候选人：");

        if(cUsers.size()>0) {
            String userStr = StringUtils.join(cUsers, ",@");
            strBuilder.append("@");
            strBuilder.append(userStr);
            strBuilder.append("\n");
        }
        strBuilder.append("--------------------------表单信息--------------------------");
        strBuilder.append("\n");

        List<PvmTransition> transitions = execution.getActivity().getIncomingTransitions();
        List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(transitions, exeMap, task.getProcessInstanceId());

        for(PvmActivity source: sources) {//开始，调整
            FormEntity form = formService.findByModelKeyAndNodeId(processDefinitionKey,source.getId());

            if("sequential".equals(execution.getActivity().getProperty("multiInstance"))) {
                List<HistoricTaskInstance> historyTasks = processEngine.getHistoryService().createHistoricTaskInstanceQuery().processInstanceId(task.getProcessInstanceId()).taskDefinitionKey(task.getTaskDefinitionKey()).orderByTaskCreateTime().desc().list();
                if(historyTasks.size()>0) {
                    form = formService.findByModelKeyAndNodeId(processDefinitionKey, task.getTaskDefinitionKey());
                }
            }

            JSONArray arr = form==null?new JSONArray():JSONArray.parseArray(form.getConfiguration());

            Boolean flag = true;
            for(Object obj: arr) {
                JSONObject json = (JSONObject)obj;
                if("upload".equals(((String) json.get("type")))) {//文件上传节点
                    String idField = (String) json.get("idField");
                    VariableInstance uploadInstance = exeMap.get(idField);
                    String uploadPath = !ObjectUtils.isEmpty(uploadInstance) && !"null".equals(uploadInstance.getTextValue()) && StringUtils.isNotBlank(uploadInstance.getTextValue())?uploadInstance.getTextValue():"";
                    result.put("uploadPath", uploadPath);
                    continue;
                }else if("environment".equals(((String) json.get("idField"))) ||"releaseType".equals(((String) json.get("idField")))||"projectCycle".equals(((String) json.get("idField")))||"category".equals(((String) json.get("idField")))) {
                    NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get((String) json.get("idField")), (String) json.get("name")+"：");
                    flag = false;
                }else if("array".equals(((String) json.get("type")))){
                    String idField = (String) json.get("idField");
                    strBuilder.append((String) json.get("name"));
                    strBuilder.append(":");
                    strBuilder.append("|");
                    strBuilder.append("\n");

                    @SuppressWarnings("unchecked")
                    List<Object> fieldArray = (List<Object>) json.get("children");

                    VariableInstance comboInstance = exeMap.get(idField);
                    if(comboInstance!=null && !"null".equals(comboInstance.getTextValue()) && StringUtils.isNotBlank(comboInstance.getTextValue())) {
                        JSONArray comboxArr = JSON.parseArray(comboInstance.getTextValue());
                        for (Object cObj : comboxArr) {
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> listMap = (List<Map<String, Object>>)cObj;
                            listMap.stream().forEach(map->{
                                for(Object fieldObject : fieldArray) {
                                    @SuppressWarnings("unchecked")
                                    Map<String, Object> objMap = (Map<String, Object>)fieldObject;
                                    NotifyStringUtil.appendStr(strBuilder, map, (String)objMap.get("idField"), (String)objMap.get("name")+"：");
                                }
                            });
                            strBuilder.append("*************\n");
                        }
                    }

                    strBuilder.append("|");
                    strBuilder.append("\n");
                }else {
                    VariableInstance instance= exeMap.get((String) json.get("idField")+"label");
                    if(instance!=null) {
                        NotifyStringUtil.appendStr(strBuilder, instance,
                                (String) json.get("name") + "：");
                    }else {
                        NotifyStringUtil.appendStr(strBuilder, exeMap.get((String) json.get("idField")),
                                (String) json.get("name") + "：");
                    }
                }
            }
            if(flag && exeMap.containsKey("environment")) {
                NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("environment"), "上线环境：");
            }
            if(flag && exeMap.containsKey("releaseType")) {
                NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("releaseType"), "发布类型：");
            }
            if(flag && exeMap.containsKey("projectCycle")) {
                NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("projectCycle"), "项目：");
            }
            if(flag && exeMap.containsKey("category")) {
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





}
