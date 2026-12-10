package com.yabo.process.entity;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiParam;

@Entity
@Table(name="process_delegate_user")
@ApiModel("流程实例代理人")
public class ProcessDelegateUserEntity extends BaseEntity {
	@ApiParam(required = true)
	private String processInstanceId;
	@ApiParam(required = true)
	private String userId;
	private String userName;
	private String createUser;
	private LocalDateTime createTime;
	private String updateUser;
	private LocalDateTime updateTime;
	
	public ProcessDelegateUserEntity() {
		super();
	}
	
	
	
	public ProcessDelegateUserEntity(String processInstanceId, String userId, String userName, String createUser,
			LocalDateTime createTime) {
		super();
		this.processInstanceId = processInstanceId;
		this.userId = userId;
		this.userName = userName;
		this.createUser = createUser;
		this.createTime = createTime;
	}



	public String getProcessInstanceId() {
		return processInstanceId;
	}
	public void setProcessInstanceId(String processInstanceId) {
		this.processInstanceId = processInstanceId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getCreateUser() {
		return createUser;
	}
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}
	public LocalDateTime getCreateTime() {
		return createTime;
	}
	public void setCreateTime(LocalDateTime createTime) {
		this.createTime = createTime;
	}
	public String getUpdateUser() {
		return updateUser;
	}
	public void setUpdateUser(String updateUser) {
		this.updateUser = updateUser;
	}
	public LocalDateTime getUpdateTime() {
		return updateTime;
	}
	public void setUpdateTime(LocalDateTime updateTime) {
		this.updateTime = updateTime;
	}
}
