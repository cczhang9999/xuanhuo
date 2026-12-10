package com.yabo.process.listener.domain.buy;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.ProcessUtil;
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
import java.util.regex.Pattern;


/**
 * 域名自动购买
 */
public class DomainAutoBuyListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());


    @Override
    public void notify(DelegateTask delegateTask) {
        logger.info("======================域名自动购买开始======================");
        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        String taskId = delegateTask.getId();
        String userName = "流程系统";
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskName = delegateTask.getName();
        boolean buyResult=true;
        TaskEntity task = (TaskEntity)delegateTask;
        String buyOrderNo=domainBuy(task);
        if(StringUtils.isBlank(buyOrderNo)){
            logger.info("域名自动购买失败！");
            buyResult=false;
        }

        //获取流程任务节点表单
        FormService formServcie= ApplicationContextUtil.getObject(FormService.class);
        FormEntity  formEntity = formServcie.findByModelKeyAndNodeId(modelKey,taskDefinitionKey);
        String configuration=formEntity.getConfiguration();
        JSONArray jsonArray= JSON.parseArray(configuration);

        //拼凑act_log详情内容
        List<Map<String,Object>> detail = new ArrayList<Map<String,Object>>();
        Map<String,Object> status = new HashMap<String,Object>();
        status.put("status",taskName);
        detail.add(status);
        for(Object obj:jsonArray){
            Map<String,Object> paramForm = JSON.parseObject(obj.toString(),Map.class);
            Object idField = paramForm.get("idField");
            if(ObjectUtils.isEmpty(idField)){
                return;
            }
            Map<String,Object> param = new HashMap<String,Object>();
            param.put("id",idField.toString());
            param.put("name",paramForm.get("name"));
            if("buyOrderNo".equals(String.valueOf(idField))){
                param.put("value",buyOrderNo);
            }else if("buyResult".equals(String.valueOf(idField))){
                param.put("value", buyResult);
            }else{
                param.put("value", null);
            }
            detail.add(param);
        }

        //提交任务日志
        ActLogEntity actLogEntity= new ActLogEntity();
        actLogEntity.setUserName(userName);
        actLogEntity.setProcessInstanceId(processInstanceId);
        actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
        actLogEntity.setDetail(JSON.toJSONString(detail));
        actLogEntity.setOperateTime(new Date());
        ActLogService actLogService =ApplicationContextUtil.getObject(ActLogService.class);
        actLogService.save(actLogEntity);

        //提交任务节点
        TaskService taskServcie= ApplicationContextUtil.getObject(TaskService.class);
        taskServcie.claim(taskId,userName);
        Map<String,Object> params =new HashMap<String,Object>();
        params.put("buyOrderNo",buyOrderNo);
        params.put("buyResult",buyResult);
        taskServcie.complete(taskId,params);
        logger.info("======================域名自动购买结束======================");
    }


    /**
     * 域名购买
     */
    public String domainBuy(TaskEntity task){
        try {
            List<IdentityLinkEntity> listIdentityLink= task.getProcessInstance().getIdentityLinks();
            String processInstanceId = task.getProcessInstanceId();
            Map<String,Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
            String starterName=null;
            List<String> listDomain =null;
            Integer domainLableId=null;
            Integer vendorsAccountId=null;
            Integer hosterAccountId=null;
            List<String> listNS=null;
            Integer parsingModelId=null;

            for(IdentityLinkEntity identityLink: listIdentityLink) {
                if("starter".equals(identityLink.getType())) {
                    if(StringUtils.isNotBlank(identityLink.getUserId())){
                        UserService userService = ApplicationContextUtil.getObject(UserService.class);
                        Optional<UserEntity>  starter = userService.findById(identityLink.getUserId());
                        if(!ObjectUtils.isEmpty(starter)){
                            starterName = starter.map(UserEntity::getName).orElse("");
                        }

                    }
                }
            }

            Object domainContentObject =mapParam.get("domainContent");
            if(!ObjectUtils.isEmpty(domainContentObject)){
                listDomain= Arrays.asList(String.valueOf(domainContentObject).trim().split(",").clone());
            }
            Object domainLableObject=mapParam.get("domainLableId");
            if(!ObjectUtils.isEmpty(domainLableObject)){
                domainLableId=Integer.parseInt(domainLableObject.toString());
            }
            Object vendorsAccountObject=mapParam.get("vendorsAccountId");
            if(!ObjectUtils.isEmpty(vendorsAccountObject)){
                vendorsAccountId=Integer.parseInt(vendorsAccountObject.toString());
            }
            Object hosterAccountObject=mapParam.get("hosterAccountId");
            if(!ObjectUtils.isEmpty(hosterAccountObject)){
                hosterAccountId=Integer.parseInt(hosterAccountObject.toString());
            }
            Object domainNSObject=mapParam.get("domainNS");
            if(!ObjectUtils.isEmpty(domainNSObject)){
                listNS=JSON.parseArray(String.valueOf(domainNSObject),String.class);
            }
            Object parsingModelIdObject=mapParam.get("parsingModelId");
            if(!ObjectUtils.isEmpty(parsingModelIdObject)){
                if(isInteger(parsingModelIdObject.toString())){
                    parsingModelId=Integer.parseInt(parsingModelIdObject.toString());
                }

            }
            return DomainBuyUtil.domainBuy(starterName,listDomain ,vendorsAccountId,listNS, domainLableId,hosterAccountId, parsingModelId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public  boolean isInteger(String str) {
        Pattern pattern = Pattern.compile("^[-\\+]?[\\d]*$");
        return pattern.matcher(str).matches();
    }




















}
