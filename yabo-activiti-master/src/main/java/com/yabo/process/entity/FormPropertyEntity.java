package com.yabo.process.entity;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yabo.base.entity.BaseEntity;

@Entity
@Table(name="form_property")
public class FormPropertyEntity extends BaseEntity {
	private String parentId;
	private String name;
	private String field;
	private String type;
	private boolean required;
	private String placeholder;
	private String value;
	private int source;//数据来源（模型-0，自定义表单-1）
	private String enums;
	
	@OneToMany(cascade = CascadeType.ALL)
	@JoinColumn(name = "parentId")
	private List<FormPropertyEntity> children = new ArrayList<FormPropertyEntity>();
	
	@ManyToOne(cascade = CascadeType.REFRESH, fetch = FetchType.LAZY)
	@JoinColumn(name = "form_id")
	private FormEntity form = new FormEntity();
	
	@JsonIgnoreProperties(value = {"formProperty"})
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "formProperty", orphanRemoval = true)
	private List<EnumValueEntity> enumValues = new ArrayList<EnumValueEntity>();
	
	public FormPropertyEntity() {
		super();
	}
	
	public FormPropertyEntity(String name, String field, String type, boolean required, int source, FormEntity form) {
		super();
		this.name = name;
		this.field = field;
		this.type = type;
		this.required = required;
		this.source = source;
		this.form = form;
	}
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getField() {
		return field;
	}
	public void setField(String field) {
		this.field = field;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public boolean isRequired() {
		return required;
	}
	public void setRequired(boolean required) {
		this.required = required;
	}
	public String getPlaceholder() {
		return placeholder;
	}
	public void setPlaceholder(String placeholder) {
		this.placeholder = placeholder;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public String getEnums() {
		return enums;
	}
	public void setEnums(String enums) {
		this.enums = enums;
	}
	public List<FormPropertyEntity> getChildren() {
		return children;
	}
	public void setChildren(List<FormPropertyEntity> children) {
		this.children = children;
	}
	public FormEntity getForm() {
		return form;
	}
	public void setForm(FormEntity form) {
		this.form = form;
	}
	public String getParentId() {
		return parentId;
	}
	public void setParentId(String parentId) {
		this.parentId = parentId;
	}
	public int getSource() {
		return source;
	}
	public void setSource(int source) {
		this.source = source;
	}

	public List<EnumValueEntity> getEnumValues() {
		return enumValues;
	}

	public void setEnumValues(List<EnumValueEntity> enumValues) {
		this.enumValues = enumValues;
	}
}
