package com.yabo.ipAddWhite.service;


import com.alibaba.fastjson.JSON;
import com.yabo.ipAddWhite.constant.IpAddWhiteConstant;
import com.yabo.ipAddWhite.entity.IpJob;
import com.yabo.ipAddWhite.timer.IpAddWhiteTask;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import com.yabo.util.RedisUtils;
import jodd.util.StringUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * ip加白异步
 */
@Component
public class IpAddWhiteAsyncService {

    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);

    @Autowired
    private ActLogService actLogService;
    @Autowired
    private IpAddWhiteService ipAddWhiteService;
    @Autowired
    private ProcessApplyService processApplyService;
    @Autowired
    private TaskService taskService;
    @Autowired
    private PushJenkinsService pushJenkinsService;

    /**
     * 异步执行调用ip加白 与 发布功能
     * @param processInstanceId
     */
    @Async("oaActivityThreadPoolTaskExecutor")
    public void ipAsync(String processInstanceId) {
        logger.info("---------------------异步执行流程:" + processInstanceId);
        //加上睡眠防止异步过快导致actLogService查不到目标任务
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        /* 从task表中查询是否审批结束 */
        Task task = taskService.createTaskQuery().processInstanceId(processInstanceId).singleResult();
        if (task != null) {
            throw new RuntimeException("审批还未结束");
        }


        /* 查询流程审批是否通过 */
        ActLogEntity ex = new ActLogEntity();
        ex.setProcessInstanceId(processInstanceId);
        Example<ActLogEntity> example = Example.of(ex);
        //1.2按照operateTime排序
        Sort sort = Sort.by("operateTime").descending();
        logger.info("开始查询actLog");
        List<ActLogEntity> actLogs = actLogService.findAll(example, sort);
        logger.info("actLog：" + actLogs);
        if (actLogs.isEmpty()) {
            throw new RuntimeException("没有查询到该审批流程！！");
        }

        /* 2.判断是否通过 */
        //例子：detail--[{\"status\":\"上线审批\"},{\"id\":\"approve\",\"name\":\"是否同意\",\"value\":true},{\"id\":\"reason\",\"name\":\"审批意见\",\"value\":\"fdsa\"}]
        //2.1解析结果
        ActLogEntity actLogEntity = actLogs.get(0);
        String detail = actLogEntity.getDetail();
        List<Map> maps = JSON.parseArray(detail, Map.class);

        //找出ipRes字段的值是否为true
        int flag = 0;
        for (Map<String, Object> map : maps) {
            String res = (String) map.get("id");
            if (!"ipRes".equals(res)) {
                continue;
            }
            flag++;
            Boolean status = (Boolean) map.get("value");
            if (status != true) {
                throw new RuntimeException("审批不通过！！");
            }

        }
        if (flag != 1) {
            throw new RuntimeException("没有审批结果ipRes字段或者字段有重复");
        }

        /* 调用ip加白系统 */
        //从流程申请单中获取数据
        IpJob ipJob = new IpJob();
        HashMap<String, Object> pushMap = new HashMap<>();
        HashMap<String, Object> paramMap = new HashMap<>();

        String det = processApplyService.findByProcessInstanceId(processInstanceId).getDetail();
        List<List> applys = JSON.parseArray(det, List.class);
        List<Map<String, Object>> apply = applys.get(0);
        String jobName = "";
        String projectName = "";
        String env = "";
        for (Map<String, Object> map : apply) {
            //-----不能使用switch case  因为有一组数据不匹配会报空指针异常---
            //项目名称
            String id = (String) map.get("id");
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
                ProcessApplyEntity entity = processApplyService.findByProcessInstanceId(processInstanceId);
                String userName = entity.getUserName();
                String value = (String) map.get("value");
                ipJob.setCodeComment(value+"-"+userName);
                continue;
            }
            //备注
            if ("remake".equals(id)) {
                ipJob.setRemark((String) map.get("value"));
                continue;
            }
            /** 发布系列 **/
            //发布应用
            if ("jobName".equals(id)) {
                jobName = (String) map.get("value");
                continue;
            }
            //项目分组
            if ("projectName".equals(id)) {
                projectName = (String) map.get("value");
                continue;
            }
            //项目环境
            if ("env".equals(id)) {
                env = (String) map.get("value");
                continue;
            }


            //发布应用Id
            if ("jobId".equals(id)) {
                pushMap.put("jobId", (String) map.get("value"));
                continue;
            }
            //paramMap
            if ("paramMap".equals(id)) {
                List<Map> value = (List<Map>) map.get("value");
                for (Map key : value) {
                    String keyId = (String) key.get("id");
                    String kValue = (String) key.get("value");
                    String keyValue = kValue;
                    paramMap.put(keyId, keyValue);
                }
                pushMap.put("paramMap", paramMap);
                continue;
            }
        }
            //从actlog中获取发起人的信息  为后续保存用户信息
        ActLogEntity actLog = actLogService.findByProcessInstanceIdAndTaskDefinitionKey(processInstanceId, IpAddWhiteConstant.STARTEVENT);
        String userId = actLog.getUserId();
        String userName = actLog.getUserName();
        Map<String, String> user = new HashMap();
        user.put("userId", userId);
        user.put("userName", userName);

        logger.info("ip加白远程调用开始："+processInstanceId);
        //ip加白
        int parent = ipAddWhiteService.addJob(ipJob, user, processInstanceId);
        RedisUtils redisUtils = ApplicationContextUtil.getObject(RedisUtils.class);
        if (parent <= 0) {
            redisUtils.removeList(IpAddWhiteTask.ipAndWhiteProcessPublish,processInstanceId);
            throw new RuntimeException("ip加白失败");
        }
        logger.info("-------------ip加白成功------,parent：" + parent);
        int data = pushJenkinsService.pushJenkinsJob(user, pushMap, parent, processInstanceId);
        if (data <= 0){
            ipAddWhiteService.putStatus(parent, 1, IpAddWhiteConstant.FAILURE,jobName,projectName,env);
            redisUtils.removeList(IpAddWhiteTask.ipAndWhiteProcessPublish,processInstanceId);
            throw new RuntimeException("发布失败！！！！！！！");
        }
        logger.info("-------------发布构建中------,push_id：" + data);
        //存入redis
        redisUtils.setObject(IpAddWhiteTask.ipAndWhiteProcessParent + processInstanceId, parent, 86400L);
        redisUtils.setObject(IpAddWhiteTask.ipAndWhiteProcessPushID + processInstanceId, data, 86400L);
        //修改IP加白
        logger.info("开始通知IP系统修改信息");
        ipAddWhiteService.putStatus(parent, data, IpAddWhiteConstant.BUILDING,jobName,projectName,env);

        }

}
