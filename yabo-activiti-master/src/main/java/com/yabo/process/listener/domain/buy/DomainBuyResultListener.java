package com.yabo.process.listener.domain.buy;


import com.alibaba.fastjson.JSON;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisUtils;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 域名自动购买结果查询
 */
public class DomainBuyResultListener  implements TaskListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void notify(DelegateTask delegateTask) {
        RedisUtils redisUtils= ApplicationContextUtil.getObject(RedisUtils.class);
        redisUtils.setList(DomainBuyResultTask.domainAutoBuyResultTask, delegateTask.getId(),86400L);
    }




}
