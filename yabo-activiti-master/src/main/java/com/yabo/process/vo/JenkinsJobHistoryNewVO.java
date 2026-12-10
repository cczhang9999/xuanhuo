package com.yabo.process.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/9/14 10:45
 */
@Data
@Accessors
@ApiModel(value = "发布历史对象信息", description = "")
public class JenkinsJobHistoryNewVO {
	private Integer id;
	@ApiModelProperty(value = "项目")
	private String projectName;
	@ApiModelProperty(value = "项目id")
	private Integer projectId;
	@ApiModelProperty(value = "环境")
	private String environment;
	@ApiModelProperty(value = "应用名称")
	private String jobName;
	@ApiModelProperty(value = "应用id")
	private Integer jobId;
	@ApiModelProperty(value = "操作人")
	private String operator;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "发布时间")
	private Date startTime;
	@ApiModelProperty(value = "发布参数")
	private String buildParam;
	@ApiModelProperty(value = "描述说明")
	private String remark;
	@ApiModelProperty(value = "发布版本")
	private Integer buildNumber;
	@ApiModelProperty(value = "耗时（秒）")
	private Integer useTime;
	@ApiModelProperty(value = "发布状态")
	private String publishStatus;
	@ApiModelProperty(value = "所属分组")
	private String groupName;

	@ApiModelProperty(value = "流程ID")
	private String processInstanceId;
	@ApiModelProperty(value = "发布批次", example = "1")
	private Integer batch;
	@ApiModelProperty(value = "来源;1-流程系统;2-发布系统")
	private String source;
	@ApiModelProperty(value = "分类:前端组,后端组")
	private String category;

}
