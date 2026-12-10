package com.yabo.process.listener.onlineCmdb.buy;

import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisUtils;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;

/**
 * 自动创建机器结果查询
 *
 */
public class OnlineCmdbResultListener implements TaskListener {


	@Override
	public void notify(DelegateTask delegateTask) {
		RedisUtils redisUtils = ApplicationContextUtil.getObject(RedisUtils.class);
		redisUtils.setList(OnlineCmdbResultTask.onlineAutoCreateResultTask, delegateTask.getId(), 86400L);
	}

}
