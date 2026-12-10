package com.yabo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

@Data
@ApiModel
public class OaRollbackVo {

	@ApiModelProperty(value = "环境")
	private String env;

	@ApiModelProperty(value = "应用名称")
	private String jobName;

	@ApiModelProperty(value = "项目名称")
	private String projectName;

	@ApiModelProperty(value = "发布参数")
	private Map<String, Object> paramMap;

	@ApiModelProperty(value = "流程ID")
	private String processInstanceId;

	@ApiModelProperty(value = "应用ID")
	private String jobId;

	@ApiModelProperty(value = "应用类型-前端-后端")
	private String appType;

	@ApiModelProperty(value = "发布批次")
	private String batch;

	@ApiModelProperty(value = "流程标题")
	private String title;

	@ApiModelProperty(value = "用户ID")
	private String userId;

	@ApiModelProperty(value = "用户名")
	private String userName;
}
