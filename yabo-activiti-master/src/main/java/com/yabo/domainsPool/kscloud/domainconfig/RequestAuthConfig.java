package com.yabo.domainsPool.kscloud.domainconfig;

/**
 * RequestAuthConfig
 * <p>
 * 时间+共享秘钥防盗链
 *
 */
public class RequestAuthConfig {

    /**
     * 需要接入CDN的域名ID
     */
    private String DomainId;

    /**
     * 配置是否开启或关闭
     */
    private String Enable;

    /**
     * 防盗链类型 类型1：对应typeA  类型2:对应typeB
     */
    private String AuthType;

    /**
     * 主密钥
     */
    private String Key1;

    /**
     * 副密钥list,以逗号分隔
     */
    private String Key2;

    /**
     * 有效期
     */
    private Long ExpirationTime;
    
}
