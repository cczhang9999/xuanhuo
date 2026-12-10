package com.yabo.system.entity;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.yabo.base.entity.BaseEntity;

@Entity
@Table(name = "service_order_record")
public class ServiceOrderRecordEntity extends BaseEntity {
	private String processInstanceId;
	private String orderNo;
	private LocalDateTime createTime;
	
	public ServiceOrderRecordEntity() {
		super();
	}
	public ServiceOrderRecordEntity(String processInstanceId, String orderNo, LocalDateTime createTime) {
		super();
		this.processInstanceId = processInstanceId;
		this.orderNo = orderNo;
		this.createTime = createTime;
	}
	public String getProcessInstanceId() {
		return processInstanceId;
	}
	public void setProcessInstanceId(String processInstanceId) {
		this.processInstanceId = processInstanceId;
	}
	public String getOrderNo() {
		return orderNo;
	}
	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}
	public LocalDateTime getCreateTime() {
		return createTime;
	}
	public void setCreateTime(LocalDateTime createTime) {
		this.createTime = createTime;
	}
}
