package com.yabo.process.entity;

import java.time.LocalDateTime;
import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Entity
@Table(name="operate_type_log")
@ApiModel(value = "子系统操作日志",description = "操作类型日志表")
public class OperateTypeLogEntity extends BaseEntity {
	@ApiModelProperty(value = "'配置表外键id")
	private String operateTypeId;
	@ApiModelProperty(value = "流程ID")
	private String processInstanceId;
	@ApiModelProperty(value = "操作行为")
	private String operDoings;
	@ApiModelProperty(value = "真实URL")
	private String realUrl;
	@ApiModelProperty(value = "操作内容")
	private String operContent;
	@ApiModelProperty(value = "操作内容描述")
	private String operDesc;
	@ApiModelProperty(value = "组长审批结果默认为空 0同意1拒绝")
	private String zzResult;
	@ApiModelProperty(value = "组长拒绝备注")
	private String zzRemark;
	@ApiModelProperty(value = "组长审批时间")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime zzApprovalTime;
	@ApiModelProperty(value = "主管审批结果默认为空 0同意1拒绝")
	private String zgResult;
	@ApiModelProperty(value = "主管拒绝备注")
	private String zgRemark;
	@ApiModelProperty(value = "主管审批时间")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime zgApprovalTime;
	@ApiModelProperty(value = "总监审批结果默认为空 0同意1拒绝")
	private String zjResult;
	@ApiModelProperty(value = "总监拒绝备注")
	private String zjRemark;
	@ApiModelProperty(value = "总监审批时间")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime zjApprovalTime;
	@ApiModelProperty(value = "处理状态 0未处理1成功2失败")
	private String status = "0";
	@ApiModelProperty(value = "处理详情")
	private String returnMessage;
	@ApiModelProperty(value = "备注")
	private String remark;
	@ApiModelProperty(value = "调用返回时间")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime returnTime;

	@Transient
	private String operateTypeLogId;

	@Transient
	private OperateTypeEntity operateTypeEntity;

	public OperateTypeEntity getOperateTypeEntity() {
		return operateTypeEntity;
	}

	public void setOperateTypeEntity(OperateTypeEntity operateTypeEntity) {
		this.operateTypeEntity = operateTypeEntity;
	}

	public String getOperateTypeLogId(){
		return this.operateTypeLogId;
	}

	public void setOperateTypeLogId(String operateTypeLogId){
		this.operateTypeLogId = operateTypeLogId;
	}

	public String getRealUrl() {
		return realUrl;
	}

	public void setRealUrl(String realUrl) {
		this.realUrl = realUrl;
	}

	public String getOperateTypeId() {
		return operateTypeId;
	}



	public void setOperateTypeId(String operateTypeId) {
		this.operateTypeId = operateTypeId;
	}



	public String getProcessInstanceId() {
		return processInstanceId;
	}



	public void setProcessInstanceId(String processInstanceId) {
		this.processInstanceId = processInstanceId;
	}



	public String getOperDoings() {
		return operDoings;
	}



	public void setOperDoings(String operDoings) {
		this.operDoings = operDoings;
	}



	public String getOperContent() {
		return operContent;
	}



	public void setOperContent(String operContent) {
		this.operContent = operContent;
	}



	public String getZzResult() {
		return zzResult;
	}



	public void setZzResult(String zzResult) {
		this.zzResult = zzResult;
	}



	public String getZzRemark() {
		return zzRemark;
	}



	public void setZzRemark(String zzRemark) {
		this.zzRemark = zzRemark;
	}



	public LocalDateTime getZzApprovalTime() {
		return zzApprovalTime;
	}



	public void setZzApprovalTime(LocalDateTime zzApprovalTime) {
		this.zzApprovalTime = zzApprovalTime;
	}



	public String getZgResult() {
		return zgResult;
	}



	public void setZgResult(String zgResult) {
		this.zgResult = zgResult;
	}



	public String getZgRemark() {
		return zgRemark;
	}



	public void setZgRemark(String zgRemark) {
		this.zgRemark = zgRemark;
	}



	public LocalDateTime getZgApprovalTime() {
		return zgApprovalTime;
	}



	public void setZgApprovalTime(LocalDateTime zgApprovalTime) {
		this.zgApprovalTime = zgApprovalTime;
	}



	public String getZjResult() {
		return zjResult;
	}



	public void setZjResult(String zjResult) {
		this.zjResult = zjResult;
	}



	public String getZjRemark() {
		return zjRemark;
	}



	public void setZjRemark(String zjRemark) {
		this.zjRemark = zjRemark;
	}



	public LocalDateTime getZjApprovalTime() {
		return zjApprovalTime;
	}



	public void setZjApprovalTime(LocalDateTime zjApprovalTime) {
		this.zjApprovalTime = zjApprovalTime;
	}


	public LocalDateTime getReturnTime() {
		return returnTime;
	}



	public void setReturnTime(LocalDateTime returnTime) {
		this.returnTime = returnTime;
	}



	public OperateTypeLogEntity() {
		super();
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getReturnMessage() {
		return returnMessage;
	}

	public void setReturnMessage(String returnMessage) {
		this.returnMessage = returnMessage;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getOperDesc() {
		return operDesc;
	}

	public void setOperDesc(String operDesc) {
		this.operDesc = operDesc;
	}

	@Override
	public String toString() {
		return "OperateTypeLogEntity{" +
				"operateTypeId='" + operateTypeId + '\'' +
				", processInstanceId='" + processInstanceId + '\'' +
				", operDoings='" + operDoings + '\'' +
				", realUrl='" + realUrl + '\'' +
				", operContent='" + operContent + '\'' +
				", operDesc='" + operDesc + '\'' +
				", zzResult='" + zzResult + '\'' +
				", zzRemark='" + zzRemark + '\'' +
				", zzApprovalTime=" + zzApprovalTime +
				", zgResult='" + zgResult + '\'' +
				", zgRemark='" + zgRemark + '\'' +
				", zgApprovalTime=" + zgApprovalTime +
				", zjResult='" + zjResult + '\'' +
				", zjRemark='" + zjRemark + '\'' +
				", zjApprovalTime=" + zjApprovalTime +
				", status='" + status + '\'' +
				", returnMessage='" + returnMessage + '\'' +
				", remark='" + remark + '\'' +
				", returnTime=" + returnTime +
				", operateTypeLogId='" + operateTypeLogId + '\'' +
				", operateTypeEntity=" + operateTypeEntity +
				'}';
	}
}
