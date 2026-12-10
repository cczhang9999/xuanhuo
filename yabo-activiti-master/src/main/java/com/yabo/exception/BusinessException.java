package com.yabo.exception;

import com.yabo.constant.ResponseCodeEnum;


/**
 * 业务逻辑错误类
 * @author pk
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private int code;
    private String message;
    public int getCode() {
        return code;
    }
    public String getMessage() {
        return message;
    }

    public BusinessException(ResponseCodeEnum responseCodeEnum) {
        this.code = responseCodeEnum.getCode();
        this.message = responseCodeEnum.getMessage();
    }

    public BusinessException(ResponseCodeEnum responseCodeEnum,String message) {
        this.code = responseCodeEnum.getCode();
        this.message = responseCodeEnum.getMessage().concat("-->").concat(message);
    }


}