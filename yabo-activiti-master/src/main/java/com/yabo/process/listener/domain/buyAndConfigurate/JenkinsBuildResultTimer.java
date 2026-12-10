package com.yabo.process.listener.domain.buyAndConfigurate;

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
public class JenkinsBuildResultTimer {

    @Autowired
    private RedisUtils redisUtils;

    /**
     * 定时器执行task
     *  cron 秒 分 时 日 月 年
     */
    @Scheduled(cron = "0/30 * * * * *")
    public void executeTask(){
       // System.out.println("================================"+new Moment().toSimpleTime() +"=================================");
        List<String> listTask = redisUtils.getList(JenkinsBuildResultTask.jenkinsBuildResultTask);
        if(CollectionUtils.isEmpty(listTask)){
            return ;
        }
        for(String taskId:listTask){
            if(StringUtils.isBlank(taskId)){
                continue;
            }
            //尝试取锁
            String lockKey = JenkinsBuildResultTask.getJenkinsBuildResultTaskLock(taskId);
            RedisLock redisLock= ApplicationContextUtil.getObject(RedisLock.class);
            boolean lock = redisLock.tryLock(lockKey,taskId);
            if(!lock){
                continue;
            }
            try {
                int result = JenkinsBuildResultTask.executeTask(taskId);
                if(result ==1){
                    redisUtils.removeList(JenkinsBuildResultTask.jenkinsBuildResultTask,taskId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }finally {
                //解锁
                redisLock.releaseLock(lockKey,taskId);
            }
        }

    }







}
