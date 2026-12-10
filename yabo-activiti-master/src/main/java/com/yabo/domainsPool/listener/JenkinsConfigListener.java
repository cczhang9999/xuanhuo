package com.yabo.domainsPool.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.exception.UserException;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.JwtUtil;
import com.yabo.util.ProcessUtil;
import com.yabo.vo.AppJobOaReleaseVo;
import io.jsonwebtoken.Claims;
import lombok.SneakyThrows;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * 自动调用jenkins
 */
public class JenkinsConfigListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserService userService;

    /**
     * 获取当前登录用户信息
     *
     * @return
     */
    protected Optional<UserEntity> getUser() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String token = request.getHeader("authorization");
        Claims claims = JwtUtil.verifyJwt(token);
        Map<?, ?> userData = (Map<?, ?>) claims.get("data");
        String userId = String.valueOf(userData.get("user_id"));
        Optional<UserEntity> user = userService.findById(userId);
        if (user.isPresent()) {
            return user;
        } else {
            throw new UserException("无法获取当前登录用户信息！");
        }
    }

    @SneakyThrows
    @Override
    public void notify(DelegateTask delegateTask) {
        logger.info("=====GitlabConfiguration=================自动调用jenkins======================");
        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        String taskId = delegateTask.getId();
        String userName = "流程系统";
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskName = delegateTask.getName();
        Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
        String jenkinsParams = mapParam.get("jenkinsParams").toString();

        logger.info("---------------------jenkinsParams:{}", jenkinsParams);
        String resultMsg = "";
        boolean jenkinsResult = false;
        String historyId = "";

        if (!StringUtils.isEmpty(jenkinsParams)) {
            JSONObject jenkinsParamsObject = JSON.parseObject(jenkinsParams);
            jenkinsParamsObject.put("processInstanceId", processInstanceId);
            logger.info("---------------------jenkinsParamsObject:{}", jenkinsParamsObject);

            AppJobOaReleaseVo appJobOaReleaseVo = new AppJobOaReleaseVo();
            appJobOaReleaseVo.setProcInstId("");

            //调用发布系统-返回historyID
            resultMsg = CMDBUtil.postApiValue("publish-new-java", "/publish/jenkinsJob/build2", jenkinsParamsObject);

            logger.info("---------------------jenkins resultMsg:{}", resultMsg);
            try {
                JSONObject jsonObject = JSON.parseObject(resultMsg);
                logger.info("---------------------jsonObject:{}", jsonObject);
                int code = (Integer) jsonObject.get("code");

                if (code == 0 && StringUtils.equals(jsonObject.get("mesg").toString(), "处理成功")) {
                    historyId = jsonObject.get("data").toString();
                    jenkinsResult = true;
                    logger.info("---------------------jenkinsResult111:{}", jenkinsResult);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        logger.info("---------------------historyId:{}", historyId);

        logger.info("---------------------jenkinsResult222:{}", jenkinsResult);


        String remark = resultMsg;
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
            if (("jenkinsResult").equals(String.valueOf(idField))) {
                param.put("value", jenkinsResult);
            } else if (("remark").equals(String.valueOf(idField))) {
                param.put("value", remark);
            } else if ("historyId".equals(String.valueOf(idField))) {
                param.put("value", historyId);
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
        params.put("jenkinsResult", jenkinsResult);
        params.put("remark", remark);
        taskServcie.complete(taskId, params);
        logger.info("======================自动调用jenkins结束======================");
    }

}