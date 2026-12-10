package com.yabo.domainsPool.kscloud.domainconfig;

import lombok.Data;

@Data
public class IpProtectionConfig {
    /**
     * 配置是否开启或关闭 开启时，下述必须项为必填项；关闭时，只更改此标识，忽略后面的项目。
     * 取值：
     *
     */

    protected String Enable;

    /**
     * refer类型，取值：block：黑名单；allow：白名单，开启后必填
     */
    protected String IpType;

    /**
     * 逗号隔开的域名列表
     */
    protected String IpList;
    
}
