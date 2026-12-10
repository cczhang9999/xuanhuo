package com.yabo.domainsPool.listener;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.domainsPool.entity.CertificateEntity;
import com.yabo.domainsPool.service.CertificatePoolService;
import com.yabo.domainsPool.service.impl.DomainAutoBuyResultAsyncUnicornService;
import com.yabo.exception.BusinessException;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.GitlabConfigEntity;
import com.yabo.system.service.GitlabConfigService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import com.yabo.util.ProcessUtil;
import com.yabo.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.task.Task;
import org.apache.http.Header;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicHeader;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 证书自动购买结果查
 */
@Slf4j
public class DomainCheckListener implements TaskListener {

    @Override
    public void notify(DelegateTask delegateTask) {

        log.info("********************域名检测DomainCheckListener:" + delegateTask.getId());

        String taskId = delegateTask.getId();
        try {
            log.info("===============域名检测 taskId:" + taskId + "=================");


            CertificatePoolService certificatePoolService = ApplicationContextUtil.getObject(CertificatePoolService.class);

            String processInstanceId = delegateTask.getProcessInstanceId();
            log.info("--------------processInstanceId: " + processInstanceId);
            String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
            log.info("--------------taskDefinitionKey: " + taskDefinitionKey);

            String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
            String taskName = delegateTask.getName();
            String userName = "流程系统";
            String remark = "";
            boolean checkStatus = false;
            Map<String, Object> processParam = ProcessUtil.getProcessParams(processInstanceId);
            String cdnType = processParam.get("cdnType").toString();

            List<String> checkSuccessList = new ArrayList<>();
            List<String> checkFailList = new ArrayList<>();

            //从证书池中获取
            List<CertificateEntity> certificateEntityList = certificatePoolService.findByProcessInstanceId(processInstanceId);
            List<String> listDomain = certificateEntityList.stream().map(CertificateEntity::getHostDomain).collect(Collectors.toList());
            if (cdnType.equals("2")){
                listDomain.stream().forEach(x->checkSuccessList.add(x));
            }else {

                //通过projectName获取GitlabConfigEntity中的validPath
                GitlabConfigService gitlabConfigService = ApplicationContextUtil.getObject(GitlabConfigService.class);
                //域名购买参数逻辑修改
//                GitlabConfigEntity gitlabConfigEntity = gitlabConfigService.findByProjectName(processApply.getProjectName());
                Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);

                String projectName = mapParam.get("projectName").toString();

                String env = mapParam.get("env").toString();

                String branch = mapParam.get("branch").toString();

                GitlabConfigEntity gitlabConfigEntity = gitlabConfigService.findByProjectNameAndEnvAndBranch(projectName, env, branch);

                //域名检测
                int times = 1;

                //查询域名是否可用  内置重试机制
                checkDomainUse(listDomain, checkSuccessList, gitlabConfigEntity, checkFailList, times, certificatePoolService);

                log.info("----------------checkSuccessList:{},checkFailList:{}", checkSuccessList, checkFailList);

                if (checkFailList.size() == 0 && checkSuccessList.size() > 0) {//没有失败的
                    checkStatus = true;
                }
            }




            remark += "可用域名为：" + checkSuccessList.toString() + "，不可用域名为：" + checkFailList.toString() + "。";
            if (checkFailList.size() > 0) {
                remark += "请人工核查不可用域名。";
            }

            for (String failDomain : checkFailList) {
                //修改失败的域名为 3
                try{
                    updateCertStatus(certificatePoolService, failDomain, 3);
                    log.info("修改检测域名节点 失败的状态为 3 ：" + failDomain);
                }catch (Exception e){
                    log.info("该" + failDomain + "域名修改证书池异常!!!!!!!!" + e.getStackTrace());
                }
            }

            for (String domain : checkSuccessList) {
                //修改数据库成功状态
                try{
                    updateCertStatus(certificatePoolService, domain, 2);
                    log.info("证书池修改为2成功！！" + domain);
                }catch (Exception e){
                    log.info("该" + domain + "域名修改证书池异常!!!!!!!!" + e.getStackTrace());
                }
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
                    break;
                }
                Map<String, Object> param = new HashMap<String, Object>();
                param.put("id", idField.toString());
                if (("checkStatus").equals(String.valueOf(idField))) {
                    param.put("value", checkStatus);
                } else if (("remark").equals(String.valueOf(idField))) {
                    param.put("value", remark);
                } else if (("accessSuccessList").equals(String.valueOf(idField))) {
                    param.put("value", JSON.toJSONString(checkSuccessList));
                } else if (("accessFailSuccessList").equals(String.valueOf(idField))) {
                    param.put("value", JSON.toJSONString(checkFailList));
                } else {
                    param.put("value", null);
                }
                param.put("id", idField.toString());
                param.put("name", paramForm.get("name"));
                detail.add(param);
            }

