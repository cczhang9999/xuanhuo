package com.yabo.vo;

import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.ObjectUtils;

import java.text.DecimalFormat;

public class ReportStattisticsByProjectExcelVo {

	@ApiModelProperty(name = "projectName", value = "项目名称")
	private String projectName;
	@ApiModelProperty(name = "deployTotal", value = "发布操作数")
	private Long deployTotal;

	@ApiModelProperty(name = "uatTotal", value = "预发环境总数")
	private Long uatTotal;

	@ApiModelProperty(name = "uatPercent", value = "预发占比")
	private String uatPercent;

	@ApiModelProperty(name = "prdTotal", value = "生产环境总数")
	private Long prdTotal;

	@ApiModelProperty(name = "prdPercent", value = "生产占比")
	private String prdPercent;
	@ApiModelProperty(name = "rollbackPercent", value = "后端总数")
	private Long backTotal;
	@ApiModelProperty(name = "rollbackPercent", value = "后端占比")
	private String backPercent;

	@ApiModelProperty(name = "frontTotal", value = "前端总数")
	private Long frontTotal;
	@ApiModelProperty(name = "rollbackPercent", value = "前端占比")
	private String frontPercent;

	@ApiModelProperty(name = "rollbackTotal", value = "回滚操作数")
	private Long rollbackTotal;

	@ApiModelProperty(name = "rollbackPercent", value = "回滚占比")
	private String rollbackPercent;

	@ApiModelProperty(name = "processType", value = "流程类型")
	private String processType;

	@ApiModelProperty(name = "processTypeCode", value = "流程类型编码")
	private String processTypeCode;

	public String getFrontPercent() {
		return this.countPercent(this.frontTotal, this.deployTotal);
	}

	public String getBackPercent() {
		return this.countPercent(this.backTotal, this.deployTotal);
	}

	public String getUatPercent() {
		return this.countPercent(this.uatTotal, this.deployTotal);
	}

	public String getPrdPercent() {
		return this.countPercent(this.prdTotal, this.deployTotal);
	}

	public String getRollbackPercent() {
		return this.countPercent(this.rollbackTotal, this.deployTotal);
	}

	private String countPercent(Long y, Long z) {
		if (!ObjectUtils.allNotNull(y, z)) {
			return "0";
		}
		if (z==0) {
			return "0.00%";
		}
		if (y==0) {
			return "0.00%";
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

	public Long getFrontTotal() {
		return frontTotal == null ? 0 : frontTotal;
	}

	public void setFrontTotal(Long frontTotal) {
		this.frontTotal = frontTotal;
	}

	public Long getBackTotal() {
		return backTotal == null ? 0 : backTotal;
	}

	public void setBackTotal(Long backTotal) {
		this.backTotal = backTotal;
	}

	public String getProcessType() {
		return processType;
	}

	public void setProcessType(String processType) {
		this.processType = processType;
	}

	public String getProcessTypeCode() {
		return processTypeCode;
	}

	public void setProcessTypeCode(String processTypeCode) {
		this.processTypeCode = processTypeCode;
	}
}
