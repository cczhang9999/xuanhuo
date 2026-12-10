package com.yabo.process.listener.domain.buy;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.exception.BusinessException;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.ProcessUtil;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;

public class DomainBuyResultTask{

    public static Logger logger = LoggerFactory.getLogger(DomainBuyResultTask.class);

    public final static String domainAutoBuyResultTask="process:task:domain_auto_buy_result_task";
    private final static String domainAutoBuyResultTaskLock="process:task:domain_auto_buy_result_task:lock";

    /**
     * 获取任务锁的key
     * @return
     */
    public static String getDomainAutoBuyResultTaskLock(String taskId){
        return  domainAutoBuyResultTaskLock.concat(":").concat(taskId);
    }


    /**
     * 执行自动购买域名查询结果任务
     *  @param taskId            任务id
     * @return 1查询完毕，0查询等待，-1查询异常
     */
    public static int executeTask(String taskId){

        try {
            logger.info("===============域名自动购买结果查询taskId:"+taskId+"=================");

            ProcessEngine processEngine = ApplicationContextUtil.getObject(ProcessEngine.class);
            Task task = processEngine.getTaskService().createTaskQuery().taskId(taskId).singleResult();
            if(ObjectUtils.isEmpty(task)){
                return 0;
            }
            String processInstanceId=task.getProcessInstanceId();
            String taskDefinitionKey=task.getTaskDefinitionKey();

            String modelKey = task.getProcessDefinitionId().split(":")[0];
            String taskName = task.getName();
            String userName ="流程系统";

            //节点数据
            Map<String,Object> params = null;
            Map<String,Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
            Object buyOrderNo = mapParam.get("buyOrderNo");
            if(ObjectUtils.isEmpty(buyOrderNo)){
                //获取失败节点数据
                params = DomainBuyUtil.getDomainBuyFailResultMap(processInstanceId);
            }else{
                String reusltData = DomainBuyUtil.getDomainBuyResult(String.valueOf(buyOrderNo));
                int result = DomainBuyUtil.formatDomainBuyResult(String.valueOf(buyOrderNo),reusltData);
                if(result==0){
                    return 0;
                }
                //获取成功节点数据
                params = DomainBuyUtil.getDomainBuySuccessResultMap(reusltData);
            }

            //获取流程任务节点表单
            FormService formServcie= ApplicationContextUtil.getObject(FormService.class);
            FormEntity formEntity = formServcie.findByModelKeyAndNodeId(modelKey,taskDefinitionKey);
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
                    continue;
                }
                Map<String,Object> param = new HashMap<String,Object>();
                param.put("id",idField.toString());
                param.put("name",paramForm.get("name"));
                param.put("value",params.get(idField.toString()));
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
            taskServcie.complete(taskId,params);
            return 1;
        } catch (BusinessException e) {
            e.printStackTrace();
        }
        return 0;
    }











}
