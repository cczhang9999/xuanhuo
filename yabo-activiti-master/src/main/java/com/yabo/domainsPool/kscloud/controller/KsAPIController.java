package com.yabo.domainsPool.kscloud.controller;

import com.yabo.domainsPool.entity.ForceRedirectConfig;
import com.yabo.domainsPool.kscloud.domainconfig.GetDomainConfigResult;
import com.yabo.domainsPool.kscloud.entity.*;
import com.yabo.domainsPool.kscloud.common.KscCdnClient;
import com.yabo.domainsPool.kscloud.common.enums.*;
import com.yabo.domainsPool.kscloud.common.request.HttpsAuthDomainContentRequest;
import com.yabo.domainsPool.kscloud.common.request.HttpsAuthDomainOwnerRequest;
import com.yabo.domainsPool.kscloud.common.request.HttpsConfCertRequest;
import com.yabo.domainsPool.kscloud.common.request.HttpsSetCertRequest;
import com.yabo.domainsPool.kscloud.createdomain.AddDomainRequest;
import com.yabo.domainsPool.kscloud.createdomain.AddDomainResult;
import com.yabo.domainsPool.kscloud.createdomain.GetDomainBaseResult;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.ArrayList;
import java.util.List;

/**
 * HttpsTest
 * 证书管理单元测试
 * Created by YANGXUEYI on 2017/7/13.
 */
@Component
public class KsAPIController {

    KscCdnClient client;

    @PostConstruct
    public void init() {

        client = new KscCdnClient();
    }

    /**
     * 为单域名或者多域名配置证书，多域名用英文半角逗号隔开
     * <p>
     * 说明：
     * <p>
     * Eable取值on或者off，DomainIds必填。
     * on的时候，CertificateId为空的时候，证书名称，证书内容，证书私钥必填
     * off的时候，只有DomainIds是必填
     * @throws Exception
     */

    public void testConfigCertificate() throws Exception {
        HttpsConfCertRequest request = new HttpsConfCertRequest();
        request.setEnable("on");

        request.setDomainIds("");
        request.setCertificateName("2D09VN9_test");
        request.setServerCertificate("-----BEGIN CERTIFICATE-----\n" +

                "+U+EGOF31pUgw7FLg5Tb0ejhE1aOmjYybWCt6FTldPBHHEDCcQZjOEXn56YG\n" +
                "-----END CERTIFICATE-----\n");
        request.setPrivateKey("-----BEGIN PRIVATE KEY-----\n" +
                "Uh7RZC32iKP+TdxeXlTpHKxfCfp5NvXRoH5BBnI2kcwvmEMKKToWYppv99/jmXQA\n" +
                "bT7gY3gln0TZI6WyJTxCZ7NJIg==\n" +
                "-----END PRIVATE KEY-----\n");
        client.configCertificate(request);
    }

