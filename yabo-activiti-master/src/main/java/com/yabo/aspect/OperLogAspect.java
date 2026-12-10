package com.yabo.aspect;

import com.alibaba.fastjson.JSON;
import com.yabo.interceptor.OperLog;
import com.yabo.system.entity.ExceptionLogEntity;
import com.yabo.system.entity.OperationLogEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.ExceptionLogService;
import com.yabo.system.service.OperationLogService;
import com.yabo.system.service.UserService;
import com.yabo.util.IPUtils;
import com.yabo.util.JwtUtil;
import com.yabo.vo.Result;

import antlr.StringUtils;
import io.jsonwebtoken.Claims;
import io.netty.util.internal.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.*;

/**
 * 切面处理类，操作日志异常日志记录处理
 *
 * @author haaland
 * @date 2021/06/21
 */
@Aspect
@Component
@Slf4j
public class OperLogAspect {

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private ExceptionLogService exceptionLogService;

    @Autowired
    private UserService userService;

    /**
     * 设置操作日志切入点 记录操作日志 在注解的位置切入代码
     */
    @Pointcut("@annotation(com.yabo.interceptor.OperLog)")
    public void operLogPoinCut() {
    }

    /**
     * 设置操作异常切入点记录异常日志 扫描所有controller包下操作
     */
    @Pointcut("execution(* com.yabo.system.controller..*.*(..)) || execution(* com.yabo.process.controller..*.*(..))")
    public void operExceptionLogPoinCut() {
    }

    /**
     * 正常返回通知，拦截用户操作日志，连接点正常执行完成后执行， 如果连接点抛出异常，则不会执行
     *
     * @param joinPoint 切入点
     * @param keys      返回结果
     */
    @AfterReturning(value = "operLogPoinCut()", returning = "keys")
    public void saveOperLog(JoinPoint joinPoint, Object keys) {

        // 获取RequestAttributes
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        // 从获取RequestAttributes中获取HttpServletRequest的信息
        HttpServletRequest request = (HttpServletRequest) requestAttributes
                .resolveReference(RequestAttributes.REFERENCE_REQUEST);
        String token = request.getHeader("authorization");
        if(StringUtil.isNullOrEmpty(token)) {
        	return ;
        }
        Claims claims = JwtUtil.verifyJwt(token);
        Map<?, ?> userData = (Map<?, ?>) claims.get("data");
        String userId = String.valueOf(userData.get("user_id"));
        Optional<UserEntity> user = userService.findById(userId);
        Result map = (Result) keys;
        OperationLogEntity operlog = new OperationLogEntity();
        try {
            // 从切面织入点处通过反射机制获取织入点处的方法
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            // 获取切入点所在的方法
            Method method = signature.getMethod();
            // 获取操作
            OperLog opLog = method.getAnnotation(OperLog.class);
            if (opLog != null) {
                String operModul = opLog.operModul();
                String operType = opLog.operType();
                String operDesc = opLog.operDesc();
                operlog.setOperModul(operModul); // 操作模块
                operlog.setOperType(operType); // 操作类型
                operlog.setOperDesc(operDesc); // 操作描述
            }
            if (!opLog.operFlag()) {//false 不添加操作日志，只添加操作异常日志
                return;
            }
            // 获取请求的类名
            String className = joinPoint.getTarget().getClass().getName();
            // 获取请求的方法名
            String methodName = method.getName();
            methodName = className + "." + methodName;

            operlog.setOperMethod(methodName); // 请求方法

            // 请求的参数
            Map<String, String> rtnMap = converMap(request.getParameterMap());
            // 将参数所在的数组转换成json
            String params = JSON.toJSONString(rtnMap);

            operlog.setOperRequParam(params); // 请求参数
            operlog.setOperRespParam(JSON.toJSONString(map.getMsg())); // 返回结果
            operlog.setOperUserId(userId); // 请求用户ID
            operlog.setOperUserName(user.map(UserEntity::getName).orElse("")); // 请求用户名称
            operlog.setOperIp(IPUtils.getIpAddr(request)); // 请求IP
            operlog.setOperUri(request.getRequestURI()); // 请求URI
            operlog.setOperCreateTime(new Date()); // 创建时间
            operationLogService.save(operlog);
            log.info("--------------日志保存完成");
        } catch (Exception e) {
            e.printStackTrace();
            log.info("切点功能出错!!!!!!");
        }
    }

