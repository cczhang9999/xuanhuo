package com.yabo.domainsPool.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.yabo.domainsPool.entity.TencentCloudEntity;
import com.yabo.domainsPool.service.TencentCloudService;
import com.yabo.domainsPool.util.TencentCloudUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class TencentCloudServiceImpl implements TencentCloudService {

    /**
     * 生产解析记录   -该接口用于验证
     */
    @Override
    public String getCreateVerifyRecord(String domain){
        //构建参数
        TencentCloudEntity tencentCloudEntity = new TencentCloudEntity();
        tencentCloudEntity.setService("cdn");
        tencentCloudEntity.setHost("cdn.tencentcloudapi.com");
        tencentCloudEntity.setAction("CreateVerifyRecord");
        tencentCloudEntity.setVersion("2018-06-06");
        tencentCloudEntity.setAlgorithm("TC3-HMAC-SHA256");
        tencentCloudEntity.setHttpRequestMethod("POST");
        tencentCloudEntity.setContentType("application/json; charset=utf-8");
        tencentCloudEntity.setPayload("{\"Domain\":\"" + domain + "\"}");
        tencentCloudEntity.setCanonicalQueryString("");
        String result = null;
        try {
            //发送get请求
            log.info("开始发送腾讯云请求---------");
            result = TencentCloudUtil.sendPostRequest(tencentCloudEntity);
            log.info("腾讯云请求结束---------");
        } catch (Exception e) {
            throw new RuntimeException(e.toString());
        }
        return result;
//        {"Response":{"RequestId":"0bc9d9c2-b7b0-4abf-9274-ab37e4912693","SubDomain":"_cdnauth","Record":"20240511140602a449098ad78dc970536156a9c89dc217","RecordType":"TXT","FileVerifyUrl":"http:\/\/npjjbd.com\/verification.html","FileVerifyDomains":["npjjbd.com","dsdsa.npjjbd.com"],"FileVerifyName":"verification.html"}}

    }

    /**
     * 2.去cdn系统去解析
     * 3.验证域名解析  -该接口用于验证域名解析记录值前  GET
     */
    @Override
    public String getVerifyDomainRecord(String domain) {
        TencentCloudEntity tencentCloudEntity = new TencentCloudEntity();
        tencentCloudEntity.setService("cdn");
        tencentCloudEntity.setHost("cdn.tencentcloudapi.com");
        tencentCloudEntity.setAction("VerifyDomainRecord");
        tencentCloudEntity.setVersion("2018-06-06");
        tencentCloudEntity.setAlgorithm("TC3-HMAC-SHA256");
        tencentCloudEntity.setHttpRequestMethod("GET");
        tencentCloudEntity.setContentType("application/x-www-form-urlencoded; charset=utf-8");
        tencentCloudEntity.setPayload("");
        tencentCloudEntity.setCanonicalQueryString("Domain=" + domain);
        String result = null;
        try {
            //发送get请求
            log.info("开始发送腾讯云请求---------");
            result = TencentCloudUtil.sendGETRequest(tencentCloudEntity);
            log.info("腾讯云请求结束---------");
        } catch (Exception e) {
            throw new RuntimeException(e.toString());
        }
        return result;
    }

    /**
     * 4.添加域名
     * @return
     */
    @Override
    public String getAddCdnDomain(Map param) {
        //构建参数
        TencentCloudEntity tencentCloudEntity = new TencentCloudEntity();
        tencentCloudEntity.setService("cdn");
        tencentCloudEntity.setHost("cdn.tencentcloudapi.com");
        tencentCloudEntity.setAction("AddCdnDomain");
        tencentCloudEntity.setVersion("2018-06-06");
        tencentCloudEntity.setAlgorithm("TC3-HMAC-SHA256");
        tencentCloudEntity.setHttpRequestMethod("POST");
        tencentCloudEntity.setContentType("application/json; charset=utf-8");
        String params = JSONObject.toJSONString(param);
        tencentCloudEntity.setPayload(params);
        tencentCloudEntity.setCanonicalQueryString("");
        String result = null;
        try {
            //发送get请求
            log.info("开始发送腾讯云请求---------");
            result = TencentCloudUtil.sendPostRequest(tencentCloudEntity);
            log.info("腾讯云请求结束---------");
        } catch (Exception e) {
            throw new RuntimeException(e.toString());
        }
        return result;
    }


    /**
     * 5.获取Cname
     * @return
     */
    @Override
    public String getCname() {
        TencentCloudEntity tencentCloudEntity = new TencentCloudEntity();
        tencentCloudEntity.setService("cdn");
        tencentCloudEntity.setHost("cdn.tencentcloudapi.com");
        tencentCloudEntity.setAction("DescribeDomains");
        tencentCloudEntity.setVersion("2018-06-06");
        tencentCloudEntity.setAlgorithm("TC3-HMAC-SHA256");
        tencentCloudEntity.setHttpRequestMethod("GET");
        tencentCloudEntity.setContentType("application/x-www-form-urlencoded; charset=utf-8");
        tencentCloudEntity.setPayload("");
        tencentCloudEntity.setCanonicalQueryString("");
        String result = null;
        try {
            //发送get请求
            log.info("开始发送腾讯云请求---------");
            result = TencentCloudUtil.sendGETRequest(tencentCloudEntity);
            log.info("腾讯云请求结束---------");
        } catch (Exception e) {
            throw new RuntimeException(e.toString());
        }
        return result;
    }


}