    /**
     * 更新证书
     * <p>
     * 注意
     * <p>
     * 证书名称一旦确定，不能修改，此处证书名称非必传
     * @throws Exception
     */
@Test
    public void testSetCertificate() throws Exception {
        HttpsSetCertRequest request = new HttpsSetCertRequest();
        request.setCertificateId("23848");
        request.setCertificateName("ff3Z91.hhymym.com");
        request.setServerCertificate("-----BEGIN CERTIFICATE-----\n" +
        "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\n"+
        "hzfwQoTVcnvqeQ9EIftyNIRwVFg=\n"+
        "-----END CERTIFICATE-----\n"+
        "-----BEGIN CERTIFICATE-----\n"+
        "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\n"+
        "nLRbwHOoq7hHwg==\n"+
        "-----END CERTIFICATE-----\n"+
        "-----BEGIN CERTIFICATE-----\n"+
        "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\n"+
                "-----END CERTIFICATE-----");

        request.setPrivateKey("-----BEGIN PRIVATE KEY-----\n" +
                "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCnoM/0M1prg5Ev\n"+
                "42i8PhdpPSNSbRdRbfuHBAzYCdmvqhTicUpBc50WhKml5eLHOu6g7L1+4wvbFfzq\n"+
                "YL1gfW+AURR3rkSEtyOJjMxR7F68ivykmrJbds+cPuVmuBZCqD9ldPH3Kwz0yJo5\n"+
                "sL9Y/X9MVplK97moxHkoylqLJp464ZSHflOogCvySXmVeKPPoZjzHWdL7iWbnZh2\n"+
                "dfimJd+HbFTt04g5JN3rLGKjJvWFWWO4hJ3xFPwX9Cy6Zwk1mXI61YVwlBc923LA\n"+
                "Y9/12mG4i9fnsSPYeMivdtz29YQwTlTPtdIXQtMrceqSj6p0FCOfBIRe+lwrr9G+\n"+
                "Iffmnr33AgMBAAECggEALn9iD8gK5dXZ+SGolMbYcZ2+5YdTN4g9hCcwdODOnHae\n"+
                "Um3AfkVWpr9n25fX/xGuzb69lavfRwdjX5Q0E8bXng1fkw8o/HNcjTQcHQFnCf+3\n"+
                "suUiYlKjpiCgO40Gx7ip1TfKQpiTgHcAqM4JVeMDY6aF4RC0VEcjoJf4465zp7sm\n"+
                "IQSOjjvE/oJIXhrgan0eQZ6vaLwCA90ZAVb/nVYJClg5QTxB+BCpHU3EQYf8sfsS\n"+
                "Ek45JGe0ZNFJoILMV5Ox5RSyDIuhs+oNBU0fVdPgvlPoSfCDQjNvKRbInyxBWG+J\n"+
                "78ZphJrmTA8opBO3tdyVRhMsQV3FyLnkZv7Bp0+skQKBgQDVgXC2WNuD2pH3IyDA\n"+
                "FFSbxJUAsS4fzb33Ye8iq53WM8kJSYAFDKeT4AAJeKT7kZxw1P7vBP29eDjp1AKX\n"+
                "0fhIA8KLCkcnEkKXduIJt/4Jia35+TbkkPbWVEm5cz7mSLcxRAby6hqhUvoOEdID\n"+
                "VIS6vyZckNHMgeDqryAU0u+JaQKBgQDI/dHMpO80WOY8aRZ/qJP3fwqeSypx/D6d\n"+
                "ihWvqAPFcfszvOuq4YkAyePRMsjc5qi2QnllttWKPOg/ZXbHrfRtG9EZj2H8zvQx\n"+
                "zZiVsIsDBnSqEav0WiDqVgXlUGnnY8v/hNzGi+HJARpcIFt5jyvjk827I7xH+lzk\n"+
                "M5c0kczAXwKBgQCjI+YZH2qUpMWV/rx+qMpBwANO5RPmb1Jxnd6ZMmNHkohR1VzB\n"+
                "/vppbub4VbxTEd9lBAvMXZb5WMy8NyjIE0PQ2zajAXZ+71/81nU/kdzGMvLCKGB+\n"+
                "ZBqIiR1QXDQ6yGNafK2GncU9cebqK0m7C7Dj9T19y5bT2oYfLTOpVch8yQKBgFtw\n"+
                "FZ0rP+Opufyrtl+XWtGSy0reWU4H+piDNIB4SFbwFt8fyHsyJbjlIC6REw5kJUbd\n"+
                "kQr0FcvRD7uftlz7R6LHr+YX8/UmVbO+m/clnOhgbHzek0MUKbtSLVZ4seVh4nG5\n"+
                "iRMOmkZuqQZWdickOkxLdqH3jPWV8eKjkduJpQOzAoGBAM/0CBPYiRQ9N0BpApxi\n"+
                "JV5U3/cgdpG+Lw6CZmyWpM2xdt3Msgn12+woFS7T/9mpV34tUWaUVZtwaP973nVN\n"+
                "gwFTv44lPZ8IlWS6527+BpJg+ljtkihzLqvyoaNt+y1k7hU9L+MkFP5/6aJzH89Q\n"+
                "Ngat5thtPlVs2INmNe2k8pFS\n"+
                "-----END PRIVATE KEY-----\n");
        client.setCertificate(request);
    }

    /**
     * 删除证书
     * @throws Exception
     */

/*    public void testRemoveCertificates() throws Exception {
        HttpsRemoveCertRequest request = new HttpsRemoveCertRequest();
        request.setCertificateIds("911,910");
        client.removeCertificates(request);
    }
    /**
     * 分页获取用户证书列表
     * @return
     * @throws Exception
     */
@Test
  public void testGetCertificates() throws Exception {
        HttpsGetCertRequest request = new HttpsGetCertRequest();
        request.setPageNum(1L);
        request.setPageSize(50L);

        HttpsGetCertResponse response = client.getCertificates(request);

        Assert.assertNotNull(response);
    }

