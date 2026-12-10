package com.yabo.aspect;

import com.pengrad.telegrambot.TelegramBot;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.EmailSendOutRecordEntity;
import com.yabo.process.entity.ServerOfflineEntity;
import com.yabo.process.entity.ServerOnlineEntity;
import com.yabo.process.entity.TelegramTaskEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.AppReleaseService;
import com.yabo.process.service.DomainOfflineProjectService;
import com.yabo.process.service.DomainOfflineService;
import com.yabo.process.service.DomainOfflineTagGroupService;
import com.yabo.process.service.DomainOfflineTagService;
import com.yabo.process.service.DomainOnlineService;
import com.yabo.process.service.EmailSendOutRecordService;
import com.yabo.process.service.ServerOfflineService;
import com.yabo.process.service.ServerOnlineService;
import com.yabo.process.service.TelegramTaskService;
import com.yabo.system.entity.ServiceOrderRecordEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.ServiceOrderRecordService;
import com.yabo.system.service.UserService;
import com.yabo.util.CMDBUtil;
import com.yabo.util.TelegramBotUtil;
import com.yabo.vo.Result;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Aspect
@Component
public class ServiceStatusAspect {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ServerOnlineService serverOnlineService;

    @Autowired
    private ServerOfflineService serverOfflineService;

    @Autowired
	private EmailSendOutRecordService emailSendOutRecordService;

    @Autowired
    private HistoryService historyService;
    
    @Autowired
    private ServiceOrderRecordService serviceOrderRecordService;
    
    @Autowired
    private TelegramTaskService telegramTaskService;
    
    @Autowired
	private UserService userService;
    
    @Autowired
	private ActLogService actLogService;
    
    @Autowired
    private AppReleaseService appReleaseService;
    
    @Autowired
    private DomainOfflineService domainOfflineService;
    
    @Autowired
    private DomainOfflineProjectService domainOfflineProjectService;
    
    @Autowired
    private DomainOfflineTagGroupService domainOfflineTagGroupService;
    
    @Autowired
    private DomainOfflineTagService domainOfflineTagService;

