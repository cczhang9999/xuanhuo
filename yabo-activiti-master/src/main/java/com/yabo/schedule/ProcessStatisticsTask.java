package com.yabo.schedule;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.vo.CustomPlusPageVO;
import com.yabo.process.vo.QueryHistoryDTO;
import com.yabo.system.entity.SystemParamMonthSummaryEntity;
import com.yabo.system.entity.SystemParamStatisticsEntity;
import com.yabo.system.entity.YunProcessStatisticsEntity;
import com.yabo.system.service.SystemParamMonthSummaryService;
import com.yabo.system.service.SystemParamStatisticsService;
import com.yabo.system.service.YunProcessStatisticsService;
import com.yabo.util.*;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.persistence.criteria.Predicate;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;

@Component
public class ProcessStatisticsTask {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private YunProcessStatisticsService yunProcessStatisticsService;

    @Autowired
    private ActLogService actLogService;

    @Autowired
    private SystemParamStatisticsService systemParamStatisticsService;

    @Autowired
    private SystemParamMonthSummaryService systemParamMonthSummaryService;

    @Autowired
    private ProcessApplyService processApplyService;

    @Autowired
    StringRedisTemplate stringRedisTemplate;


    @Scheduled(cron = "0 0 5 * * ?")
//   @Scheduled(cron = "0/5 * * * * *")
    public void executeEmg() {
        try {
            logger.info("----------------------------自动脚本启动");
            String weekStart = TimeSwitch.getStartOrEndDayOfWeek(0,true);
            String weekEnd = TimeSwitch.getStartOrEndDayOfWeek(0,false);
            String lastWeekStart = TimeSwitch.getStartOrEndDayOfWeek(-1,true);
            String lastWeekEnd = TimeSwitch.getStartOrEndDayOfWeek(-1,false);

            String monthStart = TimeSwitch.getStartOrEndDayOfMonth(0,true);
            String monthEnd = TimeSwitch.getStartOrEndDayOfMonth(0,false);
            String lastMonthStart = TimeSwitch.getStartOrEndDayOfMonth(-1,true);
            String lastMonthEnd = TimeSwitch.getStartOrEndDayOfMonth(-1,false);

            String yesterdayStart = DateUtils.getYesterTime(" 00:00:00");
            String yesterdayEnd = DateUtils.getYesterTime(" 23:59:59");
            Specification<YunProcessStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.between(root.get("applyTime").as(String.class), lastMonthStart , monthEnd));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };
           List<YunProcessStatisticsEntity> entityList = yunProcessStatisticsService.findAll(spec);
           List<Map<String, String>> actLogList;
           logger.info("------------------entityList:{}",entityList);
           if(entityList.size() == 0){ //如果数据库数据为空，全量统计（统计上月到昨天）
               actLogList  = actLogService.findByModelKey2("yanFaGongDanShenPi",lastMonthStart,yesterdayEnd);


           } else{//增量统计（统计昨天）
               actLogList  = actLogService.findByModelKey2("yanFaGongDanShenPi",yesterdayStart,yesterdayEnd);
//               actLogList  = actLogService.findByModelKey2("yanFaGongDanShenPi",yesterdayStart,yesterdayEnd);
           }

           List<YunProcessStatisticsEntity> processOverTimeList = OrderStatisticsUtil.getOverTimeList2(actLogList);
           logger.info("processOverTimeList:{}", JSON.toJSONString(processOverTimeList) );
           for(YunProcessStatisticsEntity saveData:processOverTimeList){
               boolean insertFlag = true;
               logger.info("-----------------------insertFlag:{}",insertFlag);
               for(YunProcessStatisticsEntity entity:entityList){
                   if(StringUtils.equals(saveData.getProcessInstanceId(),entity.getProcessInstanceId())) {
                       insertFlag = false;
                       logger.info("-----------------------insertFlag2:{}",insertFlag);
                   }
               }
               logger.info("-----------------------insertFlag3:{}",insertFlag);
               if(insertFlag){
                   yunProcessStatisticsService.save(saveData);
               }

           }

        }catch(Exception e) {

        }
    }

    //按月统计各系统指标数据
    @Scheduled(cron = "0 0 5 * * ?")
