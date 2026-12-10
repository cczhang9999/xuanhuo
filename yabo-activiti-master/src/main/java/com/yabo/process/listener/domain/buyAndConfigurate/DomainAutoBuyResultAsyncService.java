package com.yabo.process.listener.domain.buyAndConfigurate;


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
public class DomainAutoBuyResultAsyncService {
    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);


    /**
     * 异步存储
     * @param processInstanceId
     * @param checkSuccessList
     */
    @Async("oaActivityThreadPoolTaskExecutor")
    public void saveDomainResult(String processInstanceId, List<String> checkSuccessList) {
        logger.info("异步存储流程id："+processInstanceId);
        logger.info("成功域名集合："+checkSuccessList);
        ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
        //获取节点信息
        List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node3");
        ActLogEntity initActLog = initActLogList.get(0);
        List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());

        ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
        ProcessApplyEntity entity = processApplyService.findByProcessInstanceId(processInstanceId);
        List<Object> detail1 = JSONObject.parseArray(entity.getDetail());
        List<Map<String,Object>> d = (List<Map<String, Object>>) detail1.get(0);
        List<String> allList = new ArrayList<>();

        //获取申请单中的所有域名
        for (Map<String, Object> map : d) {
            if ("domainList".equals(map.get("id"))){
                List<Map<String,Object>> children = ((List<List>) map.get("children")).get(0);
                for (Map<String,Object> child : children) {
                    if ("domainKey".equals(child.get("id"))){
                        allList = Arrays.asList(String.valueOf(child.get("value")).split("\\r?\\n"));
                        break;
                    }
                }
            }
        }
        logger.info("获取所有域名："+allList.toString());
        //获取订单号
        DomainResultEntity domainResultEntity = new DomainResultEntity();
        for (Object detail : detailArr) {
            Map<String, Object> paramForm = JSON.parseObject(detail.toString(), Map.class);
            if (StringUtils.equals("buyOrderNo", (String) paramForm.get("id"))) {
                String buyOrderNo =String.valueOf(paramForm.get("value"));
                domainResultEntity.setBuyOrderNo(buyOrderNo);
                logger.info("获取订单号："+buyOrderNo);
                break;
            }
        }
        domainResultEntity.setProcessInstanceId(processInstanceId);
        domainResultEntity.setTime(new Date());
        //复制一份所有的集合
        List<String> failList = allList.stream().map(String::new).collect(Collectors.toList());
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
