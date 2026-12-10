package com.yabo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * @author leiz
 * @Description: TODO
 * @date 2022/7/14 16:31
 */
@Data
@Accessors
@ApiModel(value = "发布历史对象信息", description = "")
public class JenkinsJobHistoryVO {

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
    @ApiModelProperty(value = "发布时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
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
    @ApiModelProperty(value = "流程实例Id")
    private String procInstId;
    @ApiModelProperty(value = "分组集合")
    private List<JenkinsJobGroupVO> groupVO;
    @ApiModelProperty(value = "当前登录人审批权限")
    private Boolean currentUndertakeStatus;

    @ApiModelProperty(value = "是否发布中（前端可据此展示「取消发布」）")
    private Boolean publishing;

    @ApiModelProperty(value = "是否可取消发布（发布中且当前用户有审批权限）")
    private Boolean canCancelPublish;

}