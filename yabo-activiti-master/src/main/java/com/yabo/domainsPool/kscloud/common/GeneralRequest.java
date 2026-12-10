package com.yabo.domainsPool.kscloud.common;

import java.text.ParseException;
import java.util.Map;

/**
 * GeneralRequest
 * 定义统计分析请求通用方法
 */
public interface GeneralRequest {
    /**
     * 获取访问api,公用请求参数对象
     * @return
     */
    GeneralRequestParam getGeneralRequestParam();

    /**
     * 生成get请求的请求参数
     * @return
     * @throws KscClientException
     * @throws ParseException
     */
    Map<String,String> buildParams() throws  ParseException;
}
