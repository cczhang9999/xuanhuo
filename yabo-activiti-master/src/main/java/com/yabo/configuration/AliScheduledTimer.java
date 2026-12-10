package com.yabo.configuration;

import com.yabo.constant.CommonConstants;
import com.yabo.util.MongoUtil;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Component
public class AliScheduledTimer {

    private Logger logger = LoggerFactory.getLogger(getClass());

//    @Autowired
//    public RedissonManager redissonManager;

    @Scheduled(cron = "0 50 21 * * ? ")
//    @Scheduled(cron = "0 20 14 * * ? ")
    public void aliDescribeSuspEventTaskDaily (){
        String url = "ali.describe.susp.event.url";
        //前一天的21点50到当天的21点50
        LocalDateTime startTime = LocalDate.now().minusDays(1).atTime(21, 50);
        LocalDateTime endTime = LocalDate.now().atTime(21, 50);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy年MM月dd日HH点mm分");
        String startDate = dtf.format(startTime);
        String endDate = dtf.format(endTime);
        String reportName = "生产环境安骑士告警汇总(日报)";
        this.executeAliDescribeSuspEventTask(CommonConstants.REDIS_LOCK_ALI_DAILY, url, startDate, endDate, reportName);
    }

    @Scheduled(cron = "0 0 16 ? * 5")
//    @Scheduled(cron = "0 36 16 * * ? ")
    public void aliDescribeSuspEventTaskWeek (){
        String url = "ali.describe.susp.event.url.week";
        //上周五16点到本周五16点
        LocalDate startTime =  LocalDate.now().plusWeeks(-1).with(DayOfWeek.FRIDAY);
        LocalDate endTime =  LocalDate.now().with(DayOfWeek.FRIDAY);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy年MM月dd日16点");
        String startDate = dtf.format(startTime);
        String endDate = dtf.format(endTime);
        String reportName = "生产环境安骑士告警汇总(周报)";
        this.executeAliDescribeSuspEventTask(CommonConstants.REDIS_LOCK_ALI_WEEK, url, startDate, endDate, reportName);
    }

    @Scheduled(cron = "0 50 21 28 * ?")
//    @Scheduled(cron = "0 36 16 * * ? ")
    public void aliDescribeSuspEventTaskMonth (){
        String url = "ali.describe.susp.event.url.month";
        //上月28号21点50分到本月28号21点50分
        LocalDateTime startTime = LocalDate.now().plusMonths(-1).withDayOfMonth(28).atTime(21,50);
        LocalDateTime endTime = LocalDate.now().withDayOfMonth(28).atTime(21,50);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy年MM月dd日HH点mm分");
        String startDate = dtf.format(startTime);
        String endDate = dtf.format(endTime);
        String reportName = "生产环境安骑士告警汇总(月报)";
        this.executeAliDescribeSuspEventTask(CommonConstants.REDIS_LOCK_ALI_DAILY, url, startDate, endDate, reportName);
    }

    @Scheduled(cron = "0 0 15 ? * 1")
//    @Scheduled(cron = "0 04 10 ? * 2")
    public void aliDescribeBugTaskWeek (){
        String url = "ali.describe.bug.url.week";
        //上月28号21点50分到本月28号21点50分
        LocalDate startTime =  LocalDate.now().plusWeeks(-1).with(DayOfWeek.FRIDAY);
        LocalDate endTime =  LocalDate.now().with(DayOfWeek.FRIDAY);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy年MM月dd日15点");
        String startDate = dtf.format(startTime);
        String endDate = dtf.format(endTime);
        String reportName = "生产环境安骑士漏洞汇总(周报)";
        this.executeAliDescribeSuspEventTask(CommonConstants.REDIS_LOCK_ALI_BUG_WEEK, url, startDate, endDate, reportName);
    }


    private void executeAliDescribeSuspEventTask(String redisKey, String urlKey, String startDate, String endDate, String reportName){
//        RLock lock = redissonManager.getRedisson().getLock(redisKey);
//        boolean getLock = false;
//        try {
//            //获取锁 参数1:等待时间 参数2:工作时间30  参数3:单位秒
//            if(getLock = lock.tryLock(0,30, TimeUnit.SECONDS)){
//                logger.info("======Redisson get lock success=====:{},ThreadName:{}=======", redisKey,Thread.currentThread().getName());
//                String url = ConfigurationPrestrain.configurations.get(urlKey);
//                String tc_str = ConfigurationPrestrain.configurations.get("ali.describe.susp.event.chatId");
//                if(StringUtils.isNotBlank(url)){
//                    String[] tc_Array = tc_str.split(",");//可能同时发送消息到多个群中，如果多个群，id用逗号隔开
//                    for(String tc : tc_Array) {
//                        MongoUtil.sendMsg(reportName + "\n查看地址：" + url + "\n数据时间范围："+startDate+" - " + endDate, tc,"2");
//                    }
//                }else{
//                    logger.error("========ali.describe.susp.event.url:[{}]========",url);
//                }
//                Thread.sleep(3000);//线程睡眠3秒，防止过早释放锁被其它实例再次执行
//            }else{
//                logger.info("======Redisson get lock fail=====:{},ThreadName:{}=======", redisKey,Thread.currentThread().getName());
//            }
//        } catch (InterruptedException e) {
//            logger.info("===========Redisson get lock key:[{}] error:[{}]=======",redisKey,e.getMessage());
//        }finally {
//            if(!getLock){
//                return;
//            }
//            lock.unlock();//释放锁
//            logger.info("========Redisson unlock:[{}]=======",redisKey);
//        }
    }

}
