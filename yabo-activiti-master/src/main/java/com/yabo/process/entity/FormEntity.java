package com.yabo.process.entity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@Entity
@Table(name="form")
@ApiModel("流程表单表")
public class FormEntity extends BaseEntity {
	private String modelKey;
	private String nodeId;
	private String configuration;
	private Date createTime;
	private String createUser;
	private Date updateTime;
	private String updateUser;
	
	@JsonIgnoreProperties(value = {"form"})
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "form", orphanRemoval = true)
	private List<FormPropertyEntity> properties = new ArrayList<FormPropertyEntity>();
	
	public FormEntity() {
		super();
	}
	
	public FormEntity(String modelKey, String nodeId) {
		super();
		this.modelKey = modelKey;
		this.nodeId = nodeId;
	}
	
	public String getModelKey() {
		return modelKey;
	}
	public void setModelKey(String modelKey) {
		this.modelKey = modelKey;
	}
	public String getNodeId() {
		return nodeId;
	}
	public void setNodeId(String nodeId) {
		this.nodeId = nodeId;
	}
	public String getConfiguration() {
		return configuration;
	}
	public void setConfiguration(String configuration) {
		this.configuration = configuration;
	}
	public Date getCreateTime() {
		return createTime;
	}
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}
	public String getCreateUser() {
		return createUser;
	}
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}
	public Date getUpdateTime() {
		return updateTime;
	}
	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}
	public String getUpdateUser() {
		return updateUser;
	}
	public void setUpdateUser(String updateUser) {
		this.updateUser = updateUser;
	}
	public List<FormPropertyEntity> getProperties() {
		return properties;
	}
	public void setProperties(List<FormPropertyEntity> properties) {
		this.properties = properties;
	}
}
