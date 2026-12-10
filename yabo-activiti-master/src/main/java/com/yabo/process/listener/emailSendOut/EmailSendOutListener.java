package com.yabo.process.listener.emailSendOut;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.EmailSendOutRecordEntity;
import com.yabo.process.service.EmailSendOutRecordService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.bpmn.behavior.NoneEndEventActivityBehavior;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author dennis
 */
public class EmailSendOutListener implements ExecutionListener {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
    public void notify(DelegateExecution execution) throws Exception {

        // 流程定义和活动实体
        ProcessDefinitionEntity processDefinitionEntity = (ProcessDefinitionEntity) execution.getEngineServices().getRepositoryService()
                .getProcessDefinition(execution.getProcessDefinitionId());
        ActivityImpl activityImpl = processDefinitionEntity.findActivity(execution.getCurrentActivityId());

        // 获取流程记录实体
        EmailSendOutRecordService emailSendOutRecordService = ApplicationContextUtil.getObject(EmailSendOutRecordService.class);
        EmailSendOutRecordEntity emailSendOutRecordEntity = emailSendOutRecordService.getByProcessInstanceId(execution.getProcessInstanceId());

        // 判断监听器是否安装在结束节点上
        if (activityImpl.getActivityBehavior() instanceof NoneEndEventActivityBehavior) {
            emailSendOutRecordEntity.setProcessStatus(ProcessStatusConstant.FINISH_PROCESS);
        } else {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String token = request.getHeader("authorization");
            Claims claims = JwtUtil.verifyJwt(token);
            Map<?, ?> userData = (Map<?, ?>) claims.get("data");
            String operateUserId = String.valueOf(userData.get("user_id"));
            String operateUserName = String.valueOf(userData.get("username"));

            // 判断之前是否已存在记录,未存在则记录原始信息
            if (null == emailSendOutRecordEntity) {
                emailSendOutRecordEntity = new EmailSendOutRecordEntity();
                emailSendOutRecordEntity.setApplyUserId(operateUserId);
                emailSendOutRecordEntity.setApplyUserName(operateUserName);
                emailSendOutRecordEntity.setApplyTime(LocalDateTime.now());
                emailSendOutRecordEntity.setProcessInstanceId(execution.getProcessInstanceId());
            }

            // 在任意节点都可能变动的数据
            emailSendOutRecordEntity.setProcessTitle(execution.getVariableInstances().get("processTitle").getTextValue());
            emailSendOutRecordEntity.setEmail(execution.getVariableInstances().get("email").getTextValue());
            emailSendOutRecordEntity.setSendTo(execution.getVariableInstances().get("sendTo").getTextValue());
            emailSendOutRecordEntity.setReason(execution.getVariableInstances().get("reason").getTextValue());
            emailSendOutRecordEntity.setDeadLine(execution.getVariableInstances().get("deadLine").getTextValue());
            if (StringUtils.equals("短期", execution.getVariableInstances().get("deadLine").getTextValue())) {
                String startDateString = StringUtils.replace(execution.getVariableInstances().get("startDate").getTextValue(), " ", "T");
                emailSendOutRecordEntity.setStartDate(LocalDateTime.parse(startDateString));
                String endDateString = StringUtils.replace(execution.getVariableInstances().get("endDate").getTextValue(), " ", "T");
                emailSendOutRecordEntity.setEndDate(LocalDateTime.parse(endDateString));
            }
            emailSendOutRecordEntity.setProcessComment(execution.getVariableInstances().get("comment").getTextValue());
            emailSendOutRecordEntity.setOperateUser(operateUserName);

            emailSendOutRecordEntity.setProcessStatus(ProcessStatusConstant.PROCESSING);
            emailSendOutRecordService.save(emailSendOutRecordEntity);
        }
    }
}
