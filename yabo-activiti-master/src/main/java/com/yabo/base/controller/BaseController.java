package com.yabo.base.controller;

import com.yabo.beans.propertyeditors.CustomLocalDateEditor;
import com.yabo.beans.propertyeditors.CustomLocalDateTimeEditor;
import com.yabo.exception.UserException;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class BaseController {

	@Autowired
	protected UserService userService;

	@InitBinder
    protected void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Date.class, new CustomDateEditor(
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"), true));
//        binder.registerCustomEditor(Date.class, new CustomDateEditor(
//                new SimpleDateFormat("yyyy-MM-dd"), true));//会覆盖掉上面的设置
        binder.registerCustomEditor(LocalDateTime.class, new CustomLocalDateTimeEditor(true));
        binder.registerCustomEditor(LocalDate.class, new CustomLocalDateEditor("yyyy-MM-dd", true));
    }

	/**
	 * 获取当前登录用户Token
	 * @return
	 */
	protected String getUserToken() {
		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
		return request.getHeader("Auth-Token");
	}

	/**
	 * 获取当前登录用户信息
	 * @return
	 */
	protected Optional<UserEntity> getUser() {
		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

		String url = request.getRequestURL().toString();

		String token = request.getHeader("authorization");

//		String maskedString = maskString(token);
//		log.info("用户token：" + maskedString);



		Claims claims = JwtUtil.verifyJwt(token);
		Map<?, ?> userData = (Map<?, ?>) claims.get("data");
		String userId = String.valueOf(userData.get("user_id"));

//		log.info("用户请求{},用户id{}", url, userId);

		Optional<UserEntity> user=userService.findById(userId);
		if(user.isPresent()) {
			return user;
		}else {
			throw new UserException("无法获取当前登录用户信息！");
		}
	}



//	public static String maskString(String input) {
//		if (input == null || input.length() <= 4) {
//			return input; // 如果长度小于等于4，则不做任何替换
//		}
//
//		StringBuilder masked = new StringBuilder();
//
//		// 用*替换除最后4位之外的所有字符
//		for (int i = 0; i < input.length() - 4; i++) {
//			masked.append('*');
//		}
//
//		// 添加最后4位字符
//		masked.append(input.substring(input.length() - 4));
//
//		return masked.toString();
//	}
}
