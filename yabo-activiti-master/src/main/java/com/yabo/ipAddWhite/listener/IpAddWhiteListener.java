package com.yabo.ipAddWhite.listener;

import com.yabo.ipAddWhite.service.IpAddWhiteAsyncService;
import com.yabo.ipAddWhite.timer.IpAddWhiteTask;
import com.yabo.process.listener.domain.buyAndConfigurate.DomainBuyResultTask;
import com.yabo.process.service.ActLogService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import com.yabo.util.RedisUtils;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;


/**
 * ip加白审批结束调用gitlab加白系统和发布系统
 */
public class IpAddWhiteListener implements ExecutionListener {

    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);


    IpAddWhiteAsyncService ipAddWhiteAsyncService = ApplicationContextUtil.getObject(IpAddWhiteAsyncService.class);

    private static final long serialVersionUID = 1L;
    @Override
    public void notify(DelegateExecution delegateExecution) throws Exception {
        logger.info("");
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String token = request.getHeader("Auth-Token");

        //1.查询审批结果
        //1.1根据流程实例id查询 审批过程
        String processInstanceId = delegateExecution.getProcessInstanceId();
        RedisUtils redisUtils= ApplicationContextUtil.getObject(RedisUtils.class);
        redisUtils.setList(IpAddWhiteTask.ipAndWhiteProcessPublish, processInstanceId,86400L);
        ipAddWhiteAsyncService.ipAsync(processInstanceId);

    }
}