    /**
     * 异常返回通知，用于拦截异常日志信息 连接点抛出异常后执行
     *
     * @param joinPoint 切入点
     * @param e         异常信息
     */
    @AfterThrowing(pointcut = "operExceptionLogPoinCut()", throwing = "e")
    public void saveExceptionLog(JoinPoint joinPoint, Throwable e) {
        // 获取RequestAttributes
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        // 从获取RequestAttributes中获取HttpServletRequest的信息
        HttpServletRequest request = (HttpServletRequest) requestAttributes
                .resolveReference(RequestAttributes.REFERENCE_REQUEST);
        String token = request.getHeader("authorization");
        if(StringUtil.isNullOrEmpty(token)) {
        	return ;
        }
        Claims claims = JwtUtil.verifyJwt(token);
        Map<?, ?> userData = (Map<?, ?>) claims.get("data");
        String userId = String.valueOf(userData.get("user_id"));
        Optional<UserEntity> user = userService.findById(userId);
        ExceptionLogEntity excepLog = new ExceptionLogEntity();
        try {
            // 从切面织入点处通过反射机制获取织入点处的方法
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            // 获取切入点所在的方法
            Method method = signature.getMethod();
            // 获取请求的类名
            String className = joinPoint.getTarget().getClass().getName();
            // 获取请求的方法名
            String methodName = method.getName();
            methodName = className + "." + methodName;
            // 请求的参数
            Map<String, String> rtnMap = converMap(request.getParameterMap());

            // 获取操作
            OperLog opLog = method.getAnnotation(OperLog.class);
            if (opLog != null) {
                String operModul = opLog.operModul();
                String operType = opLog.operType();
                String operDesc = opLog.operDesc();
                excepLog.setOperModul(operModul); // 操作模块
                excepLog.setOperType(operType); // 操作类型
                excepLog.setOperDesc(operDesc); // 操作描述
            }
            // 将参数所在的数组转换成json
            String params = JSON.toJSONString(rtnMap);
            excepLog.setExcRequParam(params); // 请求参数
            excepLog.setOperMethod(methodName); // 请求方法名
            excepLog.setExcName(e.getClass().getName()); // 异常名称
            excepLog.setExcMessage(stackTraceToString(e.getClass().getName(), e.getMessage(), e.getStackTrace())); // 异常信息
            excepLog.setOperUserId(userId); // 操作员ID
            excepLog.setOperUserName(user.map(UserEntity::getName).orElse("")); // 操作员名称
            excepLog.setOperUri(request.getRequestURI()); // 操作URI
            excepLog.setOperIp(IPUtils.getIpAddr(request)); // 操作员IP
            excepLog.setOperCreateTime(new Date()); // 发生异常时间

            exceptionLogService.save(excepLog);

        } catch (Exception e2) {
            e2.printStackTrace();
        }

    }

    /**
     * @param proceedingJoinPoint
     * @return
     * @throws Throwable
     */
    @Around("operLogPoinCut()")
    public Object doAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        //执行代理目标方法
        Object obj = proceedingJoinPoint.proceed();
        //结束时间
        long endTime = System.currentTimeMillis();
        //处理时间
        long costTime = endTime - startTime;
        Object target = proceedingJoinPoint.getTarget();
        //代理目标对象类名
        String className = target.getClass().getSimpleName();
        //代理目标对象全限定类名
        String fullClassName = target.getClass().getName();
        //切点的方法名
        // 获取RequestAttributes
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        // 从获取RequestAttributes中获取HttpServletRequest的信息
        HttpServletRequest request = (HttpServletRequest) requestAttributes
                .resolveReference(RequestAttributes.REFERENCE_REQUEST);
        String methodName = proceedingJoinPoint.getSignature().getName();
        //请求URI
        String requestURI = request.getRequestURI();
        //获取HttpServletResponse来自定义响应数据
        log.info("请求url:{}, API:{}, costTime:{} millis", requestURI, fullClassName + "." + methodName, costTime);
        return obj;
    }

    @Before("operLogPoinCut()")
    public void doBefore(JoinPoint joinPoint) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        //在系统启动时拦截器经过该位置时会触发空指针异常，这里需要进行非空判断
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            log.info("请求url: {}，客户端IP:{}，请求参数: {}", request.getRequestURL().toString(), request.getRemoteAddr(), Arrays.toString(joinPoint.getArgs()));
        }
    }
    /**
     * 转换request 请求参数
     *
     * @param paramMap request获取的参数数组
     */
    public Map<String, String> converMap(Map<String, String[]> paramMap) {
        Map<String, String> rtnMap = new HashMap<String, String>();
        for (String key : paramMap.keySet()) {
            rtnMap.put(key, paramMap.get(key)[0]);
        }
        return rtnMap;
    }

    /**
     * 转换异常信息为字符串
     *
     * @param exceptionName    异常名称
     * @param exceptionMessage 异常信息
     * @param elements         堆栈信息
     */
    public String stackTraceToString(String exceptionName, String exceptionMessage, StackTraceElement[] elements) {
        StringBuffer strbuff = new StringBuffer();
        for (StackTraceElement stet : elements) {
            strbuff.append(stet + "\n");
        }
        String message = exceptionName + ":" + exceptionMessage + "\n\t" + strbuff.toString();
        return message;
    }

}