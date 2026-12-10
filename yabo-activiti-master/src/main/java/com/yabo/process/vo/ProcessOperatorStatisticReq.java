package com.yabo.process.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value = "流程节点操作人统计请求参数对象")
@Data
public class ProcessOperatorStatisticReq {

    @ApiModelProperty(name="startTime", value = "时间开始，格式：yyyy-MM-dd HH:mm:ss")
    private String startTime;
    @ApiModelProperty(name="endTime", value = "时间结束，格式：yyyy-MM-dd HH:mm:ss")
    private String endTime;
    @ApiModelProperty(name="modelKey", value = "流程key")
    private String modelKey;

	@ApiModelProperty(name="userId", value = "审批用户id")
    private String userId;

}
