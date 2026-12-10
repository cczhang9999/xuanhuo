package com.yabo.vo;

import com.yabo.constant.ResponseCodeEnum;

import java.io.Serializable;

public class ResultVo<T> implements Serializable {

	private int code;
	private String msg;
	private T data;

	public int getCode() {
		return code;
	}
	public void setCode(int code) {
		this.code = code;
	}
	public String getMsg() {
		return msg;
	}
	public void setMsg(String msg) {
		this.msg = msg;
	}
	public T getData() {
		return data;
	}
	public void setData(T data) {
		this.data = data;
	}

	public ResultVo(T data, int code, String msg){
		this.data = data;
		this.code = code;
		this.msg = msg;
	}

	public static <T> ResultVo<T> success(T data) {
		return new ResultVo<>(data, ResponseCodeEnum.GET_SUCCESS.getCode(), ResponseCodeEnum.GET_SUCCESS.getMessage());
	}

	public static <T> ResultVo<T> error(ResponseCodeEnum resp) {
		return new ResultVo<T>(null, resp.getCode(), resp.getMessage());
	}
}
