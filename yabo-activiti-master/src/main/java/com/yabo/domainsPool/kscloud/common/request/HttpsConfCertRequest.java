package com.yabo.domainsPool.kscloud.common.request;

import com.yabo.domainsPool.kscloud.common.GeneralRequest;
import com.yabo.domainsPool.kscloud.common.GeneralRequestParam;
import lombok.Data;

import java.text.ParseException;
import java.util.Map;

/**
 * 配置证书请求信息
 */
@Data
public class HttpsConfCertRequest implements GeneralRequest {

    /**
     * 开启、关闭设置服务证书，取值：on：开启，off：关闭，默认为off，当选择开启时，以下为必填
     */
    private String Enable;

    /**
     * domainid列表，英文逗号隔开
     */
    private String DomainIds;

    /**
     * 金山云生成的安全证书唯一性ID，若输入证书ID，则以下内容可不填写，若无证书ID，则以下内容为必填
     */
    private String CertificateId;

    /**
     * 安全证书名称
     */
    private String CertificateName;

    /**
     * 域名对应的安全证书内容
     */
    private String ServerCertificate;

    private Integer statusCode;
    /**
     * 安全证书对应的私钥内容
     */
    private String PrivateKey;

    private String Result;

    private String error;
    @Override
    public GeneralRequestParam getGeneralRequestParam() {
        return new GeneralRequestParam("ConfigCertificate","2016-09-01","/2016-09-01/cert/ConfigCertificate");
    }

    @Override
    public Map<String, String> buildParams() throws  ParseException {
        return null;
    }


}
