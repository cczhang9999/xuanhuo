package com.yabo.domainsPool.apeirocdn.controller;

import com.yabo.constant.ResponseCodeEnum;
import com.yabo.domainsPool.apeirocdn.entity.DomainRequestBean;
import com.yabo.domainsPool.apeirocdn.entity.ProfilesRequestBean;
import com.yabo.domainsPool.apeirocdn.service.A8CdnService;
import com.yabo.domainsPool.apeirocdn.service.impl.A8CdnServiceImpl;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * a8cdn入口
 */
@RestController
@RequestMapping("/a8cdn")
@Slf4j
public class A8Controller {

    @Autowired
    private A8CdnService a8CdnService;

    /**
     * 1.获取专案全部
     */
    @GetMapping("/getprofiles")
    public Result getProfiles() {

        List<ProfilesRequestBean> list = a8CdnService.getProfiles();

        return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);

    }

    /**
     * 2.获取域名
     */
    @GetMapping("/getdomains")
    public Result getDomains(@RequestParam(required = false) String domain) {

        List<DomainRequestBean> domians = a8CdnService.getDomians(domain);

        return ResultUtil.success(domians, ResponseCodeEnum.SUCCESS);
    }

    /**
     * 3.删除域名
     */
    @GetMapping("/deletedomains")
    public Result deleteDomains(@RequestParam Integer domainId) {

        a8CdnService.deleteDomain(domainId);

        return ResultUtil.success(ResponseCodeEnum.SUCCESS);

    }


    @Test
    public void testDomain() {
/*
        String domain = "a8s302.cqabsled.com";
        AddDomainRequestBean domainRequestBean = new AddDomainRequestBean();
        domainRequestBean.setDomain(domain);
        domainRequestBean.setProfileId(13);

        A8CdnServiceImpl service = new A8CdnServiceImpl();
*/

        A8CdnServiceImpl service = new A8CdnServiceImpl();
        service.setCert("urs313.cqabsled.com");


    }


}
