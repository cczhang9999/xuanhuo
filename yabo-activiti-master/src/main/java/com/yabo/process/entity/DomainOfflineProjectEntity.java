package com.yabo.process.entity;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import com.yabo.constant.ProcessStatusConstant;

import io.swagger.annotations.ApiModel;

/**
 * 域名下线Entity
 * 
 * @author haaland
 *
 */

@Entity
@Table(name = "domain_offline_project")
@ApiModel("域名下线所属项目")
public class DomainOfflineProjectEntity extends BaseEntity {
	private int pkId; //新增主键列
	public int getPkId() {
		return pkId;
	}

	public void setPkId(int pkId) {
		this.pkId = pkId;
	}
	private String domain;
	private String project;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private Date offlineTime;
	private String status = ProcessStatusConstant.FINISH_PROCESS;
	private String processInstanceId;

	public String getDomain() {
		return domain;
	}

	public void setDomain(String domain) {
		this.domain = domain;
	}

	public String getProject() {
		return project;
	}

	public void setProject(String project) {
		this.project = project;
	}

	public Date getOfflineTime() {
		return offlineTime;
	}

	public void setOfflineTime(Date offlineTime) {
		this.offlineTime = offlineTime;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getProcessInstanceId() {
		return processInstanceId;
	}

	public void setProcessInstanceId(String processInstanceId) {
		this.processInstanceId = processInstanceId;
	}
	

}
