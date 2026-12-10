package com.yabo.util;

import com.yabo.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;

import com.yabo.constant.ResponseCodeEnum;
import com.yabo.vo.Result;

public class ResultUtil {
	public static Result success(Object object, ResponseCodeEnum resp) {
        Result result = new Result();
        result.setCode(resp.getCode());
        result.setMsg(StringUtils.isBlank(resp.getMessage())?"成功":resp.getMessage());
        result.setObject(object);
        return result;
    }

    public static Result success(ResponseCodeEnum resp) {
        return success(null,resp);
    }

    public static Result error(ResponseCodeEnum resp) {
        Result result = new Result();
        result.setCode(resp.getCode());
        result.setMsg(resp.getMessage());
        return result;
    }
    
    public static Result error(ResponseCodeEnum resp, String message) {
        Result result = new Result();
        result.setCode(resp.getCode());
        result.setMsg(StringUtils.isBlank(message)?resp.getMessage():message);
        return result;
    }

    public static Result error(BusinessException businessException) {
        Result result = new Result();
        result.setCode(businessException.getCode());
        result.setMsg(businessException.getMessage());
        return result;
    }
}
