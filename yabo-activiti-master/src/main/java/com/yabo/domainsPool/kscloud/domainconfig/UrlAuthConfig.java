package com.yabo.domainsPool.kscloud.domainconfig;

public class UrlAuthConfig{
    /**
     * 配置是否开启或关闭
     * 开启时，下述必须项为必填项；关闭时，只更改此标识，忽略后面的项目。
     * 取值
     */
    private String Enable;
    /**
     * 鉴权类型，只能输入一个
     * 取值
     */
    private String AuthType;
    /**
     * 主鉴权key，必须输入，输入大小写字母，数字，长度6到32位
     */
    private String Key1;
    /**
     * 副鉴权Key，输入大小写字母，数字，长度6到32位
     */
    private String Key2;
    /**
     * 鉴权缓存时间，支持B或C方式设置该参数，单位为秒；
     * URL鉴权的过期时间为指定“timestamp+timeout”;默认为1800s;
     */
    private String Timeout;
   
}
