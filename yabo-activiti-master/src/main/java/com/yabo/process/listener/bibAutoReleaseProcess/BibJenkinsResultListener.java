package com.yabo.process.listener.bibAutoReleaseProcess;


import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisUtils;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BibJenkinsResultListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void notify(DelegateTask delegateTask) {
        logger.info("---- BIB自动化jenkins结果查询监听器开启 ----");
        RedisUtils redisUtils = ApplicationContextUtil.getObject(RedisUtils.class);
        redisUtils.setList(BibJenkinsResultTask.bibJenkinsResultTask, delegateTask.getId(), 86400L);
    }
}
