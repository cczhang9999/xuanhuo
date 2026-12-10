package com.yabo.process.listener.hybriCloud;



import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.process.service.HybridCloudService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

public class HybridCloudInstallListener implements TaskListener {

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

        ProcessApplyEntity entity = processApplyService.findByProcessInstanceId(processInstanceId);
        String detail = entity.getDetail();
        List<List> lists = JSONObject.parseArray(detail, List.class);
        List<Map<String, Object>> list = (List<Map<String, Object>>) lists.get(0);

        //  虚拟机名称
        StringBuilder virtualMachineNames = new StringBuilder();

        Map<String, Object> param = new HashMap<>();

        for (Map<String, Object> map : list) {

            String id = (String) map.get("id");
            List<String> content = new ArrayList<>();
            if ("script".equals(id)) {
                int script = (int) map.get("scriptId");
                param.put("script_tmp_id", script);
                continue;
            }
            if ("template".equals(id)) {
                String template = (String) map.get("value");
                param.put("template_name", template);
                continue;
            }
            if ("content".equals(id)) {
                List<List> contentLists = (List) map.get("children");

                for (List<Map> contentList : contentLists) {

                    String name = "";
                    String ip = "";
                    String cpu = "";
                    String host = "";
                    String mem = "";
                    String disk = "";
                    String cluster = "";
                    String datacenter = "";
                    for (Map<String, String> contMap : contentList) {

                        if (contMap.get("id").equals("name")) {   //虚拟机名称
                            name = contMap.get("value");
                            virtualMachineNames.append(name).append(",");
                        }

                        if (contMap.get("id").equals("ip")) {   //IP
                            ip = contMap.get("value");
                        }

                        if (contMap.get("id").equals("cpu")) {   //CPU
                            cpu = contMap.get("value");
                        }

                        if (contMap.get("id").equals("mem")) {   //内存
                            mem = contMap.get("value");
                        }

                        if (contMap.get("id").equals("disk")) {   //硬盘
                            disk = contMap.get("value");
                        }

                        if (contMap.get("id").equals("host")) {   //宿主机
                            host = contMap.get("value");
                        }

                        if (contMap.get("id").equals("cluster")) {   //集群
                            cluster = contMap.get("value");
                        }

                        if (contMap.get("id").equals("datacenter")) {   //数据中心
                            datacenter = contMap.get("value");
                        }
                    }
                    String mess = name + "," + ip + "," + cpu + "," + mem + "," + disk + "," + host + "," + cluster + "," + datacenter;
                    content.add(mess);
                }
                param.put("content", content);
                continue;
            }

        }
        param.put("source", 1);
        if (param.size() != 4){
            throw new RuntimeException("混合云参数异常缺失");
        }

        List<Integer> result = hybridCloudService.createVms(param);

        boolean flag;
        String remark;
        if (result == null){
            flag = false;
            remark = "虚机装机失败！";
        }else {
            flag = true;
            remark = "虚机装机成功！";
        }
        //  查询装机后的真实ip

        List nameAndId = new ArrayList<>();
        List nameAndIp = new ArrayList<>();
        String message = "";
        String vmNameAndId = "";
        if (flag == true){
            List<String> lt = Arrays.asList(virtualMachineNames.toString().split(","));
            Map<String, Object> pm = new HashMap<>();
            pm.put("names", lt);
            List<Map<String, Object>> vms = hybridCloudService.getVMSByName(pm);
            for (Map<String, Object> vm : vms) {
                String hostname = vm.get("hostname").toString();
                String ip = vm.get("ip").toString();
                String id = vm.get("id").toString();
                nameAndIp.add(hostname + " : " + ip);
                nameAndId.add(hostname + " : " + id);
            }
            message = String.join("\n", nameAndIp);
            vmNameAndId = String.join(",", nameAndId);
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
                actParam.put("value", remark);
            }else if (("message").equals(String.valueOf(idField))){
                actParam.put("value", message);
            }else {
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
        params.put("install", flag);
        params.put("nameAndId", vmNameAndId);
        params.put("virtualMachineNames", virtualMachineNames.toString());
        //提交任务节点
        TaskService taskServcie = ApplicationContextUtil.getObject(TaskService.class);
        taskServcie.claim(taskId, userName);

        taskServcie.complete(taskId,params);

    }
}
