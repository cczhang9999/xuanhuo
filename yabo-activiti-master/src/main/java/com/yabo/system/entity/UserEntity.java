package com.yabo.system.entity;

import java.util.ArrayList;
import java.util.List;

import com.yabo.process.entity.GroupEntity;

public class UserEntity {
	String id;
	String name;
	String tel;
	String email;
	int departmentId;
	String departmentName;
	String department;
	String no;
	int status;
	String staff_uid;//工号
	String mango_account_id;//芒果号id（暂时记录的是teams id)
	String mango_account; //芒果号（暂时记录的是teams账号)
	String teams_username; //teams账号
	String teams_id; //teams id

	List<RoleEntity> roles = new ArrayList<RoleEntity>();
	
	List<GroupEntity> groups = new ArrayList<GroupEntity>();


	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getTel() {
		return tel;
	}
	public void setTel(String tel) {
		this.tel = tel;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public int getDepartmentId() {
		return departmentId;
	}
	public void setDepartmentId(int departmentId) {
		this.departmentId = departmentId;
	}
	public String getDepartmentName() {
		return departmentName;
	}
	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}
	public String getNo() {
		return no;
	}
	public void setNo(String no) {
		this.no = no;
	}
	public int getStatus() {
		return status;
	}
	public void setStatus(int status) {
		this.status = status;
	}
	public List<RoleEntity> getRoles() {
		return roles;
	}
	public void setRoles(List<RoleEntity> roles) {
		this.roles = roles;
	}
	public List<GroupEntity> getGroups() {
		return groups;
	}
	public void setGroups(List<GroupEntity> groups) {
		this.groups = groups;
	}
	public String getStaff_uid() {
		return staff_uid;
	}
	public void setStaff_uid(String staff_uid) {
		this.staff_uid = staff_uid;
	}
	public String getMango_account_id() {
		return mango_account_id;
	}
	public void setMango_account_id(String mango_account_id) {
		this.mango_account_id = mango_account_id;
	}
	public String getMango_account() {
		return mango_account;
	}
	public void setMango_account(String mango_account) {
		this.mango_account = mango_account;
	}
	public String getTeams_username() {
		return teams_username;
	}
	public void setTeams_username(String teams_username) {
		this.teams_username = teams_username;
	}
	public String getTeams_id() {
		return teams_id;
	}
	public void setTeams_id(String teams_id) {
		this.teams_id = teams_id;
	}
}
