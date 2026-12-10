package com.yabo.domainsPool.kscloud.entity;

import lombok.Data;

@Data
public class GetCdnDomainsResult {
    /**
     * 页码
     */
    private long PageNumber;
    /**
     * 单页大小
     */
    private long PageSize;
    /**
     * 总条数
     */
    private long TotalCount;
    /**
     * Domain列表
     */
    private DomainSummary[] Domains;

}
