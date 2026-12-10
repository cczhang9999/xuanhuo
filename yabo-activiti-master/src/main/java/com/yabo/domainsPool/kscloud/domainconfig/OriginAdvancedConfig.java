package com.yabo.domainsPool.kscloud.domainconfig;

public class OriginAdvancedConfig{
    /**
     * 配置高级回源策略的开启或关闭 取值: on、off。
     * 注意：开启后会关闭掉基础配置中的的回源配置。默认值关闭。
     * 开启时，下述必须项为必填项；关闭时，只更改此标识，忽略后面的项目。
     */

    private String Enable;
    /**
     * 源站类型 取值：ipaddr、 domain分别表示：IP源站、域名源站。
     */

    private String OriginType;

    /**
     * 主源站回源地址，可以是IP或域名；IP支持最多20个，以逗号区分，域名只能输入一个。IP与域名不能同时输入。
     */

    private String Origin;

    /**
     * rr: 轮询； quality: 按质量最优的topN来轮询回源
     */

    private String OriginPolicy;
    /**
     * 该项必填。取值1-10
     */

    private Long OriginPolicyBestCount;

    /**
     * 热备源站类型，取值：ipaddr、 domain，分别表示：IP源站、域名源站。
     */

    private String BackupOriginType;

    /**
     * 热备源站回源地址，可以是IP或域名；IP支持最多20个，以逗号区分，域名只能输入一个。IP与域名不能同时输入。
     */

    private String BackupOrigin;
    
}
