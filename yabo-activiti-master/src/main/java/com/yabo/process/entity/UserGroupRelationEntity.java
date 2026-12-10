package com.yabo.process.entity;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;

@Entity
@Table(name="user_group_relation")
@ApiModel("用户与组关联表")
public class UserGroupRelationEntity extends BaseEntity {
	private String userId;
	private String groupId;
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getGroupId() {
		return groupId;
	}
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	@Override
	public String toString() {
		return "userGroup{id=" + userId + ", name='" + groupId + "'}";
	}
}
