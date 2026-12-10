package com.yabo.process.listener.dcEbPayOnline;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.entity.ProcessPublishHisEntity;
import com.yabo.process.service.*;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.MapUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.AppJobOaReleaseVo;
import com.yabo.vo.JobOaReleaseVo;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DcEbpayPublishListener implements TaskListener {


    private Logger logger = LoggerFactory.getLogger(getClass());
    ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
    ProcessPublishHisService processPublishHisService = ApplicationContextUtil.getObject(ProcessPublishHisService.class);
    UserService userService = ApplicationContextUtil.getObject(UserService.class);
    HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();


    @Override
    public void notify(DelegateTask delegateTask) {

        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskId = delegateTask.getId();
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        String taskName = delegateTask.getName();

        //  根据流程id查询流程申请单
        ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
        String projectName = processApplyEntity.getProjectName();
        logger.info("dc-ebpay自动发布流程-项目名称{}",projectName);

        //如果中文乱码，线解决乱码
        try {
            Pattern p = Pattern.compile("[\u4e00-\u9fa5]");
            Matcher m = p.matcher(projectName);
            if (!m.find()) {
                projectName = new String(projectName.getBytes("ISO-8859-1"), "UTF-8");
                projectName = java.net.URLDecoder.decode(projectName, "UTF-8");
            }
        }catch (Exception e){
        }

        //  设置流程启动表单参数
        String detail = processApplyEntity.getDetail();
        List<Object> detailJson = JSONArray.parseArray(detail);

        List<Object> json = new ArrayList<>();
        List<JobOaReleaseVo> jobList = new ArrayList<>();


        //  解析detail
        if (detailJson.size() == 1) {
            @SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson.get(0);//开始节点
            for (Map<String, Object> map : detailListMap) {
                //  获取发布信息
                if ("application".equals(map.get("id"))) {//获取发布信息

                    if (map.keySet().contains("children") && map.get("children") != null) {
                        //  获取需要发布的应用信息 -- 及JobOaReleaseVo
                        json = MapUtil.publishDC(map.get("children").toString(), projectName);

                        for (Object job : json) {
                            List<Map<String, Object>> mapList = (List<Map<String, Object>>) job;
                            for (Map<String, Object> objectMap : mapList) {
                                JobOaReleaseVo jobOaReleaseVo = new JobOaReleaseVo();
                                jobOaReleaseVo.setJobName(objectMap.get("name").toString());
                                jobOaReleaseVo.setBatch("1");
                                jobOaReleaseVo.setEnv(objectMap.get("env").toString());
                                Map<String, Object> parameters = (Map<String, Object>) objectMap.get("parameters");
//                                parameters.put("action", "deploy");
                                jobOaReleaseVo.setParamMap(parameters);
                                jobOaReleaseVo.setProjectName(objectMap.get("project_name").toString());
                                jobList.add(jobOaReleaseVo);
                            }
                        }

                    }
                }
            }
        }
        String userId = "";
        String userName = "";
        /** 获取上一个节点审批人 并 推送 **/
        List<HistoricTaskInstance> list = historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId).orderByTaskCreateTime().desc().list();
        //  发布节点忽略
        if (list.size() > 0){
            HistoricTaskInstance historicTaskInstance = list.get(0);

            //  获取上一个节点的审批人
            if (historicTaskInstance != null){
                userId = historicTaskInstance.getAssignee();
                Optional<UserEntity> userEntity = userService.findById(userId);
                userName = userEntity.map(UserEntity::getName).orElse("");
                logger.info("上一节点审批人：" + userEntity.map(UserEntity::getName));
            }else {
                logger.info("上一节点信息获取失败");
            }
        }


        //  构建参数
        AppJobOaReleaseVo appJobOaReleaseVo = new AppJobOaReleaseVo();
        appJobOaReleaseVo.setProcInstId(processInstanceId);
        appJobOaReleaseVo.setUserId(userId); //从表单中获取
        appJobOaReleaseVo.setUserName(userName);
        appJobOaReleaseVo.setProcessType(processApplyEntity.getType());
        appJobOaReleaseVo.setJobList(jobList);
        appJobOaReleaseVo.setCategory("");
        String resultMsg = "";
        String historyId = "";
        boolean jenkinsResult = false;
        try{
            resultMsg = CMDBUtil
                    .postApiValue("publish-new-java", "/publish/jenkinsJob/oa/buildMultiByProcInstIdForDc", appJobOaReleaseVo);


            cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(resultMsg);
            int code = (Integer) jsonObject.get("code");

            if (code == 0) {
                jenkinsResult = true;
                logger.info("data数据集 : " + jsonObject.get("data"));
                List<Map<String,Object>> resultList = (List<Map<String,Object>>) jsonObject.get("data");
                if (resultList == null || resultList.size() == 0) {
                    jenkinsResult = false;
                    resultList = Collections.emptyList();
                    resultMsg = "发布接口未返回有效发布记录：" + resultMsg;
                }
                for (Map<String, Object> resultMap : resultList) {
                    String jobName = resultMap.get("jobName").toString();
                    String publishId = resultMap.get("publishId").toString();
                    if (historyId.equals("")){
                        historyId = jobName + ":" + publishId;
                    }else {
                        historyId = historyId + "," + jobName + ":" + publishId;
                    }

                    ProcessPublishHisEntity entity = new ProcessPublishHisEntity();
                    entity.setHistoryId(publishId);
                    entity.setProcInstId(appJobOaReleaseVo.getProcInstId());
                    entity.setDeployTime(LocalDateTime.now());
                    logger.info("====DC-ebpay ProcInstId:[{}]====", appJobOaReleaseVo.getProcInstId());

                    logger.info("====DC-ebpay hisId:[{}]====", publishId);
                    processPublishHisService.save(entity);
                }
            }

            logger.info("---------------------DC-ebpay自动化jenkinsResult:{}", jenkinsResult);

        }catch (Exception e){
            e.printStackTrace();
            jenkinsResult = false;
            logger.info("发布失败,请检查!!!" + e.getMessage());
            resultMsg = "发布启动异常：" + e.getClass().getSimpleName() + "：" + e.getMessage()
                    + "\n接口返回：" + resultMsg;
        }

        if (!jenkinsResult) {
            DcEbpayAlertSupport.notifyStartFailure(delegateTask, resultMsg);
        }

        //获取流程任务节点表单
        FormService formServcie = ApplicationContextUtil.getObject(FormService.class);
        FormEntity formEntity = formServcie.findByModelKeyAndNodeId(modelKey, taskDefinitionKey);
        String configuration = formEntity.getConfiguration();
        JSONArray jsonArray = JSON.parseArray(configuration);

        //拼凑act_log详情内容
        List<Map<String, Object>> det = new ArrayList<Map<String, Object>>();
        Map<String, Object> status = new HashMap<String, Object>();
        status.put("status", taskName);
        det.add(status);

        for (Object obj : jsonArray) {
            Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
            Object idField = paramForm.get("idField");
            if (ObjectUtils.isEmpty(idField)) {
                return;
            }
            Map<String, Object> param = new HashMap<String, Object>();
            param.put("id", idField.toString());
            param.put("name", paramForm.get("name"));
            if (("jenkinsResult").equals(String.valueOf(idField))) {
                param.put("value", jenkinsResult);
            } else if (("remark").equals(String.valueOf(idField))) {
                param.put("value", resultMsg);
            } else if ("historyId".equals(String.valueOf(idField))) {
                param.put("value", historyId);
            } else {
                param.put("value", null);
            }
            det.add(param);
        }

        //提交任务日志
        ActLogEntity actLogEntity = new ActLogEntity();
        actLogEntity.setUserName(userName);
        actLogEntity.setProcessInstanceId(processInstanceId);
        actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
        actLogEntity.setDetail(JSON.toJSONString(det));
        actLogEntity.setOperateTime(new Date());
        ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
        actLogService.save(actLogEntity);


        //提交任务节点
        TaskService taskServcie = ApplicationContextUtil.getObject(TaskService.class);
        taskServcie.claim(taskId, userName);
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("jenkinsResult", jenkinsResult);
        params.put("remark", resultMsg);
        taskServcie.complete(taskId, params);
        logger.info("======================DC-ebpay发布结束======================");

    }
}
