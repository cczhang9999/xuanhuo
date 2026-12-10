package com.yabo.domainsPool.entity;

import lombok.Data;

import java.util.List;

@Data
public class S3DomainVo {
    //域名类型
    private String type;
    //域名集合
    private List<String> domainList;
    //数量
    private Integer number;
}
