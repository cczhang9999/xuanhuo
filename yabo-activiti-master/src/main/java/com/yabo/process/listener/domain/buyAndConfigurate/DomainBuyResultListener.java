package com.yabo.process.listener.domain.buyAndConfigurate;


import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisUtils;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 域名自动购买结果查询
 */
public class DomainBuyResultListener  implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void notify(DelegateTask delegateTask) {
        RedisUtils redisUtils= ApplicationContextUtil.getObject(RedisUtils.class);
        redisUtils.setList(DomainBuyResultTask.domainAutoBuyConfigResultTask, delegateTask.getId(),86400L);
    }




}
