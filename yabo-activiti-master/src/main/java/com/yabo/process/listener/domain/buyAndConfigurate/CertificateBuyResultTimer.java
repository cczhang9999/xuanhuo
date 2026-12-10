package com.yabo.process.listener.domain.buyAndConfigurate;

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

@Slf4j
@Component
public class CertificateBuyResultTimer {

    @Autowired
    private RedisUtils redisUtils;

    /**
     * 定时器执行task
     * cron 秒 分 时 日 月 年
     */
    @Scheduled(cron = "0 0/2 * * * *")
    public void executeTask() {
        List<String> listTask = redisUtils.getList(CertificateBuyResultTask.certificateAutoBuyConfigResultTask);

        log.info("************CertificateBuyResultTimer定时任务开启：" + listTask);

        if (CollectionUtils.isEmpty(listTask)) {
            return;
        }
        for (String taskId : listTask) {
            if (StringUtils.isBlank(taskId)) {
                continue;
            }
            //尝试取锁
            String lockKey = CertificateBuyResultTask.getCertificateAutoBuyResultTaskLock(taskId);
            RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);

            // 处理竞争导致锁失效
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            boolean lock = redisLock.tryLock(lockKey, taskId);
            if (!lock) {
                continue;
            }
            try {
                int result = CertificateBuyResultTask.executeTask(taskId);
                log.info("*****************证书结果查询结束-result：" + result);
                if (result == 1) {
                    redisUtils.removeList(CertificateBuyResultTask.certificateAutoBuyConfigResultTask, taskId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                //解锁
                log.info("***************解锁操作" + taskId);
                redisLock.releaseLock(lockKey, taskId);
            }
        }

    }


}
