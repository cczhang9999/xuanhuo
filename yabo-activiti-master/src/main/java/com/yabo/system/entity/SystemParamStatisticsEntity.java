package com.yabo.system.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;

import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "system_param_statistics")
@ApiModel("各系统指标统计")
public class SystemParamStatisticsEntity extends BaseEntity {
	private String id; //id
	private String uuid;//配置id
	private String statisticsTime;//统计时间
	private String createTime; //创建时间
	private int number; //数量
	private String metricType;


	public String getId(){return id;}
	public void setId(String id){this.id = id;}


	public String getUuid(){return uuid;}
	public void setUuid(String uuid){this.uuid = uuid;}

	public String getStatisticsTimet(){return statisticsTime;}
	public void setStatisticsTime(String statisticsTime){this.statisticsTime = statisticsTime;}


	public String getCreateTime(){return createTime;}
	public void setCreateTime(String createTime){this.createTime = createTime;}

	public int getNumber(){return number;}
	public void setNumber(int number){this.number = number;}

	public String getMetricType(){return metricType;}
	public void setMetricType(String metricType){this.metricType = metricType;}
}
