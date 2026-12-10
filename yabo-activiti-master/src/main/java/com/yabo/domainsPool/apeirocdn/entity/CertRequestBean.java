package com.yabo.domainsPool.apeirocdn.entity;

import com.yabo.domainsPool.kscloud.common.GeneralRequest;
import com.yabo.domainsPool.kscloud.common.GeneralRequestParam;
import lombok.Data;

import java.util.Date;
import java.util.Map;

/**
 * 证书
 *
 */
@Data
public class CertRequestBean implements GeneralRequest {

    private Integer id;

    private String cert_key_raw;

    private String cert_pem_raw;

    private String keypairname;

    private String common;

    private Date end_date;

    @Override
    public GeneralRequestParam getGeneralRequestParam() {
        return new GeneralRequestParam("POST", "", "cdn-a8-cert");
    }

    @Override
    public Map<String, String> buildParams() {
        return null;
    }

}
