package com.yabo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class AllocateModelExportInfo {
    /**
     * 流程编号
     */
	private String processInstanceid;
    /**
     * 流程标题
     */
	private String processTitle;
    /**
     * 申请类型
     */
    String processDefinitionName;
    private String currentTaskName;
    private String userName;
    private String handlerName;
    private String definitionKeyStatus;
    private String allocateTime;
    private String handlerTime;
	public String getAllocateTime() {
		return allocateTime;
	}
	public void setAllocateTime(String allocateTime) {
		this.allocateTime = allocateTime;
	}
	public String getHandlerTime() {
		return handlerTime;
	}
	public void setHandlerTime(String handlerTime) {
		this.handlerTime = handlerTime;
	}
	public String getProcessInstanceid() {
		return processInstanceid;
	}
	public void setProcessInstanceid(String processInstanceid) {
		this.processInstanceid = processInstanceid;
	}
	public String getProcessTitle() {
		return processTitle;
	}
	public void setProcessTitle(String processTitle) {
		this.processTitle = processTitle;
	}
	public String getProcessDefinitionName() {
		return processDefinitionName;
	}
	public void setProcessDefinitionName(String processDefinitionName) {
		this.processDefinitionName = processDefinitionName;
	}
	public String getCurrentTaskName() {
		return currentTaskName;
	}
	public void setCurrentTaskName(String currentTaskName) {
		this.currentTaskName = currentTaskName;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getHandlerName() {
		return handlerName;
	}
	public void setHandlerName(String handlerName) {
		this.handlerName = handlerName;
	}
	public String getDefinitionKeyStatus() {
		return definitionKeyStatus;
	}
	public void setDefinitionKeyStatus(String definitionKeyStatus) {
		this.definitionKeyStatus = definitionKeyStatus;
	}
}
