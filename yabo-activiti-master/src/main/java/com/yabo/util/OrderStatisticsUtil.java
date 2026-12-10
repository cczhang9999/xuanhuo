package com.yabo.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.pagemodel.ProcessOverTimeModel;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.YunProcessStatisticsEntity;
import com.yabo.system.service.YunProcessStatisticsService;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xddf.usermodel.HasShapeProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.ObjectUtils;

import javax.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;


/**
 * 订单统计类
 * @author haaland
 *
 */
public class OrderStatisticsUtil {
    private static Logger logger = LoggerFactory.getLogger(OrderStatisticsUtil.class);

    @Autowired
    private static ProcessApplyService processApplyService;


    @Autowired
    private YunProcessStatisticsService yunProcessStatisticsService;



    //组装运维审批组（月），运维审批组（周），运维确认（周），运维确认（月） 数据
    public static Map<String,Object> makeNodeData2(Map<String,Object> lastMonthLog,Map<String,Object> monthActLogs,Map<String,Object> weekLog,Map<String,Object> lastWeekLog){

        Map<String,Object> auditWeekMap = new HashMap<>();
        Map<String,Object> auditMonthMap = new HashMap<>();
        Map<String,Object> confirmWeekMap = new HashMap<>();
        Map<String,Object> confirmMonthMap = new HashMap<>();



        auditMonthMap.put("lastMonthAverageTime",lastMonthLog.get("auditAverageTime") == null ? 0 : lastMonthLog.get("auditAverageTime"));
        auditMonthMap.put("lastMonthWeekOverTimeRatio",lastMonthLog.get("auditOverTimeRatio")== null ? 0 : lastMonthLog.get("auditOverTimeRatio"));


        confirmMonthMap.put("lastMonthAverageTime",lastMonthLog.get("confirmAverageTime")== null ? 0 :lastMonthLog.get("confirmAverageTime"));
        confirmMonthMap.put("lastMonthWeekOverTimeRatio",lastMonthLog.get("confirmOverTimeRatio") == null ? 0 :lastMonthLog.get("confirmOverTimeRatio") );


        auditMonthMap.put("monthAverageTime",monthActLogs.get("auditAverageTime") == null ? 0 :monthActLogs.get("auditAverageTime"));
        auditMonthMap.put("monthOverTimeRatio",monthActLogs.get("auditOverTimeRatio")== null ? 0 :monthActLogs.get("auditOverTimeRatio"));

        confirmMonthMap.put("monthAverageTime",monthActLogs.get("confirmAverageTime")== null ? 0 :monthActLogs.get("confirmAverageTime"));
        confirmMonthMap.put("monthOverTimeRatio",monthActLogs.get("confirmOverTimeRatio")== null ? 0 :monthActLogs.get("confirmOverTimeRatio"));


        auditWeekMap.put("weekAverageTime",weekLog.get("auditAverageTime")== null ? 0 :weekLog.get("auditAverageTime"));
        auditWeekMap.put("weekOverTimeRatio",weekLog.get("auditOverTimeRatio")== null ? 0 :weekLog.get("auditOverTimeRatio"));

        confirmWeekMap.put("weekAverageTime",weekLog.get("confirmAverageTime")== null ? 0 :weekLog.get("confirmAverageTime"));
        confirmWeekMap.put("weekOverTimeRatio",weekLog.get("confirmOverTimeRatio")== null ? 0 :weekLog.get("confirmOverTimeRatio"));




        auditWeekMap.put("lastAverageTime",lastWeekLog.get("auditAverageTime")== null ? 0 :lastWeekLog.get("auditAverageTime"));
        auditWeekMap.put("lastWeekOverTimeRatio",lastWeekLog.get("auditOverTimeRatio")== null ? 0 :lastWeekLog.get("auditOverTimeRatio"));

        confirmWeekMap.put("lastAverageTime",lastWeekLog.get("confirmAverageTime")== null ? 0 :lastWeekLog.get("confirmAverageTime"));
        confirmWeekMap.put("lastWeekOverTimeRatio",lastWeekLog.get("confirmOverTimeRatio")== null ? 0 :lastWeekLog.get("confirmOverTimeRatio"));


        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put("auditWeek",auditWeekMap);
        resultMap.put("auditMonth",auditMonthMap);
        resultMap.put("confirmWeek",confirmWeekMap);
        resultMap.put("confirmMonth",confirmMonthMap);

        logger.info("---------------resultMap:{}",JSON.toJSONString(resultMap));

        return resultMap ;

    }

    //组装运维审批组（月），运维审批组（周），运维确认（周），运维确认（月） 数据
    public static Map<String,Object> makeNodeData(List<Object> lastMonthLog,List<Object> monthActLogs,List<Object> weekLog,List<Object> lastWeekLog){

        Map<String,Object> auditWeekMap = new HashMap<>();
        Map<String,Object> auditMonthMap = new HashMap<>();
        Map<String,Object> confirmWeekMap = new HashMap<>();
        Map<String,Object> confirmMonthMap = new HashMap<>();

//        if(lastMonthLog.size() == 0){
            auditMonthMap.put("lastMonthAverageTime",0);
            auditMonthMap.put("lastMonthWeekOverTimeRatio",0);
            confirmMonthMap.put("lastMonthAverageTime",0);
            confirmMonthMap.put("lastMonthWeekOverTimeRatio",0);
//        }
        for(Object log:lastMonthLog){
            Map<String,Object> map = JSON.parseObject(JSON.toJSONString(log),Map.class);
            logger.info("----------------------map:{}",JSON.toJSONString(map));
            //运维审批组（月）
            if(StringUtils.equals("运维审批组",map.get("name").toString())){
                auditMonthMap.put("lastMonthAverageTime",map.get("averageTime"));
                auditMonthMap.put("lastMonthWeekOverTimeRatio",map.get("overTimeRatio"));
            }
            //运维确认（月）
            if(StringUtils.equals("运维二次确认完成",map.get("name").toString())){
                confirmMonthMap.put("lastMonthAverageTime",map.get("averageTime"));
                confirmMonthMap.put("lastMonthWeekOverTimeRatio",map.get("overTimeRatio"));
            }
        }
//        if(monthActLogs.size() == 0){
            auditMonthMap.put("monthAverageTime",0);
            auditMonthMap.put("monthOverTimeRatio",0);
            confirmMonthMap.put("monthAverageTime",0);
            confirmMonthMap.put("monthOverTimeRatio",0);
//        }
        for(Object log:monthActLogs){
            Map<String,Object> map = JSON.parseObject(JSON.toJSONString(log),Map.class);
            logger.info("----------------------map:{}",JSON.toJSONString(map));
            //运维审批组（月）
            if(StringUtils.equals("运维审批组",map.get("name").toString())){
                auditMonthMap.put("monthAverageTime",map.get("averageTime"));
                auditMonthMap.put("monthOverTimeRatio",map.get("overTimeRatio"));
            }
            //运维审批组（月）
            if( StringUtils.equals("运维二次确认完成",map.get("name").toString())){
                confirmMonthMap.put("monthAverageTime",map.get("averageTime"));
                confirmMonthMap.put("monthOverTimeRatio",map.get("overTimeRatio"));
            }
        }
//        if(weekLog.size() == 0){
            auditWeekMap.put("weekAverageTime",0);
            auditWeekMap.put("weekOverTimeRatio",0);
            confirmWeekMap.put("weekAverageTime",0);
            confirmWeekMap.put("weekOverTimeRatio",0);
//        }
        for(Object log:weekLog){
            Map<String,Object> map = JSON.parseObject(JSON.toJSONString(log),Map.class);
            logger.info("----------------------map:{}",JSON.toJSONString(map));
            if(StringUtils.equals("运维审批组",map.get("name").toString())){ //运维审批组（周）
                auditWeekMap.put("weekAverageTime",map.get("averageTime"));
                auditWeekMap.put("weekOverTimeRatio",map.get("overTimeRatio"));
            }

            if( StringUtils.equals("运维二次确认完成",map.get("name").toString())){ //运维审批组（周）
                confirmWeekMap.put("weekAverageTime",map.get("averageTime"));
                confirmWeekMap.put("weekOverTimeRatio",map.get("overTimeRatio"));
            }
        }
       // if(lastWeekLog.size() == 0 ){
            auditWeekMap.put("lastAverageTime",0);
            auditWeekMap.put("lastWeekOverTimeRatio",0);
            confirmWeekMap.put("lastAverageTime",0);
            confirmWeekMap.put("lastWeekOverTimeRatio",0);
        //}
        for(Object log:lastWeekLog){
            Map<String,Object> map = JSON.parseObject(JSON.toJSONString(log),Map.class);
            logger.info("----------------------map:{}",JSON.toJSONString(map));
            //运维审批组（周）
            if(StringUtils.equals("运维审批组",map.get("name").toString())){
                auditWeekMap.put("lastAverageTime",map.get("averageTime"));
                auditWeekMap.put("lastWeekOverTimeRatio",map.get("overTimeRatio"));
            }
            //运维确认（周）
            if(StringUtils.equals("运维二次确认完成",map.get("name").toString()) ){
                confirmWeekMap.put("lastAverageTime",map.get("averageTime"));
                confirmWeekMap.put("lastWeekOverTimeRatio",map.get("overTimeRatio"));
            }
        }

        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put("auditWeek",auditWeekMap);
        resultMap.put("auditMonth",auditMonthMap);
        resultMap.put("confirmWeek",confirmWeekMap);
        resultMap.put("confirmMonth",confirmMonthMap);

        logger.info("---------------resultMap:{}",JSON.toJSONString(resultMap));

        return resultMap ;

    }


