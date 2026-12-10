package com.yabo.domainsPool.kscloud;

import com.yabo.domainsPool.entity.ForceRedirectConfig;
import com.yabo.domainsPool.kscloud.domainconfig.GetDomainConfigResult;
import com.yabo.domainsPool.kscloud.common.KscCdnClient;
import com.yabo.domainsPool.kscloud.common.enums.*;
import com.yabo.domainsPool.kscloud.common.request.HttpsAuthDomainContentRequest;
import com.yabo.domainsPool.kscloud.common.request.HttpsAuthDomainOwnerRequest;
import com.yabo.domainsPool.kscloud.common.request.HttpsConfCertRequest;
import com.yabo.domainsPool.kscloud.common.request.HttpsSetCertRequest;
import com.yabo.domainsPool.kscloud.createdomain.AddDomainRequest;
import com.yabo.domainsPool.kscloud.createdomain.AddDomainResult;
import com.yabo.domainsPool.kscloud.createdomain.GetDomainBaseResult;
import com.yabo.domainsPool.kscloud.entity.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 金山云入口
 */
@Component
@Slf4j
public class KsAPIEntrance {

    KscCdnClient client;

    @PostConstruct
    public void init() {

        client = new KscCdnClient();
    }

    /**
     * 1.域名认领
     */
    public String GetDomainAuthContent(String domain) throws Exception {

        HttpsAuthDomainContentRequest request = new HttpsAuthDomainContentRequest();

        request.setDomainName(domain);

        HttpsAuthDomainContentRequest response = client.getDomainAuthContent(request);

        log.info("************域名认领结果：" + response);

        if (response.getStatusCode() != null && response.getStatusCode() == 500) {

            String content = response.getError();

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
    public String authDomainOwner(String domainName) throws Exception {

        //txt解析完成后会有5s左右等待时间
        Thread.sleep(6000);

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
     * 3.添加加速域名
     **/
    public Boolean addDomainBase(String domainName) throws Exception {

        AddDomainRequest request = new AddDomainRequest();

        request.setProjectId("109741");     //项目id

//        request.setDomainName("ff3Z91.hhymym.com");//加速域名
        request.setDomainName(domainName);

        request.setCdnType(CdnTypeEnum.page.getValue());//加速类型

        request.setCdnProtocol(CdnProtocolEnum.HTTP.getValue());//客户访问边缘节点的协议。默认http
        request.setOriginType(OriginTypeEnum.IPADDR.getValue());//源站类型

        request.setOrigin("16.163.136.60,34.92.113.130");//源站域名
        request.setOriginProtocol(CdnProtocolEnum.HTTP.getValue());//回源协议
        request.setOriginPort(80);//源站域名端口号
        request.setRegions(RegionsEnum.CN.getValue());//加速区域，默认CN， 可以输入多个，以逗号间隔。

        AddDomainResult domainResult = client.addDomainBase(request);

        log.info("**************添加加速域名返回：" + domainResult);

        if (domainResult.getStatusCode() != null && domainResult.getStatusCode() == 500) {

            String content = domainResult.getError();

            log.info("****************错误返回值内容：" + content);

            if (content.contains("already")) {

                return true;
            }

            return false;
        }

        return true;
    }


    /**
     * 为单域名或者多域名配置证书，多域名用英文半角逗号隔开
     * Eable取值on或者off，DomainIds必填。
     * on的时候，CertificateId为空的时候，证书名称，证书内容，证书私钥必填
     * off的时候，只有DomainIds是必填
     *
     * @throws Exception
     */
    public Boolean configCertificate(String domain, Map<String, String> certMap, String domainId) throws Exception {

        log.info("*****************为单域名或者多域名配置证书:域名{},ID{}:", domain, domainId);

        String key = certMap.get("key");

        String cert = certMap.get("cert");

        HttpsConfCertRequest request = new HttpsConfCertRequest();

        request.setEnable("on");

        request.setDomainIds(domainId);

        request.setCertificateName(domain);

        request.setServerCertificate(cert);

        request.setPrivateKey(key);

        HttpsConfCertRequest result = client.configCertificate(request);

        log.info("*******************ks配置证书返回结果:" + result);

        Integer statusCode = result.getStatusCode();

        if (statusCode != null && statusCode == 500) {

            String content = result.getError();

            log.info("****************错误返回值内容：" + content);

            if (content.contains("already")) {

                return true;
            }

            return false;
        }

        log.info("******************添加证书成功，证书ID："+result.getCertificateId());

        return true;
    }

    /**
     * 更新证书
     * 证书名称一旦确定，不能修改，此处证书名称非必传
     *
     * @throws Exception
     */

    public void setCertificate(Map<String, String> certMap) throws Exception {

        String key = certMap.get("key");

        String cert = certMap.get("cert");

        HttpsSetCertRequest request = new HttpsSetCertRequest();

        request.setCertificateId("23848");

        request.setCertificateName("ff3Z91.hhymym.com");

        request.setServerCertificate(cert);

        request.setPrivateKey(key);

        client.setCertificate(request);
    }

    public void getCertificates() throws Exception {
        HttpsGetCertRequest request = new HttpsGetCertRequest();
        request.setPageNum(1L);
        request.setPageSize(50L);

        HttpsGetCertResponse response = client.getCertificates(request);

        Assert.assertNotNull(response);
    }


    /**
     * 根据ID查询域名详细
     */
    public GetDomainBaseResult getCdnDomainBasic(String domainId) throws Exception {

        log.info("*******************根据ID查询域名详细:" + domainId);

        GetDomainBaseResult cdnDomainBasic = client.getCdnDomainBasic(domainId);

        return cdnDomainBasic;
    }


    /**
     * 域名列表查询
     *
     * @throws Exception
     */
    public DomainSummary getCdnDomains(String domainName) throws Exception {

        log.info("****************域名列表查询:" + domainName);

        GetCdnDomainsRequest request = new GetCdnDomainsRequest();
        //设置查询条件,可以多个条件组合查询,也可无查询条件查所有
        request.setPageNumber(1l);
        request.setPageSize(10l);
//        request.setDomainStatus(DomainStatus.ONLINE.getCode());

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

    /**
     * 设置缓存策略
     */
    public void setCacheRule() throws Exception {
        CacheConfigRequest request = new CacheConfigRequest();
        request.setDomainId("2D04S36");
        //添加缓存规则
        List<CacheRule> rules = new ArrayList<CacheRule>();
        CacheRule rule = new CacheRule();
        rule.setCacheRuleType(CacheRuleTypeEnum.FILE_SUFFIX.getValue());
        rule.setCacheTime(10l);
        rule.setValue("jpg");
        rules.add(rule);
        rule = new CacheRule();
        rule.setCacheRuleType(CacheRuleTypeEnum.DIRECTORY.getValue());
        rule.setCacheTime(100l);
        rule.setValue("/aaa/");
        rules.add(rule);
        request.setCacheRules(rules);

        client.setCacheRule(request);
    }


    /**
     * 设置强制跳转
     *
     * @throws Exception
     */
    public void setForceRedirectConfig(String domainId) {

        log.info("****************金山云设置墙跳：" + domainId);
        try {

            ForceRedirectConfig request = new ForceRedirectConfig();

            request.setDomainId(domainId);//待设置域名id

            request.setRedirectType("https");

            client.setForceRedirectConfig(request);

            GetDomainConfigResult domainConfigs = client.getDomainConfigs(domainId);

            log.info("********************金山云墙跳结果 ：" + domainConfigs);

            String redirectType = domainConfigs.getForceRedirectConfig().getRedirectType();

            log.info("********************金山云墙跳设置完成：" + redirectType);

        } catch (RuntimeException e) {
            e.printStackTrace();
        }

    }

    public void deleteCdnDomainBasic(String domainId) {

        try {

            log.info("*******************删除加速域名：" + domainId);

            client.startStopCdnDomain(domainId, ActionTypeEnum.STOP);

            domainId = client.deleteCdnDomain(domainId);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

}
