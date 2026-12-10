package com.yabo.system.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "system_param_month_summary")
@ApiModel("系统指标月汇总")
public class SystemParamMonthSummaryEntity extends BaseEntity {
	private String id; //id
	private String year; //年份
	private String month;//月份
	private int number;
	private String updateTime;
	@Column(name = "system_platform")
	private String system; //系统
	private String module;//模块
	private String param; //指标;
	private String description; //定义
	private String correctBy; //修正人
	private String uuid;




	public String getId(){return id;}
	public void setId(String id){this.id = id;}

	public String getYear(){return year;}
	public void setYear(String year){this.year = year;}

	public String getMonth(){return month;}
	public void setMonth(String month){this.month = month;}

	public int getNumber(){return number;}
	public void setNumber(int number){this.number = number;}

	public String getSystem(){return system;}
	public void setSystem(String system){this.system = system;}

	public String getModule(){return module;}
	public void setModule(String module){this.module = module;}

	public String getParam(){return param;}
	public void setParam(String param){this.param = param;}

	public String getDescription(){return description;}
	public void setDescription(String description){this.description = description;}

	public String getUpdateTime(){return updateTime;}
	public void setUpdateTime(String updateTime){this.updateTime = updateTime;}

	public String getCorrectBy(){return correctBy;}
	public void setCorrectBy(String correctBy){this.correctBy = correctBy;}
	public String getUuid(){return uuid;}
	public void setUuid(String uuid){this.uuid = uuid;}



}