    public static Map<String,String> getReleaseTime(List<ActLogEntity> actLogs){
        Map<String,String> releaseTimeMap = new HashMap<>(); //记录每个流程的用户发起流程申请时指定上线时间或者运维指定的预计完成时间
        String releaseTime = "";
        for(ActLogEntity actLogEntity:actLogs) {
            System.out.println("-----------------------actLogEntity:" + "----" + actLogEntity.getDetail() );
            JSONArray entityArray = JSON.parseArray(actLogEntity.getDetail());
            for (Object entity : entityArray) {
                Map<String, Object> map = JSON.parseObject(entity.toString(), Map.class);
                if (StringUtils.equals("releaseTime", (String) map.get("id"))) {
                    //获取期望完成时间
                    releaseTime = (String) map.get("value");
                    System.out.println("-----------------------releaseTime0:" + releaseTime);
                    releaseTimeMap.put(actLogEntity.getProcessInstanceId(),releaseTime);
                   //releaseTime = "按流程审批进行";

                }
                if (StringUtils.equals("按流程审批进行", releaseTime)) { //用户发起流程时，没有指定期望完成时间
                    //使用运维确认预计完成时间
                    System.out.println("-----------------------运维确定预计完成时间:" + map.get("status") + "|||" + map.get("id"));
                    if (StringUtils.equals("dateTime", (String) map.get("id"))) {
                        releaseTime = (String) map.get("value");
                        releaseTimeMap.put(actLogEntity.getProcessInstanceId(),releaseTime);
                        System.out.println("-----------------------releaseTime1:" + releaseTime);
                        break;
                    }
                }
            }
        }
        return releaseTimeMap;
    }

    public static Map<String,String> getReleaseTime2(List<Map<String,String>> actLogs){
        Map<String,String> releaseTimeMap = new HashMap<>(); //记录每个流程的用户发起流程申请时指定上线时间或者运维指定的预计完成时间
        String releaseTime = "";
        for(Map<String,String> actLogEntity:actLogs) {

            JSONArray entityArray = JSON.parseArray(actLogEntity.get("detail"));
            for (Object entity : entityArray) {
                Map<String, Object> map = JSON.parseObject(entity.toString(), Map.class);
                if (StringUtils.equals("releaseTime", (String) map.get("id"))) {
                    //获取期望完成时间
                    releaseTime = (String) map.get("value");
                    System.out.println("-----------------------releaseTime0:" + releaseTime);
                    releaseTimeMap.put(actLogEntity.get("process_instance_id"),releaseTime);
                    //releaseTime = "按流程审批进行";

                }
                if (StringUtils.equals("按流程审批进行", releaseTime)) { //用户发起流程时，没有指定期望完成时间
                    //使用运维确认预计完成时间
                    System.out.println("-----------------------运维确定预计完成时间:" + map.get("status") + "|||" + map.get("id"));
                    if (StringUtils.equals("dateTime", (String) map.get("id"))) {
                        releaseTime = (String) map.get("value");
                        releaseTimeMap.put(actLogEntity.get("process_instance_id"),releaseTime);
                        System.out.println("-----------------------releaseTime1:" + releaseTime);
                        break;
                    }
                }
            }
        }
        return releaseTimeMap;
    }

    //统计流程数量（按平台，需求类别）
    public static Map<String,Integer> getProcessCount2(List<YunProcessStatisticsEntity> actLogs ,String type ){

        Map<String,Integer> resultMap = new HashMap<>();
        String id = "";
        for(YunProcessStatisticsEntity actLogEntity:actLogs){
            if (StringUtils.equals("platform", type)) { //平台
                String platformStr = actLogEntity.getPlatform();
                String[] platformArr = platformStr.split("、");
                for (String platform : platformArr) {
                    if(StringUtils.isNotEmpty(platform)) {
                        if (resultMap.containsKey(platform)) {
                            resultMap.put(platform, resultMap.get(platform) + 1);
                        } else {
                            resultMap.put(platform, 1);
                        }
                    }
                }

            } else if(StringUtils.equals("category",type)){ //需求类别
                String category = actLogEntity.getCategory();
                if(StringUtils.isNotEmpty(category)) {
                    if (resultMap.containsKey(category)) {
                        resultMap.put(category, resultMap.get(category) + 1);
                    } else {
                        resultMap.put(category, 1);
                    }
                }
            } else if(StringUtils.equals("auditOpt",type)){ //审核人
                String auditOpt = actLogEntity.getAuditName();
                if(StringUtils.isNotEmpty(auditOpt)){
                    if (resultMap.containsKey(auditOpt)) {
                        resultMap.put(auditOpt, resultMap.get(auditOpt) + 1);
                    } else {
                        resultMap.put(auditOpt, 1);
                    }
                }

            } else if(StringUtils.equals("confirmOpt",type)){ //完成人
                String confirmOpt = actLogEntity.getConfirmName();
                if(StringUtils.isNotEmpty(confirmOpt)){
                    if (resultMap.containsKey(confirmOpt)) {
                        resultMap.put(confirmOpt, resultMap.get(confirmOpt) + 1);
                    } else {
                        resultMap.put(confirmOpt, 1);
                    }
                }

            }

        }

        return resultMap;
    }

    //统计流程数量（按平台，需求类别）
    public static Map<String,Integer> getProcessCount(List<ActLogEntity> actLogs ,String type ){

        Map<String,Integer> resultMap = new HashMap<>();
        String id = "";
        for(ActLogEntity actLogEntity:actLogs){
            JSONArray entityArray = JSON.parseArray(actLogEntity.getDetail());
            for (Object entity : entityArray) {
                Map<String, Object> map = JSON.parseObject(entity.toString(), Map.class);
                if (StringUtils.equals("platform", type)) {
//                    id = "toolsOption";
                    if(StringUtils.equals("toolsOption",(String) map.get("id"))) {
                        String platformStr = map.get("value").toString(); //逗号分隔的平台
                        String[] platformArr = platformStr.split("、");
                        for (String platform : platformArr) {
                            if (resultMap.containsKey(platform)) {
                                resultMap.put(platform, resultMap.get(platform) + 1);
                            } else {
                                resultMap.put(platform, 1);
                            }
                        }
                    }
                } else if(StringUtils.equals("category",type)){
                    //id = "demand";
                    if(StringUtils.equals("demand",(String) map.get("id"))) {
                        String category = map.get("value").toString(); //逗号分隔的平台
                        if (resultMap.containsKey(category)) {
                            resultMap.put(category, resultMap.get(category) + 1);
                        } else {
                            resultMap.put(category, 1);
                        }
                    }
                }
//                if(StringUtils.equals(id,(String) map.get("id"))){
//                    String platformStr = map.get("value").toString(); //逗号分隔的平台
//                    String[] platformArr = platformStr.split("、");
//                    for (String platform : platformArr) {
//                        if (resultMap.containsKey(platform)) {
//                            resultMap.put(platform, resultMap.get(platform) + 1);
//                        } else {
//                            resultMap.put(platform, 1);
//                        }
//                    }
//                }
            }
        }

        return resultMap;
    }

    //统计流程数量（按审核人）
    public static Map<String,Integer> getProcessCountByOpt(List<ActLogEntity> actLogs ,String type ){

        Map<String,Integer> resultMap = new HashMap<>();
        String id = "";
        String auditName = "运维审批组";
        String confirmName = "运维二次确认完成";

        for(ActLogEntity actLogEntity:actLogs){
            String userName = "";
            JSONArray entityArray = JSON.parseArray(actLogEntity.getDetail());
            for (Object entity : entityArray) {
                Map<String, Object> map = JSON.parseObject(entity.toString(), Map.class);
                if (StringUtils.equals("auditOpt", type)) {
                    if(!StringUtils.isEmpty((String) map.get("status")) && (StringUtils.equals(auditName,(String) map.get("status"))) ){
                        userName = actLogEntity.getUserName();
                    }
                } else if(StringUtils.equals("confirmOpt",type)){
                    if(!StringUtils.isEmpty((String) map.get("status")) && (StringUtils.equals(confirmName,(String) map.get("status"))) ){
                        userName = actLogEntity.getUserName();
                    }
                }
            }
            if(!StringUtils.isEmpty(userName)){
                if (resultMap.containsKey(userName)) {
                    resultMap.put(userName, resultMap.get(userName) + 1);
                } else {
                    resultMap.put(userName, 1);
                }
            }

        }

        return resultMap;
    }


