package com.yabo.system.entity;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ManyToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@Entity
@Table(name="permission")
@ApiModel("权限表")
public class PermissionEntity extends BaseEntity {
	String parentId;
	String name;
	String url;
	int seq;
	String icon;
	
	@ApiModelProperty(hidden = true)
	@ManyToMany(cascade = CascadeType.REFRESH, mappedBy = "permissions", fetch = FetchType.LAZY)
	@JsonIgnore
	List<RoleEntity> roles = new ArrayList<RoleEntity>();
	
	@ApiModelProperty(hidden = true)
	@Transient
	List<PermissionEntity> children = new ArrayList<PermissionEntity>();
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public String getParentId() {
		return parentId;
	}
	public void setParentId(String parentId) {
		this.parentId = parentId;
	}
	public int getSeq() {
		return seq;
	}
	public void setSeq(int seq) {
		this.seq = seq;
	}
	public List<RoleEntity> getRoles() {
		return roles;
	}
	public void setRoles(List<RoleEntity> roles) {
		this.roles = roles;
	}
	public List<PermissionEntity> getChildren() {
		return children;
	}
	public void setChildren(List<PermissionEntity> children) {
		this.children = children;
	}
	public String getIcon() {
		return icon;
	}
	public void setIcon(String icon) {
		this.icon = icon;
	}
	
}
