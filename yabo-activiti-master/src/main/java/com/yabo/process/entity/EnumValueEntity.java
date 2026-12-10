package com.yabo.process.entity;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.yabo.base.entity.BaseEntity;

@Entity
@Table(name = "enum_value")
public class EnumValueEntity extends BaseEntity {
	private String code;
	private String name;
	
	@ManyToOne(cascade = CascadeType.REFRESH, fetch = FetchType.LAZY)
	@JoinColumn(name = "form_property_id")
	private FormPropertyEntity formProperty = new FormPropertyEntity();
	
	public EnumValueEntity() {
		super();
	}
	public EnumValueEntity(String code, String name, FormPropertyEntity formProperty) {
		super();
		this.code = code;
		this.name = name;
		this.formProperty = formProperty;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
}
