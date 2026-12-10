package com.yabo.process.listener.hybriCloud;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.process.service.HybridCloudService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;

public class HybridCloudChickListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
    HybridCloudService hybridCloudService = ApplicationContextUtil.getObject(HybridCloudService.class);
    FormService formService = ApplicationContextUtil.getObject(FormService.class);


    @Override
    public void notify(DelegateTask delegateTask) {

        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskId = delegateTask.getId();
        String taskName = delegateTask.getName();
        String userName = "流程系统";

        String virtualMachineNames = delegateTask.getVariableInstance("virtualMachineNames").getTextValue();
        logger.info("查询初始化状态节点 -- 虚机名称：" + virtualMachineNames);

        List<String> lt = Arrays.asList(virtualMachineNames.split(","));
        Map<String, Object> pm = new HashMap<>();
        pm.put("names", lt);
        List<Map<String, Object>> vms = hybridCloudService.getVMSByName(pm);

        boolean flag = false;
        StringBuilder message = new StringBuilder();
        for (Map<String, Object> vm : vms) {
            String hostname = vm.get("hostname").toString();
            Integer status = (Integer) vm.get("status");
            message.append(hostname + " : 【" + status + "】").append("\n");
            if (status == 1){
                flag = true;
            }
        }

        //获取流程任务节点表单
        FormEntity formEntity = formService.findByModelKeyAndNodeId(modelKey, taskDefinitionKey);
        String configuration = formEntity.getConfiguration();
        JSONArray jsonArray = JSON.parseArray(configuration);

        //拼凑act_log详情内容
        List<Map<String, Object>> actDetail = new ArrayList<Map<String, Object>>();
        Map<String, Object> status = new HashMap<String, Object>();
        status.put("status", taskName);
        actDetail.add(status);

        for (Object obj : jsonArray) {
            Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
            Object idField = paramForm.get("idField");
            if (ObjectUtils.isEmpty(idField)) {
                return;
            }
            Map<String, Object> actParam = new HashMap<String, Object>();
            actParam.put("id", idField.toString());
            actParam.put("name", paramForm.get("name"));
            if (("remark").equals(String.valueOf(idField))) {
                actParam.put("value", message.toString());
            } else {
                actParam.put("value", null);
            }
            actDetail.add(actParam);
        }

        //提交任务日志
        ActLogEntity actLogEntity = new ActLogEntity();
        actLogEntity.setUserName(userName);
        actLogEntity.setProcessInstanceId(processInstanceId);
        actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
        actLogEntity.setDetail(JSON.toJSONString(actDetail));
        actLogEntity.setOperateTime(new Date());
        ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
        actLogService.save(actLogEntity);


        Map<String, Object> params = new HashMap<String, Object>();
        params.put("status", flag);

        //提交任务节点
        TaskService taskServcie = ApplicationContextUtil.getObject(TaskService.class);
        taskServcie.claim(taskId, userName);

        taskServcie.complete(taskId, params);

    }
}