//    @Scheduled(cron = "0/5 * * * * *")
    public void executeMonthStatistics() throws ParseException {
        //redis加锁
        String redisKey = "win_param_month_statistics2";
        String redisData = stringRedisTemplate.opsForValue().get(redisKey);
        if(null != redisData){ //已经加上锁了
            logger.info("-----------------按月统计各系统指标数据已被加锁，放弃执行。redisData：{}",redisData);
        } else {
            stringRedisTemplate.opsForValue().set(redisKey, "locked", Duration.ofHours(1));
            logger.info("-----------------按月统计各系统指标数据开始运行：{}",stringRedisTemplate.opsForValue().get(redisKey));
            String yesterday = DateUtils.getYesterTime("");
            String lastMonth = TimeSwitch.getStartOrEndDayOfMonth(-1, true);
            logger.info("-------------------按月统计各系统指标数据 lastMonth:{},{},{}", lastMonth,yesterday.split("-")[0],yesterday.split("-")[1]);
            Specification<SystemParamMonthSummaryEntity> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("year").as(String.class),yesterday.split("-")[0]));
                predicates.add(criteriaBuilder.equal(root.get("month").as(String.class), yesterday.split("-")[1]));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };

            List<Map<String, String>> list = systemParamStatisticsService.findByTime(yesterday, yesterday);


            logger.info("---------------list:{}", list);

            Map<String, List<Map<String, Object>>> dateMap = new HashMap<>();


            Map<String, Map<String, Object>> objectMap = new HashMap<>();


            for (Map<String, String> map : list) {

                //拆解统计日期为年、月
                String[] date = map.get("statistics_time").split("-");
                logger.info("---------------date:{},{}", date, map.get("statistics_time"));

                String index = date[0] + date[1];

                Map<String, Object> tempMap = new HashMap<>();
                tempMap.put("uuid", map.get("uuid"));
                tempMap.put("system", map.get("system_platform"));
                tempMap.put("module", map.get("module"));
                tempMap.put("param", map.get("param"));
                tempMap.put("description", map.get("description"));
                tempMap.put("number", Integer.parseInt(map.get("number")));
                tempMap.put("statisticsTime", map.get("statistics_time"));
                tempMap.put("year", date[0]);
                tempMap.put("month", date[1]);
                tempMap.put("metricType", map.get("metric_type"));
                List<Map<String, Object>> tempList = new ArrayList<>();
                if (dateMap.containsKey(index)) {
                    tempList = dateMap.get(index);
                }
                tempList.add(tempMap);
                dateMap.put(index, tempList);
            }


            logger.info("------------dateMap:{}", dateMap);

            for (Map.Entry<String, List<Map<String, Object>>> entry : dateMap.entrySet()) {
                logger.info("--------entry:{}", entry.getValue());

                for (Map<String, Object> map : entry.getValue()) {
                    String index = entry.getKey() + map.get("uuid");
                    if (objectMap.containsKey(index)) {
                        Map<String, Object> tempMap = objectMap.get(index);

                        if (StringUtils.equals("total", map.get("metricType").toString())) { //存量，用最新日期的数量替换之前的数量
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyy-MM-dd");
                            Date date = simpleDateFormat.parse(tempMap.get("statisticsTime").toString());
                            long statisticsTimeUnix = date.getTime();
                            Date date2 = simpleDateFormat.parse(map.get("statisticsTime").toString());
                            long statisticsTimeUnix2 = date2.getTime();
                            if (statisticsTimeUnix2 > statisticsTimeUnix) {
                                tempMap.put("number", Integer.parseInt(map.get("number").toString()));
                            }
                        } else { // 增量，直接相加
                            int number = Integer.parseInt(tempMap.get("number").toString()) + Integer.parseInt(map.get("number").toString());
                            tempMap.put("number", number);
                        }

                    } else {
                        Map<String, Object> tempMap = new HashMap<>();
                        tempMap.put("uuid", map.get("uuid"));
                        tempMap.put("system", map.get("system"));
                        tempMap.put("module", map.get("module"));
                        tempMap.put("param", map.get("param"));
                        tempMap.put("description", map.get("description"));
                        tempMap.put("number", Integer.parseInt(map.get("number").toString()));
                        tempMap.put("statisticsTime", map.get("statisticsTime"));
                        tempMap.put("year", map.get("year"));
                        tempMap.put("month", map.get("month"));
                        tempMap.put("metricType", map.get("metricType"));
                        objectMap.put(index, tempMap);
                    }
                }

            }

            logger.info("------------objectMap:{}", objectMap);

            List<SystemParamMonthSummaryEntity> systemParamMonthSummaryEntityList = systemParamMonthSummaryService.findAll(spec);


            logger.info("--------------------systemParamMonthSummaryEntityList:{}", JSON.toJSONString(systemParamMonthSummaryEntityList));


            for (Map.Entry<String, Map<String, Object>> entry : objectMap.entrySet()) {
                logger.info("--------------entry.getValue():{}", entry.getValue());
                SystemParamMonthSummaryEntity saveEntity = new SystemParamMonthSummaryEntity();
                saveEntity.setSystem((String) entry.getValue().get("system"));
                saveEntity.setModule((String) entry.getValue().get("module"));
                saveEntity.setParam((String) entry.getValue().get("param"));
                saveEntity.setDescription((String) entry.getValue().get("description"));
                saveEntity.setYear((String) entry.getValue().get("year"));
                saveEntity.setMonth((String) entry.getValue().get("month"));
                saveEntity.setNumber(Integer.parseInt(entry.getValue().get("number").toString()));
                saveEntity.setUpdateTime(DateFormateUtil.getTime());
                saveEntity.setUuid(entry.getValue().get("uuid").toString());
                for (SystemParamMonthSummaryEntity entity2 : systemParamMonthSummaryEntityList) {
//                    logger.info("---------------------------------------entity00:{}", JSON.toJSONString(entity2));
                    if (StringUtils.equals(entry.getValue().get("uuid").toString(), entity2.getUuid()) &&
                            StringUtils.equals(entry.getValue().get("year").toString(), entity2.getYear()) &&
                            StringUtils.equals(entry.getValue().get("month").toString(), entity2.getMonth())) {
                        saveEntity.setId(entity2.getId());
                        if (StringUtils.equals("gap", entry.getValue().get("metricType").toString())) {
                            saveEntity.setNumber(entity2.getNumber() + Integer.parseInt(entry.getValue().get("number").toString()));
                            logger.info("-------------------11111",saveEntity.getNumber());
                        }

                    }
                }
                logger.info("---------------------------------------saveEntity:{}", JSON.toJSONString(saveEntity));
                systemParamMonthSummaryService.save(saveEntity);
            }
        }

