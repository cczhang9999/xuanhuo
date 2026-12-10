package com.yabo.system.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@Entity
@Table(name = "base_info")
@ApiModel("属性配置表")
public class BaseInfoEntity extends BaseEntity {
	/*父id*/
	private String parentId;
	/*名称*/
	private String baseName;
	/*编码*/
	private String code;
	/*值*/
	private String value;
	/*描述*/
	private String remark;
	/*排序值*/
	private int seq;
	/*创建人*/
	private String createUser;
	/*创建时间*/
	private LocalDateTime createTime;
	/*修改人*/
	private String updateUser;
	/*修改时间*/
	private LocalDateTime updateTime;
	
	@ApiModelProperty(hidden = true)
	@Transient
	List<BaseInfoEntity> children = new ArrayList<BaseInfoEntity>();

	public String getParentId() {
		return parentId;
	}

	public void setParentId(String parentId) {
		this.parentId = parentId;
	}

	public String getBaseName() {
		return baseName;
	}

	public void setBaseName(String baseName) {
		this.baseName = baseName;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}
	
	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public int getSeq() {
		return seq;
	}

	public void setSeq(int seq) {
		this.seq = seq;
	}

	public String getCreateUser() {
		return createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public LocalDateTime getCreateTime() {
		return createTime;
	}

	public void setCreateTime(LocalDateTime createTime) {
		this.createTime = createTime;
	}

	public String getUpdateUser() {
		return updateUser;
	}

	public void setUpdateUser(String updateUser) {
		this.updateUser = updateUser;
	}

	public LocalDateTime getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(LocalDateTime updateTime) {
		this.updateTime = updateTime;
	}

	public List<BaseInfoEntity> getChildren() {
		return children;
	}

	public void setChildren(List<BaseInfoEntity> children) {
		this.children = children;
	}
	
}
