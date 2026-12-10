package com.yabo.process.listener.domain.buyAndConfigurate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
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
import com.yabo.util.CMDBUtil;
import com.yabo.util.HttpClientUtil;
import com.yabo.util.ProcessUtil;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;

import java.util.*;

public class DomainCheckTask {

    public static Logger logger = LoggerFactory.getLogger(DomainCheckTask.class);

    public final static String domainCheckTask = "process:task:domain_chek_task";
    private final static String domainCheckTaskLock = "process:task:domain_chek:lock";
    //    private static int runtimes = 1;
    private static Map<String, List<String>> checkSuccessListMap = new HashMap<>(); //
    private static Map<String, List<String>> checkFailListMap = new HashMap<>(); //
    private static Map<String, Integer> runtimesMap = new HashMap<>(); //

    /**
     * 获取任务锁的key
     *
     * @return
     */
    public static String getDomainCheckTaskLock(String taskId) {
        return domainCheckTaskLock.concat(":").concat(taskId);
    }

    /**
     * 执行自动购买域名查询结果任务
     *
     * @param taskId 任务id
     * @return 1查询完毕，0查询等待，-1查询异常
     */
    public static int executeTask(String taskId) {
        try {
            logger.info("===============域名检测 taskId:" + taskId + "=================");

            ProcessEngine processEngine = ApplicationContextUtil.getObject(ProcessEngine.class);
            Task task = processEngine.getTaskService().createTaskQuery().taskId(taskId).singleResult();
            System.out.println("--------------task: " + task);
            if (ObjectUtils.isEmpty(task)) {
                return 1;
            }

            List<String> checkSuccessList = checkSuccessListMap.get(taskId) != null ? checkSuccessListMap.get(taskId) : new ArrayList<>();
            List<String> checkFailList = checkFailListMap.get(taskId) != null ? checkFailListMap.get(taskId) : new ArrayList<>();

            int runtimes = runtimesMap.get(taskId) != null ? runtimesMap.get(taskId) : 1;
            logger.info("-------------------域名检测runtimes:{}", runtimes);

            String processInstanceId = task.getProcessInstanceId();
            System.out.println("--------------processInstanceId: " + processInstanceId);
            String taskDefinitionKey = task.getTaskDefinitionKey();
            System.out.println("--------------taskDefinitionKey: " + taskDefinitionKey);

            String modelKey = task.getProcessDefinitionId().split(":")[0];
            String taskName = task.getName();
            String userName = "流程系统";
            String remark = "";
            boolean checkStatus = false;

            if (runtimes > 3) {
                if (checkSuccessList.size() > 0) {
                    checkStatus = true;
                }
                remark = "超过最大查询次数（3次），停止查询。";
                logger.info("----runtimes >3 , 结束。 checkStatus:{}", checkStatus);
            } else {

                List<String> listDomain = new ArrayList<>();

                //获取证书购买成功的域名
                ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
                List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node10");
                ActLogEntity initActLog = initActLogList.get(0);

                List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
                logger.info("---------------域名检测 detailArr:{}", detailArr);
                for (Object detail : detailArr) {
                    Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
                    if (StringUtils.equals("certBuySuccessList", (String) paramForm.get("id"))) {
                        listDomain = Arrays.asList(String.valueOf(paramForm.get("value")).trim().split(",").clone());
                    }
                }
                //通过processInstanceId获取ProcessApplyEntity中的projectName
                ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
                ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(processInstanceId);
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
                logger.info("----------------开始第 {} 次查询", runtimes);
                int times = 1;
                checkDomainUse(listDomain, checkSuccessList, gitlabConfigEntity, checkFailList, times);

                logger.info("----------------checkSuccessList:{},checkFailList:{}", checkSuccessList, checkFailList);
                checkSuccessListMap.put(taskId, checkSuccessList);
                checkFailListMap.put(taskId, checkFailList);

                if (checkFailList.size() == 0 && checkSuccessList.size() > 0) {//没有失败的
                    checkStatus = true;
                }
                if (checkFailList.size() > 0 && runtimes < 3) {
                    runtimes++;
                    runtimesMap.put(taskId, runtimes);
                    return 0;
                }

            }
            remark += "可用域名为：" + checkSuccessList.toString() + "，不可用域名为：" + checkFailList.toString() + "。";
            if (checkFailList.size() > 0) {
                remark += "请人工核查不可用域名。";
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
            logger.info("---------保存最终可使用域名与失败的域名开始-------");
            DomainAutoBuyResultAsyncService domainAutoBuyResultAsyncService = ApplicationContextUtil.getObject(DomainAutoBuyResultAsyncService.class);
            domainAutoBuyResultAsyncService.saveDomainResult(processInstanceId, checkSuccessList);
            logger.info("---------保存最终可使用域名与失败的域名结束-------");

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

            checkFailListMap.remove(taskId);
            checkSuccessListMap.remove(taskId);
            runtimesMap.remove(taskId);
            logger.info("---------------------------------域名检测是否可用节点结束！--------------------------");
            return 1;
        } catch (BusinessException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 检测域名是否可用
     *
     * @param listDomain
     * @param checkSuccessList
     * @param gitlabConfigEntity
     * @param checkFailList
     */
    private static int checkDomainUse(List<String> listDomain, List<String> checkSuccessList, GitlabConfigEntity gitlabConfigEntity, List<String> checkFailList, int times) {
        if (times > 3){
            return 0;
        }
        //先清除前一次的历史数据
        checkSuccessList.clear();
        checkFailList.clear();
        listDomain.parallelStream().forEach(domain -> {
            String url = "https://" + domain.trim() + gitlabConfigEntity.getValidPath().trim();
            logger.info("--------------------域名检测 url：{}", url);
            Header[] headers = new BasicHeader[]{};
            List<NameValuePair> params = new LinkedList<NameValuePair>();
            int code = -1;
            try {
                code = HttpClientUtil.getStatusCode(url, params, headers);
            } catch (Exception e) {
                logger.info("第" + times + "次检测域名:" + domain + "不可用");
            }

            logger.info("-------------------code:{}", code);

            if (200 == code) {
                if (!checkSuccessList.contains(domain)) {
                    checkSuccessList.add(domain);
                }
            } else {
                if (!checkFailList.contains(domain)) {
                    checkFailList.add(domain);
                }
            }
        });
        logger.info("第" + times + "次域名检测结束！！！---------  失败的集合为：" + checkFailList.toString());
        logger.info("第" + times + "次域名检测结束！！！---------  成功的集合为：" + checkSuccessList.toString());

        //如果存在失败集合  则进行重试
        //重试机制
        if (checkFailList.size() > 0){
            try {
                Thread.sleep(5000);
                int i = checkDomainUse(listDomain, checkSuccessList,gitlabConfigEntity, checkFailList, times + 1);
                return i;
            } catch (InterruptedException e) {
                return 0;
            }
        }else {
            return 1;
        }
    }
}
