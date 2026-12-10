package com.yabo.process.entity;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;

@Entity
@Table(name="delegate_user")
@ApiModel("审批代理人")
public class DelegateUserEntity extends BaseEntity {
	private String taskUserId;
	private String taskUserName;
	private String delegateUserId;
	private String delegateUserName;
	private String delegateLastTime;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;
	private String createUser;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;
	private String updateUser;
	public String getTaskUserId() {
		return taskUserId;
	}
	public void setTaskUserId(String taskUserId) {
		this.taskUserId = taskUserId;
	}
	public String getTaskUserName() {
		return taskUserName;
	}
	public void setTaskUserName(String taskUserName) {
		this.taskUserName = taskUserName;
	}
	public String getDelegateUserId() {
		return delegateUserId;
	}
	public void setDelegateUserId(String delegateUserId) {
		this.delegateUserId = delegateUserId;
	}
	public String getDelegateUserName() {
		return delegateUserName;
	}
	public void setDelegateUserName(String delegateUserName) {
		this.delegateUserName = delegateUserName;
	}
	public String getDelegateLastTime() {
		return delegateLastTime;
	}
	public void setDelegateLastTime(String delegateLastTime) {
		this.delegateLastTime = delegateLastTime;
	}
	public LocalDateTime getCreateTime() {
		return createTime;
	}
	public void setCreateTime(LocalDateTime createTime) {
		this.createTime = createTime;
	}
	public String getCreateUser() {
		return createUser;
	}
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}
	public LocalDateTime getUpdateTime() {
		return updateTime;
	}
	public void setUpdateTime(LocalDateTime updateTime) {
		this.updateTime = updateTime;
	}
	public String getUpdateUser() {
		return updateUser;
	}
	public void setUpdateUser(String updateUser) {
		this.updateUser = updateUser;
	}
	
}
