package com.yabo.exception;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;

import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.ActivitiException;
import org.activiti.engine.ActivitiObjectNotFoundException;
import org.activiti.engine.impl.javax.el.PropertyNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import com.yabo.constant.ResponseCodeEnum;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
@ResponseBody
public class GlobalDefaultExceptionHandler {

	@ExceptionHandler(value = BusinessException.class)
	public Result BusinessExceptionHandler(HttpServletRequest req, BusinessException e)  {
		log.error("=======BusinessException=======", e);
		return ResultUtil.error(e);
	}

	@ExceptionHandler(value = Exception.class)
    public Result defaultErrorHandler(HttpServletRequest req, Exception e)  {
		log.error("=======Exception=======", e);
		return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, e.getMessage());
	}
	
	@ExceptionHandler(value = RuntimeException.class)
    public Result defaultRuntimeExceptionHandler(HttpServletRequest req, RuntimeException e)  {
		log.error("=======RuntimeException=======", e);
		return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, e.getMessage());
	}

	@ExceptionHandler(value = IOException.class)
    public Result defaultIOExceptionExceptionHandler(HttpServletRequest req, IOException e)  {
		log.error("=======IOException=======", e);
		return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, e.getMessage());
	}
	
	@ExceptionHandler(value = ActivitiException.class)
    public Result defaultActivitiErrorHandler(HttpServletRequest req, Exception e)  {
		log.error("=======ActivitiException=======", e);
		return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, e.getMessage());
	}
	
	@ExceptionHandler(value = NullPointerException.class)
    public Result defaultNullErrorHandler(HttpServletRequest req, Exception e)  {
		log.error("=======NullPointerException=======", e);
		return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, e.getMessage());
	}
	
	@ExceptionHandler(value = ActivitiObjectNotFoundException.class)
    public Result activitiObjectNotFoundHandler(HttpServletRequest req, Exception e)  {
		log.error("=======ActivitiObjectNotFoundException=======", e);
		return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, e.getMessage());
	}
	
	@ExceptionHandler(value = PropertyNotFoundException.class)
    public Result activitiPropertyNotFoundHandler(HttpServletRequest req, Exception e)  {
		log.error("=======PropertyNotFoundException=======", e);
		return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, e.getMessage());
	}
	
	@ExceptionHandler(value = UserException.class)
	public Result userExceptionHandler(HttpServletRequest req, UserException e) {
		log.error("=======UserException=======", e);
		return ResultUtil.error(ResponseCodeEnum.USER_NOT_FOUND_EXCEPTION_CODE, e.getMessage());
	}
	
	@ExceptionHandler(value = TokenInvalidateException.class)
	public Result tokenInvalidateException(HttpServletRequest req, TokenInvalidateException e) {
		log.error("=======TokenInvalidateException=======", e);
		return ResultUtil.error(ResponseCodeEnum.INVALID_TOKEN, e.getMessage());
	}

}
