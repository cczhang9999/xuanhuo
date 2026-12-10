package com.yabo.ipAddWhite.timer;

import com.yabo.process.listener.domain.buyAndConfigurate.CertificateBuyResultTask;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisLock;
import com.yabo.util.RedisUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IpAddWhiteTimer {
    @Autowired
    private RedisUtils redisUtils;

    /**
     * 定时器执行task
     *  cron 秒 分 时 日 月 年
     */
    @Scheduled(cron = "0 0/1 * * * *")
    public void executeTask(){
        List<String> processInstanceIds = redisUtils.getList(IpAddWhiteTask.ipAndWhiteProcessPublish);
        if(CollectionUtils.isEmpty(processInstanceIds)){
            return ;
        }
        for(String processInstanceId:processInstanceIds){
            if(StringUtils.isBlank(processInstanceId)){
                continue;
            }
            //尝试取锁
            String lockKey = IpAddWhiteTask.getLock(processInstanceId);
            RedisLock redisLock= ApplicationContextUtil.getObject(RedisLock.class);
            boolean lock = redisLock.tryLock(lockKey,processInstanceId);
            if(!lock){
                continue;
            }
            try {

                int result = IpAddWhiteTask.executeTask(processInstanceId);
                if(result ==1){
                    redisUtils.removeList(IpAddWhiteTask.ipAndWhiteProcessPublish,processInstanceId);
                    redisUtils.remove(IpAddWhiteTask.ipAndWhiteProcessParent+processInstanceId);
                    redisUtils.remove(IpAddWhiteTask.ipAndWhiteProcessPushID+processInstanceId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }finally {
                //解锁
                redisLock.releaseLock(lockKey,processInstanceId);
            }
        }

    }
}
