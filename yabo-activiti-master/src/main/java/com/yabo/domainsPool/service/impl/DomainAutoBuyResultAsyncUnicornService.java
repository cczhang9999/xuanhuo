package com.yabo.domainsPool.service.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.ipAddWhite.timer.IpAddWhiteTask;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.DomainResultEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.DomainResultService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import com.yabo.util.RedisLock;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 异步存储 域名自动购买及配置中 域名的成功与失败
 */
@Component
public class DomainAutoBuyResultAsyncUnicornService {
    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);


    /**
     * 异步存储
     * @param processInstanceId
     * @param checkSuccessList
     */
    @Async("oaActivityThreadPoolTaskExecutor")
    public void saveDomainResult(String processInstanceId, List<String> checkSuccessList ,List<String> listDomain) {
        logger.info("异步存储流程id："+processInstanceId);
        logger.info("成功域名集合："+checkSuccessList);

        //获取所有的域名

        logger.info("获取所有域名："+listDomain.toString());
//        //获取订单号
        DomainResultEntity domainResultEntity = new DomainResultEntity();
        domainResultEntity.setBuyOrderNo("0");
        domainResultEntity.setProcessInstanceId(processInstanceId);
        domainResultEntity.setTime(new Date());
        //复制一份所有的集合
        List<String> failList = listDomain.stream().map(String::new).collect(Collectors.toList());
        //减去成功的集合--失败的集合
        failList.removeAll(checkSuccessList);
        //格式["aaa.com","bbb.com"]
//        domainResultEntity.setSuccessList(JSON.toJSONString(checkSuccessList));
        domainResultEntity.setSuccessList(String.join(",",checkSuccessList));  //格式aaa.com,bbb.com
//        domainResultEntity.setFailList(JSON.toJSONString(failList));
        domainResultEntity.setFailList(String.join(",",failList));
        DomainResultService domainResultService = ApplicationContextUtil.getObject(DomainResultService.class);
        logger.info("落库开始！！！");
        //加锁防止出现 并发
        RedisLock redisLock= ApplicationContextUtil.getObject(RedisLock.class);
        boolean lock = redisLock.tryLock("autoBuyDomainSaveResult:lock:"+processInstanceId,processInstanceId);
        logger.info("lock:"+lock);
        if(lock){
            try {
                List<DomainResultEntity> byProcessInstanceId = domainResultService.findByProcessInstanceId(processInstanceId);
                if (byProcessInstanceId.size()<=0){
                    domainResultService.save(domainResultEntity);
                }
            }catch (Exception e){
                e.printStackTrace();
            }finally {
                //解锁
                redisLock.releaseLock("autoBuyDomainSaveResult:lock:" + processInstanceId, processInstanceId);
                logger.info("解锁");
            }
            logger.info("异步存储 域名自动购买及配置中 域名的成功与失败结束！！！！请查看domainResult表");
        }
    }
}
