package com.yabo.domainsPool.entity;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DomainPoolVo {

    private String buyOrderNo;

    private Map<String, List<String>> domainMap;

    private List<String> listNS;

}
