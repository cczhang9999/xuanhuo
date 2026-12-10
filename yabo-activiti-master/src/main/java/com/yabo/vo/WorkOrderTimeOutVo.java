package com.yabo.vo;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.util.DateFormateUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

@ApiModel(value = "工单耗时列表")
public class WorkOrderTimeOutVo {

    @ApiModelProperty(name="procInstId", value = "流程编号")
    private String procInstId;

    @ApiModelProperty(name="type", value = "所属流程；运维需求工单流程：yanFaGongDanShenPi；DBA组需求工单流程：dbaZhuGongDanShenPi")
    private String type;

    @ApiModelProperty(name="startTime", value = "流程发起时间")
    private Date startTime;

    @ApiModelProperty(name="releaseTime", value = "期望时间")
    private Date releaseTime;

    @ApiModelProperty(name="responseUser", value = "工单响应人")
    private String responseUser;

    @ApiModelProperty(name="responseTime", value = "工单响应时间")
    private Date responseTime;

    @ApiModelProperty(name="processUser", value = "工单处理人")
    private String processUser;

    @ApiModelProperty(name="planTime", value = "预计完成时间")
    private Date planTime;

    @ApiModelProperty(name="processDoneTime", value = "工单处理完成时间")
    private Date processDoneTime;

    @ApiModelProperty(name="endTime", value = "流程结束时间")
    private Date endTime;

    @ApiModelProperty(name="responseOutTime", value = "工单响应耗时")
    private String responseOutTime;

    @ApiModelProperty(name="responseOutTime", value = "工单处理耗时")
    private String processOutTime;

    @ApiModelProperty(name="receptionTime", value = "流程验收耗时")
    private String receptionTime;

    @ApiModelProperty(name="totalOutTime", value = "流程总耗时")
    private String totalOutTime;

    @ApiModelProperty(name="endType", value = "当前状态；0：审批中；1：自动结束；2：强制结束；3：人工结束", notes = "0：审批中；1：自动结束；2：强制结束；3：人工结束")
    private char endType;

    @ApiModelProperty(name="outTime", value = "超时统计")
    private String outTime;

    public String getProcInstId() {
        return procInstId;
    }

    public void setProcInstId(String procInstId) {
        this.procInstId = procInstId;
    }

    public String getType() {
        if(this.type.equals(ProcessStatusConstant.YAN_FA_GONG_DAN_SHEN_PI)){
            return "运维需求工单流程";
        }else if(this.type.equals(ProcessStatusConstant.DBA_ZHU_GONG_DAN_SHEN_PI)){
            return "DBA组需求工单流程";
        }
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public String getReleaseTime() {
        if(releaseTime == null){
            return "按流程审批进行";
        }
        return DateFormateUtil.parseDateToStr(DateFormateUtil.YYYY_MM_DD_HH_MM_SS,releaseTime);
    }

    public void setReleaseTime(Date releaseTime) {
        this.releaseTime = releaseTime;
    }

    public String getResponseUser() {
        return responseUser;
    }

    public void setResponseUser(String responseUser) {
        this.responseUser = responseUser;
    }

    public Date getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Date responseTime) {
        this.responseTime = responseTime;
    }

    public String getProcessUser() {
        return processUser;
    }

    public void setProcessUser(String processUser) {
        this.processUser = processUser;
    }

    public Date getPlanTime() {
        return planTime;
    }

    public void setPlanTime(Date planTime) {
        this.planTime = planTime;
    }

    public Date getProcessDoneTime() {
        return processDoneTime;
    }

    public void setProcessDoneTime(Date processDoneTime) {
        this.processDoneTime = processDoneTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 工单响应耗时 = 工单响应时间 - 工单开始时间
     * @return
     */
    public String getResponseOutTime() {
        if(this.getResponseTime() != null && this.getStartTime() != null){
            long resOutTime = (this.getResponseTime().getTime() - this.getStartTime().getTime()) / 1000;
            return DateFormateUtil.secondToTime(resOutTime);
        }
        return null;
    }

    public void setResponseOutTime(String responseOutTime) {
        this.responseOutTime = responseOutTime;
    }

    /**
     * 工单处理耗时 = 工单处理完成时间 - 工单响应时间
     * @return
     */
    public String getProcessOutTime() {
        if(this.getResponseTime() != null && this.getProcessDoneTime() != null){
            long proOutTime = (this.getProcessDoneTime().getTime() - this.getResponseTime().getTime()) / 1000;
            return DateFormateUtil.secondToTime(proOutTime);
        }
        return null;
    }

    public void setProcessOutTime(String processOutTime) {
        this.processOutTime = processOutTime;
    }

    /**
     * 工单验收耗时 = 工单结束时间 - 工单处理完成时间
     * @return
     */
    public String getReceptionTime() {
        if(this.getEndTime() != null && this.getProcessDoneTime() != null){
            long proOutTime = (this.getEndTime().getTime() - this.getProcessDoneTime().getTime()) / 1000;
            return DateFormateUtil.secondToTime(proOutTime);
        }
        return null;
    }

    public void setReceptionTime(String receptionTime) {
        this.receptionTime = receptionTime;
    }

    /**
     * 工单总耗时 = 工单结束时间 - 工单开始时间
     * @return
     */
    public String getTotalOutTime() {
        if(this.getEndTime() != null && this.getStartTime() != null){
            long proOutTime = (this.getEndTime().getTime() - this.getStartTime().getTime()) / 1000;
            return DateFormateUtil.secondToTime(proOutTime);
        }
        return null;
    }

    public void setTotalOutTime(String totalOutTime) {
        this.totalOutTime = totalOutTime;
    }

    public String getEndType() {
        //0：审批中；1：自动结束；2：强制结束；3：人工结束
        if(this.endType == '0' && this.endTime != null){
            return "人工结束";
        }else if(this.endType == '1'){
            return "自动结束";
        }else if(this.endType == '2'){
            return "强制结束";
        }
        return "审批中";
    }

    public void setEndType(char endType) {
        this.endType = endType;
    }

    /**
     * 工单是否超时：工单处理完成-工单预计完成时间（如果时间小于0，则正常；如果时间大于0，则已超时）
     * @return
     */
    public String getOutTime() {
        if(this.getProcessDoneTime() != null && this.getPlanTime() != null){
            long outTime = this.getProcessDoneTime().getTime() - this.getPlanTime().getTime();
            if(outTime <= 0){
                return ProcessStatusConstant.NORMAL;
            }
            return DateFormateUtil.secondToTime(outTime / 1000);
        }
        return null;
    }

    public void setOutTime(String outTime) {
        this.outTime = outTime;
    }
}
