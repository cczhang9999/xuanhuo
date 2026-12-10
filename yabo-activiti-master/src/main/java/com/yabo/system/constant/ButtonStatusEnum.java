package com.yabo.system.constant;

public enum ButtonStatusEnum {
	ENABLE("0","正常"),
	DISABLE("1","禁用");
	
	ButtonStatusEnum(String code, String message) {
		this.code = code;
		this.message = message;
	}
	
	private String code;
	private String message;

	public String getCode() {
		return code;
	}

	public String getMessage() {
		return message;
	}
}