    /**
     * 认证结果查询
     * */
    public void AuthDomainOwner() throws Exception {

        HttpsAuthDomainOwnerRequest request = new HttpsAuthDomainOwnerRequest();
//        request.setDomainName("ws.8dihj9.com");   //true

//        request.setDomainName("*.bigokq.com");
        request.setDomainName("ff3Z91.hhymym.com"); //true
//        request.setDomainName("futwb-h5.0n441y.com");
        request.setAuthType("dnsCheck");

        HttpsAuthDomainOwnerRequest response = client.getAuthDomainOwner(request);

//        Asserts.notBlank(response);
    }

    //1.认证
    @Test
    public void GetDomainAuthContent() throws Exception {

        HttpsAuthDomainContentRequest request = new HttpsAuthDomainContentRequest();

        request.setDomainName("ff3Z91.hhymym.com"); //0b28d31f8a5383524cbb9417ea378809

        HttpsAuthDomainContentRequest response = client.getDomainAuthContent(request);
// Content 3d5ab1957b8fd3c0f5e9f59db0b83538  1c4f7dc8-18c7-4c75-9ef2-1bbb8b0965d8
//        Asserts.notBlank(response);
    }

/**
 * 根据ID查询域名详细
 * */
    @Test
    public void testGetCdnDomainBasic() throws Exception {
//        GetDomainBaseResult cdnDomainBasic = client.getCdnDomainBasic("2D04UE9");
        GetDomainBaseResult cdnDomainBasic = client.getCdnDomainBasic("2D04S36");
        Assert.assertNotNull(cdnDomainBasic.getDomainName());
    }
    /**
     * 添加域名
     * **/
    @Test
    public void testAddDomainBase() throws Exception {

        AddDomainRequest request = new AddDomainRequest();

        request.setProjectId("109741");     //项目id

        request.setDomainName("ff3Z91.hhymym.com");//加速域名

        request.setCdnType(CdnTypeEnum.page.getValue());//加速类型

        request.setCdnProtocol(CdnProtocolEnum.HTTP.getValue());//客户访问边缘节点的协议。默认http
        request.setOriginType(OriginTypeEnum.DOMAIN.getValue());//源站类型

        request.setOrigin("newwaf.gcp.pay.zfwaf.com");//源站域名
        request.setOriginProtocol(CdnProtocolEnum.HTTP.getValue());//回源协议
        request.setOriginPort(80);//源站域名端口号
        request.setRegions(RegionsEnum.CN.getValue());//加速区域，默认CN， 可以输入多个，以逗号间隔。

        AddDomainResult addDomainResult = client.addDomainBase(request);

        Assert.assertNotNull(addDomainResult.getDomainId());

    }

    /**
     * 域名列表查询
     *
     * @throws Exception
     */
    @Test
    public void testGetCdnDomains() throws Exception {
        GetCdnDomainsRequest request = new GetCdnDomainsRequest();
        //设置查询条件,可以多个条件组合查询,也可无查询条件查所有
        request.setPageNumber(1l);
        request.setPageSize(30l);
//        request.setCdnType(CdnTypeEnum.video.getValue());
        request.setDomainStatus(DomainStatus.ONLINE.getCode());
//        request.setDomainName("bigokq.com");
        request.setDomainName("ff3Z91.hhymym.com");//加速域名
        request.setFuzzyMatch("on");
        request.setProjectId("109741");

        GetCdnDomainsResult cdnDomains = client.getCdnDomains(request);

        DomainSummary[] domains = cdnDomains.getDomains();
        for (DomainSummary domain : domains) {
            System.out.println(domain.getDomainName());
        }

        System.out.println(cdnDomains.getDomains());
        Assert.assertTrue(cdnDomains.getDomains().length > 0);
    }

    /**
     * 设置缓存策略
     *
     * */
    @Test
    public void testSetCacheRule() throws Exception {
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
    @Test
    public void testSetForceRedirectConfig() {
        ForceRedirectConfig request = new ForceRedirectConfig();
        request.setDomainId("2D04S36");//待设置域名id
        request.setRedirectType("https");

        client.setForceRedirectConfig(request);

        GetDomainConfigResult domainConfigs = client.getDomainConfigs("2D04S36");
        Assert.assertEquals("on", domainConfigs.getForceRedirectConfig().getRedirectType());
    }

    @Test
    public void getID(){

 /*       String runtimeName = ManagementFactory.getRuntimeMXBean().getName();

        int i = Integer.parseInt(runtimeName.split("@")[0]);

        System.out.println("id:"+i);*/

      /*

        String[] split = domain.split("\\.");

        String aa=split[0];

        domain.replaceAll(aa,"*");

        System.out.println(domain);*/
        String domain ="2www.ddfjl.com.fff";
        String host = domain.substring(domain.indexOf(".")+1);

        System.out.println(host);
    }


}
