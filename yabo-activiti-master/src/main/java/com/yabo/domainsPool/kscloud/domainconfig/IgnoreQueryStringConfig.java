package com.yabo.domainsPool.kscloud.domainconfig;

import lombok.Data;

@Data
public class IgnoreQueryStringConfig{

    private String DomainId;
    /**
     * 配置过滤参数功能的开启或关闭
     * 取值
     */
    private String Enable;

    private String HashKeyArgs;

}