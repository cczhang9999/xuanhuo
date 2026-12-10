package com.yabo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel(value = "运维需求工单统计")
public class WorkOrderStatisticsBean {

    @ApiModelProperty(name="procInstId", value = "流程编号")
    private String procInstId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @ApiModelProperty(name="startTime", value = "发起时间")
    private Date startTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @ApiModelProperty(name="endTime", value = "结束时间")
    private Date endTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @ApiModelProperty(name="acceptTime", value = "到达验收时间")
    private Date acceptTime;

    @ApiModelProperty(name="endType", value = "类型")
    private char endType;

    @ApiModelProperty(name="currentTaskName", value = "当前节点名称")
    private String currentTaskName;

}
