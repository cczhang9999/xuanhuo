package com.yabo.process.service.impl;


import com.alibaba.fastjson.JSON;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.forest.RotaChangeClient;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.service.RotaChangeService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.ConfigurationService;
import com.yabo.system.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricTaskInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RotaChangeServiceImpl implements RotaChangeService {


    @Resource
    private RotaChangeClient rotaChangeClient;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private ProcessApplyService processApplyService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private UserService userService;

    /**
     * 获取当天班次
     *
     * @param userId
     * @param date
     * @return
     */
    @Override
    public Map getRotaMessage(String userId, String date) {

        String token = configurationService.getValueByCode("cmdb.fetch.token");
        String url = configurationService.getValueByCode("rota.url");
        int user = Integer.parseInt(userId);

        String[] split = date.split("-");
        int year = Integer.parseInt(split[0]);
        int month = Integer.parseInt(split[1]);
        int day = Integer.parseInt(split[2]);

        Map<String, Object> result = new HashMap<>();

        try {

            Map<String, Object> rotaMessage = rotaChangeClient.getRotaMessage(url, token, user, year, month, day);
            if ("200".equals(String.valueOf(rotaMessage.get("code")))) {
                Map data = (Map) rotaMessage.get("data");
                List<Map<String, Object>> list = (List) data.get("list");
                result = list.get(0);
            }
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        return result;
    }


    /**
     * 修改班次
     *
     * @return
     */
    @Override
    public boolean update(String processInstanceId) {
        String token = configurationService.getValueByCode("cmdb.fetch.token");
        String url = configurationService.getValueByCode("rota.url");
        //  从申请表中查询申请表单信息
        ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);

        String detail = processApplyEntity.getDetail();   // 解析申请表单信息

        log.info("detail: " + detail);
        List jsonList = JSON.parseObject(detail, List.class);
        List<Map<String, Object>> jsList = (List<Map<String, Object>>) jsonList.get(0);

        String userId = processApplyEntity.getUserId();  // 获取用户id

        // 设定日期格式
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        // 创建 SimpleDateFormat 对象，指定字符串日期的格式
        SimpleDateFormat ymSdf = new SimpleDateFormat("yyyy-MM-dd");

        //  请求参数集合
        List<Map> list = new ArrayList<>();
        Map<String, Object> param = new HashMap<>();

        for (Map<String, Object> map : jsList) {

            String id = String.valueOf(map.get("id"));
            try {
                if ("dateList".equals(id)) {
                    String date = (String) map.get("value");
                    log.info("date: " + date);
                    List<String> dateList = Arrays.asList(date.split(","));
                    for (String str : dateList) {
                        //  内部参数集合
                        HashMap<String, Object> item = new HashMap<>();

                        String[] split = str.split("日期:");
                        String aStr = split[1].trim();
                        String[] split1 = aStr.split("是否休假:");
                        String day = split1[0].trim();  // 日期： 2025-09-30

                        Date dayTate = ymSdf.parse(day);
                        long dayStamp = dayTate.getTime() / 1000;

                        String bStr = split1[1].trim();
                        String[] split2 = bStr.split("上班时间:");
                        String holiday = split2[0].trim();  //  是否休假
                        if ("是".equals(holiday)) {
                            int b_holiday = 1;
                            item.put("b_holiday", b_holiday);
                            item.put("date", day);
                            item.put("end_time", dayStamp);
                            item.put("start_time", dayStamp);
                            item.put("user_id", Integer.parseInt(userId));
                            list.add(item);
                            continue;
                        }
                        String cStr = split2[1].trim();
                        String[] split3 = cStr.split("下班时间:");
                        String startTimeStr = split3[0].trim();   //  上班时间
                        String startTime = day + " " + startTimeStr;  //   真正的上班时间

                        String dStr = split3[1].trim();
                        String endTime = "";
                        if (dStr.contains("隔天")) {
                            String[] split4 = dStr.split("隔天");
                            String endTimeStr = split4[0].trim();  //  下班时间


                            // 将字符串转换为 Date 对象
                            Date yndDate = ymSdf.parse(day);
                            // 使用 Calendar 对象加一天
                            Calendar calendar = Calendar.getInstance();
                            calendar.setTime(yndDate);
                            calendar.add(Calendar.DAY_OF_MONTH, 1); // 增加一天
                            // 获取加一天后的日期
                            yndDate = calendar.getTime();
                            // 输出转换后的 Date 对象

                            endTime = ymSdf.format(yndDate) + " " + endTimeStr;  //  真正的下班时间

                        } else {
                            endTime = day + " " + dStr.trim();
                        }


                        long startTimeStamp = 0L;
                        long endTimeStamp = 0L;

                        Date startStamp = sdf.parse(startTime);
                        Date endStamp = sdf.parse(endTime);
                        // 获取时间戳
                        startTimeStamp = startStamp.getTime() / 1000;
                        endTimeStamp = endStamp.getTime() / 1000;


                        int b_holiday = 2;
                        item.put("b_holiday", b_holiday);
                        item.put("date", day);
                        item.put("end_time", endTimeStamp);
                        item.put("start_time", startTimeStamp);
                        item.put("user_id", Integer.parseInt(userId));
                        list.add(item);

                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 获取审批人信息
        List<HistoricTaskInstance> hisList = historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId).orderByTaskCreateTime().desc().list();

        String assigneeId = "";
        String assigneeName = "";
        //  发布节点忽略
        if (hisList.size() > 0) {
            HistoricTaskInstance historicTaskInstance = hisList.get(0);

            //  获取上一个节点的审批人
            if (historicTaskInstance != null) {
                assigneeId = historicTaskInstance.getAssignee();
                Optional<UserEntity> startUser = userService.findById(assigneeId);
                assigneeName = startUser.get().getName();

            } else {
                log.info("上一节点信息获取失败");
            }

        }
        param.put("items", list);
        param.put("operator", assigneeName);
        param.put("operator_id", Integer.parseInt(assigneeId));
        log.info("调班接口参数：" + param);

        try {
            Map<String, Object> result = rotaChangeClient.update(url, token, param);
            String status = String.valueOf(result.get("code"));
            if (status.equals("200")) {
                return true;
            } else {
                return false;
            }
        }catch (Exception e){
            log.info("班次系统调用失败 ： " + e.getMessage());
            return false;
        }

    }


}
