package com.yabo.process.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.InlineKeyboardButton;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.response.SendResponse;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.configuration.ScheduledTimer;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.TelegramTaskEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.forest.TelegramRobotClient;
import com.yabo.process.service.*;
import com.yabo.system.entity.ConfigurationEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.ConfigurationService;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.MessageTemplateNotifyUtil;
import com.yabo.util.NotifyNodeUtil;
import com.yabo.util.NotifyStringUtil;
import com.yabo.util.TelegramBotUtil;
import com.yabo.util.TelegramImResolveUtil;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.PvmActivity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.process.ProcessDefinitionImpl;
import org.activiti.engine.task.IdentityLink;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.ObjectUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class IdcNotifyListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    UserService userService = ApplicationContextUtil.getObject(UserService.class);
    GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
    FormService formService = ApplicationContextUtil.getObject(FormService.class);
    StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
    UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
    HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
    ConfigurationService configurationService = ApplicationContextUtil.getObject(ConfigurationService.class);
    TelegramRobotClient telegramRobotClient = ApplicationContextUtil.getObject(TelegramRobotClient.class);

    //屏蔽mango
//    MongoUtil mongoUtil= ApplicationContextUtil.getObject(MongoUtil.class);

    private Expression type;
    private Expression chatCode;
    private Expression targetCode;
    private Expression envInfo;
    /** 流程设计器「字段注入」：机器人 im_id */
    private Expression im_id;
    /** 流程设计器「字段注入」：机器人 im_name */
    private Expression im_name;

    /** 未在流程中配置时的默认机器人 */
    private static final int DEFAULT_IM_ID = 10;
    private static final String DEFAULT_IM_NAME = "IDC网络需求工单对接群";

    private static final long serialVersionUID = 1L;

    @Override
    public void notify(DelegateTask delegateTask) {
        String processInstanceId = null;
        String taskId = null;
        try {
//        String typeV = type==null?"":(String) type.getValue(delegateTask);
            //获取流程设计器里的标识
//        String targetCodeValue = targetCode==null?"":(String) targetCode.getValue(delegateTask);
//        logger.info("------" + "typeV" + ":" +typeV);
//        logger.info("------" + "targetCodeValue" + ":" +targetCodeValue);

            TaskEntity task = (TaskEntity)delegateTask;
            processInstanceId = delegateTask.getProcessInstanceId();
            taskId = delegateTask.getId();
            //  判断是否需要发送消息
            //获取流程定义key
            ExecutionEntity execution = task.getExecution();
            String proDefKey = execution.getProcessDefinitionKey();
            logger.info("idc监听器 流程类型：{}, taskId={}, processInstanceId={}, taskName={}",
                    proDefKey, taskId, processInstanceId, task.getName());
            if (proDefKey.equals("zfServerOnlineProcess")){
                boolean idcApprove = (boolean) delegateTask.getVariable("idcApprove");
                if (!idcApprove){
                    logger.info("idc 服务器创建、初始化、加入到堡垒机 节点 不发送信息");
                    return;
                }
            }

            //判断芒果是否开启
//        Boolean mongoIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.mongo.open")? StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.mongo.open"))?false:Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.mongo.open")):false;

            //url拼接流程实例id
            String notifyUrlBase = ConfigurationPrestrain.configurations.get("task.notify.url");
            String notifyUrl = notifyUrlBase + "?processInstanceId=" + processInstanceId;
            logger.info("idc监听器 step1 拼接notifyUrl完成, notifyUrlBase为空={}, notifyUrl={}",
                    StringUtils.isBlank(notifyUrlBase), notifyUrl);

            //获取需要发送的消息内容
            logger.info("idc监听器 step2 开始组装消息内容 getMessageContent");
            Map<String, Object> msgContent = getMessageContent(task);
            String content = (String) msgContent.get("content");//通知消息
            String processDefinitionKey = (String)msgContent.get("processDefinitionKey");
            @SuppressWarnings("unchecked")
            Map<String, Object> templateParams = (Map<String, Object>) msgContent.get("templateParams");
            logger.info("idc监听器 step3 getMessageContent完成, contentLength={}, templateParamsSize={}, userIdsSize={}",
                    content == null ? -1 : content.length(),
                    templateParams == null ? -1 : templateParams.size(),
                    msgContent.get("userIds") instanceof Set ? ((Set<?>) msgContent.get("userIds")).size() : -1);

            content = MessageTemplateNotifyUtil.renderContent(processDefinitionKey, "审批系统", templateParams, content);
            String sourceName = MessageTemplateNotifyUtil.resolveSourceName(processDefinitionKey, "审批系统");
            logger.info("idc监听器 step4 模板渲染完成, processDefinitionKey={}, sourceName={}, renderedContentLength={}",
                    processDefinitionKey, sourceName, content == null ? -1 : content.length());
//        logger.info("------" + "mongoIsOpen" + ":" +mongoIsOpen);

            //私发消息人列表
            Set<String> taskUserIds = (Set<String>) msgContent.get("userIds");

            //芒果通知（通讯软件）
//        if(mongoIsOpen) {
//            String msg = content + "审批链接:"+notifyUrl;
//            String tc_str = ConfigurationPrestrain.configurations.get(targetCodeValue);//true
//            if(StringUtils.isEmpty(tc_str)) {
//                tc_str=getMangoValue(targetCodeValue);
//            }
//            logger.info("------" + "tc_str" + ":" +tc_str);
//            if(StringUtils.isEmpty(tc_str)) throw new RuntimeException(targetCodeValue+"配置值未设置！");
//            //保存定时功能所需的redis信息
//            ScheduledTimer.putTargetCodeValue(processDefinitionKey,tc_str);
//            logger.info("-----------save redis key-----------"+processDefinitionKey+"_mongoId");
//
//            String[] tc_Array=tc_str.split(",");//可能同时发送消息到多个群中，如果多个群，id用逗号隔开
//            //----------芒果发送群消息-----------
//            //  获取机器人id
//            int robotId = Integer.parseInt(configurationService.getValueByCode("idc.mango.robot.id"));
//            //  获取机器人token
//            String token = configurationService.getValueByCode("idc.mango.robot.token");
//
//            for(String tc:tc_Array) {
//                int roomNum = Integer.parseInt(tc);
//                //屏蔽mango
////                mongoUtil.sendIdcMsgAsync(msg, roomNum, robotId, token);
//            }
//        }

            String telegramOpenRaw = ConfigurationPrestrain.configurations.get("idc.notify.task.notify.telegram.open");
            String chatIdRaw = ConfigurationPrestrain.configurations.get("idc.notify.task.telegram.bot.chatId");
            Boolean telegramIsOpen = ConfigurationPrestrain.configurations.containsKey("idc.notify.task.notify.telegram.open")
                    ? StringUtils.isBlank(telegramOpenRaw)
                    ? false : Boolean.valueOf(telegramOpenRaw) : false;
            long chatId = TelegramImResolveUtil.parseConfigLongOrDefault(chatIdRaw, 0L);

            String robotUrl = ConfigurationPrestrain.configurations.get("robot.system.url");
            String robotToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
            logger.info("idc监听器 step5 飞机配置, telegramIsOpen={}, openRaw={}, chatId={}, chatIdRaw={}, robotUrl为空={}, robotToken为空={}",
                    telegramIsOpen, telegramOpenRaw, chatId, chatIdRaw,
                    StringUtils.isBlank(robotUrl), StringUtils.isBlank(robotToken));

            if (!telegramIsOpen) {
                logger.warn("idc监听器跳过飞机发送: telegram 未开启, taskId={}, processInstanceId={}",
                        taskId, processInstanceId);
                return;
            }

            if(chatId != 0L) {
                String token = ConfigurationPrestrain.configurations.get("idc.notify.task.telegram.bot.token")==null?"":ConfigurationPrestrain.configurations.get("idc.notify.task.telegram.bot.token");

                TelegramBot bot = TelegramBotUtil.getBot(token);

                TelegramTaskEntity telegramTaskEntity = new TelegramTaskEntity();
                telegramTaskEntity.setToken(token);
                telegramTaskEntity.setChatId(chatId);

                telegramTaskEntity.setContent(content);

                Map<String, Object> agreeMap = new HashMap<String, Object>();
                agreeMap.put("taskId", delegateTask.getId());
                agreeMap.put("agree", true);
                String agreeStr = JSON.toJSONString(agreeMap);

                Map<String, Object> disAgreeMap = new HashMap<String, Object>();
                disAgreeMap.put("taskId", delegateTask.getId());
                disAgreeMap.put("agree", false);
                String disAgreeStr = JSON.toJSONString(disAgreeMap);

                //消息群组
                TelegramTaskService telegramTaskService = ApplicationContextUtil.getObject(TelegramTaskService.class);

                List<TelegramTaskEntity> telegramTasks = telegramTaskService.findByProcessInstanceIdAndChatIdOrderByCreateTimeDesc(delegateTask.getProcessInstanceId(), chatId);

                Object uploadObject = ProcessEngines.getDefaultProcessEngine().getRuntimeService().getVariable(task.getExecutionId(), "upload");
                Object attachObject = ProcessEngines.getDefaultProcessEngine().getRuntimeService().getVariable(task.getExecutionId(), "attachFile");

                String key = chatId+"_"+delegateTask.getProcessInstanceId()+"_"+delegateTask.getId();

                //如果同一流程，同一任务之前有发送相同的审批消息，进行撤回
                String prevMsgId = redisTemplate.opsForValue().get(key);
                Integer prevTelegramMsgId = TelegramImResolveUtil.parseConfigInt(prevMsgId);
                if (prevTelegramMsgId != null) {
                    TelegramBotUtil.deleteMessage(bot, chatId, prevTelegramMsgId);
                }

                // 其它挂载本监听器的流程：字段注入 / 默认机器人
                Integer resolvedImId = TelegramImResolveUtil.resolveImId(im_id, delegateTask, DEFAULT_IM_ID);
                String resolvedImName = TelegramImResolveUtil.resolveImName(im_name, delegateTask, DEFAULT_IM_NAME);
                logger.info("idc监听器 使用字段注入/默认机器人, modelKey={}, im_id={}, im_name={}",
                        proDefKey, resolvedImId, resolvedImName);
                Map<String, Object> param = new HashMap<>();
                param.put("im_id", resolvedImId);
                param.put("im_name", resolvedImName);
                param.put("source_name", sourceName);
                param.put("text", content);
                logger.info("idc监听器 step6 准备调用sendTelegram, im_id={}, im_name={}, source_name={}, textLength={}",
                        resolvedImId, resolvedImName, sourceName, content == null ? -1 : content.length());
                try{
                    Map sendResult = telegramRobotClient.sendTelegram(robotUrl, robotToken, param);
                    // HTTP 200 只表示网关收到请求；真正是否推到 Telegram 看业务返回体 / 机器人后台状态
                    logger.info("IDC飞机群调用网关完成, response={}", sendResult);
                    if (sendResult != null) {
                        Object code = sendResult.get("code");
                        Object msg = sendResult.get("msg") != null ? sendResult.get("msg") : sendResult.get("message");
                        Object success = sendResult.get("success");
                        boolean bizOk = (code == null && success == null)
                                || Boolean.TRUE.equals(success)
                                || "0".equals(String.valueOf(code))
                                || "200".equals(String.valueOf(code))
                                || Integer.valueOf(0).equals(code)
                                || Integer.valueOf(200).equals(code);
                        if (bizOk) {
                            logger.info("IDC飞机群发送成功！！");
                        } else {
                            logger.error("IDC飞机群业务发送失败！！ code={}, msg={}, response={}", code, msg, sendResult);
                        }
                    } else {
                        logger.warn("IDC飞机群网关返回为空(HTTP可能仍为200)，请到机器人后台核对发送状态");
                    }
                }catch (Exception e){
                    logger.error("IDC飞机群发送失败！！", e);
                }
                logger.info("idc监听器 step7 notify结束(已走发送分支), taskId={}, processInstanceId={}", taskId, processInstanceId);

//            if(StringUtils.isBlank(typeV)) {
//                InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup(new InlineKeyboardButton[]{
//                        new InlineKeyboardButton("网页审批").url(notifyUrl)
//                });
//
//                SendResponse sendResponse = null;
//
//
//                //或取上一次该审批流程发送的消息ID
////                if(telegramTasks.size()>0) {
//                    sendResponse = TelegramBotUtil.sendMessage(bot, chatId, content,inlineKeyboard, telegramTasks.get(0).getMessageId());
////                }else {
////                    sendResponse = TelegramBotUtil.sendMessage(bot, chatId, content,inlineKeyboard);
////                }
//
//                if(!ObjectUtils.isEmpty(sendResponse) && sendResponse.errorCode()==0) {
//                    int msgId = sendResponse.message().messageId();
//                    redisTemplate.opsForValue().set(key, String.valueOf(msgId), Duration.ofMinutes(10));//数据保存十分钟
//                }
//            }else {
//                String[] msg = typeV.split(",");
//                List<String> msgL = Arrays.asList(msg);
//
//                if(msgL.contains("examine")) {
//                    Map<String, Object> downloadMap = new HashMap<String, Object>();
//                    downloadMap.put("taskId", delegateTask.getId());
//                    downloadMap.put("download", true);
//                    String downloadStr = JSON.toJSONString(downloadMap);
//                    InlineKeyboardMarkup inlineKeyboard = (ObjectUtils.isEmpty(uploadObject)||"null".equals(uploadObject)) &&(ObjectUtils.isEmpty(attachObject)||"null".equals(attachObject))?new InlineKeyboardMarkup(new InlineKeyboardButton[]{
//                            new InlineKeyboardButton("网页审批").url(notifyUrl),
//                            new InlineKeyboardButton("审批通过").callbackData(agreeStr),
//                            new InlineKeyboardButton("审批不通过").callbackData(disAgreeStr)
//                    }):new InlineKeyboardMarkup(new InlineKeyboardButton[]{
//                            new InlineKeyboardButton("网页审批").url(notifyUrl),
//                            new InlineKeyboardButton("审批通过").callbackData(agreeStr),
//                            new InlineKeyboardButton("审批不通过").callbackData(disAgreeStr),
//                            new InlineKeyboardButton("获取上传文件").callbackData(downloadStr)
//                    });
//
//                    SendResponse sendResponse = telegramTasks.size()>0?TelegramBotUtil.sendMessage(bot, chatId, content, inlineKeyboard, telegramTasks.get(0).getMessageId()):TelegramBotUtil.sendMessage(bot, chatId, content, inlineKeyboard);
//                    if(!ObjectUtils.isEmpty(sendResponse) && sendResponse.errorCode()==0) {
//                        int msgId = sendResponse.message().messageId();
//                        redisTemplate.opsForValue().set(key, String.valueOf(msgId), Duration.ofMinutes(10));//数据保存十分钟
//                        telegramTaskEntity.setProcessInstanceId(delegateTask.getProcessInstanceId());
//                        telegramTaskEntity.setTaskId(delegateTask.getId());
//                        telegramTaskEntity.setMessageId(sendResponse.message().messageId());
//                        telegramTaskEntity.setStatus(ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
//                        telegramTaskEntity.setCreateTime(LocalDateTime.now());
//                        telegramTaskService.save(telegramTaskEntity);
//                    }else {
//                        logger.info("\n************************群消息发送失败信息****************************\n");
//                        logger.info("消息发送是否成功："+String.valueOf(sendResponse.isOk()));
//                        logger.info("\n");
//                        logger.info("消息发送返回信息码："+String.valueOf(sendResponse.errorCode()));
//                        logger.info("\n");
//                        logger.info("消息发送返回描述："+sendResponse.description());
//                        logger.info("\n");
//                        logger.info(sendResponse.toString());
//                        logger.info("\n****************************************************\n");
//                    }
//
//                    //发送给审批人员消息
//                    taskUserIds.parallelStream().map(uid->userService.findById(uid)).filter(user->user.isPresent()).filter(user->StringUtils.isNotBlank(user.get().getNo())).forEach(user->{
//                        SendResponse privateSendResponse = TelegramBotUtil.sendMessage(bot, Long.valueOf(user.get().getNo()), content, inlineKeyboard);
//                        if(!ObjectUtils.isEmpty(privateSendResponse) && privateSendResponse.errorCode()==0) {
//                            TelegramTaskEntity telegramTask = new TelegramTaskEntity();
//                            telegramTask.setMessageId(privateSendResponse.message().messageId());
//                            telegramTask.setContent(content);
//                            telegramTask.setToken(token);
//                            telegramTask.setChatId(Long.valueOf(user.get().getNo()));
//                            telegramTask.setProcessInstanceId(delegateTask.getProcessInstanceId());
//                            telegramTask.setTaskId(delegateTask.getId());
//                            telegramTask.setStatus(ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
//                            telegramTask.setCreateTime(LocalDateTime.now());
//                            telegramTaskService.save(telegramTask);
//                        }else {
//                            logger.info("\n************************个人消息发送失败信息****************************\n");
//                            logger.info(user.map(UserEntity::getName).orElse(""));
//                            logger.info("\n");
//                            logger.info("消息发送是否成功："+String.valueOf(privateSendResponse.isOk()));
//                            logger.info("\n");
//                            logger.info("消息发送返回信息码："+String.valueOf(privateSendResponse.errorCode()));
//                            logger.info("\n");
//                            logger.info("消息发送返回描述："+privateSendResponse.description());
//                            logger.info("\n");
//                            logger.info(privateSendResponse.toString());
//                            logger.info("\n****************************************************\n");
//                        }
//                    });
//                }
//            }
            } else {
                logger.warn("idc监听器跳过飞机发送: telegramIsOpen={} 或 chatId无效(chatId={}), taskId={}, processInstanceId={}",
                        telegramIsOpen, chatId, taskId, processInstanceId);
            }
        } catch (Exception e) {
            // 通知失败不阻断审批
            logger.error("idc监听器 notify异常(不阻断审批), taskId={}, processInstanceId={}, msg={}",
                    taskId, processInstanceId, e.getMessage(), e);
        }
    }

    public Map<String, Object> getMessageContent(TaskEntity task) {
        /** 获取可审批的用户信息 **/
        Map<String, Object> result = new HashMap<String, Object>();
        //获取流程定义key
        ExecutionEntity execution = task.getExecution();
        String processDefinitionKey = execution.getProcessDefinitionKey();
        logger.info("idc监听器 getMessageContent start, processDefinitionKey={}, taskId={}, nodeId={}",
                processDefinitionKey, task.getId(), task.getTaskDefinitionKey());
        //流程实例的参与者
        List<IdentityLinkEntity> idls= task.getProcessInstance().getIdentityLinks();

        String assignee = task.getAssignee();
        Set<IdentityLink> identitys = task.getCandidates();

        Set<String> cUsers = new HashSet<String>();   //-------------用户的名称集合
//			Set<String> groupNames = new HashSet<String>();
        List<UserEntity> userEntitys = new ArrayList<>(); // ----------用户的对象
        //gids组id
        Set<String> gids = groupService.getAll().parallelStream().map(GroupEntity::getId).collect(Collectors.toSet());
        //用户id
        Set<String> uids = userService.getAll().parallelStream().map(UserEntity::getId).collect(Collectors.toSet());
        logger.info("idc监听器 getMessageContent 用户/组加载完成, gids={}, uids={}, candidates={}, assignee={}",
                gids.size(), uids.size(), identitys == null ? 0 : identitys.size(), assignee);
        Set<String> candidateGroupIds = new HashSet<String>();  //---------------用户组id
        Set<String> taskUserIds = new HashSet<String>();   //------------用户id集合
        for(IdentityLink identity:identitys) {
            //候选人
            if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
                Optional<UserEntity> cUser = userService.findById(identity.getUserId());
                //任务可执行人
                taskUserIds.add(identity.getUserId());
                if(cUser.isPresent()) {
                    cUsers.add(cUser.get().getName());
                    userEntitys.add(cUser.get());
                }


            }
            //候选组
            if(StringUtils.isNotEmpty(identity.getGroupId())) {
                String groupId = identity.getGroupId();
                Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
                candidateGroupIds.add(groupId);
//					groupNames = ugs.parallelStream().filter(ug->gids.contains(ug.getGroupId())).map(ug->groupService.findById(ug.getGroupId()).getGroupName()).collect(Collectors.toSet());

                Set<UserEntity> users = ugs.parallelStream().filter(ug->uids.contains(ug.getUserId())).map(ug->userService.findById(ug.getUserId()))
                        .filter(user->user.isPresent())
                        .map(user->user.get())
                        .collect(Collectors.toSet());
                users.forEach(user->{
                    if(!StringUtils.equals(user.getId(), assignee)) {
                        taskUserIds.add(user.getId());
                        cUsers.add(user.getName());
                        userEntitys.add(user);
                    }
                });
            }
        }
        /** 获取可审批的用户信息 end   -----   taskUserIds存放用户id，cUsers存放用户名称，userEntitys存放用户对象 **/

        //获取可审批的 组名集合
        Set<String> groupNames = candidateGroupIds.parallelStream().filter(cgid->gids.contains(cgid)).map(gid->groupService.findById(gid).getGroupName()).collect(Collectors.toSet());
        //获取流程变量
        Map<String, VariableInstance> exeMap = execution.getVariableInstances();

        VariableInstance title = exeMap.get("processTitle");//流程名称
        //流程定义 名字
        ProcessDefinitionImpl processDefinition = execution.getProcessDefinition();
        String processName = processDefinition.getName();
        //拼接流程定义名称和流程实例名称
        if(title!=null && StringUtils.isNotBlank(title.getTextValue())) {
            processName+="-"+title.getTextValue();
        }
        result.put("processDefinitionKey", processDefinitionKey);
        String gNames = String.join(",", groupNames);
        // 模板渲染占位符需要的关键字段
        String starterName = "";
        String assigneeName = "";
        String candidates = "";
        String lastApprover = "";

        //  拼接 重要信息
        StringBuilder strBuilder = new StringBuilder();
        StringBuilder strBuilderCustom = new StringBuilder();//服务器下线CMDB消息再次提醒,也可以自定义消息提醒
        //流程驳回标题
        VariableInstance callBackInfo=exeMap.get("callBackInfo");
        if(callBackInfo!=null) {
            strBuilder.append(callBackInfo.getTextValue());
            strBuilder.append("\n");
            execution.removeVariable("callBackInfo");
        }

        //流程申请人
        for(IdentityLinkEntity il: idls) {
            if(il.getType().equals("starter")) {
                String starterId = il.getUserId();
                Optional<UserEntity> startUser = userService.findById(starterId);
                strBuilder.append("流程申请人：");
                starterName = startUser.map(UserEntity::getName).orElse("");
                strBuilder.append(starterName);
                strBuilder.append("\n");
            }
        }

        strBuilder.append("流程名称：");
        strBuilder.append(processName);
        strBuilder.append("\n");
        strBuilder.append("流程编号：");
        strBuilder.append(task.getProcessInstanceId());
        strBuilder.append("\n");
        strBuilderCustom.append(strBuilder.toString()); //服务器下线CMDB消息再次提醒
        strBuilder.append("当前任务节点：");
        if(StringUtils.isNotBlank(gNames)) {
            strBuilder.append(task.getName());
//				strBuilder.append(delegateTask.getName()+"  ("+gNames+")");
        }else {
            strBuilder.append(task.getName());
        }
        strBuilder.append("\n");
        strBuilder.append("当前任务审批组：");
        strBuilder.append(gNames);
        strBuilder.append("\n");
        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");
        if(StringUtils.isNoneBlank(assignee)) {
            strBuilder.append("当前任务受理人：");
            Optional<UserEntity> user = userService.findById(assignee);
            strBuilder.append("@");
            assigneeName = user.map(UserEntity::getName).orElse("");
            strBuilder.append(assigneeName);
            strBuilder.append("\n");
        }

        if(identitys.size()>0)
            strBuilder.append("当前任务候选人：");

        if(cUsers.size()>0) {
            String userStr = StringUtils.join(cUsers, ",@");
            candidates = "@" + userStr;
            strBuilder.append("@");
            strBuilder.append(userStr);
            strBuilder.append("\n");
        }
        strBuilder.append("--------------------------表单信息--------------------------");
        strBuilder.append("\n");
        //------获取前置节点信息
        List<PvmTransition> transitions = execution.getActivity().getIncomingTransitions();

        /** 获取上一个节点审批人 并 推送 **/
        List<HistoricTaskInstance> list = historyService.createHistoricTaskInstanceQuery().processInstanceId(task.getProcessInstanceId()).orderByTaskCreateTime().desc().list();
        //  发布节点忽略
        if (list.size() > 0){
            HistoricTaskInstance historicTaskInstance = list.get(0);

            //  获取上一个节点的审批人
            if (historicTaskInstance != null){
                String assigneeLast = historicTaskInstance.getAssignee();
                Optional<UserEntity> startUser = userService.findById(assigneeLast);
                logger.info("上一节点审批人：" + startUser.map(UserEntity::getName));
                strBuilder.append("上一节点审批人：");
                lastApprover = startUser.map(UserEntity::getName).orElse("");
                strBuilder.append(lastApprover);
                strBuilder.append("\n");
            }else {
                logger.info("上一节点信息获取失败");
            }
        }

        //可能是用于在工作流中查找某个任务节点的前置节点或源节点
        List<PvmActivity> sources = NotifyNodeUtil.findSourceNodes(transitions, exeMap, task.getProcessInstanceId());
        logger.info("idc监听器 getMessageContent 前置节点数={}, processDefinitionKey={}",
                sources == null ? 0 : sources.size(), processDefinitionKey);
        //sources是流程中的节点集合
        for(PvmActivity source: sources) {//开始，调整
            //获取每个节点的表单
            FormEntity form = formService.findByModelKeyAndNodeId(processDefinitionKey,source.getId());
            logger.info("idc监听器 getMessageContent 处理前置节点 sourceId={}, formExists={}",
                    source.getId(), form != null);
            //如果是会签节点  多实例  会签节点  串行
            if("sequential".equals(execution.getActivity().getProperty("multiInstance"))) {
                //---如果当前是会签节点的话，查询历史任务表里是否已经有人完成审批了
                List<HistoricTaskInstance> historyTasks = historyService.createHistoricTaskInstanceQuery().processInstanceId(task.getProcessInstanceId()).taskDefinitionKey(task.getTaskDefinitionKey()).orderByTaskCreateTime().desc().list();
                //---如果有人已经审批了
                if(historyTasks.size()>0) {
                    form = formService.findByModelKeyAndNodeId(processDefinitionKey, task.getTaskDefinitionKey());
                }
            }

            JSONArray arr = form==null?new JSONArray():JSONArray.parseArray(form.getConfiguration());

            Boolean flag = true;
            for(Object obj: arr) {
                JSONObject json = (JSONObject)obj;
                if("upload".equals(((String) json.get("type")))) {//文件上传节点
                    String idField = (String) json.get("idField");
                    VariableInstance uploadInstance = exeMap.get(idField);
                    String uploadPath = !ObjectUtils.isEmpty(uploadInstance) && !"null".equals(uploadInstance.getTextValue()) && StringUtils.isNotBlank(uploadInstance.getTextValue())?uploadInstance.getTextValue():"";
                    result.put("uploadPath", uploadPath);
                    continue;
                }else if("environment".equals(((String) json.get("idField"))) ||"releaseType".equals(((String) json.get("idField")))||"projectCycle".equals(((String) json.get("idField")))||"category".equals(((String) json.get("idField")))) {
                    NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get((String) json.get("idField")), (String) json.get("name")+"：");
                    flag = false;
                }else if("array".equals(((String) json.get("type")))){
                    String idField = (String) json.get("idField");
                    strBuilder.append((String) json.get("name"));
                    strBuilder.append(":");
                    strBuilder.append("|");
                    strBuilder.append("\n");

                    @SuppressWarnings("unchecked")
                    List<Object> fieldArray = (List<Object>) json.get("children");

                    VariableInstance comboInstance = exeMap.get(idField);
                    if(comboInstance!=null && !"null".equals(comboInstance.getTextValue()) && StringUtils.isNotBlank(comboInstance.getTextValue())) {
                        JSONArray comboxArr = JSON.parseArray(comboInstance.getTextValue());
                        for (Object cObj : comboxArr) {
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> listMap = (List<Map<String, Object>>)cObj;
                            listMap.stream().forEach(map->{
                                for(Object fieldObject : fieldArray) {
                                    @SuppressWarnings("unchecked")
                                    Map<String, Object> objMap = (Map<String, Object>)fieldObject;
                                    NotifyStringUtil.appendStr(strBuilder, map, (String)objMap.get("idField"), (String)objMap.get("name")+"：");
                                }
                            });
                            strBuilder.append("*************\n");
                        }
                    }

                    strBuilder.append("|");
                    strBuilder.append("\n");
                }else {
                    VariableInstance instance= exeMap.get((String) json.get("idField")+"label");
                    if(instance!=null) {
                        NotifyStringUtil.appendStr(strBuilder, instance,
                                (String) json.get("name") + "：");
                    }else {
                        NotifyStringUtil.appendStr(strBuilder, exeMap.get((String) json.get("idField")),
                                (String) json.get("name") + "：");
                    }
                }
            }
            if(flag && exeMap.containsKey("environment")) {
                NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("environment"), "上线环境：");
            }
            if(flag && exeMap.containsKey("releaseType")) {
                NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("releaseType"), "发布类型：");
            }
            if(flag && exeMap.containsKey("projectCycle")) {
                NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("projectCycle"), "项目：");
            }
            if(flag && exeMap.containsKey("category")) {
                NotifyStringUtil.appendStrongStr(strBuilder, exeMap.get("category"), "平台：");
            }
        }

        strBuilder.append("-----------------------------------------------------------------");
        strBuilder.append("\n");

        String content = strBuilder.toString();
        logger.info("idc监听器 getMessageContent 组装完成, contentLength={}, taskUserIds={}",
                content.length(), taskUserIds.size());
        logger.info(content);
        String custom =strBuilderCustom.toString();
        result.put("userIds", taskUserIds);
        result.put("content", content);
        result.put("custom", custom);
        result.put("userEntitys", userEntitys);
        Map<String, Object> templateParams = new HashMap<String, Object>();
        // 先写入流程变量，再覆盖关键字段，避免同名变量把申请人/流程名冲掉
        for (Map.Entry<String, VariableInstance> entry : exeMap.entrySet()) {
            if (entry.getValue() != null && StringUtils.isNotBlank(entry.getValue().getTextValue())
                    && !"null".equals(entry.getValue().getTextValue())) {
                templateParams.put(entry.getKey(), entry.getValue().getTextValue());
            }
        }
        templateParams.put("processInstanceId", task.getProcessInstanceId());
        templateParams.put("processName", processName);
        templateParams.put("flowName", processName);
        templateParams.put("taskName", task.getName());
        templateParams.put("groupNames", gNames);
        templateParams.put("starterName", starterName);
        templateParams.put("applyUser", starterName);
        templateParams.put("assigneeName", assigneeName);
        templateParams.put("candidates", candidates);
        templateParams.put("lastApprover", lastApprover);
        templateParams.put("content", content);
        if (title != null && StringUtils.isNotBlank(title.getTextValue())) {
            templateParams.put("processTitle", title.getTextValue());
        }
        result.put("templateParams", templateParams);
        return result;
    }

    /**
     *  实时获取配置文件信息
     * @param targetCodeValue
     * @return
     */
    private String getMangoValue(String targetCodeValue) {
        ConfigurationEntity configurationEntity=configurationService.findByCode(targetCodeValue);
        if(configurationEntity!=null) {
            return  configurationEntity.getValue();
        }
        return null;
    }

}