            //保存最终可使用域名与失败的域名
            log.info("---------保存最终可使用域名与失败的域名开始-------");
            DomainAutoBuyResultAsyncUnicornService domainAutoBuyResultAsyncUnicornService = ApplicationContextUtil.getObject(DomainAutoBuyResultAsyncUnicornService.class);
            domainAutoBuyResultAsyncUnicornService.saveDomainResult(processInstanceId, checkSuccessList, listDomain);
            log.info("---------保存最终可使用域名与失败的域名结束-------");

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
            params.put("remark", remark);
            params.put("checkStatus", checkStatus);
            taskServcie.complete(taskId, params);

            log.info("---------------------------------域名检测是否可用节点结束！--------------------------");
        } catch (BusinessException e) {
            e.printStackTrace();
        }

    }

    /**
     * 检测域名是否可用
     *
     * @param listDomain
     * @param checkSuccessList
     * @param gitlabConfigEntity
     * @param checkFailList
     */
    private static int checkDomainUse(List<String> listDomain, List<String> checkSuccessList, GitlabConfigEntity gitlabConfigEntity, List<String> checkFailList, int times, CertificatePoolService certificatePoolService) {
        if (times > 6) {
            log.info("--------重试机制结束-------");
            return 0;
        }
        //先清除前一次的历史数据
        checkSuccessList.clear();
        checkFailList.clear();
        listDomain.parallelStream().forEach(domain -> {
            String url = "https://" + domain.trim() + gitlabConfigEntity.getValidPath().trim();
            log.info("--------------------域名检测 url：{}", url);
            Header[] headers = new BasicHeader[]{};
            List<NameValuePair> params = new LinkedList<NameValuePair>();
            int code = -1;
            try {
                code = HttpClientUtil.getStatusCode(url, params, headers);
            } catch (Exception e) {
                log.info("第" + times + "次检测域名:" + domain + "不可用");
            }

            log.info("-------------------code:{}", code);

            if (200 == code) {
                if (!checkSuccessList.contains(domain)) {
                    checkSuccessList.add(domain);
                    log.info("检测域名是否可用成功域名：" + domain);
                }
            } else {
                if (!checkFailList.contains(domain)) {
                    checkFailList.add(domain);
                }
            }
        });
        log.info("第" + times + "次域名检测结束！！！---------  失败的集合为：" + checkFailList.toString());
        log.info("第" + times + "次域名检测结束！！！---------  成功的集合为：" + checkSuccessList.toString());

        //如果存在失败集合  则进行重试
        //重试机制
        if (checkFailList.size() > 0) {
            try {
                Thread.sleep(10000);
                int i = checkDomainUse(listDomain, checkSuccessList, gitlabConfigEntity, checkFailList, times + 1, certificatePoolService);
                return i;
            } catch (InterruptedException e) {
                return 0;
            }
        } else {
            return 1;
        }
    }

    /**
     * 配置失败修改证书池状态
     *
     * @param certificatePoolService
     * @param domain
     */
    private static void updateCertStatus(CertificatePoolService certificatePoolService, String domain, int status) {
        CertificateEntity cert = certificatePoolService.findByHostDomain(domain);
        cert.setStatus(status);
        certificatePoolService.save(cert);
    }

}