    public static List<Object> actLogAverageUseTime2(List<ActLogEntity> actLogs, String nodeStr) throws ParseException {

//        String aa = "{\"sub\":[],\"main\":[{\"node\":{\"name\":\"自动查询购买证书结果\",\"id\":\"node10\"},\"config\":true},{\"node\":{\"name\":\"自动配置WAF\",\"id\":\"node11\"},\"config\":true},{\"node\":{\"name\":\"自动购买域名\",\"id\":\"node3\"},\"config\":true},{\"node\":{\"name\":\"自动配置cdn\",\"id\":\"node4\"},\"config\":true},{\"node\":{\"name\":\"自动配置预案系统\",\"id\":\"node5\"},\"config\":true},{\"node\":{\"name\":\"自动调用gitlab\",\"id\":\"node6\"},\"config\":true},{\"node\":{\"name\":\"自动调用jenkins完成配置\",\"id\":\"node7\"},\"config\":true},{\"node\":{\"name\":\"自动解析DNS\",\"id\":\"node8\"},\"config\":true},{\"node\":{\"name\":\"购买证书\",\"id\":\"node9\"},\"config\":true},{\"node\":{\"name\":\"检测域名是否可用\",\"id\":\"sid-47297329-D0EA-4490-AF46-64A1D0FDAECF\"},\"config\":true},{\"node\":{\"name\":\"域名组审批\",\"id\":\"sid-6DC7261E-49E2-4192-836E-762E6FE02F67\"},\"config\":true},{\"node\":{\"name\":\"验收\",\"id\":\"sid-72D63635-35E5-4F16-85BB-C12E5945F629\"},\"config\":true},{\"node\":{\"name\":\"自动查询jenkins发布情况\",\"id\":\"sid-89FEF498-46BA-4AFF-87DC-04968C107ABA\"},\"config\":true},{\"node\":{\"name\":\"自动查询购买结果\",\"id\":\"sid-F2CE48C5-28AD-4864-B811-28C5976F03E4\"},\"config\":true},{\"node\":{\"name\":\"开始\",\"id\":\"startEvent\"},\"config\":true}]}";
        JSONObject nodeObject = JSONObject.parseObject(nodeStr);
        JSONArray nodeArray = JSONArray.parseArray(nodeObject.getString("main"));


        Date operateTime = null;

        Map<String, Double> timeMap = new HashMap<>();
        Map<String, Object> nodeMaps = new HashMap<>();
        Map<String, Integer> nodeCountMap = new HashMap<>();
        List<Object> nodeList = new ArrayList<>();
        double number = 0;
        String nodeKey = "";
        String releaseTime = "";
        String auditName = "运维审批组"; //部门主管审批  运维审批组
        String confirmName = "运维二次确认完成";//运维收到需求判断是否需要运维审批组审批 ，运维再次确认完成

        Map<String, BigDecimal> auditTimeMap = new HashMap<>();
        Map<String, BigDecimal> confirmTimeMap = new HashMap<>();

//        BigDecimal auditNodeOver = BigDecimal.ZERO;
//        BigDecimal confirmNodeOver =  BigDecimal.ZERO;

        int auditNode = 0;
        int confirmNode = 0;
        int auditNodeOver = 0;
        int confirmNodeOver = 0;

        Map<String, String> releaseTimeMap = getReleaseTime(actLogs); //记录每个流程的用户发起流程申请时指定上线时间或者运维指定的预计完成时间

        for (ActLogEntity actLogEntity : actLogs) {
            Map<String, Object> nodeMap = new HashMap<>();
            System.out.println("-----------------------actLogEntity2:" + "----" + actLogEntity.getDetail());
            if (StringUtils.equals("按流程审批进行", releaseTimeMap.get(actLogEntity.getProcessInstanceId()))) {
                continue;
            }

            JSONArray entityArray = JSON.parseArray(actLogEntity.getDetail());
//            Map<String, Object> nodeMap = new HashMap<>();

            for (Object entity : entityArray) {

                Map<String, Object> map = JSON.parseObject(entity.toString(), Map.class);


                //运维审批组
                if (!StringUtils.isEmpty((String) map.get("status")) && (StringUtils.equals(auditName, (String) map.get("status")) || StringUtils.equals(confirmName, (String) map.get("status")) || StringUtils.equals("运维再次确认完成",(String) map.get("status")) || StringUtils.equals("运维确认完成",(String) map.get("status")))  ) {
                    releaseTime = releaseTimeMap.get(actLogEntity.getProcessInstanceId());
                    System.out.println("-----------------------releaseTime:" + releaseTime);
                    SimpleDateFormat simpleDateFormat;

                    if (releaseTime.matches("(.*)Z")) {
                        System.out.println("-----------------------111111a:" + releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH);

                    } else if (releaseTime.matches("(.*)\\+08:00")) {
                        System.out.println("-----------------------222222a:" + releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.ENGLISH);

                    } else {
                        System.out.println("-----------------------333333a:" + releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    }


                    Date date = simpleDateFormat.parse(releaseTime);
                    long releaseTimeUnix = date.getTime();
                    System.out.println("-----------------------releaseTimeUnix:" + releaseTimeUnix + "||||" + map.get("status"));

                    if(StringUtils.equals(auditName,(String) map.get("status"))){
                        auditNode++;
                        if(actLogEntity.getOperateTime().getTime() > releaseTimeUnix){
                            auditNodeOver++;
                        }
                        System.out.println("-----------------------auditNode:" + auditNode + "||||auditNodeOver：" + auditNodeOver);
                        double overTimeRatio = auditNode == 0 ? 0 : Math.round(auditNodeOver/auditNode*10000)/100.0;
                        System.out.println("-----------------------overTimeRatio:" + overTimeRatio);
                        nodeMap.put("overTimeRatio",overTimeRatio);
                    }
                    if(StringUtils.equals(confirmName,(String) map.get("status"))  || StringUtils.equals("运维再次确认完成",(String) map.get("status")) || StringUtils.equals("运维确认完成",(String) map.get("status")) ){
                        confirmNode++;
                        if(actLogEntity.getOperateTime().getTime() > releaseTimeUnix){
                            confirmNodeOver++;
                        }
                        System.out.println("-----------------------confirmNode:" + confirmNode + "||||confirmNodeOver：" + confirmNodeOver);
                        double overTimeRatio = confirmNodeOver == 0 ? 0 : Math.round(confirmNodeOver/confirmNode*10000)/100.0 ;
                        System.out.println("-----------------------overTimeRatio:" + overTimeRatio);
                        nodeMap.put("overTimeRatio",overTimeRatio);
                    }

                }

            }

            logger.info("-=-------------------------------actLogEntity.getOperateTime().getTime() - operateTime.getTime():{},,number{}",35,Math.round(35000*100)/60000/100.00);
            if (operateTime != null) {
                number = Math.round( (actLogEntity.getOperateTime().getTime() - operateTime.getTime()) *100 ) / 60000 / 100.0;
                logger.info("-=-------------------------------actLogEntity.getOperateTime().getTime() - operateTime.getTime():{},,number{}",actLogEntity.getOperateTime().getTime() - operateTime.getTime(),number);
            }
            if (StringUtils.equals("sid-fe65587d-2422-42e3-8255-f274a74ed116", actLogEntity.getTaskDefinitionKey()) || StringUtils.equals("startEvent", actLogEntity.getTaskDefinitionKey())) {
                number = 0;
            }
            nodeKey = actLogEntity.getTaskDefinitionKey();
            if (nodeCountMap.containsKey(nodeKey)) {
                nodeCountMap.put(nodeKey, nodeCountMap.get(nodeKey) + 1);
            } else {
                nodeCountMap.put(nodeKey, 1);
            }
            operateTime = actLogEntity.getOperateTime();
            nodeMap.put("id", nodeKey);
            for (Object node : nodeArray) {
                System.out.println("---------node,{}" + node);
                JSONObject nodeMap2 = JSON.parseObject(node.toString());
                JSONObject jsonObject = JSON.parseObject(nodeMap2.get("node").toString());
                if (StringUtils.equals(nodeKey, jsonObject.getString("id"))) {
                    nodeMap.put("name", jsonObject.getString("name"));
                }
            }

            if (nodeMaps.containsKey(nodeKey)) {
                timeMap.put(nodeKey, number + timeMap.get(nodeKey));
                nodeMap.put("averageTime", Math.round(timeMap.get(nodeKey) * 100 / nodeCountMap.get(nodeKey)) / 100.0);
            } else {
                timeMap.put(nodeKey, number);
                nodeMap.put("averageTime", number);
            }

            nodeMaps.put(nodeKey, nodeMap);

        }



        for (Map.Entry<String, Object> entry : nodeMaps.entrySet()) {
            nodeList.add(entry.getValue());
        }
        return nodeList;
    }


    /**
     * 计算每个节点平均审批用时
     * @param actLogs
     */
    public static void actLogAverageUseTime(List<ActLogEntity> actLogs, String nodeStr,String type,Map<String,Object> auditResultMap,Map<String,Object> confirmResultMap) throws ParseException {

        JSONObject nodeObject = JSONObject.parseObject(nodeStr);
        JSONArray nodeArray = JSONArray.parseArray(nodeObject.getString("main"));

        Date operateTime=null;
        Map<String,Double> timeMap = new HashMap<>();
        Map<String,Object> nodeMaps = new HashMap<>();
        Map<String,Integer> nodeCountMap = new HashMap<>();
        double number = 0;
        String nodeKey = "";
        int auditNode = 0;
        int confirmNode = 0;
        int auditNodeOver = 0;
        int confirmNodeOver = 0;
        String releaseTime = "";
        String auditName = "运维审批组"; //部门主管审批  运维审批组
        String confirmName = "运维二次确认完成"; //运维确认完成 运维二次确认完成,运维再次确认完成
        System.out.println("-----------------------actLogs:"  + "----" + JSON.toJSONString(actLogs)  + "||" + type);

        Map<String,String> releaseTimeMap = getReleaseTime(actLogs); //记录每个流程的用户发起流程申请时指定上线时间或者运维指定的预计完成时间


        System.out.println("-----------------------releaseTimeMap:" + JSON.toJSONString(releaseTimeMap));

        System.out.println("-----------------------releaseTime2:" + releaseTime + "||" + type);

        for(ActLogEntity actLogEntity:actLogs) {
            System.out.println("-----------------------actLogEntity2:"  + "----" + actLogEntity.getDetail());
            if(StringUtils.equals("按流程审批进行",releaseTimeMap.get(actLogEntity.getProcessInstanceId()))){
                continue;
            }

            JSONArray entityArray = JSON.parseArray(actLogEntity.getDetail());
            Map<String,Object> nodeMap = new HashMap<>();


            for(Object entity: entityArray){

                Map<String,Object> map = JSON.parseObject(entity.toString(),Map.class);


                //运维审批组
                if(!StringUtils.isEmpty((String) map.get("status")) &&
                        (StringUtils.equals(auditName,(String) map.get("status")) || StringUtils.equals(confirmName,(String) map.get("status")) || StringUtils.equals("运维再次确认完成",(String) map.get("status")) || StringUtils.equals("运维确认完成",(String) map.get("status"))) ){
                    releaseTime = releaseTimeMap.get(actLogEntity.getProcessInstanceId());
                    System.out.println("-----------------------releaseTime:" +  releaseTime);
                    SimpleDateFormat simpleDateFormat;

                    if(releaseTime.matches("(.*)Z")){
                        System.out.println("-----------------------111111a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",Locale.ENGLISH);

                    } else if(releaseTime.matches("(.*)\\+08:00")){
                        System.out.println("-----------------------222222a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX",Locale.ENGLISH);

                    } else {
                        System.out.println("-----------------------333333a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    }


//
                    Date date = simpleDateFormat.parse(releaseTime);
                    long releaseTimeUnix = date.getTime();
                    System.out.println("-----------------------releaseTimeUnix:" +  releaseTimeUnix);
                    if(StringUtils.equals(auditName,(String) map.get("status"))){
                        auditNode++;
                        if(actLogEntity.getOperateTime().getTime() >= releaseTimeUnix){
                            auditNodeOver++;
                        }
                        String overTimeRatio = auditNode == 0 ? "0" : auditNodeOver/auditNode + "";
                        nodeMap.put("overTimeRatio",overTimeRatio);
                    }
                    if(StringUtils.equals(confirmName,(String) map.get("status")) || StringUtils.equals("运维再次确认完成",(String) map.get("status")) || StringUtils.equals("运维确认完成",(String) map.get("status")) ){
                        confirmNode++;
                        if(actLogEntity.getOperateTime().getTime() >= releaseTimeUnix){
                            confirmNodeOver++;
                        }
                        String overTimeRatio = confirmNodeOver == 0 ? "0" : confirmNodeOver/confirmNode + "";
                        nodeMap.put("overTimeRatio",overTimeRatio);
                    }

//                    isContinue = false;
                }

            }



            if(operateTime!=null) {
                number = (actLogEntity.getOperateTime().getTime() - operateTime.getTime()) / 1000;
            }
            if(StringUtils.equals("sid-fe65587d-2422-42e3-8255-f274a74ed116",actLogEntity.getTaskDefinitionKey()) || StringUtils.equals("startEvent",actLogEntity.getTaskDefinitionKey()) ){
                number = 0;
            }

            System.out.println("---------operateTime" + operateTime);
            System.out.println("---------actLogEntity.getOperateTime().getTime()" + actLogEntity.getOperateTime().getTime());

            System.out.println("---------number" + number);


            nodeKey = actLogEntity.getTaskDefinitionKey();
            if(nodeCountMap.containsKey(nodeKey)){
                nodeCountMap.put(nodeKey,nodeCountMap.get(nodeKey) +1);
            } else {
                nodeCountMap.put(nodeKey,1);
            }
            operateTime=actLogEntity.getOperateTime();

            nodeMap.put("id",nodeKey);
            for (Object node: nodeArray){
                System.out.println("---------node,{}" + node);

                JSONObject nodeMap2 = JSON.parseObject(node.toString());
                JSONObject jsonObject = JSON.parseObject( nodeMap2.get("node").toString());
                if(StringUtils.equals(nodeKey,jsonObject.getString("id"))){
                    nodeMap.put("name", jsonObject.getString("name"));
                }
            }

            if(nodeMaps.containsKey(nodeKey)){
                timeMap.put(nodeKey,number+timeMap.get(nodeKey));
                nodeMap.put("averageTime",Math.round(timeMap.get(nodeKey)*100/nodeCountMap.get(nodeKey))/100.0);
            } else{
                timeMap.put(nodeKey,number);
                nodeMap.put("averageTime",number);
                nodeMap.put("averageTime",number);
            }
            //if(!StringUtils.isEmpty(nodeMap.get("name").toString()) && (StringUtils.equals(auditName,(String) nodeMap.get("name")) || StringUtils.equals(confirmName,(String) nodeMap.get("name"))) ) {
                nodeMaps.put(nodeMap.get("name").toString(), nodeMap);
            //}
            System.out.println("-------timeMap:" + JSON.toJSONString(timeMap));
            System.out.println("-------nodeCountMap:" + JSON.toJSONString(nodeCountMap));

        }



        for(Map.Entry<String,Object> entry:nodeMaps.entrySet()){
            System.out.println("-------------entry0000" + entry.getKey() + "|||" + entry.getValue());
            String json = JSON.toJSONString(entry.getValue());
            logger.info("-------------json:{} ---- ,{}",type,json);
            JSONObject tempObject = JSON.parseObject(json);
            logger.info("-------------type:{} ---- ,{}",type,json);
                switch (type){
                    case "week":
                        if(StringUtils.equals(auditName,entry.getKey())) {
                            auditResultMap.put("weekAverageTime", tempObject.get("averageTime")); //本周平均用时
                            auditResultMap.put("weekOver",tempObject.get("overTimeRatio") == null ? 0: tempObject.get("overTimeRatio"));   //本周超时
                            //审批效率 = 本月平均用时 - 上月平均用时
                            Float weekAuditRatio ;
                            if(ObjectUtils.isEmpty(auditResultMap.get("lastWeekAverageTime"))){
                                if(ObjectUtils.isEmpty(auditResultMap.get("weekAverageTime"))){
                                    weekAuditRatio = Float.parseFloat("0");
                                } else {
                                    weekAuditRatio = Float.parseFloat(auditResultMap.get("weekAverageTime").toString());
                                }

                            } else{
                                if(ObjectUtils.isEmpty( auditResultMap.get("weekAverageTime"))){
                                    weekAuditRatio = Float.parseFloat(auditResultMap.get("lastWeekAverageTime").toString());
                                } else{
                                    weekAuditRatio = Float.parseFloat(auditResultMap.get("lastWeekAverageTime").toString()) - Float.parseFloat(auditResultMap.get("weekAverageTime").toString());
                                }

                            }

                            //超时率 = 本月超时 - 上月超时
                            Float weekOverRatio;
                            if(ObjectUtils.isEmpty( auditResultMap.get("lastWeekOver"))){
                                if(ObjectUtils.isEmpty( auditResultMap.get("weekOver"))){
                                    weekOverRatio = Float.parseFloat("0");
                                }else{
                                    weekOverRatio =  Float.parseFloat(auditResultMap.get("weekOver").toString());
                                }

                            } else{
                                if(ObjectUtils.isEmpty( auditResultMap.get("weekOver"))){
                                    weekOverRatio = Float.parseFloat(auditResultMap.get("lastWeekOver").toString());
                                } else{
                                    weekOverRatio = Float.parseFloat(auditResultMap.get("lastWeekOver").toString()) - Float.parseFloat(auditResultMap.get("weekOver").toString());
                                }

                            }


                            auditResultMap.put("weekAuditRatio", weekAuditRatio); //审批效率
                            auditResultMap.put("weekOverRatio",weekOverRatio); //本周比上周提升的超时率

                            logger.info("-------------auditResultMap:{}",auditResultMap);
                        }else if(StringUtils.equals(confirmName,entry.getKey())){
                            confirmResultMap.put("weekAverageTime", tempObject.get("averageTime"));
                            confirmResultMap.put("weekOver", tempObject.get("overTimeRatio") ==null ? 0 : tempObject.get("overTimeRatio"));
                            //审批效率 = 本月平均用时 - 上月平均用时
                            Float weekAuditRatio;
                            if(ObjectUtils.isEmpty( confirmResultMap.get("lastWeekAverageTime"))){
                                if(ObjectUtils.isEmpty( confirmResultMap.get("weekAverageTime"))){
                                    weekAuditRatio = Float.parseFloat("0");
                                } else{
                                    weekAuditRatio = Float.parseFloat(confirmResultMap.get("weekAverageTime").toString());
                                }

                            } else{
                                if(ObjectUtils.isEmpty( confirmResultMap.get("weekAverageTime"))){
                                    weekAuditRatio = Float.parseFloat(confirmResultMap.get("lastWeekAverageTime").toString());
                                } else{
                                    weekAuditRatio = Float.parseFloat(confirmResultMap.get("lastWeekAverageTime").toString()) - Float.parseFloat(confirmResultMap.get("weekAverageTime").toString());
                                }

                            }

                            //超时率 = 本月超时 - 上月超时
                            Float weekOverRatio;
                            if(ObjectUtils.isEmpty( confirmResultMap.get("lastWeekOver"))){
                                if(ObjectUtils.isEmpty( confirmResultMap.get("weekOver"))){
                                    weekOverRatio = Float.parseFloat("0");
                                } else{
                                    weekOverRatio =  Float.parseFloat(confirmResultMap.get("weekOver").toString());
                                }

                            } else{
                                if(ObjectUtils.isEmpty( confirmResultMap.get("weekOver"))){
                                    weekOverRatio = Float.parseFloat(confirmResultMap.get("lastWeekOver").toString());
                                } else{
                                    weekOverRatio = Float.parseFloat(confirmResultMap.get("lastWeekOver").toString()) - Float.parseFloat(confirmResultMap.get("weekOver").toString());
                                }

                            }


                            confirmResultMap.put("weekAuditRatio", weekAuditRatio);
                            confirmResultMap.put("weekOverRatio",weekOverRatio); //本周比上周提升的超时率
                        }
                        break;
                    case "lastWeek":
                        if(StringUtils.equals(auditName,entry.getKey())) {
                            auditResultMap.put("lastWeekAverageTime", tempObject.get("averageTime"));
                            auditResultMap.put("lastWeekOver",tempObject.get("overTimeRatio"));   //上周超时
                        }else if(StringUtils.equals(confirmName,entry.getKey())){
                            confirmResultMap.put("lastWeekAverageTime", tempObject.get("averageTime"));
                            confirmResultMap.put("lastWeekOver", tempObject.get("overTimeRatio"));
                        }
                        break;
                    case "month":
                        if(StringUtils.equals(auditName,entry.getKey())) {
                            auditResultMap.put("monthAverageTime", tempObject.get("averageTime"));
                            auditResultMap.put("monthOver",tempObject.get("overTimeRatio") == null ? 0 : tempObject.get("overTimeRatio") );   //本月超时

                            //审批效率 = 本月平均用时 - 上月平均用时
                            Float monthAuditRatio ;
                            if(ObjectUtils.isEmpty(auditResultMap.get("lasMonthAverageTime"))){
                                if(ObjectUtils.isEmpty( auditResultMap.get("lasMonthAverageTime"))){
                                    monthAuditRatio = Float.parseFloat("0");
                                } else{
                                    monthAuditRatio = Float.parseFloat(auditResultMap.get("monthAverageTime").toString());
                                }

                            } else{
                                if(ObjectUtils.isEmpty( auditResultMap.get("monthAverageTime"))){
                                    monthAuditRatio = Float.parseFloat(auditResultMap.get("lasMonthAverageTime").toString());
                                } else{
                                    monthAuditRatio = Float.parseFloat(auditResultMap.get("lasMonthAverageTime").toString()) - Float.parseFloat(auditResultMap.get("monthAverageTime").toString());
                                }

                            }

                            //超时率 = 本月超时 - 上月超时
                            Float monthOverRatio;
                            if(ObjectUtils.isEmpty( auditResultMap.get("lasMonthOver"))){
                                if(ObjectUtils.isEmpty( auditResultMap.get("lasMonthOver"))){
                                    monthOverRatio = Float.parseFloat("0");
                                } else{
                                    monthOverRatio =  Float.parseFloat(auditResultMap.get("monthOver").toString());
                                }

                            } else{
                                if(ObjectUtils.isEmpty( auditResultMap.get("monthOver"))){
                                    monthOverRatio =  Float.parseFloat(auditResultMap.get("lasMonthOver").toString());
                                } else{
                                    monthOverRatio = Float.parseFloat(auditResultMap.get("lasMonthOver").toString()) - Float.parseFloat(auditResultMap.get("monthOver").toString());
                                }

                            }

                            auditResultMap.put("monthAuditRatio",monthAuditRatio); //审批效率
                            auditResultMap.put("monthOverRatio",monthOverRatio); //本月比上月提升的超时率

                        }else if(StringUtils.equals(confirmName,entry.getKey())){
                            confirmResultMap.put("monthAverageTime", tempObject.get("averageTime"));
                            confirmResultMap.put("monthOver", tempObject.get("overTimeRatio") ==null ? 0 : tempObject.get("overTimeRatio"));
                            //审批效率 = 本月平均用时 - 上月平均用时
                            Float monthAuditRatio ;
                            if(ObjectUtils.isEmpty( confirmResultMap.get("lasMonthAverageTime"))){
                                if(ObjectUtils.isEmpty( confirmResultMap.get("monthAverageTime"))){
                                    monthAuditRatio = Float.parseFloat("0");
                                } else{
                                    monthAuditRatio = Float.parseFloat(confirmResultMap.get("monthAverageTime").toString());
                                }

                            } else{
                                if(ObjectUtils.isEmpty( confirmResultMap.get("monthAverageTime"))){
                                    monthAuditRatio = Float.parseFloat(confirmResultMap.get("lasMonthAverageTime").toString());
                                } else {
                                    monthAuditRatio = Float.parseFloat(confirmResultMap.get("lasMonthAverageTime").toString()) - Float.parseFloat(confirmResultMap.get("monthAverageTime").toString());
                                }

                            }

                            //超时率 = 本月超时 - 上月超时
                            Float monthOverRatio;
                            if(ObjectUtils.isEmpty( confirmResultMap.get("lasMonthOver"))){
                                if(ObjectUtils.isEmpty( confirmResultMap.get("monthOver"))){
                                    monthOverRatio = Float.parseFloat("0");
                                }else{
                                    monthOverRatio =  Float.parseFloat(confirmResultMap.get("monthOver").toString());
                                }

                            } else{
                                if(ObjectUtils.isEmpty( confirmResultMap.get("monthOver"))){
                                    monthOverRatio = Float.parseFloat(confirmResultMap.get("lasMonthOver").toString());
                                } else{
                                    monthOverRatio = Float.parseFloat(confirmResultMap.get("lasMonthOver").toString()) - Float.parseFloat(confirmResultMap.get("monthOver").toString());
                                }

                            }


                            confirmResultMap.put("monthAuditRatio",monthAuditRatio); //审批效率
                            confirmResultMap.put("monthOverRatio",monthOverRatio); //本月比上月提升的超时率
                        }
                        break;
                    case "lastMonth":
                        if(StringUtils.equals(auditName,entry.getKey())) {
                            auditResultMap.put("lasMonthAverageTime", tempObject.get("averageTime"));
                            auditResultMap.put("lasMonthOver", tempObject.get("overTimeRatio"));
                        }else if(StringUtils.equals(confirmName,entry.getKey())){
                            confirmResultMap.put("lasMonthAverageTime", tempObject.get("averageTime"));
                            confirmResultMap.put("lasMonthOver", tempObject.get("overTimeRatio"));
                        }
                        break;
                }

        }

        logger.info("--------------------------auditResultMap000:{},confirmResultMap000:{}",auditResultMap,confirmResultMap);

        return;
    }

    /**
     * 统计超时流程
     * @param actLogs
     */
    public static List<ProcessOverTimeModel> getOverTimeList(List<Map<String, String>> actLogs) throws ParseException {

        Date operateTime=null;
        Date operateTime2=null;
        Map<String,Double> timeMap = new HashMap<>();
        Map<String,Object> nodeMaps = new HashMap<>();
        Map<String,Integer> nodeCountMap = new HashMap<>();

        BigDecimal number = BigDecimal.ZERO;
        String nodeKey = "";
        int auditNode = 0;
        int confirmNode = 0;
        BigDecimal auditNodeOver = BigDecimal.ZERO;
        BigDecimal confirmNodeOver =  BigDecimal.ZERO;
        String releaseTime = "";
        String auditName = "运维审批组"; //部门主管审批  运维审批组
        String confirmName = "运维二次确认完成"; //运维确认完成
        System.out.println("-----------------------actLogs:"  + "----" + JSON.toJSONString(actLogs) );
        Map<String,String> releaseTimeMap = getReleaseTime2(actLogs); //记录每个流程的用户发起流程申请时指定上线时间或者运维指定的预计完成时间
        logger.info("------------releaseTimeMap:{}",releaseTimeMap);


        List<ProcessOverTimeModel> resultList = new ArrayList<>();

        Map<String,ProcessOverTimeModel> processOverTimeModelHashMap = new HashMap<>();
        String processInstanceId = "";
        ProcessOverTimeModel processOverTimeModel = new ProcessOverTimeModel();
        String nodeTitle = "";


        for(Map<String, String> actLogEntity:actLogs) {

            SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String operateTimeStr = actLogEntity.get("operate_time");
            operateTime2 = simpleDateFormat2.parse(operateTimeStr);

            System.out.println("-----------------------actLogEntity2:"  + "----" + JSON.toJSONString(actLogEntity) );
            if(StringUtils.equals("按流程审批进行",releaseTimeMap.get(actLogEntity.get("process_instance_id")))){
                continue;
            }
            JSONArray entityArray = JSON.parseArray(actLogEntity.get("detail"));
            for(Object entity: entityArray){

                Map<String,Object> map = JSON.parseObject(entity.toString(),Map.class);
                if(!ObjectUtils.isEmpty(map.get("status"))){
                    nodeTitle = (String) map.get("status");
                }

                logger.info("------------------- map.get(\"status\"):{}", map.get("status"));

                if(StringUtils.equals("申请详情",(String) map.get("status"))){
                    processOverTimeModel = new ProcessOverTimeModel();
                    processOverTimeModel.setProcessInstanceId(actLogEntity.get("process_instance_id"));
                    processOverTimeModel.setTitle(actLogEntity.get("title"));
                    //处理申请时间，去掉.0
                    String applyTime = actLogEntity.get("apply_time");
                    String newApplyTime = applyTime.replace(".0","");
                    processOverTimeModel.setApplyTime(newApplyTime);
                    auditNodeOver = BigDecimal.ZERO;
                    confirmNodeOver = BigDecimal.ZERO;
                }

                if(StringUtils.equals("toolsOption",(String) map.get("id"))){
                    processOverTimeModel.setCategory(map.get("value").toString());
                }

                if(StringUtils.equals("demand",(String) map.get("id"))){
                    processOverTimeModel.setDepartment(map.get("value").toString());
                }


                if (StringUtils.equals("releaseTime", (String) map.get("id"))) {
                    processOverTimeModel.setReleaseTime(map.get("value").toString());
                }
                if (StringUtils.equals("dateTime", (String) map.get("id"))) {

                    String expectedTime = map.get("value").toString();
                    SimpleDateFormat simpleDateFormat;
                    if(expectedTime.matches("(.*)Z")){
                        System.out.println("-----------------------111111a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",Locale.ENGLISH);

                    } else if(expectedTime.matches("(.*)\\+08:00")){
                        System.out.println("-----------------------222222a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX",Locale.ENGLISH);

                    } else {
                        System.out.println("-----------------------333333a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    }
                    Date expectedDate = simpleDateFormat.parse(expectedTime);
                    SimpleDateFormat simpleDateFormat3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String aa = simpleDateFormat3.format(expectedDate);
                    System.out.println("-----------------------expectedDate:" +  aa);
                   // 转换时间格式
                   processOverTimeModel.setExpectedTime(aa);
                }


                //运维审批组
                if(!StringUtils.isEmpty((String) map.get("status")) &&
                        (StringUtils.equals(auditName,(String) map.get("status")) || StringUtils.equals(confirmName,(String) map.get("status")) || StringUtils.equals("运维确认完成",(String) map.get("status")) || StringUtils.equals("运维再次确认完成",(String) map.get("status")) ) ){
                    releaseTime = releaseTimeMap.get(actLogEntity.get("process_instance_id"));
                    System.out.println("-----------------------releaseTime:" +  releaseTime + "||" + actLogEntity.get("operate_time"));
                    SimpleDateFormat simpleDateFormat;

                    if(releaseTime.matches("(.*)Z")){
                        System.out.println("-----------------------111111a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",Locale.ENGLISH);

                    } else if(releaseTime.matches("(.*)\\+08:00")){
                        System.out.println("-----------------------222222a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX",Locale.ENGLISH);

                    } else {
                        System.out.println("-----------------------333333a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    }

                    Date date = simpleDateFormat.parse(releaseTime);
                    long releaseTimeUnix = date.getTime();
                    System.out.println("-----------------------releaseTimeUnix:" +  releaseTimeUnix + "||||" +  map.get("status"));
                    if(StringUtils.equals(auditName,(String) map.get("status"))){
                        String auditTime = actLogEntity.get("operate_time");
                        String newAuditTime = auditTime.replace(".0","");
                        processOverTimeModel.setAuditName(actLogEntity.get("user_name"));
                        processOverTimeModel.setAuditDate(newAuditTime);
                        if(operateTime2.getTime() > releaseTimeUnix){
                            BigDecimal operateTime2Decimal = new BigDecimal(operateTime2.getTime());
                            BigDecimal releaseTimeUnixDecimal = new BigDecimal(releaseTimeUnix);
                            logger.info("-----------------------operateTime2Decimal:{},,,{}",operateTime2Decimal,releaseTimeUnixDecimal);
//                            auditNodeOver = (operateTime2Decimal - releaseTimeUnixDecimal)/1000/60;
                            auditNodeOver = operateTime2Decimal.subtract(releaseTimeUnixDecimal).divide(new BigDecimal(60000),BigDecimal.ROUND_CEILING);
                            System.out.println("-----------------------auditNodeOver:" +  auditNodeOver);

                        }
                    }
                    if(StringUtils.equals(confirmName,(String) map.get("status")) || StringUtils.equals("运维确认完成",(String) map.get("status")) ){
                        processOverTimeModel.setConfirmName(actLogEntity.get("user_name"));
                        String confirmTime = actLogEntity.get("operate_time");
                        String newConfirmTime = confirmTime.replace(".0","");
                        processOverTimeModel.setConfirmDate(newConfirmTime);
                        if(operateTime2.getTime() > releaseTimeUnix){
                            BigDecimal operateTime2Decimal = new BigDecimal(operateTime2.getTime());
                            BigDecimal releaseTimeUnixDecimal = new BigDecimal(releaseTimeUnix);
                            confirmNodeOver = operateTime2Decimal.subtract(releaseTimeUnixDecimal).divide(new BigDecimal(60000),BigDecimal.ROUND_CEILING);
//                            confirmNodeOver = (operateTime2.getTime() - releaseTimeUnix)/1000/60;
                            System.out.println("-----------------------confirmNodeOver:" +  confirmNodeOver);

                        }
                    }



                }
            }

            if(operateTime!=null) {
//                number = (operateTime2.getTime() - operateTime.getTime()) / 1000/60;
                number = new BigDecimal(operateTime2.getTime()).subtract(new BigDecimal(operateTime.getTime())).divide(new BigDecimal(60000),BigDecimal.ROUND_CEILING);
            }
            if(StringUtils.equals("sid-fe65587d-2422-42e3-8255-f274a74ed116",actLogEntity.get("task_definition_key")) || StringUtils.equals("startEvent",actLogEntity.get("task_definition_key")) ){
                number = BigDecimal.ZERO;
            }



            operateTime = operateTime2;
            logger.info("-----------nodeTitle:{}",nodeTitle);
            if(StringUtils.equals(auditName,nodeTitle)){
                processOverTimeModel.setAuditTime(number);
            }

            if(StringUtils.equals(confirmName,nodeTitle)){
                processOverTimeModel.setFinishTime(number);
            }

            //总超时,确认超时就用确认超时时间；没有确认节点，就用审批时间
            if(confirmNodeOver.compareTo(BigDecimal.ZERO) > 0) {
                processOverTimeModel.setOverTime(confirmNodeOver);
            } else{
                processOverTimeModel.setOverTime(auditNodeOver);
            }


           // processOverTimeModel.setOverTime(auditNodeOver.add(confirmNodeOver));
            processInstanceId = actLogEntity.get("process_instance_id");
            logger.info("--------------------processInstanceId:{}",processInstanceId);
            processOverTimeModelHashMap.put(processInstanceId,processOverTimeModel);


        }

        logger.info("------------processOverTimeModelHashMap:{}",JSON.toJSONString(processOverTimeModelHashMap));

        List<String> processIdList = new ArrayList<>();



        for(Map.Entry<String,ProcessOverTimeModel> entry:processOverTimeModelHashMap.entrySet()){
            logger.info("-----------循环：{},{}",entry.getKey(), JSON.toJSONString(entry.getValue()));
            if(entry.getValue().getOverTime().compareTo(BigDecimal.ZERO) >0) { //流程超时了
                resultList.add(entry.getValue());
                processIdList.add(entry.getKey());
            }
        }

        return resultList;
    }


    /**
     * 统计超时流程
     * @param actLogs
     */
    public static List<YunProcessStatisticsEntity> getOverTimeList2(List<Map<String, String>> actLogs) throws ParseException {

        Date operateTime=null;
        Date operateTime2=null;
        Map<String,Double> timeMap = new HashMap<>();
        Map<String,Object> nodeMaps = new HashMap<>();
        Map<String,Integer> nodeCountMap = new HashMap<>();

        BigDecimal number = BigDecimal.ZERO;
        String nodeKey = "";
        int auditNode = 0;
        int confirmNode = 0;
        BigDecimal auditNodeOver = BigDecimal.ZERO;
        BigDecimal confirmNodeOver =  BigDecimal.ZERO;
        String releaseTime = "";
        String auditName = "运维审批组"; //部门主管审批  运维审批组
        String confirmName = "运维二次确认完成"; //运维确认完成
        System.out.println("-----------------------actLogs:"  + "----" + JSON.toJSONString(actLogs) );
        Map<String,String> releaseTimeMap = getReleaseTime2(actLogs); //记录每个流程的用户发起流程申请时指定上线时间或者运维指定的预计完成时间
        logger.info("------------releaseTimeMap:{}",releaseTimeMap);


        List<YunProcessStatisticsEntity> resultList = new ArrayList<>();

        Map<String,YunProcessStatisticsEntity> processOverTimeModelHashMap = new HashMap<>();
        String processInstanceId = "";
        YunProcessStatisticsEntity yunProcessStatisticsEntity = new YunProcessStatisticsEntity();
        String nodeTitle = "";


        for(Map<String, String> actLogEntity:actLogs) {

            SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String operateTimeStr = actLogEntity.get("operate_time");
            operateTime2 = simpleDateFormat2.parse(operateTimeStr);

            System.out.println("-----------------------actLogEntity2:"  + "----" + JSON.toJSONString(actLogEntity) );
            if(StringUtils.equals("按流程审批进行",releaseTimeMap.get(actLogEntity.get("process_instance_id")))){
                continue;
            }
            JSONArray entityArray = JSON.parseArray(actLogEntity.get("detail"));
            for(Object entity: entityArray){

                Map<String,Object> map = JSON.parseObject(entity.toString(),Map.class);
                if(!ObjectUtils.isEmpty(map.get("status"))){
                    nodeTitle = (String) map.get("status");
                }

                logger.info("------------------- map.get(\"status\"):{}", map.get("status"));

                if(StringUtils.equals("申请详情",(String) map.get("status"))){
                    yunProcessStatisticsEntity = new YunProcessStatisticsEntity();
                    yunProcessStatisticsEntity.setProcessInstanceId(actLogEntity.get("process_instance_id"));
                    yunProcessStatisticsEntity.setTitle(actLogEntity.get("title"));
                    //处理申请时间，去掉.0
                    String applyTime = actLogEntity.get("apply_time");
                    String newApplyTime = applyTime.replace(".0","");
                    yunProcessStatisticsEntity.setApplyTime(newApplyTime);
                    auditNodeOver = BigDecimal.ZERO;
                    confirmNodeOver = BigDecimal.ZERO;
                }

                if(StringUtils.equals("toolsOption",(String) map.get("id"))){ //平台
                    yunProcessStatisticsEntity.setPlatform(map.get("value").toString());
                }

                if(StringUtils.equals("demand",(String) map.get("id"))){ //需求
                    yunProcessStatisticsEntity.setCategory(map.get("value").toString());
                }

                if(StringUtils.equals("department",(String) map.get("id"))){ //部门
                    yunProcessStatisticsEntity.setDepartment(map.get("value").toString());
                }


                if (StringUtils.equals("releaseTime", (String) map.get("id"))) {
                    yunProcessStatisticsEntity.setReleaseTime(map.get("value").toString());
                }
                if (StringUtils.equals("dateTime", (String) map.get("id"))) {

                    String expectedTime = map.get("value").toString();
                    SimpleDateFormat simpleDateFormat;
                    if(expectedTime.matches("(.*)Z")){
                        System.out.println("-----------------------111111a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",Locale.ENGLISH);

                    } else if(expectedTime.matches("(.*)\\+08:00")){
                        System.out.println("-----------------------222222a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX",Locale.ENGLISH);

                    } else {
                        System.out.println("-----------------------333333a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    }
                    Date expectedDate = simpleDateFormat.parse(expectedTime);
                    SimpleDateFormat simpleDateFormat3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String aa = simpleDateFormat3.format(expectedDate);
                    System.out.println("-----------------------expectedDate:" +  aa);
                    // 转换时间格式
                    yunProcessStatisticsEntity.setExpectedTime(aa);
                }


                //运维审批组
                if(!StringUtils.isEmpty((String) map.get("status")) &&
                        (StringUtils.equals(auditName,(String) map.get("status")) || StringUtils.equals(confirmName,(String) map.get("status")) || StringUtils.equals("运维确认完成",(String) map.get("status")) || StringUtils.equals("运维再次确认完成",(String) map.get("status")) ) ){
                    releaseTime = releaseTimeMap.get(actLogEntity.get("process_instance_id"));
                    System.out.println("-----------------------releaseTime:" +  releaseTime + "||" + actLogEntity.get("operate_time"));
                    SimpleDateFormat simpleDateFormat;

                    if(releaseTime.matches("(.*)Z")){
                        System.out.println("-----------------------111111a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",Locale.ENGLISH);

                    } else if(releaseTime.matches("(.*)\\+08:00")){
                        System.out.println("-----------------------222222a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX",Locale.ENGLISH);

                    } else {
                        System.out.println("-----------------------333333a:" +  releaseTime);
                        simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    }

                    Date date = simpleDateFormat.parse(releaseTime);
                    long releaseTimeUnix = date.getTime();
                    System.out.println("-----------------------releaseTimeUnix:" +  releaseTimeUnix + "||||" +  map.get("status"));
                    if(StringUtils.equals(auditName,(String) map.get("status"))){
                        String auditTime = actLogEntity.get("operate_time");
                        String newAuditTime = auditTime.replace(".0","");
                        yunProcessStatisticsEntity.setAuditName(actLogEntity.get("user_name"));
                        yunProcessStatisticsEntity.setAuditDate(newAuditTime);
                        if(operateTime2.getTime() > releaseTimeUnix){
                            BigDecimal operateTime2Decimal = new BigDecimal(operateTime2.getTime());
                            BigDecimal releaseTimeUnixDecimal = new BigDecimal(releaseTimeUnix);
                            logger.info("-----------------------operateTime2Decimal:{},,,{}",operateTime2Decimal,releaseTimeUnixDecimal);
//                            auditNodeOver = (operateTime2Decimal - releaseTimeUnixDecimal)/1000/60;
                            auditNodeOver = operateTime2Decimal.subtract(releaseTimeUnixDecimal).divide(new BigDecimal(60000),BigDecimal.ROUND_CEILING);
                            System.out.println("-----------------------auditNodeOver:" +  auditNodeOver);

                        }
                    }
                    if(StringUtils.equals(confirmName,(String) map.get("status")) || StringUtils.equals("运维确认完成",(String) map.get("status")) ){
                        yunProcessStatisticsEntity.setConfirmName(actLogEntity.get("user_name"));
                        String confirmTime = actLogEntity.get("operate_time");
                        String newConfirmTime = confirmTime.replace(".0","");
                        yunProcessStatisticsEntity.setConfirmDate(newConfirmTime);
                        if(operateTime2.getTime() > releaseTimeUnix){
                            BigDecimal operateTime2Decimal = new BigDecimal(operateTime2.getTime());
                            BigDecimal releaseTimeUnixDecimal = new BigDecimal(releaseTimeUnix);
                            confirmNodeOver = operateTime2Decimal.subtract(releaseTimeUnixDecimal).divide(new BigDecimal(60000),BigDecimal.ROUND_CEILING);
//                            confirmNodeOver = (operateTime2.getTime() - releaseTimeUnix)/1000/60;
                            System.out.println("-----------------------confirmNodeOver:" +  confirmNodeOver);

                        }
                    }



                }
            }

            if(operateTime!=null) {
//                number = (operateTime2.getTime() - operateTime.getTime()) / 1000/60;
                number = new BigDecimal(operateTime2.getTime()).subtract(new BigDecimal(operateTime.getTime())).divide(new BigDecimal(60000),BigDecimal.ROUND_CEILING);
            }
            if(StringUtils.equals("sid-fe65587d-2422-42e3-8255-f274a74ed116",actLogEntity.get("task_definition_key")) || StringUtils.equals("startEvent",actLogEntity.get("task_definition_key")) ){
                number = BigDecimal.ZERO;
            }



            operateTime = operateTime2;
            logger.info("-----------nodeTitle:{}",nodeTitle);
            if(StringUtils.equals(auditName,nodeTitle)){
                yunProcessStatisticsEntity.setAuditTime(number);
            }

            if(StringUtils.equals(confirmName,nodeTitle)){
                yunProcessStatisticsEntity.setFinishTime(number);
            }

            //总超时,确认超时就用确认超时时间；没有确认节点，就用审批时间
            if(confirmNodeOver.compareTo(BigDecimal.ZERO) > 0) {
                yunProcessStatisticsEntity.setOverTime(confirmNodeOver);
            } else{
                yunProcessStatisticsEntity.setOverTime(auditNodeOver);
            }


            // processOverTimeModel.setOverTime(auditNodeOver.add(confirmNodeOver));
            processInstanceId = actLogEntity.get("process_instance_id");
            logger.info("--------------------processInstanceId:{}",processInstanceId);
            processOverTimeModelHashMap.put(processInstanceId,yunProcessStatisticsEntity);


        }

        logger.info("------------processOverTimeModelHashMap:{}",JSON.toJSONString(processOverTimeModelHashMap));

//        List<String> processIdList = new ArrayList<>();



        for(Map.Entry<String,YunProcessStatisticsEntity> entry:processOverTimeModelHashMap.entrySet()){
//            logger.info("-----------循环：{},{}",entry.getKey(), JSON.toJSONString(entry.getValue()));
//            if(entry.getValue().getOverTime().compareTo(BigDecimal.ZERO) <= 0) { //流程超时了
                resultList.add(entry.getValue());
//                processIdList.add(entry.getKey());

//            }
        }

        return resultList;
    }

    public static void actLogAverageUseTime3( List<YunProcessStatisticsEntity> processOverTimeList,String type,Map<String,Object> auditResultMap,Map<String,Object> confirmResultMap) throws ParseException {

        int auditNode = 0;
        int auditNodeOver = 0;
        int confirmNode = 0;
        int confirmNodeOver = 0;
//        BigDecimal auditTime = BigDecimal.ZERO; //运维审批组审批用时
        float auditTime = 0; //运维审批组审批用时
        float confirmTime = 0; //运维审批组审批用时
//        BigDecimal confirmTime = BigDecimal.ZERO; //运维确认完成用时
        Map<String,Object> nodeMap = new HashMap<>();
        Map<String,Object> nodeMaps = new HashMap<>();
        for (YunProcessStatisticsEntity entity:processOverTimeList){
            String releaseTime = entity.getReleaseTime();
            if(StringUtils.equals("按流程审批进行",releaseTime)){
                releaseTime = entity.getExpectedTime();
            }
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = simpleDateFormat.parse(releaseTime);
            long releaseTimeUnix = date.getTime();

            String auditDate = entity.getAuditDate();
            if(StringUtils.isNotEmpty(auditDate)) { //运维审批组节点
                auditNode++;
                Date date2 = simpleDateFormat.parse(auditDate);
                long auditDateUnix = date2.getTime();
                logger.info("-------------------------ddddd:{},{}",auditDateUnix,releaseTimeUnix);
                if(auditDateUnix > releaseTimeUnix) {
                    auditNodeOver++;
                }
                //计算超时率（超时流程/总流程）
                String overTimeRatio = auditNode == 0 ? "0" : auditNodeOver/auditNode*100 + "";
                nodeMap.put("auditOverTimeRatio",overTimeRatio);
                //计算平均用时
//                auditTime = auditTime.add(entity.getAuditTime()).divide(new BigDecimal(60),BigDecimal.ROUND_FLOOR);
                auditTime = auditTime + entity.getAuditTime().floatValue();
                logger.info("-------------------auditTime:{},{}",auditTime,auditNode );
//                nodeMap.put("auditAverageTime",auditTime.divide(new BigDecimal(auditNode),BigDecimal.ROUND_FLOOR).floatValue());
//                Math.round(auditNodeOver/auditNode*10000)/100.0;
                nodeMap.put("auditAverageTime",String.format("%.2f",Math.round(auditTime/auditNode)/60.0));
            }
            String confirmDate = entity.getConfirmDate();
            if(StringUtils.isNotEmpty(confirmDate)) { //运维确认完成
                confirmNode++;
                Date date2 = simpleDateFormat.parse(confirmDate);
                long confirmDateUnix = date2.getTime();
                logger.info("-------------------------ddddd:{},{}",confirmDateUnix,releaseTimeUnix);
                if(confirmDateUnix > releaseTimeUnix) {
                    confirmNodeOver++;
                }
                String overTimeRatio = confirmNode == 0 ? "0" : confirmNodeOver/confirmNode*100 + "";
                nodeMap.put("confirmOverTimeRatio",overTimeRatio);
                //计算平均用时
//                confirmTime = confirmTime.add(entity.getFinishTime()).divide(new BigDecimal(60),BigDecimal.ROUND_FLOOR);
                if(entity.getFinishTime()!=null){
                    confirmTime = confirmTime + entity.getFinishTime().floatValue();
                }

                logger.info("-------------------confirmTime:{},{}",confirmTime ,confirmNode);
                nodeMap.put("confirmAverageTime", String.format("%.2f",Math.round(confirmTime/confirmNode)/60.0) );
            }

        }
        logger.info("------------------type:{},nodeMap:{}",type,JSON.toJSONString(nodeMap) );

//        if(nodeMap.size() > 0) {
            switch (type) {
                case "week":

                    auditResultMap.put("weekAverageTime", nodeMap.get("auditAverageTime") == null ? 0 : nodeMap.get("auditAverageTime"));//本周平均用时
                    auditResultMap.put("weekOver", nodeMap.get("auditOverTimeRatio") == null ? 0 : nodeMap.get("auditOverTimeRatio"));   //本周超时
                    //审批效率 = 本月平均用时 - 上月平均用时
                    Float weekAuditRatio;
                    if (ObjectUtils.isEmpty(auditResultMap.get("lastWeekAverageTime"))) {
                        if (ObjectUtils.isEmpty(auditResultMap.get("weekAverageTime"))) {
                            weekAuditRatio = Float.parseFloat("0");
                        } else {
                            weekAuditRatio = Float.parseFloat(auditResultMap.get("weekAverageTime").toString());
                        }

                    } else {
                        if (ObjectUtils.isEmpty(auditResultMap.get("weekAverageTime"))) {
                            weekAuditRatio = Float.parseFloat(auditResultMap.get("lastWeekAverageTime").toString());
                        } else {
                            weekAuditRatio = Float.parseFloat(auditResultMap.get("lastWeekAverageTime").toString()) - Float.parseFloat(auditResultMap.get("weekAverageTime").toString());
                        }

                    }

                    //超时率 = 本月超时 - 上月超时
                    Float weekOverRatio;
                    if (ObjectUtils.isEmpty(auditResultMap.get("lastWeekOver"))) {
                        if (ObjectUtils.isEmpty(auditResultMap.get("weekOver"))) {
                            weekOverRatio = Float.parseFloat("0");
                        } else {
                            weekOverRatio = Float.parseFloat(auditResultMap.get("weekOver").toString());
                        }

                    } else {
                        if (ObjectUtils.isEmpty(auditResultMap.get("weekOver"))) {
                            weekOverRatio = Float.parseFloat(auditResultMap.get("lastWeekOver").toString());
                        } else {
                            weekOverRatio = Float.parseFloat(auditResultMap.get("lastWeekOver").toString()) - Float.parseFloat(auditResultMap.get("weekOver").toString());
                        }

                    }
                    auditResultMap.put("weekAuditRatio", weekAuditRatio); //审批效率
                    auditResultMap.put("weekOverRatio", weekOverRatio); //本周比上周提升的超时率

                    confirmResultMap.put("weekAverageTime", nodeMap.get("confirmAverageTime")  == null ? 0 : nodeMap.get("confirmAverageTime"));
                    confirmResultMap.put("weekOver", nodeMap.get("confirmOverTimeRatio") == null ? 0 : nodeMap.get("confirmOverTimeRatio"));


                    //审批效率 = 本月平均用时 - 上月平均用时
                    Float confirmWeekRatio;
                    if (ObjectUtils.isEmpty(confirmResultMap.get("lastWeekAverageTime"))) {
                        if (ObjectUtils.isEmpty(confirmResultMap.get("weekAverageTime"))) {
                            confirmWeekRatio = Float.parseFloat("0");
                        } else {
                            confirmWeekRatio = Float.parseFloat(confirmResultMap.get("weekAverageTime").toString());
                        }

                    } else {
                        if (ObjectUtils.isEmpty(confirmResultMap.get("weekAverageTime"))) {
                            confirmWeekRatio = Float.parseFloat(confirmResultMap.get("lastWeekAverageTime").toString());
                        } else {
                            confirmWeekRatio = Float.parseFloat(confirmResultMap.get("lastWeekAverageTime").toString()) - Float.parseFloat(confirmResultMap.get("weekAverageTime").toString());
                        }

                    }

                    //超时率 = 本月超时 - 上月超时
                    Float confirmWeekOverRatio;
                    if (ObjectUtils.isEmpty(confirmResultMap.get("lastWeekOver"))) {
                        if (ObjectUtils.isEmpty(confirmResultMap.get("weekOver"))) {
                            confirmWeekOverRatio = Float.parseFloat("0");
                        } else {
                            confirmWeekOverRatio = Float.parseFloat(confirmResultMap.get("weekOver").toString());
                        }

                    } else {
                        if (ObjectUtils.isEmpty(confirmResultMap.get("weekOver"))) {
                            confirmWeekOverRatio = Float.parseFloat(confirmResultMap.get("lastWeekOver").toString());
                        } else {
                            confirmWeekOverRatio = Float.parseFloat(confirmResultMap.get("lastWeekOver").toString()) - Float.parseFloat(confirmResultMap.get("weekOver").toString());
                        }

                    }


                    confirmResultMap.put("weekAuditRatio", confirmWeekRatio);
                    confirmResultMap.put("weekOverRatio", confirmWeekOverRatio); //本周比上周提升的超时率

                    break;
                case "lastWeek":
                    auditResultMap.put("lastWeekAverageTime", nodeMap.get("auditAverageTime") == null ? 0 : nodeMap.get("auditAverageTime"));
                    auditResultMap.put("lastWeekOver", nodeMap.get("auditOverTimeRatio") == null ? 0 : nodeMap.get("auditOverTimeRatio"));   //上周超时
                    confirmResultMap.put("lastWeekAverageTime", nodeMap.get("confirmAverageTime") == null ? 0 : nodeMap.get("confirmAverageTime"));
                    confirmResultMap.put("lastWeekOver", nodeMap.get("confirmOverTimeRatio") == null ? 0 : nodeMap.get("confirmOverTimeRatio"));
                    break;
                case "month":

                    auditResultMap.put("monthAverageTime", nodeMap.get("auditAverageTime") == null ? 0 : nodeMap.get("auditAverageTime") );
                    auditResultMap.put("monthOver", nodeMap.get("auditOverTimeRatio") == null ? 0 : nodeMap.get("auditOverTimeRatio"));   //本月超时

                    //审批效率 = 本月平均用时 - 上月平均用时
                    Float monthAuditRatio;
                    if (ObjectUtils.isEmpty(auditResultMap.get("lasMonthAverageTime"))) {
                        if (ObjectUtils.isEmpty(auditResultMap.get("lasMonthAverageTime"))) {
                            monthAuditRatio = Float.parseFloat("0");
                        } else {
                            monthAuditRatio = Float.parseFloat(auditResultMap.get("monthAverageTime").toString());
                        }

                    } else {
                        if (ObjectUtils.isEmpty(auditResultMap.get("monthAverageTime"))) {
                            monthAuditRatio = Float.parseFloat(auditResultMap.get("lasMonthAverageTime").toString());
                        } else {
                            monthAuditRatio = Float.parseFloat(auditResultMap.get("lasMonthAverageTime").toString()) - Float.parseFloat(auditResultMap.get("monthAverageTime").toString());
                        }

                    }

                    //超时率 = 本月超时 - 上月超时
                    Float monthOverRatio;
                    if (ObjectUtils.isEmpty(auditResultMap.get("lasMonthOver"))) {
                        if (ObjectUtils.isEmpty(auditResultMap.get("lasMonthOver"))) {
                            monthOverRatio = Float.parseFloat("0");
                        } else {
                            monthOverRatio = Float.parseFloat(auditResultMap.get("monthOver").toString());
                        }

                    } else {
                        if (ObjectUtils.isEmpty(auditResultMap.get("monthOver"))) {
                            monthOverRatio = Float.parseFloat(auditResultMap.get("lasMonthOver").toString());
                        } else {
                            monthOverRatio = Float.parseFloat(auditResultMap.get("lasMonthOver").toString()) - Float.parseFloat(auditResultMap.get("monthOver").toString());
                        }

                    }

                    auditResultMap.put("monthAuditRatio", monthAuditRatio); //审批效率
                    auditResultMap.put("monthOverRatio", monthOverRatio); //本月比上月提升的超时率


                    confirmResultMap.put("monthAverageTime", nodeMap.get("confirmAverageTime")  == null ? 0 : nodeMap.get("confirmAverageTime"));
                    confirmResultMap.put("monthOver", nodeMap.get("confirmOverTimeRatio") == null ? 0 : nodeMap.get("confirmOverTimeRatio"));
                    //审批效率 = 本月平均用时 - 上月平均用时
                    Float confirmMonthAuditRatio;
                    if (ObjectUtils.isEmpty(confirmResultMap.get("lasMonthAverageTime"))) {
                        if (ObjectUtils.isEmpty(confirmResultMap.get("monthAverageTime"))) {
                            confirmMonthAuditRatio = Float.parseFloat("0");
                        } else {
                            confirmMonthAuditRatio = Float.parseFloat(confirmResultMap.get("monthAverageTime").toString());
                        }

                    } else {
                        if (ObjectUtils.isEmpty(confirmResultMap.get("monthAverageTime"))) {
                            confirmMonthAuditRatio = Float.parseFloat(confirmResultMap.get("lasMonthAverageTime").toString());
                        } else {
                            confirmMonthAuditRatio = Float.parseFloat(confirmResultMap.get("lasMonthAverageTime").toString()) - Float.parseFloat(confirmResultMap.get("monthAverageTime").toString());
                        }

                    }

                    //超时率 = 本月超时 - 上月超时
                    Float confirmMonthOverRatio;
                    if (ObjectUtils.isEmpty(confirmResultMap.get("lasMonthOver"))) {
                        if (ObjectUtils.isEmpty(confirmResultMap.get("monthOver"))) {
                            confirmMonthOverRatio = Float.parseFloat("0");
                        } else {
                            confirmMonthOverRatio = Float.parseFloat(confirmResultMap.get("monthOver").toString());
                        }

                    } else {
                        if (ObjectUtils.isEmpty(confirmResultMap.get("monthOver"))) {
                            confirmMonthOverRatio = Float.parseFloat(confirmResultMap.get("lasMonthOver").toString());
                        } else {
                            confirmMonthOverRatio = Float.parseFloat(confirmResultMap.get("lasMonthOver").toString()) - Float.parseFloat(confirmResultMap.get("monthOver").toString());
                        }

                    }


                    confirmResultMap.put("monthAuditRatio", confirmMonthAuditRatio); //审批效率
                    confirmResultMap.put("monthOverRatio", confirmMonthOverRatio); //本月比上月提升的超时率

                    break;
                case "lastMonth":
                    auditResultMap.put("lasMonthAverageTime", nodeMap.get("auditAverageTime"));
                    auditResultMap.put("lasMonthOver", nodeMap.get("auditOverTimeRatio"));
                    confirmResultMap.put("lasMonthAverageTime", nodeMap.get("confirmAverageTime"));
                    confirmResultMap.put("lasMonthOver", nodeMap.get("confirmOverTimeRatio"));

                    break;
            }
//        }

        logger.info("-----------------auditResultMap:{}",auditResultMap);
        logger.info("-----------------confirmResultMap:{}",confirmResultMap);



    }

    public static Map<String,Object> actLogAverageUseTime4( List<YunProcessStatisticsEntity> processOverTimeList) throws ParseException {

        int auditNode = 0;
        int auditNodeOver = 0;
        int confirmNode = 0;
        int confirmNodeOver = 0;
//        BigDecimal auditTime = BigDecimal.ZERO; //运维审批组审批用时
        float auditTime = 0; //运维审批组审批用时
        float confirmTime = 0; //运维审批组审批用时
//        BigDecimal confirmTime = BigDecimal.ZERO; //运维确认完成用时
        Map<String,Object> nodeMap = new HashMap<>();
        Map<String,Object> nodeMaps = new HashMap<>();
        for (YunProcessStatisticsEntity entity:processOverTimeList){
            logger.info("-----------------entity:{}",JSON.toJSONString(entity));
            String releaseTime = entity.getReleaseTime();
            if(StringUtils.equals("按流程审批进行",releaseTime)){
                releaseTime = entity.getExpectedTime();
            }
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = simpleDateFormat.parse(releaseTime);
            long releaseTimeUnix = date.getTime();

            String auditDate = entity.getAuditDate();
            if(StringUtils.isNotEmpty(auditDate)) { //运维审批组节点
                auditNode++;
                Date date2 = simpleDateFormat.parse(auditDate);
                long auditDateUnix = date2.getTime();
                logger.info("-------------------------ddddd:{},{}",auditDateUnix,releaseTimeUnix);
                if(auditDateUnix > releaseTimeUnix) {
                    auditNodeOver++;
                }
                //计算超时率（超时流程/总流程）
                String overTimeRatio = auditNode == 0 ? "0" : auditNodeOver/auditNode*100 + "";
                nodeMap.put("auditOverTimeRatio",overTimeRatio);
                //计算平均用时
//                auditTime = auditTime.add(entity.getAuditTime()).divide(new BigDecimal(60),BigDecimal.ROUND_FLOOR);
                auditTime = auditTime + entity.getAuditTime().floatValue();
                logger.info("-------------------auditTime:{},{}",auditTime,auditNode );
//                nodeMap.put("auditAverageTime",auditTime.divide(new BigDecimal(auditNode),BigDecimal.ROUND_FLOOR).floatValue());
//                Math.round(auditNodeOver/auditNode*10000)/100.0;
                nodeMap.put("auditAverageTime",String.format("%.2f",Math.round(auditTime/auditNode)/60.0));
            }
            String confirmDate = entity.getConfirmDate();
            if(StringUtils.isNotEmpty(confirmDate)) { //运维确认完成
                confirmNode++;
                Date date2 = simpleDateFormat.parse(confirmDate);
                long confirmDateUnix = date2.getTime();
                logger.info("-------------------------ddddd:{},{}",confirmDateUnix,releaseTimeUnix);
                if(confirmDateUnix > releaseTimeUnix) {
                    confirmNodeOver++;
                }
                String overTimeRatio = confirmNode == 0 ? "0" : confirmNodeOver/confirmNode*100 + "";
                nodeMap.put("confirmOverTimeRatio",overTimeRatio);
                //计算平均用时
//                confirmTime = confirmTime.add(entity.getFinishTime()).divide(new BigDecimal(60),BigDecimal.ROUND_FLOOR);
                BigDecimal finishTime = entity.getFinishTime();
                if(finishTime!=null){
                    confirmTime = confirmTime + finishTime.floatValue();
                }
                logger.info("-------------------confirmTime:{},{}",confirmTime ,confirmNode);
                nodeMap.put("confirmAverageTime", String.format("%.2f",Math.round(confirmTime/confirmNode)/60.0) );
            }

        }
        logger.info("-------------------nodeMap:{}",JSON.toJSONString(nodeMap) );
        return nodeMap;



    }

}