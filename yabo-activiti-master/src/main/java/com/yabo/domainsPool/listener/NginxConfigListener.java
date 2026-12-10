package com.yabo.domainsPool.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.domainsPool.entity.CertificateEntity;
import com.yabo.domainsPool.service.CertificatePoolService;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.system.entity.GitlabConfigEntity;
import com.yabo.system.service.GitlabConfigService;
import com.yabo.util.AesUtils;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.GitlabUtil;
import com.yabo.util.ProcessUtil;
import lombok.SneakyThrows;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.lang3.StringUtils;
import org.gitlab4j.api.GitLabApi;
import org.gitlab4j.api.models.RepositoryFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;


/**
 * 自动配置nginx
 */
public class NginxConfigListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    private final String encryptKey = "8E24712FCDFCB265";

    @SneakyThrows
    @Override
    public void notify(DelegateTask delegateTask) {
        logger.info("=====GitlabConfiguration=================自动配置nginx开始======================");

        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        String taskId = delegateTask.getId();
        String userName = "流程系统";
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskName = delegateTask.getName();
        TaskEntity task = (TaskEntity) delegateTask;
        String serverName = "";

        Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
        String gitPath = mapParam.get("gitPath").toString();
        String projectName = mapParam.get("projectName").toString();

        String env = mapParam.get("env").toString();
        String branch = mapParam.get("branch").toString();

        logger.info("------------------------mapParam:{}", mapParam);
        logger.info("------------------------gitPath:{}", gitPath);
        logger.info("------------------------projectName:{}", projectName);

        GitlabConfigService gitlabConfigService = ApplicationContextUtil.getObject(GitlabConfigService.class);

        //获取gitlab配置-域名购买参数逻辑修改
        GitlabConfigEntity configEntity = gitlabConfigService.findByProjectNameAndEnvAndBranch(projectName, env, branch);
        logger.info("-------configEntity:{}", configEntity);

        logger.info("-------configEntity.getGitlabUrl:{}", configEntity.getGitlabUrl());
        logger.info("-----gitPath.substring(0,gitPath.lastIndexOf(\"/\")):{}", gitPath.substring(0, gitPath.lastIndexOf("/")));

//        //获取域名购买内容
//        ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
//        List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node10");
//        ActLogEntity initActLog = initActLogList.get(0);
        //从证书池中获取
        CertificatePoolService certificatePoolService = ApplicationContextUtil.getObject(CertificatePoolService.class);
        List<CertificateEntity> certificateEntityList = certificatePoolService.findListByStatusAndProcessInstanceId(1,processInstanceId);
        List<String> serverNameList = certificateEntityList.stream().map(CertificateEntity::getHostDomain).collect(Collectors.toList());



//        List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
//        List<String> serverNameList = new ArrayList<>();
//        for (Object detail : detailArr) {
//            Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
//            if (StringUtils.equals("certBuySuccessList", (String) paramForm.get("id"))) {
//                //serverName = paramForm.get("value").toString().replaceAll(","," ");
//                List<String> tmpList = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
//                for (String tmp : tmpList) {
//                    serverNameList.add(tmp);
//                }
//            }
//            if (StringUtils.equals("dnsDomainList", (String) paramForm.get("id"))) {
//                //serverName = paramForm.get("value").toString().replaceAll(","," ");
//                List<String> tmpList = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
//                for (String tmp : tmpList) {
//                    if (!serverNameList.contains(tmp)) {
//                        serverNameList.add(tmp);
//                    }
//
//                }
//            }
//        }
//        serverName = String.join(" ", serverNameList);
        serverName = serverNameList.stream().collect(Collectors.joining());
//
//        logger.info("--------------------nginx serverName：{}", serverName);
        boolean nginxResult = false;
        String remark = "";
        if (StringUtils.isNotEmpty(serverName) && null != configEntity) {

//            logger.info("-------serverName:{}", serverName);

            String host = configEntity.getGitlabUrl();

            String account = configEntity.getGitlabAccount();

            //密码解密
            String decryptPwd = AesUtils.decrypt(configEntity.getGitlabPassword(), encryptKey);
            GitLabApi gitLabApi = GitLabApi.oauth2Login(host, account, decryptPwd);
            logger.info("-------------------gitLabApi" + gitLabApi);
            logger.info("------gitPath:{}", gitPath);
            try {

                Long projectId = Long.parseLong(configEntity.getGitlabProjectId());

                String directory = gitPath.substring(0, gitPath.lastIndexOf("/"));

                final List<String> allFil = GitlabUtil.getAllFiles(gitLabApi, projectId, directory, branch);

                for (int i = 0; i < allFil.size(); i++) {
                    logger.info("-------allFil: " + allFil.get(i));
                    if (allFil.get(i).equals(gitPath)) {
                        logger.info("------allFil.get(i):{}", allFil.get(i));
                        RepositoryFile file = gitLabApi.getRepositoryFileApi().getFile(allFil.get(i), projectId, branch);
                        String content = file.getDecodedContentAsString();

                        logger.info("-------------content:"+content);
                        //如果已经配置了server_name，就追加域名;
                        if (content.indexOf("server_name") != -1) {
//                             content = content.replaceAll("server_name ", "server_name " + serverName + " ");
                            String newStr = String.join(System.lineSeparator(), serverNameList);

                            content = content.replaceAll("server_name", "server_name\n" + newStr );
                            //添加换行符号

                            nginxResult = true;
                            remark = "调用gitlab成功";
                        } else {//没有配置server_name，不是正确的nginx配置文件
//							content += "\nserver_name " + serverName;
                            nginxResult = false;
                            remark = gitPath + " 不是正确的nginx配置文件";
                        }
                        file.encodeAndSetContent(content);
                        gitLabApi.getRepositoryFileApi().updateFile(projectId, file, branch, "128");

                    }
                }

            } catch (Exception e) {
                nginxResult = false;
                remark = e.getMessage();
                e.printStackTrace();
            }
        } else {
            nginxResult = false;
            remark = "没有购买成功的域名，无需调用gitlab";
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
            if (("nginxResult").equals(String.valueOf(idField))) {
                param.put("value", nginxResult);
            } else if (("remark").equals(String.valueOf(idField))) {
                param.put("value", remark);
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
//		params.put("buyOrderNo", buyOrderNo);
        params.put("nginxResult", nginxResult);
        params.put("remark", remark);
        taskServcie.complete(taskId, params);
        logger.info("======================自动配置nginx结束======================");
    }

}