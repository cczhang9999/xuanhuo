package com.yabo.vo;

import com.yabo.process.entity.PublishHistoryEntity;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.ObjectUtils;

import java.text.DecimalFormat;

public class PublishReportByProjectExcelVo {

    @ApiModelProperty(name="projectName", value = "项目名称")
    private String projectName;

    @ApiModelProperty(name="total", value = "发布总数")
    private Long total;

    @ApiModelProperty(name="uatTotal", value = "预发环境总数")
    private Long uatTotal;

    @ApiModelProperty(name="uatPercent", value = "预发占比")
    private String uatPercent;

    @ApiModelProperty(name="prdTotal", value = "生产环境总数")
    private Long prdTotal;

    @ApiModelProperty(name="prdPercent", value = "生产占比")
    private String prdPercent;

    @ApiModelProperty(name="deployTotal", value = "发布操作数")
    private Long deployTotal;

    @ApiModelProperty(name="deployPercent", value = "发布占比")
    private String deployPercent;

    @ApiModelProperty(name="rollbackTotal", value = "回滚操作数")
    private Long rollbackTotal;

    @ApiModelProperty(name="rollbackPercent", value = "回滚占比")
    private String rollbackPercent;

    public PublishReportByProjectExcelVo(PublishHistoryEntity entity){
        this.projectName = entity.getProjectName();
        this.total = entity.getTotal();
        this.uatTotal = entity.getUatTotal();
        this.prdTotal = entity.getPrdTotal();
        this.deployTotal = entity.getDeployTotal();
        this.rollbackTotal = entity.getRollbackTotal();
    }

    public String getUatPercent(){
        return this.countPercent(this.uatTotal, this.total);
    }

    public String getPrdPercent(){
        return this.countPercent(this.prdTotal, this.total);
    }

    public String getDeployPercent(){
        return this.countPercent(this.deployTotal, this.total);
    }

    public String getRollbackPercent(){
        return this.countPercent(this.rollbackTotal, this.total);
    }

    private String countPercent(Long y, Long z) {
        if(!ObjectUtils.allNotNull(y,z)){
            return "0";
        }
        String baifenbi = "0";// 接受百分比的值
        double baiy = y * 1.0;
        double baiz = z * 1.0;
        double fen = baiy / baiz;
        DecimalFormat df1 = new DecimalFormat("##.00%");
        baifenbi = df1.format(fen);
        return baifenbi;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public Long getTotal() {
        return total == null ? 0 : total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public Long getUatTotal() {
        return uatTotal == null ? 0 : uatTotal;
    }

    public void setUatTotal(Long uatTotal) {
        this.uatTotal = uatTotal;
    }

    public Long getPrdTotal() {
        return prdTotal == null ? 0 : prdTotal;
    }

    public void setPrdTotal(Long prdTotal) {
        this.prdTotal = prdTotal;
    }

    public Long getDeployTotal() {
        return deployTotal == null ? 0 : deployTotal;
    }

    public void setDeployTotal(Long deployTotal) {
        this.deployTotal = deployTotal;
    }

    public Long getRollbackTotal() {
        return rollbackTotal == null ? 0 : rollbackTotal;
    }

    public void setRollbackTotal(Long rollbackTotal) {
        this.rollbackTotal = rollbackTotal;
    }
}
