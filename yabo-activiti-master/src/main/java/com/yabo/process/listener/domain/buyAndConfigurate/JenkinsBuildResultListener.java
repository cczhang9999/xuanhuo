package com.yabo.process.listener.domain.buyAndConfigurate;


import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisUtils;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * jenkins发布结果查询
 */
public class JenkinsBuildResultListener implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void notify(DelegateTask delegateTask) {
        RedisUtils redisUtils= ApplicationContextUtil.getObject(RedisUtils.class);
        redisUtils.setList(JenkinsBuildResultTask.jenkinsBuildResultTask, delegateTask.getId(),86400L);
    }

}
