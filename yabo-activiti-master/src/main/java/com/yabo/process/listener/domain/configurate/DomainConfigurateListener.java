package com.yabo.process.listener.domain.configurate;

import cn.hutool.core.lang.TypeReference;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;

import com.yabo.constant.ResponseCodeEnum;
import com.yabo.exception.BusinessException;
import com.yabo.process.entity.ActLogEntity;

import com.yabo.process.service.ActLogService;

import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.ProcessUtil;
import com.yabo.util.RedisUtils;

import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;

/**
 * @author leiz
 */
public class DomainConfigurateListener implements TaskListener {

	private static final long serialVersionUID = 1L;
	private final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void notify(DelegateTask delegateTask) {
    	RedisUtils redisUtils= ApplicationContextUtil.getObject(RedisUtils.class);
        redisUtils.setList(DomainConfigurateResultTask.domainConfigurateResultTask, delegateTask.getProcessInstanceId(),86400L);
        logger.debug("domain configurate start.");
        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        String taskId = delegateTask.getId();
        String userName = "流程系统";
        String taskName = delegateTask.getName();
        TaskEntity task = (TaskEntity) delegateTask;
        List<IdentityLinkEntity> listIdentityLink = task.getProcessInstance().getIdentityLinks();
        Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
        String fromUser = "";
        List<String> domainList = new ArrayList<>();
        List<String> nameServerList = new ArrayList<>();
        String tagId = "";
        String templateId = "";
        String hosterId = "";
        List<String> projects = new ArrayList<>();
        for (IdentityLinkEntity identityLink : listIdentityLink) {
            if ("starter".equals(identityLink.getType())) {
                if (StringUtils.isNotBlank(identityLink.getUserId())) {
                    UserService userService = ApplicationContextUtil.getObject(UserService.class);
                    Optional<UserEntity> starter = userService.findById(identityLink.getUserId());
                    if (!ObjectUtils.isEmpty(starter)) {
                        fromUser = starter.map(UserEntity::getName).orElse("");
                    }

                }
            }
        }
        logger.debug("start domain config param map {}", JSONUtil.toJsonStr(mapParam));
        Object domainContentObject = mapParam.get("domainList");
        if (!ObjectUtils.isEmpty(domainContentObject)) {
            domainList = Arrays.asList(String.valueOf(domainContentObject).trim().split(",").clone());

        }
        Object categoryContentObject = mapParam.get("category");
        if (!ObjectUtils.isEmpty(categoryContentObject)) {
            projects = (List<String>) categoryContentObject;
        }
        Object nsContentObject = mapParam.get("nsList");
        if (!ObjectUtils.isEmpty(nsContentObject)) {
            nameServerList = Arrays.asList(String.valueOf(nsContentObject).trim().split(
                    ",").clone());

        }
        Object hosterIdObject = mapParam.get("providerId");
        if (!ObjectUtils.isEmpty(hosterIdObject)) {
            hosterId = String.valueOf(hosterIdObject);
        }

        Object tagIdObject = mapParam.get("domainLableId");
        if (!ObjectUtils.isEmpty(tagIdObject)) {
            tagId = String.valueOf(tagIdObject);
        }
        Object templateIdObject = mapParam.get("templateId");
        if (!ObjectUtils.isEmpty(templateIdObject)) {
            templateId = String.valueOf(templateIdObject);
        }

        String configResult = doConfigurate(fromUser, domainList,
                nameServerList, projects, hosterId,
                tagId, templateId
        );
        DomainConfigurateResponse<DomainConfigurateTask> res = JSONUtil.toBean(
                configResult,
                new TypeReference<DomainConfigurateResponse<DomainConfigurateTask>>() {
                }, true
        );
        boolean confResult=false;
        if (res.getCode() == 0) {
        	confResult=true;
        }
        //请求成功
        String configTask = res.getData().getTaskId();
        List<Map<String, Object>> detail = new ArrayList<Map<String, Object>>();
        Map<String, Object> status = new HashMap<String, Object>();
        Map<String, Object> params = new HashMap<String, Object>();
        status.put("status", taskName);
        detail.add(status);
        //提交任务日志
        ActLogEntity actLogEntity = new ActLogEntity();
        actLogEntity.setUserName(userName);
        actLogEntity.setProcessInstanceId(processInstanceId);
        actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
        actLogEntity.setDetail(JSON.toJSONString(detail));
        actLogEntity.setOperateTime(new Date());
        ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
        actLogService.save(actLogEntity);
        //提交任务节点
        TaskService taskServcie = ApplicationContextUtil.getObject(TaskService.class);
        taskServcie.claim(taskId, userName);
        params.put("confOrderNo",configTask);
        params.put("confResult",confResult);
        taskServcie.complete(taskId, params);
        logger.debug(
                "complete task with data {}",
                JSONUtil.toJsonStr(params)
        );
    }



    private String doConfigurate(String userName,
                                 List<String> domainList,
                                 List<String> nameServers, List<String> projects,
                                 String hosterId,
                                 String tagId,
                                 String templateId
    ) {
        try {
            logger.debug("config domain param domainList {},nameServers {}," +
                    "projects {},hosterId {},tageId {},templateId {}");
            DomainConfigurateParam params = new DomainConfigurateParam();
            params.setDomainList(domainList);
            if (nameServers != null && nameServers.size() > 1) {
                params.setNameServers(nameServers);
            }
            if (!"null".equals(hosterId) && StrUtil.isNotEmpty(hosterId)) {
                params.setHosterId(Integer.valueOf(hosterId));
            }
            if (!"null".equals(tagId) && StrUtil.isNotEmpty(tagId)) {
                params.setTagId(Integer.valueOf(tagId));
            }
            if (!"null".equals(templateId) && StrUtil.isNotEmpty(templateId)) {
                params.setTemplateId(Integer.valueOf(templateId));
            }
            params.setFromUser(userName);
            if (projects != null && projects.size() > 0) {
                params.setProjects(projects);
            }
            params.setFromSystem(1);
            logger.debug(
                    "do domain configurate param:{}",
                    JSON.toJSONString(params)
            );
            return CMDBUtil.postApiValue("domain2", "/v2/batch_config_resolve", params);

        }
        catch (BusinessException e) {
            throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_CONFIGURATE_FAIL);
        }
    }
}
