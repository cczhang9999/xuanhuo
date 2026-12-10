package com.yabo.process.vo;

import com.yabo.process.entity.ProcessApplyEntity;
import lombok.Data;

@Data
public class ReleaseTimesVo {
    private String processInstanceId;
    private String processInstanceKey;
    private String processTitle;
    private String startActId;
    private String endActId;
    private String startTime;
    private String endTime;
    private String title;
    private String endType;
    private String processStatus;
    private String environment;

}
