package com.yabo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/7/20 16:20
 */
@Data
@Accessors
@ApiModel(value = "应用分组对象", description = "")
public class JenkinsJobGroupVO {
	@ApiModelProperty(value = "分组名称")
	private String groupName;
	@ApiModelProperty(value = "jobId")
	private Integer jobId;
	private Integer groupId;
}
