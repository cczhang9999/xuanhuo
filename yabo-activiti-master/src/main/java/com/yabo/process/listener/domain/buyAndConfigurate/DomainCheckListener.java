package com.yabo.process.listener.domain.buyAndConfigurate;

import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;

/**
 * 证书自动购买结果查
 */
@Slf4j
public class DomainCheckListener implements TaskListener {

    @Override
    public void notify(DelegateTask delegateTask) {

        log.info("********************域名检测DomainCheckListener:" + delegateTask.getId());

        RedisUtils redisUtils = ApplicationContextUtil.getObject(RedisUtils.class);

        redisUtils.setList(DomainCheckTask.domainCheckTask, delegateTask.getId(), 86400L);

    }

}