//        logger.info("--------------resultList:{}",resultList);

    }

    //统计服务器上线工单总数
    @Scheduled(cron = "0 0 4 * * ?")
//    @Scheduled(cron = "0/5 * * * * *")
    public void executeServerOnlineOrder() throws ParseException {
        //redis加锁
        String redisKey = "win_ServerOnlineOrder";
        String redisData = stringRedisTemplate.opsForValue().get(redisKey);
        if(null != redisData){ //已经加上锁了
            logger.info("-----------------统计服务器上线工单总数已被加锁，放弃执行。redisData：{}",redisData);
        } else {
            logger.info("-----------------统计服务器上线工单总数开始运行");
            stringRedisTemplate.opsForValue().set(redisKey, "locked", Duration.ofHours(1));
            //统计昨天的服务器上线流程
            String uuid = "oa-server-online_order";
            String uuid2 = "oa-server-online_server";
            String yesterday = DateUtils.getYesterTime("");
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date yesterdayStart = simpleDateFormat.parse(yesterday + " 00:00:00");
            Date yesterdayEnd = simpleDateFormat.parse(yesterday + " 23:59:59");
            List<ProcessApplyEntity> entities = processApplyService.selectProcessApplyTypeApplyTimeSort("serverOnlineProcess", yesterdayStart, yesterdayEnd);


            //统计服务器上线工单服务器数量
            int serverNumber = 0;
            for (ProcessApplyEntity applyEntity : entities) {
                String detail = applyEntity.getDetail();
                JSONArray jsonArray = JSONArray.parseArray(detail);
                JSONArray jsonArray2 = JSONArray.parseArray(jsonArray.get(0).toString());
                logger.info("-------------detail:{}", JSON.toJSONString(jsonArray2));
                for (Object obj : jsonArray2) {
                    Map<String, Object> map = JSONObject.parseObject(obj.toString(), Map.class);
                    if (null != map.get("children") || StringUtils.isNotEmpty((String) map.get("children"))) {

                        logger.info("-------------map:{}", JSON.toJSONString(map.get("children")));
                        JSONArray jsonArray3 = JSONArray.parseArray(map.get("children").toString());
                        logger.info("-------------jsonArray3:{}", JSON.toJSONString(jsonArray3));

                        if (jsonArray3.size() > 0) {
                            JSONArray jsonArray4 = JSONArray.parseArray(jsonArray3.get(0).toString());
                            logger.info("-------------jsonArray4:{}", JSON.toJSONString(jsonArray4));
                            for (Object obj2 : jsonArray4) {
                                Map<String, Object> map2 = JSONObject.parseObject(obj2.toString(), Map.class);
                                logger.info("-------------map2:{}", JSON.toJSONString(map2));
                                if (StringUtils.equals("number", map2.get("id").toString())) {
                                    serverNumber += Integer.parseInt(map2.get("value").toString());
                                }
                            }

                        }
                    }

                }
            }

            Specification<SystemParamStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("statisticsTime").as(String.class), yesterday));
                predicates.add(criteriaBuilder.equal(root.get("uuid").as(String.class), uuid));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };
            List<SystemParamStatisticsEntity> checkList = systemParamStatisticsService.findAll(spec);

            Specification<SystemParamStatisticsEntity> spec2 = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("statisticsTime").as(String.class), yesterday));
                predicates.add(criteriaBuilder.equal(root.get("uuid").as(String.class), uuid2));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };
            List<SystemParamStatisticsEntity> checkList2 = systemParamStatisticsService.findAll(spec2);

            logger.info("---------checkList2:{}", checkList2);

            logger.info("--------------------------serverNumber:{}", serverNumber);
            if (checkList2.size() == 0) {
                SystemParamStatisticsEntity systemParamStatisticsEntity = new SystemParamStatisticsEntity();
                systemParamStatisticsEntity.setUuid(uuid2);
                systemParamStatisticsEntity.setCreateTime(DateFormateUtil.getTime());
                systemParamStatisticsEntity.setStatisticsTime(yesterday);
                systemParamStatisticsEntity.setNumber(serverNumber);
                systemParamStatisticsEntity.setMetricType("gap");
                systemParamStatisticsService.save(systemParamStatisticsEntity);
            }

            //统计服务器上线工单总数
            if (checkList.size() == 0) {
                SystemParamStatisticsEntity systemParamStatisticsEntity = new SystemParamStatisticsEntity();
                systemParamStatisticsEntity.setUuid(uuid);
                systemParamStatisticsEntity.setCreateTime(DateFormateUtil.getTime());
                systemParamStatisticsEntity.setStatisticsTime(yesterday);
                systemParamStatisticsEntity.setNumber(entities.size());
                systemParamStatisticsEntity.setMetricType("gap");
                systemParamStatisticsService.save(systemParamStatisticsEntity);
            }
        }
    }

    //统计服务器下线工单总数
    @Scheduled(cron = "0 0 4 * * ?")
