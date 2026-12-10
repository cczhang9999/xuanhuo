package com.yabo.process.listener.domain.buyAndConfigurate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.configuration.GitlabConfiguration;
import com.yabo.ipAddWhite.service.IpAddWhiteAsyncService;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.listener.domain.buy.DomainBuyUtil;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.FailedDomainCallbackUtil;
import com.yabo.util.ProcessUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.lang3.StringUtils;
import org.gitlab4j.api.GitLabApi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.regex.Pattern;


/**
 * 域名自动购买
 */
public class DomainAutoBuyListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());


    @Override
    public void notify(DelegateTask delegateTask) {
        //1.获取流程定义 实例 任务的信息
        Map<String, List<String>> domainMap = new HashMap<>(); //域名主机头对应关系
        logger.info("======================域名自动购买开始======================");
        //获取当前任务的--流程实例
        String processInstanceId = delegateTask.getProcessInstanceId();
        // 任务定定义的key
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        logger.info("======================processInstanceId======================" + processInstanceId);
        logger.info("======================taskDefinitionKey======================" + taskDefinitionKey);
        logger.info("======================delegateTask.getProcessDefinitionId()======================" + delegateTask.getProcessDefinitionId());
        //获取任务id
        String taskId = delegateTask.getId();
        String userName = "流程系统";
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        String taskName = delegateTask.getName();
        logger.info("======================taskName======================" + taskName);

        //2.购买域名
        //订单号
        String buyOrderNo = "";
        boolean buyResult = true;
        TaskEntity task = (TaskEntity) delegateTask;
        try {
            Thread.sleep(5000);//防止过快，出现乱序
            buyOrderNo = domainBuy(task, domainMap);

            logger.info("DomainAutoBuyListener.notify-域名购买成功，单号：" + buyOrderNo);

            if (StringUtils.isBlank(buyOrderNo)) {
                logger.info("域名自动购买失败！");
                buyResult = false;
            }
        } catch (Exception e) {
            logger.error("======================error======================" + e);
            buyResult = false;
        }
        logger.info("======================modelKey======================" + modelKey);
        logger.info("======================taskDefinitionKey======================" + taskDefinitionKey);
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
            if ("buyOrderNo".equals(String.valueOf(idField))) {
                param.put("value", buyOrderNo);
            } else if ("buyResult".equals(String.valueOf(idField))) {
                param.put("value", buyResult);
            } else if ("domainMap".equals(String.valueOf(idField))) {
                param.put("value", JSON.toJSONString(domainMap));
            } else {
                param.put("value", null);
            }
            detail.add(param);
        }

        if (!buyResult) { //域名回调
            try {
//                FailedDomainCallbackUtil failedDomainCallbackUtil = ApplicationContextUtil.getObject(FailedDomainCallbackUtil.class);
//                failedDomainCallbackUtil.domainCallback(processInstanceId);
            } catch (Exception e) {
                e.printStackTrace();
                logger.info("-----------------------------------域名回调失败 err:{},", e.getMessage());
            }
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
        //完成并提交流程参数
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("buyOrderNo", buyOrderNo);
        params.put("buyResult", buyResult);
        taskServcie.complete(taskId, params);
        logger.info("======================域名自动购买结束======================");
    }


    /**
     * 域名购买
     */
    public String domainBuy(TaskEntity task, Map<String, List<String>> domainMap) {
        try {
            //获取开始执行人的名字集合
            List<IdentityLinkEntity> listIdentityLink = task.getProcessInstance().getIdentityLinks();
            String processInstanceId = task.getProcessInstanceId();
            Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
            logger.info("-------------------------------mapParam: " + mapParam);
            String starterName = null;
            List<String> listDomain = new ArrayList<String>();
            Integer domainLableId = null;
            Integer vendorsAccountId = null;
            Integer hosterAccountId = null;
            List<String> listNS = null;
            Integer parsingModelId = null;
            //查找启动人-申请人的信息
            for (IdentityLinkEntity identityLink : listIdentityLink) {
                if ("starter".equals(identityLink.getType())) {
                    if (StringUtils.isNotBlank(identityLink.getUserId())) {
                        UserService userService = ApplicationContextUtil.getObject(UserService.class);
                        Optional<UserEntity> starter = userService.findById(identityLink.getUserId());
                        if (!ObjectUtils.isEmpty(starter)) {
                            starterName = starter.map(UserEntity::getName).orElse("");
                        }

                    }
                }
            }


            Object domainList = mapParam.get("domainList");
            logger.info("-------------------------------domainList: " + domainList);
            JSONArray resultArray = JSON.parseArray(domainList.toString());
            logger.info("-------------------------------resultArray: " + resultArray);

            List<String> tmpDomainList = new ArrayList<>();

            for (Object result : resultArray) {
                JSONArray objArray = JSON.parseArray(result.toString());

                logger.info("-------------------------------objArray: " + objArray);
                for (Object obj : objArray) {
                    logger.info("-------------------------------obj: " + obj);
                    Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);

                    //域名列表
                    if (StringUtils.equals("domainKey", paramForm.get("id").toString())) {
                        Object domainContentObject = paramForm.get("value");
                        if (!ObjectUtils.isEmpty(domainContentObject)) {
                            //  域名集合
                            tmpDomainList = Arrays.asList(String.valueOf(domainContentObject).trim().split("\\n").clone());

                            for (String tmpDomain : tmpDomainList) {
                                //去掉主机头
                                if (tmpDomain.indexOf(".") != -1) {
                                    String domainStr = tmpDomain.substring(tmpDomain.indexOf(".") + 1);
                                    //过滤重复域名
                                    if (!listDomain.contains(domainStr)) {
                                        listDomain.add(domainStr);
                                    }

                                    List<String> domainVal = new ArrayList<>();
                                    if (domainMap.containsKey(domainStr)) {
                                        domainVal = domainMap.get(domainStr);
                                    }
                                    if (!domainVal.contains(tmpDomain)) {
                                        domainVal.add(tmpDomain);
                                    }
                                    domainMap.put(domainStr, domainVal);
                                }
                            }
                        }
                    }
                    if (StringUtils.equals("domainUse", paramForm.get("id").toString())) {
                        Object domainLableObject = paramForm.get("vid").toString();
                        if (!ObjectUtils.isEmpty(domainLableObject)) {
                            domainLableId = Integer.parseInt(domainLableObject.toString());
                        }
                    }
                }
            }


            logger.info("-----------------listDomain: {}", listDomain);
            if (listDomain.size() == 0) {
                logger.info("-----------------没有符合规则的域名 listDomain:{}，tmpDomainList：{} ", listDomain, tmpDomainList);
                return "";
            }

            Object vendorsAccountObject = mapParam.get("vendorsAccountId");
            if (!ObjectUtils.isEmpty(vendorsAccountObject)) {
                vendorsAccountId = Integer.parseInt(vendorsAccountObject.toString());
            }
            Object hosterAccountObject = mapParam.get("hosterAccountId");
            if (!ObjectUtils.isEmpty(hosterAccountObject)) {
                hosterAccountId = Integer.parseInt(hosterAccountObject.toString());
            }
            Object domainNSObject = mapParam.get("domainNS");
            if (!ObjectUtils.isEmpty(domainNSObject)) {
                listNS = JSON.parseArray(String.valueOf(domainNSObject), String.class);
            }
            Object parsingModelIdObject = mapParam.get("parsingModelId");
            if (!ObjectUtils.isEmpty(parsingModelIdObject)) {
                if (isInteger(parsingModelIdObject.toString())) {
                    parsingModelId = Integer.parseInt(parsingModelIdObject.toString());
                }

            }
            //购买域名
            return DomainBuyUtil.domainBuy(starterName, listDomain, vendorsAccountId, listNS, domainLableId, hosterAccountId, parsingModelId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isInteger(String str) {
        Pattern pattern = Pattern.compile("^[-\\+]?[\\d]*$");
        return pattern.matcher(str).matches();
    }


}
