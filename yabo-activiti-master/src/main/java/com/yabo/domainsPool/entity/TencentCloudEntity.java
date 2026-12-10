package com.yabo.domainsPool.entity;

import lombok.Data;

@Data
public class TencentCloudEntity {
    //服务
    private String service;
    //域名
    private String host;
    //地域
    private String region;
    //方法名
    private String action;
    //版本
    private String version;
    //签名方式
    private String algorithm;
    //发送请求方式
    private String httpRequestMethod;
    //请求类型
    private String contentType;
    //请求体  get为空字符串  post为json字符串
    private String payload;
    //请求头
    private String canonicalQueryString;
}
