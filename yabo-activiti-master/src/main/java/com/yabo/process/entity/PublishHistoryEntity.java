package com.yabo.process.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.ObjectUtils;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.text.DecimalFormat;
import java.time.LocalDateTime;

@Entity
@Table(name="publish_history_result")
@ApiModel("统计发布历史")
public class PublishHistoryEntity extends BaseEntity {

	@ApiModelProperty(name="total", value = "发布总数")
	private Long total;

	@ApiModelProperty(name="prdTotal", value = "生产环境总数")
	private Long prdTotal;

	@ApiModelProperty(name="uatTotal", value = "预发环境总数")
	private Long uatTotal;

	@ApiModelProperty(name="deployTotal", value = "发布操作数")
	private Long deployTotal;

	@ApiModelProperty(name="rollbackTotal", value = "回滚操作数")
	private Long rollbackTotal;

	@ApiModelProperty(name="projectName", value = "项目名称")
	private String projectName;

	@ApiModelProperty(name="startTime", value = "发布时间")
	private LocalDateTime startTime;

	@ApiModelProperty(name="dimension", value = "统计维度D：天 和 M：月")
	private char dimension;

	@ApiModelProperty(name="proPercent", value = "生产占比")
	public String getProPercent(){
		return this.countPercent(this.prdTotal, this.total);
	}

	@ApiModelProperty(name="proPercent", value = "预发占比")
	public String getUatPercent(){
		return this.countPercent(this.uatTotal, this.total);
	}

	@ApiModelProperty(name="proPercent", value = "发布占比")
	public String getDeployPercent(){
		return this.countPercent(this.deployTotal, this.total);
	}

	@ApiModelProperty(name="proPercent", value = "回滚占比")
	public String getRollbackPercent(){
		return this.countPercent(this.rollbackTotal, this.total);
	}

	private String countPercent(Long y, Long z) {
		if(!ObjectUtils.allNotNull(y,z)){
			return null;
		}
		String baifenbi = "";// 接受百分比的值
		double baiy = y * 1.0;
		double baiz = z * 1.0;
		double fen = baiy / baiz;
		DecimalFormat df1 = new DecimalFormat("##.00%");
		baifenbi = df1.format(fen);
		return baifenbi;
	}

	public Long getTotal() {
		return total;
	}

	public void setTotal(Long total) {
		this.total = total;
	}

	public Long getPrdTotal() {
		return prdTotal;
	}

	public void setPrdTotal(Long prdTotal) {
		this.prdTotal = prdTotal;
	}

	public Long getUatTotal() {
		return uatTotal;
	}

	public void setUatTotal(Long uatTotal) {
		this.uatTotal = uatTotal;
	}

	public Long getDeployTotal() {
		return deployTotal;
	}

	public void setDeployTotal(Long deployTotal) {
		this.deployTotal = deployTotal;
	}

	public Long getRollbackTotal() {
		return rollbackTotal;
	}

	public void setRollbackTotal(Long rollbackTotal) {
		this.rollbackTotal = rollbackTotal;
	}

	public String getProjectName() {
		return projectName;
	}

	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}

	public char getDimension() {
		return dimension;
	}

	public void setDimension(char dimension) {
		this.dimension = dimension;
	}

}
