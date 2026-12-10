package com.yabo.domainsPool.kscloud.createdomain;

import lombok.Data;

@Data
public class AddDomainResult {

    private String DomainId;
    /**
     * 域名当前状态
     */
    private String DomainStatus;

    private Integer statusCode;

    private String error;

}
