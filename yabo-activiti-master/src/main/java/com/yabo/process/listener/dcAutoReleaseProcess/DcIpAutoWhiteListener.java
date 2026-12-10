package com.yabo.process.listener.dcAutoReleaseProcess;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.ipAddWhite.entity.IpJob;
import com.yabo.ipAddWhite.service.IpAddWhiteAsyncService;
import com.yabo.ipAddWhite.service.IpAddWhiteService;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;

public class DcIpAutoWhiteListener implements TaskListener {

    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);
    ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
    IpAddWhiteService ipAddWhiteService = ApplicationContextUtil.getObject(IpAddWhiteService.class);

    @Override
    public void notify(DelegateTask delegateTask) {

        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskId = delegateTask.getId();
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        String taskName = delegateTask.getName();

        /* 调用ip加白系统 */
        //从流程申请单中获取数据
        IpJob ipJob = new IpJob();
        Map<String,String> user = new HashMap<>();

        ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
        String det = processApplyEntity.getDetail();
        List<List> applys = JSON.parseArray(det, List.class);
        List<Map<String, Object>> apply = applys.get(0);
        String userName = "";
        String ipRemark = "";
        for (Map<String, Object> map : apply) {
            //-----不能使用switch case  因为有一组数据不匹配会报空指针异常---
            //项目名称
            String id = (String) map.get("id");
            if ("approver".equals(id)){
                String name = (String) map.get("value");
                if (!name.isEmpty()){
                    userName = name.split("@")[0];
                }
                continue;
            }

            if ("projectId".equals(id)) {
                Integer projectId = (Integer) map.get("value");
                ipJob.setProjectId(projectId);
                continue;
            }
            //加白ip
            if ("ips".equals(id)) {
                String value = (String) map.get("value");
                String[] ips = value.split("[\\r\\n]+");
                List<String> list = Arrays.asList(ips);
                ipJob.setIps(list);
                continue;
            }
            //git路径
            if ("fileAddress".equals(id)) {
                ipJob.setFilePath((String) map.get("value"));
                continue;
            }
            //ip注释
            if ("ipRemake".equals(id)) {
                //将ip注释 拼接上申请人名称
                
                ipRemark = (String) map.get("value");
                continue;
            }
            //备注
            if ("remake".equals(id)) {
                ipJob.setRemark((String) map.get("value"));
                continue;
            }
        }
        ipJob.setCodeComment(ipRemark+"-"+userName);
        logger.info("ip加白远程调用开始："+processInstanceId);
        boolean result = true;
        //ip加白
        try {
            int parent = ipAddWhiteService.addJob(ipJob, user, processInstanceId);
            if (parent <= 0){
                result = false;
            }
        }catch (Exception e){
            result = false;
        }


        //获取流程任务节点表单
        FormService formServcie = ApplicationContextUtil.getObject(FormService.class);
        FormEntity formEntity = formServcie.findByModelKeyAndNodeId(modelKey, taskDefinitionKey);
        String configuration = formEntity.getConfiguration();
        JSONArray jsonArray = JSON.parseArray(configuration);

        //拼凑act_log详情内容
        List<Map<String, Object>> detail = new ArrayList<Map<String, Object>>();
        Map<String, Object> status = new HashMap<String, Object>();
        status.put("status", taskName);
        detail.add(status);

        for (Object obj : jsonArray) {
            Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
            Object idField = paramForm.get("idField");
            if (ObjectUtils.isEmpty(idField)) {
                return;
            }
            Map<String, Object> param = new HashMap<String, Object>();
            param.put("id", idField.toString());
            param.put("name", paramForm.get("name"));
            if (("result").equals(String.valueOf(idField))) {
                param.put("value", result);
//            } else if (("remark").equals(String.valueOf(idField))) {
//                param.put("value", resultMsg);
            } else {
                param.put("value", null);
            }
            detail.add(param);
        }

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
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("result", result);
//        params.put("remark", resultMsg);
        taskServcie.complete(taskId, params);
        logger.info("======================dcip自动加白结束======================");
    }

}
