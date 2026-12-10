package com.yabo.process.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;


@Entity
@Table(name = "operate_type")
@ApiModel(value = "系统操作分类配置", description = "系统操作分类配置表")
public class OperateTypeEntity extends BaseEntity {
    @ApiModelProperty(value = "项目id")
    private String projectId;
    @ApiModelProperty(value = "项目名")
    private String projectName;
    @ApiModelProperty(value = "操作页面")
    private String operatePage;
    @ApiModelProperty(value = "操作功能")
    private String operateAction;
    @ApiModelProperty(value = "功能编码")
    private String actionCode;

    public String getOperationDesc() {
        return operationDesc;
    }

    public void setOperationDesc(String operateDesc) {
        this.operationDesc = operateDesc;
    }

    @ApiModelProperty(value = "操作描述")
	private String operationDesc;
    @ApiModelProperty(value = "是否需要审批,0不需要1需要")
    private String isApproval;
    @ApiModelProperty(value = "组长审批,0不需要1需要")
    private String zzApproval;
    @ApiModelProperty(value = "主管审批,0不需要1需要")
    private String zgApproval;
    @ApiModelProperty(value = "总监审批,0不需要1需要")
    private String zjApproval;
    @ApiModelProperty(value = "是否启用0启用1禁用")
    private String isEnable;
    @ApiModelProperty(value = "是否删除0正常1删除")
    private String isDel;
    @ApiModelProperty(value = "项目编码")
    private String projectCode;
    @ApiModelProperty(value = "菜单编码")
    private String menuCode;
    @ApiModelProperty(value = "接口参数")
    private String interfaceParam;
    @ApiModelProperty(value = "创建人")
    private String creater;
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @ApiModelProperty(value = "修改人")
    private String updator;
    @ApiModelProperty(value = "修改时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    @ApiModelProperty(value = "描述")
    private String remark;
    @ApiModelProperty(value = "请求方式POST/GET")
    private String reqMothed;


    public OperateTypeEntity() {
        super();
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getOperatePage() {
        return operatePage;
    }

    public void setOperatePage(String operatePage) {
        this.operatePage = operatePage;
    }

    public String getOperateAction() {
        return operateAction;
    }

    public void setOperateAction(String operateAction) {
        this.operateAction = operateAction;
    }

    public String getIsApproval() {
        return isApproval;
    }

    public void setIsApproval(String isApproval) {
        this.isApproval = isApproval;
    }

    public String getZzApproval() {
        return zzApproval;
    }

    public void setZzApproval(String zzApproval) {
        this.zzApproval = zzApproval;
    }

    public String getZgApproval() {
        return zgApproval;
    }

    public void setZgApproval(String zgApproval) {
        this.zgApproval = zgApproval;
    }

    public String getZjApproval() {
        return zjApproval;
    }

    public void setZjApproval(String zjApproval) {
        this.zjApproval = zjApproval;
    }

    public String getIsEnable() {
        return isEnable;
    }

    public void setIsEnable(String isEnable) {
        this.isEnable = isEnable;
    }

    public String getIsDel() {
        return isDel;
    }

    public void setIsDel(String isDel) {
        this.isDel = isDel;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getMenuCode() {
        return menuCode;
    }

    public void setMenuCode(String menuCode) {
        this.menuCode = menuCode;
    }

    public String getInterfaceParam() {
        return interfaceParam;
    }

    public void setInterfaceParam(String interfaceParam) {
        this.interfaceParam = interfaceParam;
    }

    public String getCreater() {
        return creater;
    }

    public void setCreater(String creater) {
        this.creater = creater;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getUpdator() {
        return updator;
    }

    public void setUpdator(String updator) {
        this.updator = updator;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getReqMothed() {
        return reqMothed;
    }

    public void setReqMothed(String reqMothed) {
        this.reqMothed = reqMothed;
    }

    public String getActionCode() {
        return actionCode;
    }

    public void setActionCode(String actionCode) {
        this.actionCode = actionCode;
    }

    @Override
    public String toString() {
        return "OperateTypeEntity{" +
                "projectId='" + projectId + '\'' +
                ", projectName='" + projectName + '\'' +
                ", operatePage='" + operatePage + '\'' +
                ", operateAction='" + operateAction + '\'' +
                ", actionCode='" + actionCode + '\'' +
                ", operationDesc='" + operationDesc + '\'' +
                ", isApproval='" + isApproval + '\'' +
                ", zzApproval='" + zzApproval + '\'' +
                ", zgApproval='" + zgApproval + '\'' +
                ", zjApproval='" + zjApproval + '\'' +
                ", isEnable='" + isEnable + '\'' +
                ", isDel='" + isDel + '\'' +
                ", projectCode='" + projectCode + '\'' +
                ", menuCode='" + menuCode + '\'' +
                ", interfaceParam='" + interfaceParam + '\'' +
                ", creater='" + creater + '\'' +
                ", createTime=" + createTime +
                ", updator='" + updator + '\'' +
                ", updateTime=" + updateTime +
                ", remark='" + remark + '\'' +
                ", reqMothed='" + reqMothed + '\'' +
                '}';
    }
}
