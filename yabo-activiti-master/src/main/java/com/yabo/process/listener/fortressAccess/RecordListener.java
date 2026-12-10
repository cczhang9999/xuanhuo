package com.yabo.process.listener.fortressAccess;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.FortressAccessRecordEntity;
import com.yabo.process.service.FortressAccessService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.bpmn.behavior.NoneEndEventActivityBehavior;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author dennis
 */
public class RecordListener implements ExecutionListener {

	private static final long serialVersionUID = 1L;

	@Override
    public void notify(DelegateExecution execution) throws Exception {

        // 流程定义和活动实体
        ProcessDefinitionEntity processDefinitionEntity = (ProcessDefinitionEntity) execution.getEngineServices().getRepositoryService()
                .getProcessDefinition(execution.getProcessDefinitionId());
        ActivityImpl activityImpl = processDefinitionEntity.findActivity(execution.getCurrentActivityId());

        // 获取流程记录实体
        FortressAccessService fortressAccessService = ApplicationContextUtil.getObject(FortressAccessService.class);
        FortressAccessRecordEntity fortressAccessRecordEntity = fortressAccessService.getByProcessInstanceId(execution.getProcessInstanceId());

        // 判断监听器是否安装在结束节点上
        if (activityImpl.getActivityBehavior() instanceof NoneEndEventActivityBehavior) {
            fortressAccessRecordEntity.setProcessStatus(ProcessStatusConstant.FINISH_PROCESS);
        } else {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String token = request.getHeader("authorization");
            Claims claims = JwtUtil.verifyJwt(token);
            Map<?, ?> userData = (Map<?, ?>) claims.get("data");
            String operateUserId = String.valueOf(userData.get("user_id"));
            String operateUserName = String.valueOf(userData.get("username"));

            // 判断之前是否已存在记录,未存在则记录原始信息
            if (null == fortressAccessRecordEntity) {
                fortressAccessRecordEntity = new FortressAccessRecordEntity();
                fortressAccessRecordEntity.setApplyUserId(operateUserId);
                fortressAccessRecordEntity.setApplyUserName(operateUserName);
                fortressAccessRecordEntity.setApplyTime(LocalDateTime.now());
                fortressAccessRecordEntity.setProcessInstanceId(execution.getProcessInstanceId());
            }

            // 在任意节点都可能变动的数据
            Map<String, VariableInstance> variableInstances = execution.getVariableInstances();
            fortressAccessRecordEntity.setProcessTitle(variableInstances.get("processTitle").getTextValue());
            fortressAccessRecordEntity.setEmail(variableInstances.get("email").getTextValue());
            fortressAccessRecordEntity.setDepartment(variableInstances.get("department").getTextValue());
            fortressAccessRecordEntity.setProject(variableInstances.get("project").getTextValue());
            fortressAccessRecordEntity.setHosts(variableInstances.get("hosts").getTextValue());
            fortressAccessRecordEntity.setEnv(variableInstances.get("env").getTextValue());
            fortressAccessRecordEntity.setComment(variableInstances.get("comment").getTextValue());

            fortressAccessRecordEntity.setOperateUser(operateUserName);
            fortressAccessRecordEntity.setProcessStatus(ProcessStatusConstant.PROCESSING);

            fortressAccessService.save(fortressAccessRecordEntity);
        }
    }
}
