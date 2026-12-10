package com.yabo.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@Slf4j
public class ThreadPoolConfig {

    /**
     *   默认情况下，在创建了线程池后，线程池中的线程数为0，当有任务来之后，就会创建一个线程去执行任务，
     *  当线程池中的线程数目达到corePoolSize后，就会把到达的任务放到缓存队列当中；
     *  当队列满了，就继续创建线程，当线程数量大于等于maxPoolSize后，开始使用拒绝策略拒绝
     */

    /**
     * 线程池名称前缀
     */
    private static final String threadNamePrefix = "Oa-Activity-Thread-Service-";
    @Value("${async.executor.thread.core_pool_size}")
    public int corePoolSizeConfig;
    @Value("${async.executor.thread.queue_capacity}")
    public int queueCapacity;
    @Value("${async.executor.thread.keep_alive_seconds}")
    public int keepAliveSeconds;

    @Primary
    @Bean(name = "oaActivityThreadPoolTaskExecutor")
    public ThreadPoolTaskExecutor threadPoolTaskExecutor() {
        int availableProcessors =
                corePoolSizeConfig == 0 ? Runtime.getRuntime().availableProcessors() : corePoolSizeConfig;
        int maxPoolSize = 2 * availableProcessors;
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setMaxPoolSize(maxPoolSize);
        executor.setCorePoolSize(availableProcessors);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix(threadNamePrefix);
        // CallerRunsPolicy：由调用线程（提交任务的线程）处理该任务
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 初始化
        executor.initialize();
        log.info("init thread pool: max [{}],core [{}],queue [{}]", maxPoolSize, availableProcessors, queueCapacity);
        return executor;
    }
}
