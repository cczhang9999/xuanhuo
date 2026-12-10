package com.yabo.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ActLogEntity;
import org.apache.commons.lang3.StringUtils;
import org.apache.xpath.operations.Bool;


/**
 * 将日期和秒数转换为日时分秒，如：2天3小时23分32秒
 * @author haaland
 *
 */
public class TimeSwitch {

    public static void main(String[] args) {
        String time1 = secondToTime(1631443734);
        String time2 = dateToTime("2017/10/25 16:42:46", "yyyy/MM/dd HH:mm:ss");
     //   System.out.println(time1);
     //   System.out.println(time2);
        		SimpleDateFormat sdf= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        		java.util.Date date = new Date(1631443734000l);
        		String str = sdf.format(date);
        		System.out.println(str);
    }
    
    /**
     * 将秒数转换为日时分秒，
     * @param second
     * @return
     */
    public static String secondToTime(long second){
        long days = second / 86400;            //转换天数
        second = second % 86400;            //剩余秒数
        long hours = second / 3600;            //转换小时
        second = second % 3600;                //剩余秒数
        long minutes = second /60;            //转换分钟
        second = second % 60;                //剩余秒数
        if(days>0){
            return days + "天" + hours + "小时" + minutes + "分" + second + "秒";
        }else if(hours>0){
            return hours + "小时" + minutes + "分" + second + "秒";
        }else if(minutes>0) {
        	return minutes + "分" + second + "秒";
        }else {
        	return second + "秒";
        }
    }
    
    /**
     * 将日期转换为日时分秒
     * @param date
     * @return
     */
    public static String dateToTime(String date, String dateStyle){
        SimpleDateFormat format = new SimpleDateFormat(dateStyle);
        try {
            Date oldDate = format.parse(date);
            long time = oldDate.getTime();                    //输入日期转换为毫秒数
            long nowTime = System.currentTimeMillis();        //当前时间毫秒数
            long second = nowTime - time;                    //二者相差多少毫秒
            second = second / 1000;                            //毫秒转换为妙
            long days = second / 86400;
            second = second % 86400;
            long hours = second / 3600;
            second = second % 3600;
            long minutes = second /60;
            second = second % 60;
            if(days>0){
                return days + "天" + hours + "小时" + minutes + "分" + second + "秒";
            }else{
                return hours + "小时" + minutes + "分" + second + "秒";
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }
    /**
     * 计算每个节点审批用时
     * @param actLogs
     */
    public static void actLogUseTime(List<ActLogEntity> actLogs) {
    	Date operateTime=null;
    	for(ActLogEntity actLogEntity:actLogs) {
    		if(operateTime!=null) {
    			long number=(actLogEntity.getOperateTime().getTime()-operateTime.getTime())/1000;
    			actLogEntity.setUseTime(secondToTime(number));
    		}
    		operateTime=actLogEntity.getOperateTime();
    	}
    }


    //获取周第一天和最后一天
    public static String getStartOrEndDayOfWeek(long weeks,Boolean isFirst){
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        String today = format.format(date);
        LocalDate time = LocalDate.parse(today, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDate resDate = time.plusWeeks(weeks);
        DayOfWeek week = resDate.getDayOfWeek();
        int value = week.getValue();
        String dateStr;
        if(isFirst){
            dateStr = resDate.minusDays(value-1) + "";
        } else{
            dateStr = resDate.plusDays(7-value) + "";
        }
        return dateStr;

    }
    //获取y月第一天和最后一天
    public static String getStartOrEndDayOfMonth(long months,Boolean isFirst){
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat format2 = new SimpleDateFormat("yyyy");
        Date date = new Date();
        String today = format.format(date);
        int year = Integer.parseInt(format2.format(date));
        LocalDate time = LocalDate.parse(today, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDate resDate = time.plusMonths(months);
        Month month = resDate.getMonth();
        int length = month.length(resDate.isLeapYear());
        String dateStr;
        if(isFirst){
            dateStr = LocalDate.of(resDate.getYear(),month,1) + "";
        } else{
            dateStr = LocalDate.of(resDate.getYear(),month,length) + "";
        }
        return dateStr;

    }

    /**
     * 计算每个节点平均审批用时
     * @param actLogs
     */
    public static List<Object> actLogAverageUseTime(List<ActLogEntity> actLogs, String nodeStr) {

//        String aa = "{\"sub\":[],\"main\":[{\"node\":{\"name\":\"自动查询购买证书结果\",\"id\":\"node10\"},\"config\":true},{\"node\":{\"name\":\"自动配置WAF\",\"id\":\"node11\"},\"config\":true},{\"node\":{\"name\":\"自动购买域名\",\"id\":\"node3\"},\"config\":true},{\"node\":{\"name\":\"自动配置cdn\",\"id\":\"node4\"},\"config\":true},{\"node\":{\"name\":\"自动配置预案系统\",\"id\":\"node5\"},\"config\":true},{\"node\":{\"name\":\"自动调用gitlab\",\"id\":\"node6\"},\"config\":true},{\"node\":{\"name\":\"自动调用jenkins完成配置\",\"id\":\"node7\"},\"config\":true},{\"node\":{\"name\":\"自动解析DNS\",\"id\":\"node8\"},\"config\":true},{\"node\":{\"name\":\"购买证书\",\"id\":\"node9\"},\"config\":true},{\"node\":{\"name\":\"检测域名是否可用\",\"id\":\"sid-47297329-D0EA-4490-AF46-64A1D0FDAECF\"},\"config\":true},{\"node\":{\"name\":\"域名组审批\",\"id\":\"sid-6DC7261E-49E2-4192-836E-762E6FE02F67\"},\"config\":true},{\"node\":{\"name\":\"验收\",\"id\":\"sid-72D63635-35E5-4F16-85BB-C12E5945F629\"},\"config\":true},{\"node\":{\"name\":\"自动查询jenkins发布情况\",\"id\":\"sid-89FEF498-46BA-4AFF-87DC-04968C107ABA\"},\"config\":true},{\"node\":{\"name\":\"自动查询购买结果\",\"id\":\"sid-F2CE48C5-28AD-4864-B811-28C5976F03E4\"},\"config\":true},{\"node\":{\"name\":\"开始\",\"id\":\"startEvent\"},\"config\":true}]}";
        JSONObject nodeObject = JSONObject.parseObject(nodeStr);
        JSONArray nodeArray = JSONArray.parseArray(nodeObject.getString("main"));


        Date operateTime=null;
        Map<String,Double> timeMap = new HashMap<>();
        Map<String,Object> nodeMaps = new HashMap<>();
        Map<String,Integer> nodeCountMap = new HashMap<>();
        List<Object> nodeList = new ArrayList<>();
        double number = 0;
        String nodeKey = "";
        for(ActLogEntity actLogEntity:actLogs) {
//            System.out.println("-----------------------actLogEntity:" + actLogEntity.getTaskDefinitionKey() + "----" + actLogEntity.getUserName());
            Map<String,Object> nodeMap = new HashMap<>();
            if(operateTime!=null) {
                number = (actLogEntity.getOperateTime().getTime() - operateTime.getTime()) / 1000;
            }
            if(StringUtils.equals("sid-fe65587d-2422-42e3-8255-f274a74ed116",actLogEntity.getTaskDefinitionKey()) || StringUtils.equals("startEvent",actLogEntity.getTaskDefinitionKey()) ){
                number = 0;
            }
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
            }

            nodeMaps.put(nodeKey,nodeMap);

        }

        for(Map.Entry<String,Object> entry:nodeMaps.entrySet()){
            nodeList.add(entry.getValue());
        }
        return nodeList;
    }
}