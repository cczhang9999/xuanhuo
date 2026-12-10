package com.yabo.domainsPool.kscloud.common.request;

import com.yabo.domainsPool.kscloud.common.GeneralRequest;
import com.yabo.domainsPool.kscloud.common.GeneralRequestParam;
import lombok.Data;

import java.util.Map;

/**
 * 配置证书参数
 * Created by YANGXUEYI on 2017/7/13.
 */
@Data
public class HttpsSetCertRequest implements GeneralRequest {
    /**
     * 证书对应的唯一ID
     */
//    @NonNull
    private String CertificateId;

    /**
     * 安全证书名称
     */
    private String CertificateName;

    /**
     * 域名对应的安全证书内容
     */
//    @FieldValidate
    private String ServerCertificate;

    /**
     * 安全证书对应的私钥内容
     */
//    @FieldValidate
    private String PrivateKey;

    @Override
    public GeneralRequestParam getGeneralRequestParam() {
        return new GeneralRequestParam("SetCertificate", "2016-09-01","/2016-09-01/cert/SetCertificate");
    }

    @Override
    public Map<String, String> buildParams() {
        return null;
    }

}
