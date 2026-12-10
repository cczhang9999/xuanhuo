package com.yabo.system.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.exception.BusinessException;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.pagemodel.ProcessOverTimeModel;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.entity.YunProcessStatisticsEntity;
import com.yabo.system.service.SensitiveWordsService;
import com.yabo.system.service.YunProcessStatisticsService;
import com.yabo.util.*;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jodd.util.ObjectUtil;
import org.activiti.bpmn.model.*;
import org.activiti.editor.language.json.converter.BpmnJsonConverter;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.Model;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.web.PageableDefault;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.persistence.criteria.Predicate;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;


@Api(value = "order statistics", tags = "运维流程统计")
@RestController
@RequestMapping("/orderStatistics")
public class OrderStatisticsController extends BaseController {

    @Autowired
    private ActLogService actLogService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private FormService formService;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private YunProcessStatisticsService yunProcessStatisticsService;

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    public Map<String,List<YunProcessStatisticsEntity>> getActLogByData2(){
        Map<String,List<YunProcessStatisticsEntity>> resultMap;
        List<YunProcessStatisticsEntity> lastWeekActLogs;
        List<YunProcessStatisticsEntity> weekActLogs;
        List<YunProcessStatisticsEntity> lastMonthActLogs;
        List<YunProcessStatisticsEntity> monthActLogs;

        //运维审批组（周）
        String weekStart = TimeSwitch.getStartOrEndDayOfWeek(0,true);
        String weekEnd = TimeSwitch.getStartOrEndDayOfWeek(0,false);
        String lastWeekStart = TimeSwitch.getStartOrEndDayOfWeek(-1,true);
        String lastWeekEnd = TimeSwitch.getStartOrEndDayOfWeek(-1,false);

        String monthStart = TimeSwitch.getStartOrEndDayOfMonth(0,true);
        String monthEnd = TimeSwitch.getStartOrEndDayOfMonth(0,false);
        String lastMonthStart = TimeSwitch.getStartOrEndDayOfMonth(-1,true);
        String lastMonthEnd = TimeSwitch.getStartOrEndDayOfMonth(-1,false);






        //上周流程

        if(redisTemplate.opsForValue().get("act_log_last_week_new") != null){
            lastWeekActLogs = JSON.parseArray(redisTemplate.opsForValue().get("act_log_last_week_new"), YunProcessStatisticsEntity.class);
        } else{
            Specification<YunProcessStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.between(root.get("applyTime").as(String.class), lastWeekStart , lastWeekEnd));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };

            lastWeekActLogs = yunProcessStatisticsService.findAll(spec);
//            lastWeekActLogs = actLogService.findByModelKey("yanFaGongDanShenPi",lastWeekStart,lastWeekEnd);
            redisUtils.setList("act_log_last_week_new",JSONObject.toJSONString(lastWeekActLogs),600);
        }

        //本周流程
//            weekActLogs = redisUtils.getList("act_log_week");
        if(redisTemplate.opsForValue().get("act_log_week_new") != null) {
            weekActLogs = JSON.parseArray(redisTemplate.opsForValue().get("act_log_week_new"), YunProcessStatisticsEntity.class);
        } else{
//            weekActLogs = actLogService.findByModelKey("yanFaGongDanShenPi", weekStart, weekEnd);
            Specification<YunProcessStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.between(root.get("applyTime").as(String.class), weekStart , weekEnd));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };

            weekActLogs = yunProcessStatisticsService.findAll(spec);
            redisUtils.setList("act_log_week_new",JSONObject.toJSONString(weekActLogs),600);
        }
        //上月流程
        if(redisTemplate.opsForValue().get("act_log_last_month_new") != null) {
            lastMonthActLogs = JSON.parseArray(redisTemplate.opsForValue().get("act_log_last_month_new"), YunProcessStatisticsEntity.class);
        } else{
            Specification<YunProcessStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.between(root.get("applyTime").as(String.class), lastMonthStart , lastMonthEnd));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };

            lastMonthActLogs = yunProcessStatisticsService.findAll(spec);
