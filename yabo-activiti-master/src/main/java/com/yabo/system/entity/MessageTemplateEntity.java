package com.yabo.system.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@Entity
@Table(name = "message_template")
@ApiModel(value = "消息模板", description = "消息模板表")
public class MessageTemplateEntity extends BaseEntity {

	@ApiModelProperty(value = "模板名称")
	private String name;

	@ApiModelProperty(value = "消息来源")
	private String messageSource;

	@ApiModelProperty(value = "关联流程key，多个用英文逗号分隔")
	@Column(columnDefinition = "text")
	private String modelKey;

	@ApiModelProperty(value = "关联流程名称，多个用英文逗号分隔")
	@Column(columnDefinition = "text")
	private String modelName;

	@ApiModelProperty(value = "模板内容，支持{{参数名}}占位符")
	@Column(columnDefinition = "text")
	private String content;

	@ApiModelProperty(value = "是否启用：0启用 1禁用")
	private String isEnable;

	@ApiModelProperty(value = "是否删除：0正常 1删除")
	private String isDel;

	@ApiModelProperty(hidden = true)
	private String createUser;

	@ApiModelProperty(hidden = true)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private LocalDateTime createTime;

	@ApiModelProperty(hidden = true)
	private String updateUser;

	@ApiModelProperty(hidden = true)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private LocalDateTime updateTime;

	/** 列表/搜索关键字：模板名称或消息来源（非表字段） */
	@javax.persistence.Transient
	@ApiModelProperty(value = "搜索关键字（模板名称/消息来源）")
	private String keyword;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMessageSource() {
		return messageSource;
	}

	public void setMessageSource(String messageSource) {
		this.messageSource = messageSource;
	}

	public String getModelKey() {
		return modelKey;
	}

	public void setModelKey(String modelKey) {
		this.modelKey = modelKey;
	}

	public String getModelName() {
		return modelName;
	}

	public void setModelName(String modelName) {
		this.modelName = modelName;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getIsEnable() {
		return isEnable;
	}

	public void setIsEnable(String isEnable) {
		this.isEnable = isEnable;
	}

	public String getIsDel() {
		return isDel;
	}

	public void setIsDel(String isDel) {
		this.isDel = isDel;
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

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}
}
