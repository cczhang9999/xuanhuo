package com.yabo.system.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "yun_process_statistics")
@ApiModel("运维需求工单数据统计")
public class YunProcessStatisticsEntity extends BaseEntity {
	private String processInstanceId; //流程编号
	private String title; //流程标题
	private String platform ;//平台
	private String category; //需求类别
	private String department; //部门
	private String applyTime; //申请时间
	private String releaseTime; //指定完成时间
	private String expectedTime; //运维预计完成时间
	private String auditName; //运维审批组审批人
	private String auditDate; //运维审批组审批时间
	private BigDecimal auditTime; //审批用时(分钟)
	private String confirmName;//运维确认完成人
	private String confirmDate;//运维确认完成时间
	private BigDecimal finishTime; //完成用时(分钟)
	private BigDecimal overTime; //总超时


	public void setPlatform(String platform){
		this.platform = platform;
	}

	public String getPlatform(){return platform;}

	public String getProcessInstanceId() {
		return processInstanceId;
	}

	public void setProcessInstanceId(String processInstanceId) {
		this.processInstanceId = processInstanceId;
	}


	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getCategory() { return category; }

	public void setCategory(String category) { this.category = category; }

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public String getApplyTime() {
		return applyTime;
	}

	public void setApplyTime(String applyTime) {
		this.applyTime = applyTime;
	}

	public String getReleaseTime() {
		return releaseTime;
	}

	public void setReleaseTime(String releaseTime) {
		this.releaseTime = releaseTime;
	}

	public String getAuditName() {
		return auditName;
	}

	public void setAuditName(String auditName) {
		this.auditName = auditName;
	}
	public String getAuditDate() {
		return auditDate;
	}

	public void setAuditDate(String auditDate) {
		this.auditDate = auditDate;
	}
	public BigDecimal getAuditTime() {
		return auditTime;
	}

	public void setAuditTime(BigDecimal auditTime) {
		this.auditTime = auditTime;
	}
	public String getConfirmName() {
		return confirmName;
	}

	public void setConfirmName(String confirmName) {
		this.confirmName = confirmName;
	}
	public String getConfirmDate() {
		return confirmDate;
	}

	public void setConfirmDate(String confirmDate) {
		this.confirmDate = confirmDate;
	}
	public String getExpectedTime() {
		return expectedTime;
	}

	public void setExpectedTime(String expectedTime) {
		this.expectedTime = expectedTime;
	}

	public BigDecimal getFinishTime() {
		return finishTime;
	}

	public void setFinishTime(BigDecimal finishTime) {
		this.finishTime = finishTime;
	}
	public BigDecimal getOverTime() {
		return overTime;
	}

	public void setOverTime(BigDecimal overTime) {
		this.overTime = overTime;
	}

}
