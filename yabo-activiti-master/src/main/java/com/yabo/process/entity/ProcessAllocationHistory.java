package com.yabo.process.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 
 * @author xinzhao
 *
 */
@Entity
@Table(name = "process_allocation_history")
@ApiModel(value = "流程分配历史实体", description = "流程分配历史实体")
public class ProcessAllocationHistory extends BaseEntity {

	@ApiModelProperty(value = "流程ID")
	private String processInstanceId;
	@ApiModelProperty(value = "流程节点")
	private String taskDefinitionKey;
	@ApiModelProperty(value = "流程节点名称")
	private String taskDefinitionName;
	@ApiModelProperty(value = "分配处理人ID")
	private String userId;
	@ApiModelProperty(value = "分配时间")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime allocateTime;
	@ApiModelProperty(value = "是否值班号0不是,1是")
	private String isDutyNo;
	@ApiModelProperty(value = "分配处理人Name")
	private String userName;
	@ApiModelProperty(value = "处理人id")
	private String handlerId;
	@ApiModelProperty(value = "处理人Name")
	private String handlerName;
	@ApiModelProperty(value = "处理时间")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime handlerTime;
	@ApiModelProperty(value = "节点状态0未处理,1已处理(驳回),2终止")
	private String definitionKeyStatus;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getProcessInstanceId() {
		return processInstanceId;
	}

	public void setProcessInstanceId(String processInstanceId) {
		this.processInstanceId = processInstanceId;
	}

	public String getTaskDefinitionKey() {
		return taskDefinitionKey;
	}

	public void setTaskDefinitionKey(String taskDefinitionKey) {
		this.taskDefinitionKey = taskDefinitionKey;
	}

	public String getHandlerId() {
		return handlerId;
	}

	public void setHandlerId(String handlerId) {
		this.handlerId = handlerId;
	}

	public String getHandlerName() {
		return handlerName;
	}

	public void setHandlerName(String handlerName) {
		this.handlerName = handlerName;
	}

	public LocalDateTime getHandlerTime() {
		return handlerTime;
	}

	public void setHandlerTime(LocalDateTime handlerTime) {
		this.handlerTime = handlerTime;
	}

	public String getDefinitionKeyStatus() {
		return definitionKeyStatus;
	}

	public void setDefinitionKeyStatus(String definitionKeyStatus) {
		this.definitionKeyStatus = definitionKeyStatus;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public LocalDateTime getAllocateTime() {
		return allocateTime;
	}

	public void setAllocateTime(LocalDateTime allocateTime) {
		this.allocateTime = allocateTime;
	}

	public String getIsDutyNo() {
		return isDutyNo;
	}

	public void setIsDutyNo(String isDutyNo) {
		this.isDutyNo = isDutyNo;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getTaskDefinitionName() {
		return taskDefinitionName;
	}

	public void setTaskDefinitionName(String taskDefinitionName) {
		this.taskDefinitionName = taskDefinitionName;
	}
}
