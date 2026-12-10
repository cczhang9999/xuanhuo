package com.yabo.process.listener.dcEbPayOnline;


import com.alibaba.fastjson.JSONArray;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.forest.TelegramRobotClient;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.MapUtil;
import com.yabo.util.MessageTemplateNotifyUtil;
import com.yabo.util.TelegramImResolveUtil;
import com.yabo.vo.JobOaReleaseVo;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class DcResultNotifyListener implements TaskListener {


    private Logger logger = LoggerFactory.getLogger(getClass());
    UserService userService = ApplicationContextUtil.getObject(UserService.class);
    ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
    ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
    TelegramRobotClient telegramRobotClient = ApplicationContextUtil.getObject(TelegramRobotClient.class);

    /** 流程设计器「字段注入」：机器人 im_id / im_name */
    private Expression im_id;
    private Expression im_name;
    private static final String DEFAULT_IM_NAME = "兼容所有告警测试代码群";


    @Override
    public void notify(DelegateTask delegateTask) {
        try {
            doNotify(delegateTask);
        } catch (Exception e) {
            logger.error("dc结果通知监听器异常(不阻断审批), taskId={}, processInstanceId={}",
                    delegateTask == null ? null : delegateTask.getId(),
                    delegateTask == null ? null : delegateTask.getProcessInstanceId(), e);
        }
    }

    private void doNotify(DelegateTask delegateTask) {
        String robotIdCode = String.valueOf(im_id.getValue(delegateTask));
        String robotNameCode = String.valueOf(im_name.getValue(delegateTask));
        TaskEntity task = (TaskEntity) delegateTask;

        String msgContent = getMessageContent(task);
        String processDefinitionKey = task.getExecution().getProcessDefinitionKey();
        Map<String, Object> templateParams = new HashMap<String, Object>();
        templateParams.put("content", msgContent);
        templateParams.put("processInstanceId", task.getProcessInstanceId());
        // 从已拼好的正文中提取关键字段，保证模板里的 {{applyUser}} / {{flowName}} 能填充真实值
        templateParams.put("starterName", extractByPrefix(msgContent, "流程申请人："));
        templateParams.put("processTitle", extractByPrefix(msgContent, "流程标题："));
        templateParams.put("processName", extractByPrefix(msgContent, "流程类型："));
        msgContent = MessageTemplateNotifyUtil.renderContent(processDefinitionKey, "审批系统", templateParams, msgContent);
        String sourceName = MessageTemplateNotifyUtil.resolveSourceName(processDefinitionKey, "审批系统");

        Boolean telegramIsOpen = ConfigurationPrestrain.configurations.containsKey("idc.notify.task.notify.telegram.open")
                ? StringUtils.isBlank(ConfigurationPrestrain.configurations.get("idc.notify.task.notify.telegram.open"))
                ? false : Boolean.valueOf(ConfigurationPrestrain.configurations.get("idc.notify.task.notify.telegram.open")) : false;


        String robotUrl = ConfigurationPrestrain.configurations.get("robot.system.url");
        String robotToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        int robotId = 0;
        try {
            robotId = Integer.parseInt(ConfigurationPrestrain.configurations.get(robotIdCode));
        }catch (Exception e){
            logger.info("-- 机器人id类型值配置有误！请检查！");
        }
        String robotName = ConfigurationPrestrain.configurations.get(robotNameCode);
        if (telegramIsOpen && robotId != 0) {
            Map<String, Object> param = new HashMap<>();
            param.put("im_id", robotId);
            param.put("im_name", robotName);
            param.put("source_name", sourceName);
            param.put("text", msgContent);
            logger.info("dc结果准备调用sendTelegram, im_id={}, im_name={}, source_name={}",
                    robotId, robotName, sourceName);
            try {
                telegramRobotClient.sendTelegram(robotUrl, robotToken, param);
                logger.info("dc飞机群发送成功！！");
            } catch (Exception e) {
                logger.info("dc飞机机群发送失败！！");
                logger.info(e.getMessage());
            }

        }

    }

    public String getMessageContent(TaskEntity task) {
        //获取流程定义key
        ExecutionEntity execution = task.getExecution();
        //流程实例的参与者
        List<IdentityLinkEntity> idls = task.getProcessInstance().getIdentityLinks();

        /** 获取可审批的用户信息 end   -----   taskUserIds存放用户id，cUsers存放用户名称，userEntitys存放用户对象 **/

        //获取流程变量
        Map<String, VariableInstance> exeMap = execution.getVariableInstances();

        VariableInstance title = exeMap.get("processTitle");//流程名称
        //流程定义 名字
        ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
        String processName = processDefinition.getName();


        //  拼接 重要信息
        StringBuilder strBuilder = new StringBuilder();
//        StringBuilder strBuilderCustom = new StringBuilder();//服务器下线CMDB消息再次提醒,也可以自定义消息提醒
        //流程驳回标题
        VariableInstance callBackInfo = exeMap.get("callBackInfo");
        if (callBackInfo != null) {
            strBuilder.append(callBackInfo.getTextValue());
            strBuilder.append("\n");
            execution.removeVariable("callBackInfo");
        }

        //流程申请人
        for (IdentityLinkEntity il : idls) {
            if (il.getType().equals("starter")) {
                String starterId = il.getUserId();
                Optional<UserEntity> startUser = userService.findById(starterId);
                strBuilder.append("\uD83D\uDC64 流程申请人：");
                strBuilder.append(startUser.map(UserEntity::getName).orElse(""));
                strBuilder.append("\n");
            }
        }

        strBuilder.append("\uD83D\uDCDD 流程类型：");
        strBuilder.append(processName);
        strBuilder.append("\n");
        strBuilder.append("\uD83D\uDCD1 流程标题：");
        strBuilder.append(title.getTextValue());
        strBuilder.append("\n");
        strBuilder.append("\uD83C\uDD94 流程编号：");
        strBuilder.append(task.getProcessInstanceId());
        strBuilder.append("\n");
        strBuilder.append("-------------------------执行结果------------------------------");
        strBuilder.append("\n");


        List<ActLogEntity> resultLogs = actLogService.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(task.getProcessInstanceId(), "node2");

        if (resultLogs == null || resultLogs.isEmpty()) {
            logger.info("未找到node2发布结果，processInstanceId={}", task.getProcessInstanceId());

            strBuilder.append("暂无发布结果\n");
            return strBuilder.toString();
        }

        ActLogEntity entity = resultLogs.get(0);
        String detail = entity.getDetail();
        ProcessApplyEntity applyEntity = processApplyService.findByProcessInstanceId(task.getProcessInstanceId());
        String applyDetail = applyEntity.getDetail();


        List<Map> list = JSONArray.parseArray(detail, Map.class);


        List<Object> detailJson = JSONArray.parseArray(applyDetail);
        Map<String, String> hashMap = new HashMap<>();


        //  解析detail
        if (detailJson.size() == 1) {
            @SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson.get(0);//开始节点
            for (Map<String, Object> map : detailListMap) {
                //  获取发布信息
                if ("application".equals(map.get("id"))) {//获取发布信息

                    if (map.keySet().contains("children") && map.get("children") != null) {
                        //  获取需要发布的应用信息 -- 及JobOaReleaseVo
                        List<Object> jsonList = (List<Object>) map.get("children");
                        List<Map<String, Object>> json = (List<Map<String, Object>>)jsonList.get(0);
                        for (Map<String, Object> job : json) {
                            String name = job.get("name").toString();
                            Map<String, String> parameters = (Map<String, String>)job.get("parameters");
                            String commitID = parameters.get("check_commitID");
                            hashMap.put(name, commitID);
                        }

                    }
                }
            }
        }

        for (Map map : list) {

            String id = (String) map.get("id");
            if ("remark".equals(id)){
                strBuilder.append("\uD83D\uDCBB 发布结果：").append("\n");
                String value = (String) map.get("value");
                List<String> stringList = Arrays.asList(value.split("\n"));
                for (String str : stringList) {
                    String jobName = str.split(":")[0];
                    String hisId = str.split(":")[1];
                    String result = str.split(":")[2];
                    String commitID = hashMap.get(jobName);
                    strBuilder.append("应用：").append(jobName).append("\n");
                    strBuilder.append("commitId：").append(commitID).append("\n");
                    strBuilder.append("发布id：").append(hisId).append("\n");
                    strBuilder.append("发布结果：").append(result).append("\n");
                    strBuilder.append("------").append("\n");
                }
            }

        }
        String content = strBuilder.toString();
        logger.info(content);
        return strBuilder.toString();
    }

    private String extractByPrefix(String text, String prefix) {
        if (text == null || prefix == null) {
            return "";
        }
        Pattern p = Pattern.compile(Pattern.quote(prefix) + "(.*?)($|\\r?\\n)");
        Matcher m = p.matcher(text);
        if (m.find()) {
            return m.group(1) == null ? "" : m.group(1).trim();
        }
        return "";
    }
}
