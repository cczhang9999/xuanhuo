package com.yabo.process.timer;

import com.yabo.process.entity.DomainResultEntity;
import com.yabo.process.service.DomainResultService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.service.ConfigurationService;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Slf4j
public class ProcessHistoryDelTimer {

    @Autowired
    private ProcessApplyService processApplyService;

    @Autowired
    private ConfigurationService configurationService;



    /**
     *  所有流程都保留3个月数据
     */
//    @Scheduled(cron = "0 0 1 * * ?")
    public void exeTask(){
        log.info("历史数据定时清理 -- 启动");
        int day = 0;
        try {
            day = Integer.parseInt(configurationService.getValueByCode("history.data.clean.month"));
        }catch (Exception e){
            log.info("-- 请正确配置history.data.clean.month参数 --！");
        }
        if (day <= 0){
            return;
        }
        processApplyService.delData(day);
        log.info("历史数据定时清理 -- 成功!!");
    }



}
