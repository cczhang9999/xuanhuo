package com.yabo.process.listener.dcAutoReleaseProcess;


import com.yabo.domainsPool.listener.JenkinsBuildResultTask;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisLock;
import com.yabo.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Slf4j
@Component
public class DcJenkinsResultTimer {

    @Autowired
    private RedisUtils redisUtils;

    /**
     * 定时器执行task
     * cron 秒 分 时 日 月 年
     */
    @Scheduled(cron = "0/30 * * * * *")
    public void executeTask() {
        log.info(" ----- dc发布相关流程 查询自动发布结果-----");
//        RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);
//        //尝试取锁
//        String lockKey = DcJenkinsResultTask.getJenkinsBuildResultTaskLock("");
//        boolean lock = redisLock.tryLock(lockKey, "1", 10);

        RedisLock redisLock;
        String lockKey = DcJenkinsResultTask.getJenkinsBuildResultTaskLock("");
        boolean lock;

        try {
            log.info("准备获取 RedisLock Bean");
            redisLock = ApplicationContextUtil.getObject(RedisLock.class);
            log.info("获取 RedisLock Bean 成功");

            long start = System.currentTimeMillis();
            log.info("开始获取锁，key={}", lockKey);

            lock = redisLock.tryLock(lockKey, "1", 10);

            log.info("获取锁返回，key={}, acquired={}, 耗时={}ms",
                    lockKey, lock, System.currentTimeMillis() - start);
        } catch (Exception e) {
            log.error("获取锁过程异常，key={}", lockKey, e);
            return;
        }
        if (lock){
            log.info(" ----- 当前线程获取锁成功!!! -----");
            try {
                List<String> listTask = redisUtils.getList(DcJenkinsResultTask.dcJenkinsResultTask);
                if (CollectionUtils.isEmpty(listTask)) {
                    return;
                }
                for (String taskId : listTask) {
                    int result = DcJenkinsResultTask.executeTask(taskId);
                    if (result == 1) {
                        redisUtils.removeList(DcJenkinsResultTask.dcJenkinsResultTask, taskId);
                    }
                }
            }catch (Exception e){
                e.printStackTrace();
            }finally {
                //解锁
                redisLock.releaseLock(lockKey, "1");
            }
        }

    }
}
