package com.yabo.process.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name="work_order")
@ApiModel("工单耗时信息")
public class WorkOrderEntity extends BaseEntity {

	//流程ID
	private String processInstanceId;
	//工单响应人
	private String responseUser;
	//工单响应时间
	private LocalDateTime responseTime;
	//工单处理人
	private String processUser;
	//预计完成时间
	private LocalDateTime planTime;
	//期望时间
	private LocalDateTime releaseTime;
	//工单处理完成时间
	private LocalDateTime processDoneTime;

	public String getProcessInstanceId() {
		return processInstanceId;
	}

	public void setProcessInstanceId(String processInstanceId) {
		this.processInstanceId = processInstanceId;
	}

	public String getResponseUser() {
		return responseUser;
	}

	public void setResponseUser(String response_user) {
		this.responseUser = response_user;
	}

	public LocalDateTime getResponseTime() {
		return responseTime;
	}

	public void setResponseTime(LocalDateTime response_time) {
		this.responseTime = response_time;
	}

	public String getProcessUser() {
		return processUser;
	}

	public void setProcessUser(String process_user) {
		this.processUser = process_user;
	}

	public LocalDateTime getPlanTime() {
		return planTime;
	}

	public void setPlanTime(LocalDateTime plan_time) {
		this.planTime = plan_time;
	}

	public LocalDateTime getReleaseTime() {
		return releaseTime;
	}

	public void setReleaseTime(LocalDateTime receive_time) {
		this.releaseTime = receive_time;
	}

	public LocalDateTime getProcessDoneTime() {
		return processDoneTime;
	}

	public void setProcessDoneTime(LocalDateTime processDoneTime) {
		this.processDoneTime = processDoneTime;
	}
}
