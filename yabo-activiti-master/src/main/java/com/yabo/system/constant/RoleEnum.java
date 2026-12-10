package com.yabo.system.constant;

public enum RoleEnum {
	IS_DEFAULT("1","默认"),
	NOT_DEFAULT("0","非默认");

	RoleEnum(String code, String message) {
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
