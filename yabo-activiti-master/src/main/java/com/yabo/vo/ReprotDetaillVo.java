package com.yabo.vo;

import java.text.DecimalFormat;

import org.apache.commons.lang3.ObjectUtils;

import com.yabo.process.entity.PublishHistoryEntity;

@SuppressWarnings("unused")
public class ReprotDetaillVo {

	private String pId;

	private String title;
	private String projectName;

	private String environment;

	private String applicationType;

	private String appName;
	
	private String rollBackTime;
	private String status;
	private String operationName;
	
	public String getOperationName() {
		return operationName;
	}
	public void setOperationName(String operationName) {
		this.operationName = operationName;
	}
	public String getpId() {
		return pId;
	}
	public void setpId(String pId) {
		this.pId = pId;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	
	public String getProjectName() {
		return projectName;
	}
	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}
	public String getEnvironment() {
		return environment;
	}
	public void setEnvironment(String environment) {
		this.environment = environment;
	}
	public String getApplicationType() {
		return applicationType;
	}
	public void setApplicationType(String applicationType) {
		this.applicationType = applicationType;
	}
	public String getAppName() {
		return appName;
	}
	public void setAppName(String appName) {
		this.appName = appName;
	}
	public String getRollBackTime() {
		return rollBackTime;
	}
	public void setRollBackTime(String rollBackTime) {
		this.rollBackTime = rollBackTime;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}

}
