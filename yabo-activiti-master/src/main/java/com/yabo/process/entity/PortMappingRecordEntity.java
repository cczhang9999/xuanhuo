package com.yabo.process.entity;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;

@Entity
@Table(name="port_mapping_record")
public class PortMappingRecordEntity extends BaseEntity {
	private String processInstanceId;
	private String originIp;
	private String originPort;
	private String natType;
	private String outerInterface;
	private String outerIp;
	private String outerPort;
	private String applyUserId;
	private String applyUserName;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime applyTime;
	private String operateUserId;
	private String operateUserName;
	private String status;
	private String remark;
	
	public String getProcessInstanceId() {
		return processInstanceId;
	}
	public void setProcessInstanceId(String processInstanceId) {
		this.processInstanceId = processInstanceId;
	}
	public String getOriginIp() {
		return originIp;
	}
	public void setOriginIp(String originIp) {
		this.originIp = originIp;
	}
	public String getOriginPort() {
		return originPort;
	}
	public void setOriginPort(String originPort) {
		this.originPort = originPort;
	}
	public String getNatType() {
		return natType;
	}
	public void setNatType(String natType) {
		this.natType = natType;
	}
	public String getOuterInterface() {
		return outerInterface;
	}
	public void setOuterInterface(String outerInterface) {
		this.outerInterface = outerInterface;
	}
	public String getOuterIp() {
		return outerIp;
	}
	public void setOuterIp(String outerIp) {
		this.outerIp = outerIp;
	}
	public String getOuterPort() {
		return outerPort;
	}
	public void setOuterPort(String outerPort) {
		this.outerPort = outerPort;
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
	public String getOperateUserId() {
		return operateUserId;
	}
	public void setOperateUserId(String operateUserId) {
		this.operateUserId = operateUserId;
	}
	public String getOperateUserName() {
		return operateUserName;
	}
	public void setOperateUserName(String operateUserName) {
		this.operateUserName = operateUserName;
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
