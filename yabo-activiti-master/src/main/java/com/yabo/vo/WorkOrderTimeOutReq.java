package com.yabo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;

@ApiModel(value = "工单耗时参数")
public class WorkOrderTimeOutReq {

    @ApiModelProperty(name="startTimeBegin", value = "发起起始时间;默认最近45天，格式：yyyy-MM-dd HH:mm:ss")
    private String startTimeBegin;
    @ApiModelProperty(name="startTimeEnd", value = "发起截至时间;默认最近45天，格式：yyyy-MM-dd HH:mm:ss")
    private String startTimeEnd;
    @ApiModelProperty(name="endTimeBegin", value = "格式：yyyy-MM-dd HH:mm:ss")
    private String endTimeBegin;
    @ApiModelProperty(name="endTimeEnd", value = "格式：yyyy-MM-dd HH:mm:ss")
    private String endTimeEnd;
    @ApiModelProperty(name="processType", value = "所属流程；全部：空； 运维需求工单流程：yanFaGongDanShenPi；DBA组需求工单流程：dbaZhuGongDanShenPi")
    private String processType;
    @ApiModelProperty(name="currentStatus", value = "当前状态；0：审批中；1：自动结束；2：强制结束；3：人工结束")
    private String currentStatus;
    @ApiModelProperty(name="statisticStatus", value = "超时统计；全部：空； 1：正常； 2：超时")
    private String statisticStatus;
    @ApiModelProperty(name="responseUser", value = "响应人查询")
    private String responseUser;
    @ApiModelProperty(name="processUser", value = "处理人查询")
    private String processUser;

    public String getStartTimeBegin() {
        return startTimeBegin;
    }

    public void setStartTimeBegin(String startTimeBegin) {
        this.startTimeBegin = startTimeBegin;
    }

    public String getStartTimeEnd() {
        return startTimeEnd;
    }

    public void setStartTimeEnd(String startTimeEnd) {
        this.startTimeEnd = startTimeEnd;
    }

    public String getEndTimeBegin() {
        return endTimeBegin;
    }

    public void setEndTimeBegin(String endTimeBegin) {
        this.endTimeBegin = endTimeBegin;
    }

    public String getEndTimeEnd() {
        return endTimeEnd;
    }

    public void setEndTimeEnd(String endTimeEnd) {
        this.endTimeEnd = endTimeEnd;
    }

    public String getProcessType() {
        return processType;
    }

    public void setProcessType(String processType) {
        this.processType = processType;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public String getStatisticStatus() {
        return statisticStatus;
    }

    public void setStatisticStatus(String statisticStatus) {
        this.statisticStatus = statisticStatus;
    }

    public String getResponseUser() {
        return responseUser;
    }

    public void setResponseUser(String responseUser) {
        this.responseUser = responseUser;
    }

    public String getProcessUser() {
        return processUser;
    }

    public void setProcessUser(String processUser) {
        this.processUser = processUser;
    }
}