//            lastMonthActLogs = actLogService.findByModelKey("yanFaGongDanShenPi", lastMonthStart, lastMonthEnd);
            redisUtils.setList("act_log_last_month_new",JSONObject.toJSONString(lastMonthActLogs),600);
        }
        //上月流程

        if(redisTemplate.opsForValue().get("act_log_month_new") != null) {
            monthActLogs = JSON.parseArray(redisTemplate.opsForValue().get("act_log_month_new"), YunProcessStatisticsEntity.class);
        } else{
//            monthActLogs = actLogService.findByModelKey("yanFaGongDanShenPi", monthStart, monthEnd);
            Specification<YunProcessStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.between(root.get("applyTime").as(String.class), monthStart , monthEnd));
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            };

            monthActLogs = yunProcessStatisticsService.findAll(spec);
            redisUtils.setList("act_log_month_new",JSONObject.toJSONString(monthActLogs),600);
        }

        resultMap = new HashMap<>();
        resultMap.put("lastWeek",lastWeekActLogs);
        resultMap.put("week",weekActLogs);
        resultMap.put("lastMonth",lastMonthActLogs);
        resultMap.put("month",monthActLogs);

//        String aa = "{\"week\":[],\"month\":[{\"applyTime\":\"2023-12-04 16:05:28\",\"auditDate\":\"2023-12-04 16:31:15\",\"auditName\":\"jswbwin\",\"auditTime\":1,\"category\":\"查询类/日志查询\",\"department\":\"SKG测试部\",\"expectedTime\":\"2023-12-03 16:00:00\",\"id\":\"8ae4386e8c671d62018c6720024d0001\",\"overTime\":1472,\"platform\":\"KM、K站、系统研发部\",\"processInstanceId\":\"f2f92ca2090d499db7f7c35878afacb9\",\"releaseTime\":\"按流程审批进行\",\"title\":\"运维需求工单流程\"}],\"lastMonth\":[{\"applyTime\":\"2023-11-17 16:14:28\",\"category\":\"查询类/日志查询\",\"confirmDate\":\"2023-11-17 16:17:39\",\"confirmName\":\"jshaaland\",\"department\":\"SKG测试部\",\"expectedTime\":\"2023-11-24 00:00:00\",\"id\":\"8ae4386e8c671d62018c672002390000\",\"overTime\":0,\"platform\":\"G站\",\"processInstanceId\":\"f17ef18d8acb40da8c5384590319a315\",\"releaseTime\":\"2023-11-30 00:00:00\",\"title\":\"test\"},{\"applyTime\":\"2023-11-17 16:10:03\",\"auditDate\":\"2023-11-17 16:12:04\",\"auditName\":\"jshaaland\",\"auditTime\":1,\"category\":\"部署类/监控\",\"confirmDate\":\"2023-11-17 16:13:29\",\"confirmName\":\"jshaaland\",\"department\":\"产品部\",\"expectedTime\":\"2023-11-23 16:00:00\",\"id\":\"8ae4386e8c671d62018c672002500002\",\"overTime\":0,\"platform\":\"ZF\",\"processInstanceId\":\"15012b7e3f524ee18e05bd656fb01511\",\"releaseTime\":\"2023-11-30 00:00:00\",\"title\":\"yrdy\"}],\"lastWeek\":[{\"$ref\":\"$.month[0]\"}]}";
//        Map<String,List<YunProcessStatisticsEntity>> map = JSONObject.parseObject(aa,Map.class);
//        logger.info("--------------mapmap:{},{}",map, JSON.toJSONString(map.get("month")));
//        List<YunProcessStatisticsEntity> lastWeek = JSONArray.parseArray(map.get("lastWeek").toString(),YunProcessStatisticsEntity.class);
//        List<YunProcessStatisticsEntity> week = JSONArray.parseArray(map.get("week").toString(),YunProcessStatisticsEntity.class);
//
//        List<YunProcessStatisticsEntity> lastMonth = JSONArray.parseArray(map.get("lastMonth").toString(),YunProcessStatisticsEntity.class);
//        List<YunProcessStatisticsEntity> month = JSONArray.parseArray(map.get("month").toString(),YunProcessStatisticsEntity.class);
//
//        resultMap.put("lastWeek",lastWeek);
//        resultMap.put("week",week);
//        resultMap.put("lastMonth",lastMonth);
//        resultMap.put("month",month);


        logger.info("---------------resultMap222:{}", JSON.toJSONString(resultMap) );
        return resultMap;
    }

    public Map<String,List<ActLogEntity>> getActLogByData(){
        Map<String,List<ActLogEntity>> resultMap;
        List<ActLogEntity> lastWeekActLogs;
        List<ActLogEntity> weekActLogs;
        List<ActLogEntity> lastMonthActLogs;
        List<ActLogEntity> monthActLogs;
        //先查缓存，再查数据库
//        resultMap = redisUtils.getObject("act_log_order_statistics2");
//        logger.info("-------------------------redis:{}",resultMap);
//        if(ObjectUtils.isEmpty(resultMap) || resultMap.size() == 0){
            //运维审批组（周）
            String weekStart = TimeSwitch.getStartOrEndDayOfWeek(0,true);
            String weekEnd = TimeSwitch.getStartOrEndDayOfWeek(0,false);
            String lastWeekStart = TimeSwitch.getStartOrEndDayOfWeek(-1,true);
            String lastWeekEnd = TimeSwitch.getStartOrEndDayOfWeek(-1,false);

            String monthStart = TimeSwitch.getStartOrEndDayOfMonth(0,true);
            String monthEnd = TimeSwitch.getStartOrEndDayOfMonth(0,false);
            String lastMonthStart = TimeSwitch.getStartOrEndDayOfMonth(-1,true);
            String lastMonthEnd = TimeSwitch.getStartOrEndDayOfMonth(-1,false);



            //上周流程

            if(redisTemplate.opsForValue().get("act_log_last_week") != null){
                lastWeekActLogs = JSON.parseArray(redisTemplate.opsForValue().get("act_log_last_week"), ActLogEntity.class);
            } else{
                lastWeekActLogs = actLogService.findByModelKey("yanFaGongDanShenPi",lastWeekStart,lastWeekEnd);
                redisUtils.setList("act_log_last_week",JSONObject.toJSONString(lastWeekActLogs),600);
            }

            //本周流程
//            weekActLogs = redisUtils.getList("act_log_week");
            if(redisTemplate.opsForValue().get("act_log_week") != null) {
                weekActLogs = JSON.parseArray(redisTemplate.opsForValue().get("act_log_week"), ActLogEntity.class);
            } else{
                weekActLogs = actLogService.findByModelKey("yanFaGongDanShenPi", weekStart, weekEnd);
                redisUtils.setList("act_log_week",JSONObject.toJSONString(weekActLogs),600);
            }
            //上月流程
            if(redisTemplate.opsForValue().get("act_log_last_month") != null) {
                lastMonthActLogs = JSON.parseArray(redisTemplate.opsForValue().get("act_log_last_month"), ActLogEntity.class);
            } else{
                lastMonthActLogs = actLogService.findByModelKey("yanFaGongDanShenPi", lastMonthStart, lastMonthEnd);
                redisUtils.setList("act_log_last_month",JSONObject.toJSONString(lastMonthActLogs),600);
            }
            //上月流程

            if(redisTemplate.opsForValue().get("act_log_month") != null) {
                monthActLogs = JSON.parseArray(redisTemplate.opsForValue().get("act_log_month"), ActLogEntity.class);
            } else{
                monthActLogs = actLogService.findByModelKey("yanFaGongDanShenPi", monthStart, monthEnd);
                redisUtils.setList("act_log_month",JSONObject.toJSONString(monthActLogs),600);
            }

            resultMap = new HashMap<>();
            resultMap.put("lastWeek",lastWeekActLogs);
            resultMap.put("week",weekActLogs);
            resultMap.put("lastMonth",lastMonthActLogs);
            resultMap.put("month",monthActLogs);
//            Object resultObject =  JSONObject.parseObject( JSON.toJSONString(resultMap));
//            redisUtils.setObject("act_log_order_statistics2",resultMap,60);
//        }
        return resultMap;
    }

    private Map<String,Integer> mapSort(Map<String,Integer> map){
        Map<String,Integer> resultMap = new LinkedHashMap<>();
        if(map.size()==0){
            return resultMap;
        }
        List<Map.Entry<String,Integer>> list = new ArrayList<>(map.entrySet());
        list.sort(Comparator.comparing(Map.Entry::getValue));
        Collections.reverse(list);

        for(Map.Entry<String,Integer> entry: list){
            resultMap.put(entry.getKey(), entry.getValue());
        }
        return resultMap;
    }

    @ApiOperation(value = "分类统计")
    @RequestMapping(value = "/getCategoryStatistics/{category}", method = RequestMethod.GET)
    public Result getCategoryStatistics(@PathVariable(required = true) String category) throws Exception {
        Map<String,Object> processMap = new HashMap<>();


        if(StringUtils.equals("all",category)){

            String node = JSON.toJSONString(getMainAndSubNodesByKey("yanFaGongDanShenPi"));
            Map<String,Object> auditResultMap = new HashMap<>();
            Map<String,Object> confirmResultMap = new HashMap<>();



//            Map<String,List<ActLogEntity>> actLogsMap = getActLogByData();
//            List<ActLogEntity> lastWeekActLogs = actLogsMap.get("lastWeek");
//            List<ActLogEntity> weekActLogs = actLogsMap.get("week");
//            List<ActLogEntity> lastMonthActLogs = actLogsMap.get("lastMonth");
//            List<ActLogEntity> monthActLogs = actLogsMap.get("month");



            Map<String,List<YunProcessStatisticsEntity>> map = getActLogByData2( );
            logger.info("-------------------map:{}",JSON.toJSONString(map));
            List<YunProcessStatisticsEntity> lastWeekActLogs = map.get("lastWeek");
            List<YunProcessStatisticsEntity> weekActLogs = map.get("week");
            List<YunProcessStatisticsEntity> lastMonthActLogs = map.get("lastMonth");
            List<YunProcessStatisticsEntity> monthActLogs = map.get("month");



            //上周流程
//            List<ActLogEntity> lastWeekActLogs = actLogService.findByModelKey("yanFaGongDanShenPi",lastWeekStart,lastWeekEnd);
            Map<String,Object> lastWeekLog = OrderStatisticsUtil.actLogAverageUseTime4(lastWeekActLogs);

            logger.info("----------lastWeekLog:{}",lastWeekLog);

            //本周流程
//            List<ActLogEntity> weekActLogs = actLogService.findByModelKey("yanFaGongDanShenPi",weekStart,weekEnd);
//            List<Object> weekLog = OrderStatisticsUtil.actLogAverageUseTime2(weekActLogs,node);
            Map<String,Object> weekLog = OrderStatisticsUtil.actLogAverageUseTime4(weekActLogs);

            //上月流程
//            List<ActLogEntity> lastMonthActLogs = actLogService.findByModelKey("yanFaGongDanShenPi",lastMonthStart,lastMonthEnd);
//            List<Object> lastMonthLog = OrderStatisticsUtil.actLogAverageUseTime2(lastMonthActLogs,node);
            Map<String,Object> lastMonthLog = OrderStatisticsUtil.actLogAverageUseTime4(lastMonthActLogs);
            logger.info("----------lastMonthLog:{}",lastMonthLog);

            //上月流程
//            List<ActLogEntity> monthActLogs = actLogService.findByModelKey("yanFaGongDanShenPi",monthStart,monthEnd);
//            List<Object> monthLog = OrderStatisticsUtil.actLogAverageUseTime2(monthActLogs,node);
            Map<String,Object> monthLog = OrderStatisticsUtil.actLogAverageUseTime4(monthActLogs);
            logger.info("----------monthLog:{}",lastMonthLog);

            //平台（周）
            Map<String,Integer> platformWeekMap = OrderStatisticsUtil.getProcessCount2(weekActLogs,"platform");

            //排序，从多到少
            Map<String,Integer> platformWeekMapNew = mapSort(platformWeekMap);

            processMap.put("platformWeek",platformWeekMapNew);

            //平台（月）
            Map<String,Integer> platformMonthMap = OrderStatisticsUtil.getProcessCount2(monthActLogs,"platform");

            //排序，从多到少
            Map<String,Integer> platformMonthMapNew = mapSort(platformMonthMap);

            processMap.put("platformMonth",platformMonthMapNew);




            //需求类别（周）
            Map<String,Integer> categoryWeekMap = OrderStatisticsUtil.getProcessCount2(weekActLogs,"category");
//            //排序，从多到少
            Map<String,Integer> categoryWeekMapNew = mapSort(categoryWeekMap);
            processMap.put("categoryWeek",categoryWeekMapNew);
//
//            //需求类别（月）
            Map<String,Integer> categoryMonth = OrderStatisticsUtil.getProcessCount2(monthActLogs,"category");
            //排序，从多到少
            Map<String,Integer> categoryMonthNew = mapSort(categoryMonth);
            processMap.put("categoryMonth",categoryMonthNew);
//
//
//            //运维审批组-审核人（周）
            Map<String,Integer> auditOptWeekMap = OrderStatisticsUtil.getProcessCount2(weekActLogs,"auditOpt");
            logger.info("-----------sss:{}",auditOptWeekMap);
//            //排序，从多到少
            Map<String,Integer> auditOptWeekMapNew = mapSort(auditOptWeekMap);
            if(auditOptWeekMap.size() >0) {
                processMap.put("auditOptWeek",auditOptWeekMapNew);
            }
//
//
//            //运维审批组-审核人（月）
            Map<String,Integer> auditOptMonthMap = OrderStatisticsUtil.getProcessCount2(monthActLogs,"auditOpt");
//            //排序，从多到少
            Map<String,Integer> auditOptMonthMapNew = mapSort(auditOptMonthMap);
            if(auditOptMonthMap.size()>0){
                processMap.put("auditOptMonth",auditOptMonthMapNew);
            }
//
//
//            //运维确认完成 - 完成人（周）
            Map<String,Integer> confirmOptWeekMap = OrderStatisticsUtil.getProcessCount2(weekActLogs,"confirmOpt");
//            //排序，从多到少
            Map<String,Integer> confirmOptWeekMapNew = mapSort(confirmOptWeekMap);

            if(confirmOptWeekMap.size()>0){
                processMap.put("confirmOptWeek",confirmOptWeekMapNew);
            }
//
//            //运维确认完成 - 完成人（月）
            Map<String,Integer> confirmOptMonthMap = OrderStatisticsUtil.getProcessCount2(monthActLogs,"confirmOpt");
            //排序，从多到少
            Map<String,Integer> confirmOptMonthMapNew = mapSort(confirmOptMonthMap);
            if(confirmOptMonthMap.size()>0){
                processMap.put("confirmOptMonth",confirmOptMonthMapNew);
            }

            Map<String,Object> resultMap = OrderStatisticsUtil.makeNodeData2(lastMonthLog,monthLog,weekLog,lastWeekLog);





            processMap.put("auditWeek",resultMap.get("auditWeek"));
            processMap.put("auditMonth",resultMap.get("auditMonth"));
            processMap.put("confirmWeek",resultMap.get("confirmWeek"));
            processMap.put("confirmMonth",resultMap.get("confirmMonth"));


        }

        return ResultUtil.success(processMap, ResponseCodeEnum.GET_SUCCESS);
    }




    /**
     * 统计上周、本周、上月、本月平均用时，超时
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "审批节点用时统计")
    @RequestMapping(value = "/getAuditNodeStatistics", method = RequestMethod.GET)
    public Result getAuditNodeStatistics() throws Exception {







//        String node = JSON.toJSONString(getMainAndSubNodesByKey("yanFaGongDanShenPi"));

        Map<String,Object> auditResultMap = new HashMap<>();
        Map<String,Object> confirmResultMap = new HashMap<>();

        auditResultMap.put("weekAverageTime", 0); //本周平均用时
        auditResultMap.put("weekOver", 0);   //本周超时
        auditResultMap.put("weekAuditRatio", 0); //审批效率
        auditResultMap.put("weekOverRatio", 0); //本周比上周提升的超时率

        confirmResultMap.put("weekAverageTime", 0);
        confirmResultMap.put("weekOver", 0);
        confirmResultMap.put("weekAuditRatio", 0);
        confirmResultMap.put("weekOverRatio", 0); //本周比上周提升的超时率

        auditResultMap.put("lastWeekAverageTime", 0); //本周平均用时
        auditResultMap.put("lastWeekOver", 0);   //本周超时
        confirmResultMap.put("lastWeekAverageTime", 0);
        confirmResultMap.put("lastWeekOver", 0);

        auditResultMap.put("monthAverageTime", 0);
        auditResultMap.put("monthOver", 0);   //本月超时
        auditResultMap.put("monthAuditRatio", 0); //审批效率
        auditResultMap.put("monthOverRatio", 0); //本月比上月提升的超时率

        confirmResultMap.put("monthAverageTime", 0);
        confirmResultMap.put("monthOver", 0);
        confirmResultMap.put("monthAuditRatio", 0); //审批效率
        confirmResultMap.put("monthOverRatio", 0); //本月比上月提升的超时率

        auditResultMap.put("lasMonthAverageTime", 0);
        auditResultMap.put("lasMonthOver", 0);
        confirmResultMap.put("lasMonthAverageTime", 0);
        confirmResultMap.put("lasMonthOver", 0);






        Map<String,List<YunProcessStatisticsEntity>> map = getActLogByData2( );
        logger.info("-------------------map:{}",JSON.toJSONString(map));
        List<YunProcessStatisticsEntity> lastWeekActLogs = map.get("lastWeek");
        List<YunProcessStatisticsEntity> weekActLogs = map.get("week");
        List<YunProcessStatisticsEntity> lastMonthActLogs = map.get("lastMonth");
        List<YunProcessStatisticsEntity> monthActLogs = map.get("month");
//
//
//
//        //上周流程
//        OrderStatisticsUtil.actLogAverageUseTime(lastWeekActLogs,node,"lastWeek",auditResultMap,confirmResultMap);
//
//        //本周流程
//        OrderStatisticsUtil.actLogAverageUseTime(weekActLogs,node,"week",auditResultMap,confirmResultMap);
//
//        //上月流程
//        OrderStatisticsUtil.actLogAverageUseTime(lastMonthActLogs,node,"lastMonth",auditResultMap,confirmResultMap);
//
//        //本月流程;
//        OrderStatisticsUtil.actLogAverageUseTime(monthActLogs,node,"month",auditResultMap,confirmResultMap);
//
//        System.out.println("-------------auditResultMap" + JSON.toJSONString(auditResultMap));
//
//        System.out.println("-------------confirmResultMap" + JSON.toJSONString(confirmResultMap));
//
//
//
//
//
//
//


        OrderStatisticsUtil.actLogAverageUseTime3(lastWeekActLogs,"lastWeek",auditResultMap,confirmResultMap);
        OrderStatisticsUtil.actLogAverageUseTime3(weekActLogs,"week",auditResultMap,confirmResultMap);
        OrderStatisticsUtil.actLogAverageUseTime3(lastMonthActLogs,"lastMonth",auditResultMap,confirmResultMap);
        OrderStatisticsUtil.actLogAverageUseTime3(monthActLogs,"month",auditResultMap,confirmResultMap);
        Map<String,Object> logMap = new HashMap<>();
        logMap.put("audit",auditResultMap);
        logMap.put("confirm",confirmResultMap);


        return ResultUtil.success(logMap,ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "获取本月/上月超时流程")
    @RequestMapping(value = "/getOverTimeList/{type}", method = RequestMethod.GET)
    public Result getOverTimeList(@PageableDefault(sort = {"startTime"}, size = 10, direction = Sort.Direction.DESC) Pageable pageable,@PathVariable(required = true) String type) throws ParseException {
//        long month = 0;
        List<YunProcessStatisticsEntity> processOverTimeList;
        List<YunProcessStatisticsEntity> resultList = new ArrayList<>();
//        String start = TimeSwitch.getStartOrEndDayOfMonth(month,true) + " 00:00:00";
//        String end = TimeSwitch.getStartOrEndDayOfMonth(month,false) +  " 23:59:59";
//        List<Map<String, String>> processList = actLogService.findByModelKey2("yanFaGongDanShenPi",start,end);
//        List<ProcessOverTimeModel> processOverTimeList = OrderStatisticsUtil.getOverTimeList(processList);

//        Specification<YunProcessStatisticsEntity> spec = (root, query, criteriaBuilder) -> {
//            List<Predicate> predicates = new ArrayList<>();
//            predicates.add(criteriaBuilder.between(root.get("applyTime").as(String.class), start , end));
//            predicates.add(criteriaBuilder.gt(root.get("overTime"),0));
//            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
//        };
//
//        List<YunProcessStatisticsEntity> processOverTimeList = yunProcessStatisticsService.findAll(spec);

        Map<String,List<YunProcessStatisticsEntity>> map = getActLogByData2();

        if(StringUtils.equals("lastMonth",type)){ //上月
            processOverTimeList =  map.get("lastMonth");
        } else {
            processOverTimeList =  map.get("month");
        }
        for(YunProcessStatisticsEntity entity:processOverTimeList){
            if(entity.getOverTime().compareTo(BigDecimal.ZERO) > 0){ //返回超时的
                resultList.add(entity);
            }
        }

        return ResultUtil.success(resultList, ResponseCodeEnum.GET_SUCCESS);
    }

    private Map<String, Object> getMainAndSubNodesByKey(String modelKey) {
        try {
            Model mode = repositoryService.createModelQuery().modelKey(modelKey).singleResult();
            ObjectNode modelNode = null;
            try {
                modelNode = (ObjectNode) new ObjectMapper()
                        .readTree(repositoryService.getModelEditorSource(mode.getId()));
            } catch (IOException e1) {
                e1.printStackTrace();
            }
            BpmnModel bpmnModel = new BpmnJsonConverter().convertToBpmnModel(modelNode);
            Map<String, Object> result = new HashMap<String, Object>();
            List<FlowElement> mainProcesses = new ArrayList<FlowElement>();
            List<Map<String, Object>> subProcesses = new ArrayList<Map<String, Object>>();
            if (bpmnModel != null) {
                Collection<FlowElement> flowElements = bpmnModel.getMainProcess().getFlowElements();
                for (FlowElement e : flowElements) {
                    if ((e instanceof StartEvent || e instanceof UserTask) && !mainProcesses.contains(e)) {
                        mainProcesses.add(e);
                    }
                    if (e instanceof SubProcess) {
                        Map<String, Object> map = new HashMap<String, Object>();
                        List<FlowElement> sub = new ArrayList<FlowElement>();
                        Collection<FlowElement> subFlowElements = ((SubProcess) e).getFlowElements();
                        for (FlowElement ele : subFlowElements) {
                            if ((ele instanceof UserTask) && !sub.contains(ele)) {
                                sub.add(ele);
                            }
                        }
                        sub.sort(Comparator.comparing(FlowElement::getId));
                        map.put("title", e.getName());
                        map.put("nodes", sub);
                        subProcesses.add(map);
                    }
                }
            }
            mainProcesses.sort(Comparator.comparing(FlowElement::getId));
            List<Map<String, Object>> mainNodes = new ArrayList<Map<String, Object>>();
            mainProcesses.forEach(process -> {
//                logger.info("----------------------process{},{}",process,JSON.toJSONString(process));
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("config", false);
                FormEntity form = formService.findByModelKeyAndNodeId(modelKey, process.getId());
                if (form != null) {
                    map.put("config", true);
                }
//                logger.info("----------------------id:{},name:{}",process.getId(),process.getName());
                Map<String,String> processMap = new HashMap<>();
                processMap.put("id",process.getId());
                processMap.put("name",process.getName());
                map.put("node", processMap);
                mainNodes.add(map);
            });
            List<Map<String, Object>> subNodes = new ArrayList<Map<String, Object>>();
            subProcesses.forEach(process -> {
                Map<String, Object> subMap = new HashMap<String, Object>();
                List<Map<String, Object>> subN = new ArrayList<Map<String, Object>>();
                subMap.put("title", process.get("title"));

                ((List<FlowElement>) process.get("nodes")).forEach(node -> {
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("config", false);
                    FormEntity form = formService.findByModelKeyAndNodeId(modelKey, node.getId());
                    if (form != null) {
                        map.put("config", true);
                    }
                    map.put("node", node);
                    subN.add(map);
                });
                subMap.put("nodes", subN);
                subNodes.add(subMap);
            });
            result.put("main", mainNodes);
            result.put("sub", subNodes);
//            logger.info("----------------result:{}", JSON.toJSONString(result));
            return result;
        } catch (Exception ex) {
            logger.error("=============获取模型节点信息失败:" + ex.getMessage());
        }
        throw new BusinessException(ResponseCodeEnum.EXCEPTION_CODE);
    }



}
