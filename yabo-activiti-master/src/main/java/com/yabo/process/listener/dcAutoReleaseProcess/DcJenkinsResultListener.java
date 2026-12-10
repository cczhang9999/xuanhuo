package com.yabo.process.listener.dcAutoReleaseProcess;


import com.yabo.domainsPool.listener.JenkinsBuildResultTask;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisUtils;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DcJenkinsResultListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void notify(DelegateTask delegateTask) {
        logger.info("---- dc自动化jenkins结果查询监听器开启 ----");
        RedisUtils redisUtils = ApplicationContextUtil.getObject(RedisUtils.class);
        redisUtils.setList(DcJenkinsResultTask.dcJenkinsResultTask, delegateTask.getId(), 86400L);
    }
}
