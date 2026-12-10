package com.yabo.process.entity;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;

@Entity
@Table(name="communication_tools_apply_record")
@ApiModel("通讯工具申请记录表")
public class CommunicationToolsApplyRecordEntity extends BaseEntity {
	private String processInstanceId;
	private String communicationTool;
	private String communicationPlateform;
	private String applyUserId;
	private String applyUserName;
	private LocalDateTime applyTime;
	private String status;
	private String remark;
	public String getProcessInstanceId() {
		return processInstanceId;
	}
	public void setProcessInstanceId(String processInstanceId) {
		this.processInstanceId = processInstanceId;
	}
	public String getCommunicationTool() {
		return communicationTool;
	}
	public void setCommunicationTool(String communicationTool) {
		this.communicationTool = communicationTool;
	}
	public String getCommunicationPlateform() {
		return communicationPlateform;
	}
	public void setCommunicationPlateform(String communicationPlateform) {
		this.communicationPlateform = communicationPlateform;
	}
	public String getApplyUserId() {
		return applyUserId;
	}
	public void setApplyUserId(String applyUserId) {
		this.applyUserId = applyUserId;
	}
	public String getApplyUserName() {
		return applyUserName;
	}
	public void setApplyUserName(String applyUserName) {
		this.applyUserName = applyUserName;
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
}
