package com.yabo.vo;

import java.text.DecimalFormat;

import org.apache.commons.lang3.ObjectUtils;

import com.yabo.process.entity.PublishHistoryEntity;

@SuppressWarnings("unused")
public class ReprotStattisticsCategoryExcelVo {

	private String applicationType;

	private Long deployTotal;

	

	private Long rollbackTotal;

	private String rollbackPercent;
	
	

	public String getDeployPercent() {
		return this.countPercent(this.deployTotal, this.deployTotal);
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

	public String getApplicationType() {
		return applicationType;
	}

	public void setApplicationType(String applicationType) {
		this.applicationType = applicationType;
	}



	public void setRollbackPercent(String rollbackPercent) {
		this.rollbackPercent = rollbackPercent;
	}
}
