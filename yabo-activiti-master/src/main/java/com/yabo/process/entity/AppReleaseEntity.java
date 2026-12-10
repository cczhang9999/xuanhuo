package com.yabo.process.entity;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import com.yabo.constant.ProcessStatusConstant;

import io.swagger.annotations.ApiModel;

@Entity
@Table(name="app_release")
@ApiModel("应用上线发布明细表")
public class AppReleaseEntity extends BaseEntity {
	private String userId;
	private String processInstanceId;
	private String userName;
	private String project;
	private String category;
	private String environment;
	private String releaseType;
	private String standardPlatformName;
	private String standardAppName;
	private Boolean sqlUpdate;
	private Boolean mainBusiness;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime applyTime;
	private String status = ProcessStatusConstant.FINISH_PROCESS;
	private String remark;
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getProcessInstanceId() {
		return processInstanceId;
	}
	public void setProcessInstanceId(String processInstanceId) {
		this.processInstanceId = processInstanceId;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public String getEnvironment() {
		return environment;
	}
	public void setEnvironment(String environment) {
		this.environment = environment;
	}
	public String getReleaseType() {
		return releaseType;
	}
	public void setReleaseType(String releaseType) {
		this.releaseType = releaseType;
	}
	public String getStandardPlatformName() {
		return standardPlatformName;
	}
	public void setStandardPlatformName(String standardPlatformName) {
		this.standardPlatformName = standardPlatformName;
	}
	public String getStandardAppName() {
		return standardAppName;
	}
	public void setStandardAppName(String standardAppName) {
		this.standardAppName = standardAppName;
	}
	public Boolean getSqlUpdate() {
		return sqlUpdate;
	}
	public void setSqlUpdate(Boolean sqlUpdate) {
		this.sqlUpdate = sqlUpdate;
	}
	public Boolean getMainBusiness() {
		return mainBusiness;
	}
	public void setMainBusiness(Boolean mainBusiness) {
		this.mainBusiness = mainBusiness;
	}
	public LocalDateTime getApplyTime() {
		return applyTime;
	}
	public void setApplyTime(LocalDateTime applyTime) {
		this.applyTime = applyTime;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}
	public String getProject() {
		return project;
	}
	public void setProject(String project) {
		this.project = project;
	}
	public void setValue(String variable, Object value) {
		switch (variable) {
		case "category":
			setCategory(String.valueOf(value));
			break;
		case "environment":
			setEnvironment(String.valueOf(value));
			break;
		case "releaseType":
			setReleaseType(String.valueOf(value));
			break;
		case "standardPlatformName":
			setStandardPlatformName(String.valueOf(value));
			break;
		case "standardAppName":
			setStandardAppName(String.valueOf(value));
			break;
		case "sqlUpdate":
			setSqlUpdate((Boolean) value);
			break;
		case "mainBusiness":
			setMainBusiness((Boolean) value);
			break;

		default:
			break;
		}
	}
}
