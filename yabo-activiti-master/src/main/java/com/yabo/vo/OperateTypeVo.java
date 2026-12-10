package com.yabo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OperateTypeVo {

    @ApiModelProperty(value = "子系统名称")
    private String projectName;

    @ApiModelProperty(value = "操作点名称")
    private String operateAction;

    @ApiModelProperty(value = "接口地址")
    private String interfaceParam;

    @ApiModelProperty(value = "请求方式POST/GET")
    private String reqMothed;

    @ApiModelProperty(value = "所属菜单")
    private String operatePage;

    @ApiModelProperty(value = "项目编码")
    private String projectCode;

    @ApiModelProperty(value = "功能编码")
    private String actionCode;

    @ApiModelProperty(value = "菜单编码")
    private String menuCode;

    @ApiModelProperty(value = "是否需要审批,0不需要1需要")
    private String isApproval;

    @ApiModelProperty(value = "组长审批,0不需要1需要")
    private String zzApproval;

    @ApiModelProperty(value = "主管审批,0不需要1需要")
    private String zgApproval;

    @ApiModelProperty(value = "总监审批,0不需要1需要")
    private String zjApproval;

    @ApiModelProperty(value = "操作值模板")
    private String operationDesc;

    @ApiModelProperty(value = "是否启用0启用1禁用")
    private String isEnable;

    @ApiModelProperty(value = "描述")
    private String remark;

    public String getIsApproval() {
        return isApproval.equals("0") ? "否":"是";
    }

    public String getZzApproval() {
        return zzApproval.equals("0") ? "否":"是";
    }

    public String getZgApproval() {
        return zgApproval.equals("0") ? "否":"是";
    }

    public String getZjApproval() {
        return zjApproval.equals("0") ? "否":"是";
    }

    public String getIsEnable() {
        return isEnable.equals("0") ? "是":"否";
    }
}
