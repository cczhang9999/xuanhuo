package com.yabo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.process.entity.ProcessApplyEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("审批消息对象")
public class ApprovalMessageVO implements Serializable {
    private String id;

    private String executionId;

    private ProcessApplyEntity applyEntity;
    /**
     * 流程任务id
     */
    @ApiModelProperty(name = "任务id", value = "当前待办任务id")
    private String taskId;
    /**
     * 流程任务节点名称
     */
    @ApiModelProperty(name = "流程审批节点名称", value = "流程审批节点名称")
    private String taskName;
    /**
     * 流程实例id
     */
    @ApiModelProperty(name = "流程实例id", value = "流程实例id")
    private String procInstId;
    /**
     * 流程定义id
     */
    @ApiModelProperty(name = "流程定义id", value = "流程定义id")
    private String procDefId;
    /**
     * 流程名称
     */
    @ApiModelProperty(name = "流程名称", value = "流程名称")
    private String procDefName;
    /**
     * 是否忽略，已读未读状态
     */
    @ApiModelProperty(name = "消息状态", value = "0-未读，1-已读")
    private String ignored;
    /**
     * 审批消息类型
     */
    @ApiModelProperty(name = "审批消息类型", value = "0-待办，1-经办，2-发起")
    private String approvalType;
    /**
     * 审批结果
     */
    @ApiModelProperty(name = "流程审批结果", value = "审批结果,0-通过，1-不通过，2-自动结束，3-人工结束，4-强制结束")
    private String approvalResult;

    @ApiModelProperty(name = "流程审批消息处理人用户名", value = "流程审批消息处理人用户名")
    private String createUser;
    @ApiModelProperty(name = "流程审批消息处理时间", value = "流程审批消息处理时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    /*创建时间*/
    private LocalDateTime createTime;
}
