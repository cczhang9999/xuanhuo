package com.yabo.domainsPool.controller;


import com.yabo.constant.ResponseCodeEnum;
import com.yabo.domainsPool.forest.NewWafClient;
import com.yabo.domainsPool.service.NewWafService;
import com.yabo.system.service.ConfigurationService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;


@Slf4j
@Api(value = "NewWafController", tags = "新waf页面控制层")
@RestController
@RequestMapping("/newWaf")
public class NewWafController {


    @Autowired
    private NewWafService newWafService;

    /**
     *  查询防护组信息
     * @return
     */
    @GetMapping("/findCloudGroups")
    public Result findCloudGroups(){
        Map cloudGroups = newWafService.getCloudGroups();
        return ResultUtil.success(cloudGroups, ResponseCodeEnum.SUCCESS);
    }

    /**
     *  查询账号信息
     * @return
     */
    @GetMapping("/wafAccounts")
    public Result wafAccounts(){
        Map wafAccounts = newWafService.getWafAccounts();
        return ResultUtil.success(wafAccounts, ResponseCodeEnum.SUCCESS);
    }

}
