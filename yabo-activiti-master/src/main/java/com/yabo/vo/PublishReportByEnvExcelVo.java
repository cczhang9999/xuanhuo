package com.yabo.vo;

import com.yabo.constant.ProcessStatusConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.ObjectUtils;

import java.text.DecimalFormat;

@ApiModel(value = "发布系统按环境统计")
public class PublishReportByEnvExcelVo {

    @ApiModelProperty(name="type", value = "环境类型")
    private String type;

    @ApiModelProperty(name="total", value = "发布数")
    private long total;

    @ApiModelProperty(name="envPercent", value = "环境占比")
    private String envPercent;

    @ApiModelProperty(name="deployTotal", value = "发布操作数")
    private long deployTotal;

    @ApiModelProperty(name="deployPercent", value = "发布占比")
    private String deployPercent;

    @ApiModelProperty(name="deployTotal", value = "回滚操作数")
    private long rollbackTotal;

    @ApiModelProperty(name="prdPercent", value = "回滚占比")
    private String rollbackPercent;

    public String getType() {
        if(this.type.equals(ProcessStatusConstant.UAT)){
            return "预发环境";
        }
        return "生产环境";
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getTotal() {
        return this.deployTotal + this.rollbackTotal;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public String getEnvPercent() {
        return this.envPercent;
    }

    public void setEnvPercent(long total) {
        this.envPercent = this.countPercent(this.getTotal(), this.getTotal() + total);
    }

    public long getDeployTotal() {
        return deployTotal;
    }

    public void setDeployTotal(long deployTotal) {
        this.deployTotal = deployTotal;
    }

    public String getDeployPercent() {
        return this.countPercent(this.deployTotal, this.getTotal());
    }

    public void setDeployPercent(String deployPercent) {
        this.deployPercent = deployPercent;
    }

    public long getRollbackTotal() {
        return rollbackTotal;
    }

    public void setRollbackTotal(long rollbackTotal) {
        this.rollbackTotal = rollbackTotal;
    }

    public String getRollbackPercent() {
        return this.countPercent(this.rollbackTotal, this.getTotal());
    }

    public void setRollbackPercent(String rollbackPercent) {
        this.rollbackPercent = rollbackPercent;
    }

    private String countPercent(long y, long z) {
        if(y == 0 || z == 0){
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
}
