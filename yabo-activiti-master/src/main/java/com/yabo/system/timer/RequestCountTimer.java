package com.yabo.system.timer;


import com.yabo.configuration.RequestStatisticsConfig;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.system.entity.RoleGroupEntity;
import com.yabo.system.service.RequestCountService;
import com.yabo.util.RedisUtils;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.web.PageableDefault;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@Api(value = "requesrStatistics", tags = "接口调用统计")
@Component
@RestController
@RequestMapping("/requestCount")
public class RequestCountTimer {

    @Autowired
    private RequestCountService countService;


    @Scheduled(cron = "0 0 1 * * ?")
//    @GetMapping("/test")
    public Result saveMessage(){
        countService.saveMessage();
        return ResultUtil.success( ResponseCodeEnum.SUCCESS);
    }


    @GetMapping("/getUri")
    public Result getExtraUri(){
        List<String> extraUri = countService.getExtraUri();
        return ResultUtil.success(extraUri, ResponseCodeEnum.SUCCESS);
    }

}
