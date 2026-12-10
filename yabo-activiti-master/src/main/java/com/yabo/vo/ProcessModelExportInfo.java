package com.yabo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

public class ProcessModelExportInfo {
    /**
     * 流程编号
     */
    String processInstanceid;
    /**
     * 流程标题
     */
    String processTitle;
    /**
     * 申请类型
     */
    String processDefinitionName;
    /**
     * 上线环境
     */
    private String environment;
    /**
     * 发布类型
     */

    private String releaseType;
    /**
     * 操作类型
     */
    private String operationType;
    /**
     * 项目名称
     */
    private String projectName;
    private String startTime;
    /** 紧急度 */
    private String urgency;
    /** 期望时间 */
    private String expectDate;
    /** 预计完成时间（账号 · 环节 · 日期，多段拼接） */
    private String nodeExpectTimeText;
    private String currentTaskName;
    private  String delegateUser;
    private String status;
    private String  overTime;
    private Integer processScore;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getReleaseType() {
        return releaseType;
    }

    public void setReleaseType(String releaseType) {
        this.releaseType = releaseType;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getUrgency() {
        return urgency;
    }

    public void setUrgency(String urgency) {
        this.urgency = urgency;
    }

    public String getExpectDate() {
        return expectDate;
    }

    public void setExpectDate(String expectDate) {
        this.expectDate = expectDate;
    }

    public String getNodeExpectTimeText() {
        return nodeExpectTimeText;
    }

    public void setNodeExpectTimeText(String nodeExpectTimeText) {
        this.nodeExpectTimeText = nodeExpectTimeText;
    }

    public String getCurrentTaskName() {
        return currentTaskName;
    }

    public void setCurrentTaskName(String currentTaskName) {
        this.currentTaskName = currentTaskName;
    }

    public String getDelegateUser() {
        return delegateUser;
    }

    public void setDelegateUser(String delegateUser) {
        this.delegateUser = delegateUser;
    }

    public String getOverTime() {
        return overTime;
    }

    public void setOverTime(String overTime) {
        this.overTime = overTime;
    }

    public Integer getProcessScore() {
        return processScore;
    }

    public void setProcessScore(Integer processScore) {
        this.processScore = processScore;
    }
}
