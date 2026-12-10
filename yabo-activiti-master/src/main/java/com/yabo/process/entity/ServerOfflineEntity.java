package com.yabo.process.entity;

import java.time.LocalDateTime;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import com.yabo.constant.ProcessStatusConstant;

@Entity
@Table(name="server_offline")
public class ServerOfflineEntity extends BaseEntity {
	private String userId;
	private String processInstanceId;
	private String userName;
	private String serverName;
	private String serverInnerIp;
	private String serverOuterIp;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime applyTime;
	private String status = ProcessStatusConstant.FINISH_PROCESS;
	private String resourceStatus = ProcessStatusConstant.FINISH_PROCESS;
	private String sevenFlag;
	private String remark;
	
	public ServerOfflineEntity() {
		super();
	}
	
	public ServerOfflineEntity(String userId, String processInstanceId, String userName, String serverName,
			String serverInnerIp, String serverOuterIp, LocalDateTime applyTime, String status) {
		super();
		this.userId = userId;
		this.processInstanceId = processInstanceId;
		this.userName = userName;
		this.serverName = serverName;
		this.serverInnerIp = serverInnerIp;
		this.serverOuterIp = serverOuterIp;
		this.applyTime = applyTime;
		this.status = status;
	}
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
	public String getServerName() {
		return serverName;
	}
	public void setServerName(String serverName) {
		this.serverName = serverName;
	}
	public String getServerInnerIp() {
		return serverInnerIp;
	}
	public void setServerInnerIp(String serverInnerIp) {
		this.serverInnerIp = serverInnerIp;
	}
	public String getServerOuterIp() {
		return serverOuterIp;
	}
	public void setServerOuterIp(String serverOuterIp) {
		this.serverOuterIp = serverOuterIp;
	}
	public LocalDateTime getApplyTime() {
		return applyTime;
	}
	public void setApplyTime(LocalDateTime applyTime) {
		this.applyTime = applyTime;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getResourceStatus() {
		return resourceStatus;
	}

	public void setResourceStatus(String resourceStatus) {
		this.resourceStatus = resourceStatus;
	}

	public String getSevenFlag() {
		return sevenFlag;
	}

	public void setSevenFlag(String sevenFlag) {
		this.sevenFlag = sevenFlag;
	}
}