    @Autowired
    private DomainOnlineService domainOnlineService;
    
    
    @AfterReturning(value = "execution(public * com.yabo.process.controller.ProcessController.deleteProcess(..))", returning = "result")
    public void after(JoinPoint joinPoint, Result result) throws Throwable {
    	Object[] object = joinPoint.getArgs();  
    	String procInstId = (String) object[0];
    	String reason = (String) object[1];
    	@SuppressWarnings("unchecked")
		Map<String, Object> resultMap = (Map<String, Object>)result.getObject();
		String userId = (String) resultMap.get("userId");
		
		Optional<UserEntity> user = userService.findById(userId);
		ActLogEntity actLog = new ActLogEntity();
		actLog.setUserId(userId);
		actLog.setUserName(user.isPresent()?user.get().getName():"");
		actLog.setProcessInstanceId(procInstId);
		
		String logStr = "[{\"status\":\"终止流程\"},{\"id\":\"reason\",\"name\":\"终止原因\",\"value\":\""+reason+"\"}]";
		actLog.setDetail(logStr);
		actLog.setOperateTime(new Date());
    	
    	HistoricProcessInstance processInstance = historyService.createHistoricProcessInstanceQuery().processInstanceId(procInstId).singleResult();
    	
    	List<HistoricTaskInstance> historicTask = historyService.createHistoricTaskInstanceQuery().processInstanceId(procInstId).orderByTaskCreateTime().desc().list();
    	
    	actLog.setTaskDefinitionKey(historicTask.get(0).getTaskDefinitionKey());
    	
    	actLogService.save(actLog);
    	
        if ("serverOnlineProcess".equals(processInstance.getProcessDefinitionKey())) {
            List<ServerOnlineEntity> serverOnlines = serverOnlineService.findByProcessInstanceId(procInstId);
            serverOnlines.forEach(serverOnline -> {
                serverOnline.setStatus(ProcessStatusConstant.TERMINATE_PROCESS);
                serverOnlineService.update(serverOnline);
            });
            
    		ServiceOrderRecordEntity serviceOrderRecord = serviceOrderRecordService.findByProcessInstanceId(procInstId);
    		if(serviceOrderRecord!=null) {
    			String order_no = serviceOrderRecord.getOrderNo();
    			if(ConfigurationPrestrain.configurations.containsKey("cmdb.base.url") || StringUtils.isBlank(ConfigurationPrestrain.configurations.get("cmdb.base.url"))) {
    				throw new Exception("cmdb.base.url值没有配置！");
    			}else {
    				String url = ConfigurationPrestrain.configurations.get("cmdb.base.url")+"/api/rds/api/ecs/order/cancel/";
        			Map<String, Object> map = new HashMap<String, Object>();
        			map.put("order", order_no);
        			CMDBUtil.changServerOrderStatus(url, map);
    			}
    		}
        }

        if ("serviceOfflineProcess".equals(processInstance.getProcessDefinitionKey())) {
            List<ServerOfflineEntity> serverOfflines = serverOfflineService.findByProcessInstanceId(procInstId);
            serverOfflines.forEach(serverOffline -> {
                serverOffline.setStatus(ProcessStatusConstant.TERMINATE_PROCESS);
                serverOfflineService.update(serverOffline);
            });
        }
        
        if ("domainOfflineProcess".equals(processInstance.getProcessDefinitionKey())) {
        	domainOfflineService.updateStatusByProcessInstanceId(procInstId,ProcessStatusConstant.TERMINATE_PROCESS);
        	domainOfflineProjectService.updateStatusByProcessInstanceId(procInstId,ProcessStatusConstant.TERMINATE_PROCESS);
        	domainOfflineTagGroupService.updateStatusByProcessInstanceId(procInstId,ProcessStatusConstant.TERMINATE_PROCESS);
        	domainOfflineTagService.updateStatusByProcessInstanceId(procInstId,ProcessStatusConstant.TERMINATE_PROCESS);
        }
        
        if ("domainOnlineProcess".equals(processInstance.getProcessDefinitionKey())) {
        	domainOnlineService.updateStatusByProcessInstanceId(procInstId,ProcessStatusConstant.TERMINATE_PROCESS);
        }

        if ("emailSendOut".equals(processInstance.getProcessDefinitionKey())) {
            EmailSendOutRecordEntity emailSendOutRecordEntity = emailSendOutRecordService.getByProcessInstanceId(procInstId);
            if (null != emailSendOutRecordEntity) {
                emailSendOutRecordEntity.setProcessStatus(ProcessStatusConstant.TERMINATE_PROCESS);
                emailSendOutRecordEntity.setProcessComment(StringUtils.isBlank(reason) ? "结束" : reason);
                emailSendOutRecordService.save(emailSendOutRecordEntity);
            }
        }
        
        if (StringUtils.equals("appReleaseApplyProcess", processInstance.getProcessDefinitionKey()) || StringUtils.equals("appReleasePublishProcess", processInstance.getProcessDefinitionKey())) {
        	appReleaseService.findByProcessInstanceId(procInstId).ifPresent(apps->apps.forEach(app->{
        		app.setStatus(ProcessStatusConstant.TERMINATE_PROCESS);
        		appReleaseService.update(app);
        	}));
        }
        
        //存在小飞机审批任务消息，就更新消息状态
        List<TelegramTaskEntity> telegramTasks = telegramTaskService.findByProcessInstanceIdAndStatus(procInstId, ProcessStatusConstant.TELEGRAM_TASK_WAIT_COMPLETE);
        telegramTasks.stream().forEach(telegramTask->{
//        	TelegramBot bot = TelegramBotUtil.getBot(telegramTask.getToken());
//			StringBuilder strBuilder = new StringBuilder(telegramTask.getContent());
//
//			strBuilder.append("该流程已被终止！");
//			strBuilder.append("\n");
//    		strBuilder.append("终止操作人：");
//    		strBuilder.append(user.isPresent()?user.get().getName():"");
//			strBuilder.append("\n");
//    		strBuilder.append("终止原因：");
//    		strBuilder.append(reason);
//    		strBuilder.append("\n");
//    		strBuilder.append("-----------------------------------------------------------------");
//    		strBuilder.append("\n");
//
//			TelegramBotUtil.editMessage(bot, telegramTask.getChatId(), telegramTask.getMessageId(), strBuilder.toString());
			telegramTask.setStatus(ProcessStatusConstant.TELEGRAM_TASK_COMPLETE);
			telegramTaskService.update(telegramTask);
        });
    }
}
