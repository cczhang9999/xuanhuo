package com.yabo.process.pagemodel;

import java.util.HashMap;
import java.util.Map;

public class FormPropertyModel {
	private String id;
	private String name;
	private String type;
	private String value;
	private boolean readable;
	private boolean writable;
	private boolean required;
	private Map<String, String> enumValues = new HashMap<String, String>();
	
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
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public boolean isReadable() {
		return readable;
	}
	public void setReadable(boolean readable) {
		this.readable = readable;
	}
	public boolean isWritable() {
		return writable;
	}
	public void setWritable(boolean writable) {
		this.writable = writable;
	}
	public boolean isRequired() {
		return required;
	}
	public void setRequired(boolean required) {
		this.required = required;
	}
	public Map<String, String> getEnumValues() {
		return enumValues;
	}
	public void setEnumValues(Map<String, String> enumValues) {
		this.enumValues = enumValues;
	}
}
