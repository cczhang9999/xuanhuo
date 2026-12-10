package com.yabo.system.entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@Entity
@Table(name="role")
@ApiModel("角色表")
public class RoleEntity extends BaseEntity {
	String roleCode;
	String roleName;
	String description;
	//默认标识:0-非默认，1-默认
	String isDefault;


	@Transient
	List<UserEntity> users = new ArrayList<UserEntity>();
	

	@Transient
	List<RoleGroupEntity> roleGroups = new ArrayList<RoleGroupEntity>();

	@ApiModelProperty(hidden = true)
	@ManyToMany(cascade = {CascadeType.REFRESH}, fetch = FetchType.EAGER)
	@JsonIgnoreProperties(value = {"roles"})
    @JoinTable(name = "role_permission",joinColumns = @JoinColumn(name = "role_id"),
    inverseJoinColumns = @JoinColumn(name = "permission_id"))
	Set<PermissionEntity> permissions = new HashSet<PermissionEntity>();

	@ApiModelProperty(hidden = true)
	@ManyToMany(cascade = {CascadeType.REFRESH}, fetch = FetchType.EAGER)
	@JsonIgnoreProperties(value = {"roles"})
    @JoinTable(name = "role_button",joinColumns = @JoinColumn(name = "role_id"),
    inverseJoinColumns = @JoinColumn(name = "button_id"))
	Set<ButtonEntity> buttons = new HashSet<ButtonEntity>();
	
	public String getRoleCode() {
		return roleCode;
	}
	public void setRoleCode(String roleCode) {
		this.roleCode = roleCode;
	}
	public String getRoleName() {
		return roleName;
	}
	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public List<UserEntity> getUsers() {
		return users;
	}
	public void setUsers(List<UserEntity> users) {
		this.users = users;
	}
	public Set<PermissionEntity> getPermissions() {
		return permissions;
	}
	public void setPermissions(Set<PermissionEntity> permissions) {
		this.permissions = permissions;
	}
	public Set<ButtonEntity> getButtons() {
		return buttons;
	}
	public void setButtons(Set<ButtonEntity> buttons) {
		this.buttons = buttons;
	}
	public List<RoleGroupEntity> getRoleGroups() {
		return roleGroups;
	}
	public void setRoleGroups(List<RoleGroupEntity> roleGroups) {
		this.roleGroups = roleGroups;
	}
	public String getIsDefault() {return isDefault;}
	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}
}