//    @Scheduled(cron = "0/5 * * * * *")
    public void executeServerOfflineOrder() throws ParseException {
        //redis加锁
        String redisKey = "win_ServerOfflineOrder";
        String redisData = stringRedisTemplate.opsForValue().get(redisKey);
        if(null != redisData){ //已经加上锁了
            logger.info("-----------------统计服务器下线工单数/服务器数已被加锁，放弃执行。redisData：{}",redisData);
        } else {
            logger.info("-----------------统计服务器下线工单数/服务器数开始运行");
            stringRedisTemplate.opsForValue().set(redisKey, "locked", Duration.ofHours(1));
            //统计昨天的服务器上线流程
            String uuid = "oa-server-offline_order";
            String uuid2 = "oa-server-offline_server";
            String yesterday = DateUtils.getYesterTime("");
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date yesterdayStart = simpleDateFormat.parse(yesterday + " 00:00:00");
            Date yesterdayEnd = simpleDateFormat.parse(yesterday + " 23:59:59");
            List<ProcessApplyEntity> entities = processApplyService.selectProcessApplyTypeApplyTimeSort("serviceOfflineProcess", yesterdayStart, yesterdayEnd);
            logger.info("-----------entities:{}:{}", entities.size(), JSON.toJSONString(entities));


            int serverNumber = 0;
            for (ProcessApplyEntity applyEntity : entities) {
                String detail = applyEntity.getDetail();
                JSONArray jsonArray = JSONArray.parseArray(detail);
                JSONArray jsonArray2 = JSONArray.parseArray(jsonArray.get(0).toString());
                logger.info("-------------detail:{}", JSON.toJSONString(jsonArray2));
                for (Object obj : jsonArray2) {
                    Map<String, Object> map = JSONObject.parseObject(obj.toString(), Map.class);
                    if (null != map.get("children") || StringUtils.isNotEmpty((String) map.get("children"))) {

                        logger.info("-------------map:{}", JSON.toJSONString(map.get("children")));
                        JSONArray jsonArray3 = JSONArray.parseArray(map.get("children").toString());
                        logger.info("-------------jsonArray3:{}", JSON.toJSONString(jsonArray3));

                        if (jsonArray3.size() > 0) {
                            JSONArray jsonArray4 = JSONArray.parseArray(jsonArray3.get(0).toString());
                            serverNumber += jsonArray4.size();

                        }
                    }

                }
            }

            Specification<SystemParamStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("statisticsTime").as(String.class), yesterday));
                predicates.add(criteriaBuilder.equal(root.get("uuid").as(String.class), uuid));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };
            List<SystemParamStatisticsEntity> checkList = systemParamStatisticsService.findAll(spec);

            Specification<SystemParamStatisticsEntity> spec2 = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("statisticsTime").as(String.class), yesterday));
                predicates.add(criteriaBuilder.equal(root.get("uuid").as(String.class), uuid2));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };
            List<SystemParamStatisticsEntity> checkList2 = systemParamStatisticsService.findAll(spec2);

            logger.info("---------checkList2:{}", checkList2);

            logger.info("--------------------------serverNumber:{}", serverNumber);
            if (checkList2.size() == 0) {
                SystemParamStatisticsEntity systemParamStatisticsEntity = new SystemParamStatisticsEntity();
                systemParamStatisticsEntity.setUuid(uuid2);
                systemParamStatisticsEntity.setCreateTime(DateFormateUtil.getTime());
                systemParamStatisticsEntity.setStatisticsTime(yesterday);
                systemParamStatisticsEntity.setNumber(serverNumber);
                systemParamStatisticsEntity.setMetricType("gap");
                systemParamStatisticsService.save(systemParamStatisticsEntity);
            }

            if (checkList.size() == 0) {
                SystemParamStatisticsEntity systemParamStatisticsEntity = new SystemParamStatisticsEntity();
                systemParamStatisticsEntity.setUuid(uuid);
                systemParamStatisticsEntity.setCreateTime(DateFormateUtil.getTime());
                systemParamStatisticsEntity.setStatisticsTime(yesterday);
                systemParamStatisticsEntity.setNumber(entities.size());
                systemParamStatisticsEntity.setMetricType("gap");
                systemParamStatisticsService.save(systemParamStatisticsEntity);
            }
        }
    }



    //IDC网络对接需求流程总数
    @Scheduled(cron = "0 0 4 * * ?")
