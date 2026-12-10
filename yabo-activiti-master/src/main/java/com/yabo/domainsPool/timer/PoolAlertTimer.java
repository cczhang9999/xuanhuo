package com.yabo.domainsPool.timer;

import com.yabo.domainsPool.service.PoolAlertService;
import com.yabo.system.service.ConfigurationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 *  域名证书池 告警
 */
@Slf4j
@RestController
@RequestMapping("/domainPoolAlert")
public class PoolAlertTimer {


    @Autowired
    private PoolAlertService poolAlertService;


    @Scheduled(cron = "0 0 14 * * *")
    @GetMapping("/poolAlert")
    public void executeTask(){
        poolAlertService.executeTask();
    }

}
