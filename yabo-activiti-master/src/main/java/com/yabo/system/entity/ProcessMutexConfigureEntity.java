package com.yabo.system.entity;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;

@Entity
@Table(name="process_mutex_configure")
@ApiModel("流程应用互斥表")
public class ProcessMutexConfigureEntity extends BaseEntity{
	/*模型名称*/
	private String modelName;
	/*模型key*/
	private String modelKey;
	/*应用互斥1*/
	private String appNameEach;
	/*应用互斥2*/
	private String appNameOther;
	/*创建人*/
	private String createUser;
	/*创建时间*/
	private LocalDateTime createTime;
	
	public String getModelName() {
		return modelName;
	}
	public void setModelName(String modelName) {
		this.modelName = modelName;
	}
	public String getModelKey() {
		return modelKey;
	}
	public void setModelKey(String modelKey) {
		this.modelKey = modelKey;
	}
	public String getAppNameEach() {
		return appNameEach;
	}
	public void setAppNameEach(String appNameEach) {
		this.appNameEach = appNameEach;
	}
	public String getAppNameOther() {
		return appNameOther;
	}
	public void setAppNameOther(String appNameOther) {
		this.appNameOther = appNameOther;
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
	
}
