package com.yabo.system.controller;



import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.system.entity.*;
import com.yabo.system.service.ReportParamConfigService;
import com.yabo.system.service.SystemParamMonthSummaryService;
import com.yabo.system.service.SystemParamStatisticsService;
import com.yabo.util.*;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;

import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import javax.persistence.criteria.Predicate;
import java.text.SimpleDateFormat;
import java.util.*;




@Api(value = "system param statistics", tags = "系统指标统计")
@RestController
@RequestMapping("/systemParamStatistics")
public class SystemParamStatisticsController extends BaseController {


    @Autowired
    private SystemParamStatisticsService systemParamStatisticsService;

    @Autowired
    private ReportParamConfigService reportParamConfigService;

    @Autowired
    private SystemParamMonthSummaryService systemParamMonthSummaryService;


    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${system.api_key}")
    private String systemApiKey;


    // 给python 调用，统计数据入库
    @ApiOperation(value = "统计数据入库")
    @RequestMapping(value = "/insert", method = RequestMethod.POST)
    public Result insert(SystemParamStatisticsEntity entity,String appKey) throws Exception {

        if(!StringUtils.equals("AiOiJKV1QiLCJhbGciOi1NiJ9.eyJpYXQiOjE3MDI3MTI",appKey)){
            return ResultUtil.error(ResponseCodeEnum.INVALID_TOKEN);
        }

        logger.info("---------appKey:{}",appKey);

        if(StringUtils.isEmpty(entity.getUuid()) || StringUtils.isEmpty(entity.getStatisticsTimet()) || ObjectUtils.isEmpty(entity.getNumber()) ){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }

        //查找configId
        ReportParamConfigEntity reportParamConfigEntity = reportParamConfigService.findByUuid(entity.getUuid());
        logger.info("-------------------reportParamConfigEntity:{}", reportParamConfigEntity );

        if(null == reportParamConfigEntity) {
            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        }
        entity.setCreateTime(DateFormateUtil.getTime());
        logger.info("-------------------entity:{}", JSON.toJSONString(entity) );
        systemParamStatisticsService.save(entity);
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    // 给python 调用，统计数据入库
    @ResponseBody
    @ApiOperation(value = "批量统计数据入库")
    @RequestMapping(value = "/batchInsert", method = RequestMethod.POST,produces = "application/json;charset=UTF-8")
    public Result batchInsert(@RequestBody JSONObject jsonObject) throws Exception {
        logger.info("-------------------jsonObject:{}",jsonObject.getString("param"));
        if(ObjectUtils.isEmpty(jsonObject)){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }


        String param = JSON.toJSONString(jsonObject.getJSONArray("param")) ;
        String appKey = jsonObject.getString("appKey");
        logger.info("-------------------systemApiKey:{},param:{}",systemApiKey,param);
        logger.info("-------------------appKey:{}",appKey);
        if(!StringUtils.equals(systemApiKey,appKey)){
            return ResultUtil.error(ResponseCodeEnum.INVALID_TOKEN);
        }
        List<SystemParamStatisticsEntity> list = JSONArray.parseArray(param,SystemParamStatisticsEntity.class);

        if(list.size() == 0) {
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }

        String yesterday = DateUtils.getYesterTime("");

        logger.info("---------------yesterday:{}",yesterday);
        Specification<SystemParamStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("statisticsTime").as(String.class), yesterday));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };

        List<SystemParamStatisticsEntity> checkList  = systemParamStatisticsService.findAll(spec);

        for(SystemParamStatisticsEntity entity:list){
            if(StringUtils.isEmpty(entity.getUuid()) || StringUtils.isEmpty(entity.getStatisticsTimet()) || ObjectUtils.isEmpty(entity.getNumber()) ){
                return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
            }
            boolean insertFlag = true;

            for (SystemParamStatisticsEntity redis : checkList) {
                if (StringUtils.equals(entity.getStatisticsTimet(), redis.getStatisticsTimet()) && StringUtils.equals(entity.getUuid(), redis.getUuid())) {
                    insertFlag = false;
                }
            }
            logger.info("----------insertFlag:{}",insertFlag);
            if(insertFlag) {
                entity.setCreateTime(DateFormateUtil.getTime());
                systemParamStatisticsService.save(entity);
            }
        }
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }


    @ApiOperation(value = "各系统当前月数据指标")
    @RequestMapping(value = "/systemCurrentMonthData", method = RequestMethod.GET)
    public Result systemCurrentMonthData(String year,String month){
        /**
         * 本月数据
         */
        String monthStart = TimeSwitch.getStartOrEndDayOfMonth(0,true);
        logger.info("-----------year:{},month:{}",year,month);
        if(StringUtils.isEmpty(year)) {
            year = monthStart.split("-")[0];
        }
        if(StringUtils.isEmpty(month)) {
            month = monthStart.split("-")[1];
        }
        if(month.length() == 1){
            month = "0" + month;
        }

        String finalYear = year;
        String finalMonth = month;
        logger.info("-----------finalYear:{},finalMonth:{}",year,month);
        Specification<SystemParamMonthSummaryEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("year").as(String.class), finalYear));
            predicates.add(criteriaBuilder.equal(root.get("month").as(String.class), finalMonth));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        List<SystemParamMonthSummaryEntity> monthList =  systemParamMonthSummaryService.findAll(spec);

        /**
         * 上月数据
         */
        String diffYear = "";
        String diffMonth = "";



        if(StringUtils.equals("1",month) || StringUtils.equals("01",month)) {
            diffYear = String.valueOf(Integer.parseInt(year) - 1);
            diffMonth = "12";
        } else {
            diffYear = year;
            diffMonth = String.valueOf(Integer.parseInt(month) - 1);
        }
        if(diffMonth.length() == 1){
            diffMonth = "0" + diffMonth;
        }

        String finalDiffYear = diffYear;
        String finalDiffMonth = diffMonth;
        logger.info("-----------finalDiffYear:{},finalDiffMonth:{}",finalDiffYear,finalDiffMonth);
        Specification<SystemParamMonthSummaryEntity> spec2 = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("year").as(String.class), finalDiffYear));
            predicates.add(criteriaBuilder.equal(root.get("month").as(String.class), finalDiffMonth));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        List<SystemParamMonthSummaryEntity> lastMonthList =  systemParamMonthSummaryService.findAll(spec2);

        List<Map<String,Object>> resultList = new ArrayList<>();

        List<ReportParamConfigEntity> reportParamConfigEntityList = reportParamConfigService.findIsDel(0);

        logger.info("=================reportParamConfigEntityList:{}",JSON.toJSONString( reportParamConfigEntityList));

        for(SystemParamMonthSummaryEntity monthEntity:monthList){
            Map<String,Object> tempMap = new HashMap<>();
            tempMap.put("uuid",monthEntity.getUuid());
            tempMap.put("system",monthEntity.getSystem());
            tempMap.put("param",monthEntity.getParam());
            tempMap.put("year",monthEntity.getYear());
            tempMap.put("month",monthEntity.getMonth());
            tempMap.put("module",monthEntity.getModule());
            tempMap.put("number",monthEntity.getNumber());
            tempMap.put("change",monthEntity.getNumber());
            tempMap.put("description",monthEntity.getDescription());
            if(monthEntity.getNumber() == 0) {
                tempMap.put("changeRatio",0);
            } else{
                tempMap.put("changeRatio",100);
            }



            for(SystemParamMonthSummaryEntity lastMonthEntity:lastMonthList){
                logger.info("-----------lastMonthEntity:{}",JSON.toJSONString(lastMonthEntity));
                if(StringUtils.equals(monthEntity.getUuid(),lastMonthEntity.getUuid())){
                    //本月比上月数量变化
                    tempMap.put("change",monthEntity.getNumber() - lastMonthEntity.getNumber());
                    if(lastMonthEntity.getNumber()!=0){
                        double monthNumber = Double.valueOf(monthEntity.getNumber() );
                        double lastMonthNumber = Double.valueOf(lastMonthEntity.getNumber() );
                        tempMap.put("changeRatio", String.format("%.2f", Math.round( (monthNumber - lastMonthNumber) *10000 ) /100.0 / lastMonthEntity.getNumber()) );
                    } else{
                        if(monthEntity.getNumber() >0) {
                            tempMap.put("changeRatio",100);
                        } else{
                            tempMap.put("changeRatio",0);
                        }

                    }

                }
            }

            resultList.add(tempMap);

        }
        List<Map<String,Object>> resultList2 = resultList;
        for(ReportParamConfigEntity entity:reportParamConfigEntityList){
            boolean isOk = true;
            for(Map<String,Object> resultMap:resultList){
                if(StringUtils.equals(entity.getUuid(),resultMap.get("uuid").toString())){
                    isOk = false;
                    break;
                }
            }
            if(isOk){
                Map<String,Object> tempMap = new HashMap<>();
                tempMap.put("uuid",entity.getUuid());
                tempMap.put("system",entity.getSystem());
                tempMap.put("param",entity.getParam());
                tempMap.put("year", year);
                tempMap.put("month", month);
                tempMap.put("module",entity.getModule());
                tempMap.put("number",0);
                tempMap.put("change",0);
                tempMap.put("description",entity.getDescription());
                tempMap.put("changeRatio",0);

                for(SystemParamMonthSummaryEntity lastMonthEntity:lastMonthList){
                    logger.info("-----------lastMonthEntity:{}",JSON.toJSONString(lastMonthEntity));
                    if(StringUtils.equals(tempMap.get("uuid").toString(),lastMonthEntity.getUuid())){
                        //本月比上月数量变化
                        tempMap.put("change",0 - lastMonthEntity.getNumber());
                        if(lastMonthEntity.getNumber()!=0){
                            double monthNumber = 0;
                            double lastMonthNumber = Double.valueOf(lastMonthEntity.getNumber() );
                            tempMap.put("changeRatio", String.format("%.2f", Math.round( (monthNumber - lastMonthNumber) *10000 ) /100.0 / lastMonthEntity.getNumber()) );
                        } else{
                            tempMap.put("changeRatio",0);
                        }

                    }
                }
                resultList2.add(tempMap);
            }
        }

        //查询实时的指标配置表，显示最新的定义
        List<ReportParamConfigEntity> configList = reportParamConfigService.getAll();
        for(Map<String,Object> tempMap:resultList2){
            for(ReportParamConfigEntity config:configList){
                if(StringUtils.equals(config.getUuid(),tempMap.get("uuid").toString())){
                    tempMap.put("description",config.getDescription());
                }
            }
        }


        return ResultUtil.success(resultList2, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "各系统历史数据指标统计")
    @RequestMapping(value = "/systemHistoryData", method = RequestMethod.GET)
    public Result systemHistoryData(String year){
        String monthStart = TimeSwitch.getStartOrEndDayOfMonth(0,true);
        if(StringUtils.isEmpty(year)) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy");
            Date date = new Date();
            year = simpleDateFormat.format(date);
        }

        String finalYear = year;
        Specification<SystemParamMonthSummaryEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("year").as(String.class), finalYear));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        List<SystemParamMonthSummaryEntity> systemParamMonthSummaryEntityList =  systemParamMonthSummaryService.findAll(spec);
        List<ReportParamConfigEntity> reportParamConfigEntityList = reportParamConfigService.findIsDel(0);
        Map<String,Map<String,Object>> resultMap = new HashMap<>();
        //组装数据
        for(SystemParamMonthSummaryEntity entity:systemParamMonthSummaryEntityList){
            Map<String,Integer> monthMap = new HashMap<>();
            monthMap.put("number",entity.getNumber());
            if(StringUtils.isEmpty(entity.getCorrectBy())){
                monthMap.put("correct",0);
            } else{
                monthMap.put("correct",1);
            }
            if(resultMap.containsKey(entity.getUuid())) {
                Map<String,Object> tempMap = resultMap.get(entity.getUuid());
                tempMap.put(entity.getMonth(),monthMap);
            } else {
                Map<String,Object> tempMap = new HashMap<>();
                tempMap.put("system",entity.getSystem());
                tempMap.put("module",entity.getModule());
                tempMap.put("param",entity.getParam());
                tempMap.put(entity.getMonth(),monthMap);
                tempMap.put("description",entity.getDescription());
                tempMap.put("uuid",entity.getUuid());
                tempMap.put("year",entity.getYear());

                resultMap.put(entity.getUuid(),tempMap);
            }
        }
        List<Map<String,Object>> resultList = new ArrayList<>();
        for(Map.Entry<String,Map<String,Object>> entry:resultMap.entrySet()){
            resultList.add(entry.getValue());
        }
        List<Map<String,Object>> resultList2 = resultList;

        for(ReportParamConfigEntity entity:reportParamConfigEntityList){
            boolean isOk = true;
            for(Map<String,Object> resultMap2:resultList){
                if(StringUtils.equals(entity.getUuid(),resultMap2.get("uuid").toString())){
                    isOk = false;
                    break;
                }
            }
            if(isOk){
                Map<String,Integer> monthMap = new HashMap<>();
                monthMap.put("number",0);
                monthMap.put("correct",0);

                Map<String,Object> tempMap = new HashMap<>();
                tempMap.put("uuid",entity.getUuid());
                tempMap.put("system",entity.getSystem());
                tempMap.put("param",entity.getParam());
                tempMap.put("year", year);
                tempMap.put("month", 0);
                tempMap.put("module",entity.getModule());
                tempMap.put("number",0);
                tempMap.put("correct",0);
                tempMap.put("description",entity.getDescription());
                tempMap.put(monthStart.split("-")[1],monthMap);
                resultList2.add(tempMap);
            }
        }

        //查询实时的指标配置表，显示最新的定义
        List<ReportParamConfigEntity> configList = reportParamConfigService.getAll();
        for(Map<String,Object> tempMap:resultList2){
            for(ReportParamConfigEntity config:configList){
                if(StringUtils.equals(config.getUuid(),tempMap.get("uuid").toString())){
                    tempMap.put("description",config.getDescription());
                }
            }
        }



        return ResultUtil.success(resultList, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "数据修正")
    @RequestMapping(value = "/dataCorrect", method = RequestMethod.POST)
    public Result dataCorrect(String uuid,String year,String month,int number) throws Exception {

        if(ObjectUtils.isEmpty(number) || StringUtils.isEmpty(uuid) || StringUtils.isEmpty(year) || StringUtils.isEmpty(month)){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        Optional<UserEntity> user = getUser();
        SystemParamMonthSummaryEntity entity = systemParamMonthSummaryService.findByUuidAndDate(uuid, year, month);
        logger.info("--------entity:{}",entity);
//        Optional<UserEntity> user = getUser();
        if(null == entity) {
            //插入新数据
            SystemParamMonthSummaryEntity entity1 = systemParamMonthSummaryService.findByUuid(uuid);
            SystemParamMonthSummaryEntity entity2 = new SystemParamMonthSummaryEntity();
            entity2.setYear(year);
            entity2.setMonth(month);
            entity2.setNumber(number);
            entity2.setCorrectBy(user.get().getName());
            entity2.setUpdateTime(DateFormateUtil.getTime());
            entity2.setSystem(entity1.getSystem());
            entity2.setModule(entity1.getModule());
            entity2.setParam(entity1.getParam());
            entity2.setDescription(entity1.getDescription());
            entity2.setUuid(entity1.getUuid());
            systemParamMonthSummaryService.save(entity2);
//            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        } else{
            entity.setNumber(number);
            entity.setCorrectBy(user.get().getName());
            entity.setUpdateTime(DateFormateUtil.getTime());
            logger.info("--------entity2:{}",entity);
            systemParamMonthSummaryService.save(entity);
        }


        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }


    @ApiOperation(value = "获取年份")
    @RequestMapping(value = "/getYear", method = RequestMethod.GET)
    public Result getYear() throws Exception {

        List<String> entity = systemParamMonthSummaryService.getYearList();

        return ResultUtil.success(entity, ResponseCodeEnum.SUCCESS);
    }





}
