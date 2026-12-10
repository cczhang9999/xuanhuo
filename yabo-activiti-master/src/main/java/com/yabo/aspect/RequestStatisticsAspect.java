package com.yabo.aspect;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.system.entity.RequestCountEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.RedisUtils;
import com.yabo.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 接口调用统计 AOP
 */
@Slf4j
@Aspect
@Component
public class RequestStatisticsAspect {

    private static final String requestStatistics = "requestStatistics";

    @Autowired
    private RedisUtils redisUtils;

    @AfterReturning(returning = "result", pointcut = "execution(* com.yabo.system.controller..*.*(..)) || execution(* com.yabo.process.controller..*.*(..))")
    public void afterStartReturning(JoinPoint joinPoint, Object result) throws Throwable {

        // 获取RequestAttributes
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        // 从获取RequestAttributes中获取HttpServletRequest的信息
        HttpServletRequest request = (HttpServletRequest) requestAttributes.resolveReference(RequestAttributes.REFERENCE_REQUEST);

        try {
//            /** hash **/
//            //  判断是否存在该接口的访问
//            String uri = request.getRequestURI();
//            boolean exist = redisUtils.exist(requestStatistics, uri);
//
//            if (exist) {
//                //  更改  计数
//                int newMessage = redisUtils.getCurrentValue(requestStatistics, uri);
//                redisUtils.setInitialValue(requestStatistics, uri, newMessage + 1);
//            } else {
//                //  设置初始值
//                redisUtils.setInitialValue(requestStatistics, uri, 1);
//            }

            /** zset **/
            String uri = request.getRequestURI();
            redisUtils.zIncrementScore(requestStatistics, uri,1);

//            int newMessage = redisUtils.getCurrentValue(requestStatistics, uri);
//            log.info("接口：" + uri + ",次数：" + newMessage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
