package com.yabo.domainsPool.kscloud.controller;

import com.yabo.domainsPool.entity.ForceRedirectConfig;
import com.yabo.domainsPool.kscloud.common.KscCdnClient;
import com.yabo.domainsPool.kscloud.common.enums.*;
import com.yabo.domainsPool.kscloud.common.request.HttpsAuthDomainContentRequest;
import com.yabo.domainsPool.kscloud.common.request.HttpsAuthDomainOwnerRequest;
import com.yabo.domainsPool.kscloud.common.request.HttpsConfCertRequest;
import com.yabo.domainsPool.kscloud.common.request.HttpsSetCertRequest;
import com.yabo.domainsPool.kscloud.createdomain.AddDomainRequest;
import com.yabo.domainsPool.kscloud.createdomain.AddDomainResult;
import com.yabo.domainsPool.kscloud.createdomain.GetDomainBaseResult;
import com.yabo.domainsPool.kscloud.domainconfig.GetDomainConfigResult;
import com.yabo.domainsPool.kscloud.entity.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 金山云入口
 */
@RestController
@RequestMapping("/ks")
@Slf4j
public class KsController {

    KscCdnClient client;

    @PostConstruct
    public void init() {

        client = new KscCdnClient();
    }

    /**
     * 1.域名认领
     */
    @GetMapping("/GetDomainAuthContent/{domain}")
    public String GetDomainAuthContent(@PathVariable String domain) throws Exception {

        HttpsAuthDomainContentRequest request = new HttpsAuthDomainContentRequest();

        request.setDomainName(domain);

        HttpsAuthDomainContentRequest response = client.getDomainAuthContent(request);

        log.info("************域名认领结果：" + response);

        if (response.getStatusCode() != null && request.getStatusCode() == 500) {

            String content = response.getResult();

            log.info("****************错误返回值内容：" + content);

            if (content.contains("already")) {

                log.info("**********认领过的：" + response.getResult());

                HttpsAuthDomainOwnerRequest checkquest = new HttpsAuthDomainOwnerRequest();

                checkquest.setDomainName(domain);

                checkquest.setAuthType("dnsCheck");

                HttpsAuthDomainOwnerRequest checkResponse = client.getAuthDomainOwner(checkquest);

                String result = checkResponse.getContent();      //认证内容

                return result;

            } else {
                //domain operation failed.the domain name already exists.
                return "";
            }
        }

        String content = response.getContent();

        return content;
    }

    /**
     * 2.域名归属校验
     */
    @GetMapping("/authDomainOwner/{domainName}")
    public String authDomainOwner(@PathVariable String domainName) throws Exception {

        //txt解析完成后会有5s左右等待时间

        Thread.sleep(1000 * 5);

        log.info("*******************2.域名归属校验  " + domainName);

        HttpsAuthDomainOwnerRequest request = new HttpsAuthDomainOwnerRequest();

        request.setDomainName(domainName);

        request.setAuthType("dnsCheck");

        HttpsAuthDomainOwnerRequest response = client.getAuthDomainOwner(request);

        log.info("******************域名归属校验结果：" + response);

        String result = response.getResult();

        return result;

    }


    /**
     * 域名列表查询
     *
     * @throws Exception
     */
    @GetMapping("/getCdnDomains/{domainName}")
    public DomainSummary getCdnDomains(@PathVariable String domainName) throws Exception {

        log.info("****************域名列表查询:" + domainName);

        GetCdnDomainsRequest request = new GetCdnDomainsRequest();
        //设置查询条件,可以多个条件组合查询,也可无查询条件查所有
        request.setPageNumber(1l);
        request.setPageSize(10l);
        request.setDomainStatus(DomainStatus.ONLINE.getCode());

        request.setDomainName(domainName);//加速域名

        request.setFuzzyMatch("on");

        request.setProjectId("109741");

        GetCdnDomainsResult cdnDomains = client.getCdnDomains(request);

        DomainSummary[] domains = cdnDomains.getDomains();

        DomainSummary domain = null;

        if (domains != null && domains.length > 0) {
            domain = domains[0];
        }

        return domain;
    }


}
