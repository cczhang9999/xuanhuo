package com.yabo.domainsPool.kscloud.domainconfig;

/**
 * Created by CrazyHorse on 9/22/16.
 * 设置高级回源策略
 */
public class OriginAdvancedConfigRequest extends OriginAdvancedConfig {

 
    private String DomainId;

    public String getDomainId() {
        return DomainId;
    }

    public void setDomainId(String domainId) {
        DomainId = domainId;
    }


}
