package com.yabo.process.listener.bibAutoReleaseProcess;

import com.yabo.process.listener.dcAutoReleaseProcess.DcJenkinsResultTask;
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
public class BibJenkinsResultTimer {

    @Autowired
    private RedisUtils redisUtils;

    /**
     * 定时器执行task
     * cron 秒 分 时 日 月 年
     */
    @Scheduled(cron = "0/30 * * * * *")
    public void executeTask() {
        List<String> listTask = redisUtils.getList(BibJenkinsResultTask.bibJenkinsResultTask);
        if (CollectionUtils.isEmpty(listTask)) {
            return;
        }
        for (String taskId : listTask) {
            if (StringUtils.isBlank(taskId)) {
                continue;
            }

            //尝试取锁
            String lockKey = BibJenkinsResultTask.getJenkinsBuildResultTaskLock(taskId);
            RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);

            //添加随机休眠时间
            Random rand = new Random();
            int randomNumber = (rand.nextInt(900) + 100) * 2;
            try {
                Thread.sleep(randomNumber);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            boolean lock = redisLock.tryLock(lockKey, taskId);
            if (!lock) {
                continue;
            }
            log.info(" ----- 当前线程获取锁成功!!! -----");
            try {
                int result = BibJenkinsResultTask.executeTask(taskId);
                if (result == 1) {
                    redisUtils.removeList(BibJenkinsResultTask.bibJenkinsResultTask, taskId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                //解锁
                redisLock.releaseLock(lockKey, taskId);
            }
        }

    }
}
