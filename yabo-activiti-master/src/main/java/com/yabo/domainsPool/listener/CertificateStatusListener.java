package com.yabo.domainsPool.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.domainsPool.entity.CertificateEntity;
import com.yabo.domainsPool.service.CertificatePoolService;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.ProcessUtil;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;


public class CertificateStatusListener implements TaskListener {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void notify(DelegateTask delegateTask) {

        logger.info("======================修改证书池状态节点======================");
        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskId = delegateTask.getId();
        String taskName = delegateTask.getName();
        String userName = "流程系统";
        boolean size = true;

        Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
        int certCount = 0;
        String domainType = "";
        Object domainList = mapParam.get("domainList");
        logger.info("******************domainList" + domainList);

        JSONArray resultArray = JSON.parseArray(domainList.toString());
        for (Object result : resultArray) {
            JSONArray objArray = JSON.parseArray(result.toString());
            for (Object obj : objArray) {
                Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                if (paramForm.size() == 0){
                    continue;
                }
                //证书数量
                if (StringUtils.equals("domainKey", paramForm.get("id").toString())) {
                    String count = paramForm.get("value").toString();
                    certCount = Integer.parseInt(count);
                }

                //证书类型
                if (StringUtils.equals("cdnType", paramForm.get("id").toString())) {
                    domainType = paramForm.get("value").toString();
                }
            }
        }
        //睡眠1秒
        //添加随机休眠时间
        Random rand = new Random();
        int randomNumber = rand.nextInt(1000);
        try {
            Thread.sleep(randomNumber);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        String result = "";
        //从证书池中获取
        CertificatePoolService certificatePoolService = ApplicationContextUtil.getObject(CertificatePoolService.class);
        logger.info("获取的域名证书类型:{},获取的数量为:{}",domainType,certCount );
        List<CertificateEntity> certificateEntityList = certificatePoolService.findListByStatus(0, certCount, domainType);
        List<String> list = certificateEntityList.stream().map(x -> x.getHostDomain()).collect(Collectors.toList());
        logger.info("获取的域名证书集合为:" + list);
        if (certificateEntityList.size() > 0) {
            //修改证书池域名状态 添加流程id 设置使用时间
            certificateEntityList.stream().forEach(x -> {
                x.setStatus(1);
                x.setProcessInstanceId(processInstanceId);
                x.setUseTime(new Date());
            });
            certificatePoolService.saveAll(certificateEntityList);
            result = "证书池修改成功!";
        }else {
            size = false;
            logger.info("证书池中没有可使用域名！！！");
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
            if (("remark").equals(String.valueOf(idField))) {
                param.put("value", result);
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


        Map<String, Object> params = new HashMap<String, Object>();
        params.put("cdnType", domainType);
        params.put("size", size);
        //提交任务节点
        TaskService taskServcie = ApplicationContextUtil.getObject(TaskService.class);
        taskServcie.claim(taskId, userName);

        taskServcie.complete(taskId,params);
        logger.info("======================修改证书池状态节点结束======================");
    }
}