//    @Scheduled(cron = "0/5 * * * * *")
    public void executeServerWhiteningOrder() throws ParseException {
        //redis加锁
        String redisKey = "win_ServerWhiteningOrder";
        String redisData = stringRedisTemplate.opsForValue().get(redisKey);
        if(null != redisData){ //已经加上锁了
            logger.info("-----------------IDC网络对接需求流程总数已被加锁，放弃执行。redisData：{}",redisData);
        } else {
            logger.info("-----------------IDC网络对接需求流程总数开始运行");
            stringRedisTemplate.opsForValue().set(redisKey, "locked", Duration.ofHours(1));
            //统计昨天的IDC网络对接需求流程
            String uuid = "oa-service-whitening_order";

            String yesterday = DateUtils.getYesterTime("");
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date yesterdayStart = simpleDateFormat.parse(yesterday + " 00:00:00");
            Date yesterdayEnd = simpleDateFormat.parse(yesterday + " 23:59:59");
            List<ProcessApplyEntity> entities = processApplyService.selectProcessApplyTypeApplyTimeSort("serviceWhiteningProcess", yesterdayStart, yesterdayEnd);
            logger.info("-----------entities:{}:{}", entities.size(), JSON.toJSONString(entities));
            Specification<SystemParamStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("statisticsTime").as(String.class), yesterday));
                predicates.add(criteriaBuilder.equal(root.get("uuid").as(String.class), uuid));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };
            List<SystemParamStatisticsEntity> checkList = systemParamStatisticsService.findAll(spec);


            if (checkList.size() == 0) {
                SystemParamStatisticsEntity systemParamStatisticsEntity = new SystemParamStatisticsEntity();
                systemParamStatisticsEntity.setUuid(uuid);
                systemParamStatisticsEntity.setCreateTime(DateFormateUtil.getTime());
                systemParamStatisticsEntity.setStatisticsTime(yesterday);
                systemParamStatisticsEntity.setNumber(entities.size());
                systemParamStatisticsEntity.setMetricType("gap");
                systemParamStatisticsService.save(systemParamStatisticsEntity);
            }
        }
    }

    //运维需求工单统计
    @Scheduled(cron = "0 0 4 * * ?")
