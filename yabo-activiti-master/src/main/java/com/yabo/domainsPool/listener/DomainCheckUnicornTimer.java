//package com.yabo.domainsPool.listener;
//
//import com.yabo.util.ApplicationContextUtil;
//import com.yabo.util.RedisLock;
//import com.yabo.util.RedisUtils;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections4.CollectionUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//import java.util.Random;
//
//@Slf4j
//@Component
//public class DomainCheckUnicornTimer {
//
//    @Autowired
//    private RedisUtils redisUtils;
//
//    /**
//     * 定时器执行task
//     *  cron 秒 分 时 日 月 年
//     */
//    @Scheduled(cron = "0 0/1 * * * ?")
//    public void executeTask(){
//        List<String> listTask = redisUtils.getList(DomainCheckTask.domainCheckTask);
//
//        if(CollectionUtils.isEmpty(listTask)){
//            return ;
//        }
//        for(String taskId:listTask){
//            if(StringUtils.isBlank(taskId)){
//                continue;
//            }
//
//            log.info("************DomainCheckTimer定时任务："+taskId);
//            //尝试取锁
//            String lockKey = DomainCheckTask.getDomainCheckTaskLock(taskId);
//            RedisLock redisLock= ApplicationContextUtil.getObject(RedisLock.class);
//            //添加随机休眠时间
//            Random rand = new Random();
//            int randomNumber = rand.nextInt(900) + 100;
//            try {
//                Thread.sleep(randomNumber);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//
//            boolean lock = redisLock.tryLock(lockKey,taskId);
//            if(!lock){
//                continue;
//            }
//            try {
//                int result = DomainCheckTask.executeTask(taskId);
//                if(result ==1){
//                    redisUtils.removeList(DomainCheckTask.domainCheckTask,taskId);
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }finally {
//                //解锁
//                redisLock.releaseLock(lockKey,taskId);
//            }
//        }
//
//    }
//
//
//
//
//
//
//
//}
