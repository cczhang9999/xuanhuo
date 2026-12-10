package com.yabo.domainsPool.apeirocdn.entity;

import com.yabo.domainsPool.kscloud.common.GeneralRequest;
import com.yabo.domainsPool.kscloud.common.GeneralRequestParam;
import lombok.Data;

import java.util.Map;

/**
 * 添加加速域名
 *
 */
@Data
public class AddDomainRequestBean implements GeneralRequest {

    private Integer profileId;

    private String domain;

    private Boolean useSystemCert;

    @Override
    public GeneralRequestParam getGeneralRequestParam() {
        return new GeneralRequestParam("POST", "", "cdn-a8-domain");
    }

    @Override
    public Map<String, String> buildParams() {
        return null;
    }

}