//    @Scheduled(cron = "0/5 * * * * *")
    public void executeYunweiDemandOrder() throws ParseException {
        //redis加锁
        String redisKey = "win_YunweiDemandOrder";
        String redisData = stringRedisTemplate.opsForValue().get(redisKey);
        if(null != redisData){ //已经加上锁了
            logger.info("-----------------运维需求工单统计已被加锁，放弃执行。redisData：{}",redisData);
        } else {
            logger.info("-----------------运维需求工单统计开始运行");
            stringRedisTemplate.opsForValue().set(redisKey, "locked", Duration.ofHours(1));
            //统计昨天的IDC网络对接需求流程
            String uuid = "oa-yunwei-demand_order";

            String yesterday = DateUtils.getYesterTime("");
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date yesterdayStart = simpleDateFormat.parse(yesterday + " 00:00:00");
            Date yesterdayEnd = simpleDateFormat.parse(yesterday + " 23:59:59");
            List<ProcessApplyEntity> entities = processApplyService.selectProcessApplyTypeApplyTimeSort("yanFaGongDanShenPi", yesterdayStart, yesterdayEnd);
            logger.info("-----------entities:{}:{}", entities.size(), JSON.toJSONString(entities));
            Specification<SystemParamStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("statisticsTime").as(String.class), yesterday));
                predicates.add(criteriaBuilder.equal(root.get("uuid").as(String.class), uuid));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };
            List<SystemParamStatisticsEntity> checkList = systemParamStatisticsService.findAll(spec);


            if (checkList.size() == 0) {
                SystemParamStatisticsEntity systemParamStatisticsEntity = new SystemParamStatisticsEntity();
                systemParamStatisticsEntity.setUuid(uuid);
                systemParamStatisticsEntity.setCreateTime(DateFormateUtil.getTime());
                systemParamStatisticsEntity.setStatisticsTime(yesterday);
                systemParamStatisticsEntity.setNumber(entities.size());
                systemParamStatisticsEntity.setMetricType("gap");
                systemParamStatisticsService.save(systemParamStatisticsEntity);
            }
        }
    }

    //发布工单统计
    @Scheduled(cron = "0 0 4 * * ?")
