package com.yabo.vo;

import java.time.LocalDateTime;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;


@ApiModel(value = "排班人员信息")
@Data
@ToString(callSuper = true)
public class AutobotUserVo {
	 @ApiModelProperty(value = "岗位")
	private String job;
	 @ApiModelProperty(value = "用过户名")
	private String usr;
	 @ApiModelProperty(value = "值班开始时间")
	private LocalDateTime et;
	 @ApiModelProperty(value = "值班结束时间")
	private LocalDateTime st;

}
