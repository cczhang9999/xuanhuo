package com.yabo.process.listener;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.AppReleaseEntity;
import com.yabo.process.service.AppReleaseService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;

public class DataCollectionListener implements ExecutionListener {
	private Logger logger = LoggerFactory.getLogger(this.getClass());
	UserService userService = ApplicationContextUtil.getObject(UserService.class);
	AppReleaseService appReleaseService = ApplicationContextUtil.getObject(AppReleaseService.class);
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private Expression elements;
	
	@Override
	public void notify(DelegateExecution execution) {
		try {
			String variables = Optional.ofNullable(elements.getValue(execution)).map(obj->String.valueOf(obj)).orElse("");
			String processInstanceId = execution.getProcessInstanceId();
			Map<String, VariableInstance> map = execution.getVariableInstances();
			
			AppReleaseEntity appRelease = new AppReleaseEntity();
			ExecutionEntity exe = (ExecutionEntity) execution;
			String project = exe.getProcessDefinition().getName().substring(0, 2);
			appRelease.setProject(project);
			String userId = map.get("userId")==null?null:map.get("userId").getTextValue();
			Optional<UserEntity> user = userService.findById(userId);
			appRelease.setUserId(userId);
			appRelease.setUserName(user.map(UserEntity::getName).orElse(""));
			appRelease.setProcessInstanceId(processInstanceId);
			appRelease.setStatus(ProcessStatusConstant.PROCESSING);
			Optional.ofNullable(variables).ifPresent(vars->Arrays.asList(vars.split(",")).parallelStream().forEach(var->{
				appRelease.setValue(var, Optional.ofNullable(map.get(var)).map(varInstance->{
					if("string".equals(varInstance.getTypeName())) {
						return varInstance.getTextValue();
					}else if("boolean".equals(varInstance.getTypeName())){
						if(varInstance.getLongValue()==1L) return true;
						else return false;
					}
					return "";
				}).orElse(""));
			}));
			appRelease.setApplyTime(LocalDateTime.now());
			appReleaseService.save(appRelease);
		} catch(Exception e) {
			logger.error(e.getMessage());
		}
		
	}
}