//    @Scheduled(cron = "0/5 * * * * *")
    public void executePublishOrder() throws ParseException {
        //redis加锁
        String redisKey = "win_PublishOrder";
        String redisData = stringRedisTemplate.opsForValue().get(redisKey);
        if(null != redisData){ //已经加上锁了
            logger.info("-----------------发布工单统计已被加锁，放弃执行。redisData：{}",redisData);
        } else {
            logger.info("-----------------发布工单统计开始运行");
            stringRedisTemplate.opsForValue().set(redisKey, "locked", Duration.ofHours(1));
            //统计昨天的发布工单流程
            String uuid = "publish-history_order";

            String yesterday = DateUtils.getYesterTime("");
            CustomPlusPageVO pageVO = new CustomPlusPageVO();
            pageVO.setSize(1000);
            pageVO.setCurrent(1);

            QueryHistoryDTO dto = new QueryHistoryDTO();
            dto.setPage(pageVO);
            dto.setStartTime(yesterday + " 00:00:00");
            dto.setEndTime(yesterday + " 23:59:59");

            logger.info("-----------dto:{}", dto);
            //调用发布系统，获取pageOa
            String resultMsg = CMDBUtil.postApiValue("publish-new-java", "/publish/history/pageOa", dto);
            logger.info("-----------resultMsg:{}", resultMsg);
            JSONObject object = JSONObject.parseObject(resultMsg);
            if (object.getIntValue("code") == 0) {
                String data = object.getString("data");
                JSONObject dataObject = JSONObject.parseObject(data);
                JSONArray recordArray = JSONArray.parseArray(dataObject.getString("records"));
                logger.info("---------------------recordArray:{}", recordArray.size());


                Specification<SystemParamStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                    List<Predicate> predicates = new ArrayList<>();
                    predicates.add(criteriaBuilder.equal(root.get("statisticsTime").as(String.class), yesterday));
                    predicates.add(criteriaBuilder.equal(root.get("uuid").as(String.class), uuid));
                    return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
                };
                List<SystemParamStatisticsEntity> checkList = systemParamStatisticsService.findAll(spec);


                if (checkList.size() == 0) {
                    SystemParamStatisticsEntity systemParamStatisticsEntity = new SystemParamStatisticsEntity();
                    systemParamStatisticsEntity.setUuid(uuid);
                    systemParamStatisticsEntity.setCreateTime(DateFormateUtil.getTime());
                    systemParamStatisticsEntity.setStatisticsTime(yesterday);
                    systemParamStatisticsEntity.setNumber(recordArray.size());
                    systemParamStatisticsEntity.setMetricType("gap");
                    systemParamStatisticsService.save(systemParamStatisticsEntity);
                    logger.info("--------------------入库成功:{}", systemParamStatisticsEntity);
                }
            }
        }
    }

    //发布回滚统计
    @Scheduled(cron = "0 0 4 * * ?")
//    @Scheduled(cron = "0/5 * * * * *")
    public void executeRollbackOrder() throws ParseException {
        //redis加锁
        String redisKey = "win_RollbackOrder";
        String redisData = stringRedisTemplate.opsForValue().get(redisKey);
        if(null != redisData){ //已经加上锁了
            logger.info("-----------------发布回滚统计已被加锁，放弃执行。redisData：{}",redisData);
        } else {
            logger.info("-----------------发布回滚统计开始运行");
            stringRedisTemplate.opsForValue().set(redisKey, "locked", Duration.ofHours(1));
            //统计昨天的发布工单流程
            String uuid = "oa-rollback_order";
            String yesterday = DateUtils.getYesterTime("");
            //调用发布系统，获取pageOa
            String resultMsg = CMDBUtil.getApiValue("publish-new-java", "/publish/rollback/countByTime?beginTime=" + yesterday + " 00:00:00" + "&endTime=" + yesterday + " 23:59:59");
            logger.info("-----------resultMsg:{}", resultMsg);
            JSONObject object = JSONObject.parseObject(resultMsg);
            if (object.getIntValue("code") == 0) {
                int number = object.getInteger("data");
                Specification<SystemParamStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                    List<Predicate> predicates = new ArrayList<>();
                    predicates.add(criteriaBuilder.equal(root.get("statisticsTime").as(String.class), yesterday));
                    predicates.add(criteriaBuilder.equal(root.get("uuid").as(String.class), uuid));
                    return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
                };
                List<SystemParamStatisticsEntity> checkList = systemParamStatisticsService.findAll(spec);

                if (checkList.size() == 0) {
                    SystemParamStatisticsEntity systemParamStatisticsEntity = new SystemParamStatisticsEntity();
                    systemParamStatisticsEntity.setUuid(uuid);
                    systemParamStatisticsEntity.setCreateTime(DateFormateUtil.getTime());
                    systemParamStatisticsEntity.setStatisticsTime(yesterday);
                    systemParamStatisticsEntity.setNumber(number);
                    systemParamStatisticsEntity.setMetricType("gap");
                    systemParamStatisticsService.save(systemParamStatisticsEntity);
                    logger.info("--------------------入库成功:{}", systemParamStatisticsEntity);
                }
            }
        }
    }




}

