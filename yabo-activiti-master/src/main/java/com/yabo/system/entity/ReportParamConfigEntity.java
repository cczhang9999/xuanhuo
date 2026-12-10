package com.yabo.system.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "report_param_config")
@ApiModel("报表指标配置")
public class ReportParamConfigEntity extends BaseEntity {
	private String id; //id
	@Column(name = "system_platform")
	private String system; //系统
	private String module;//模块
	private String param; //指标;
	private String description; //定义
	private String updateBy; // 更新人
	private String updateTime; //
	private String createBy;//
	private String createTime; //
	private int isDel;
	private String uuid;

	public String getId(){return id;}
	public void setId(String id){this.id = id;}

	public String getSystem(){return system;}
	public void setSystem(String system){this.system = system;}

	public String getModule(){return module;}
	public void setModule(String module){this.module = module;}

	public String getParam(){return param;}
	public void setParam(String param){this.param = param;}

	public String getDescription(){return description;}
	public void setDescription(String description){this.description = description;}

	public String getUpdateBy(){return updateBy;}
	public void setUpdateBy(String updateBy){this.updateBy = updateBy;}

	public String getUpdateTime(){return updateTime;}
	public void setUpdateTime(String updateTime){this.updateTime = updateTime;}

	public String getCreateBy(){return createBy;}
	public void setCreateBy(String createBy){this.createBy = createBy;}

	public String getCreateTime(){return createTime;}
	public void setCreateTime(String createTime){this.createTime = createTime;}

	public int getIsDel(){return isDel;}
	public void setIsDel(int isDel){this.isDel = isDel;}

	public String getUuid(){return uuid;}
	public void setUuid(String uuid){this.uuid = uuid;}

}
