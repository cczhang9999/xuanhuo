package com.yabo.process.timer;


import com.alibaba.fastjson.JSON;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.AppPermissionService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisLock;
import com.yabo.util.RedisUtils;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/timerTest")
public class AppPermissionTimer {

    private static String app_permission_lock = "app_permission_lock";

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private ActLogService actLogService;

    @Autowired
    private AppPermissionService appPermissionService;

    /**
     * sso应用平台权限申请  延时启动
     */
    @Scheduled(cron = "1 0/1 * * * ?")
    @GetMapping("/timer")
    public void exeTask() {
        Date nowDate = new Date();
        long time = nowDate.getTime();
        RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);
        //  尝试获取锁
        boolean lock = redisLock.tryLock(app_permission_lock, "1", 10);
        //  判断缓存中是否有需要执行任务


        if (lock) {
            try {
                Set<String> set = redisUtils.zRange("app_permission_pre_trigger_key", 0, time);

                if (set.size() > 0) {

                    for (String processInstanceId : set) {
                        //  防止其中一个出现问题卡顿所有
                        try {
                            //  申请平台权限
                            log.info("sso外部域名平台延时启动流程号：" + processInstanceId);
                            String result = appPermissionService.ipAsync(processInstanceId);
                            //  修改日志详情
                            if ("申请平台权限成功".equals(result)) {
                                ActLogEntity actLogEntity = actLogService.findByProcessInstanceIdAndTaskDefinitionKey(processInstanceId, "node2");
                                String detail = actLogEntity.getDetail();
                                List<Map<String, Object>> messList = JSON.parseObject(detail, List.class);
                                for (Map<String, Object> map : messList) {
                                    String id = (String) map.get("id");
                                    if ("remark".equals(id)) {
                                        map.put("value", "申请平台权限成功");
                                    }
                                }
                                actLogEntity.setDetail(JSON.toJSONString(messList));
                                actLogService.save(actLogEntity);
                            }
                            //  redis移除该任务
                            redisUtils.zRemove("app_permission_pre_trigger_key", processInstanceId);
                            //  日志提醒输出
                            log.info("流程[" + processInstanceId + "]" + result);
                        } catch (Exception e) {
                            log.info("该流程：" + processInstanceId + ",权限申请失败，请排查！！！");
                            log.info(e.getMessage());
                        }
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                //解锁
                redisLock.releaseLock(app_permission_lock, "1");

            }
        } else {
            log.info("外部域名流程已经开启锁被占有");
        }
    }

}

