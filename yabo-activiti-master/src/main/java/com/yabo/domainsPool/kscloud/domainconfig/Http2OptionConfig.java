package com.yabo.domainsPool.kscloud.domainconfig;

/**
 * description：
 * 设置HTTP 2.0
 * https://docs.ksyun.com/documents/6262
 */
public class Http2OptionConfig {

    private String DomainId;

    private String Enable;

    public String getEnable() {
        return Enable;
    }

    public void setEnable(String enable) {
        Enable = enable;
    }

    public String getDomainId() {
        return DomainId;
    }

    public void setDomainId(String domainId) {
        DomainId = domainId;
    }
}
