package com.yabo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "运维需求工单统计")
public class WorkOrderStatisticsResVo {

    @ApiModelProperty(name="start", value = "发起")
    private int start;
    @ApiModelProperty(name="autoDone", value = "自动完成")
    private int autoDone;
    @ApiModelProperty(name="manualDone", value = "手动完成")
    private int manualDone;
    @ApiModelProperty(name="accept", value = "待验收")
    private int accept;
    @ApiModelProperty(name="thirdDayProcess", value = "3天内申请且正在处理中")
    private int thirdDayProcess;
    @ApiModelProperty(name="thirdOutDayProcess", value = "3天前申请且正在处理中")
    private int thirdOutDayProcess;

    public WorkOrderStatisticsResVo(int start, int autoDone, int manualDone, int accept, int thirdDayProcess, int thirdOutDayProcess) {
        this.start = start;
        this.autoDone = autoDone;
        this.manualDone = manualDone;
        this.accept = accept;
        this.thirdDayProcess = thirdDayProcess;
        this.thirdOutDayProcess = thirdOutDayProcess;
    }
}
