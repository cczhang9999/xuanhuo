package com.yabo.domainsPool.apeirocdn.entity;

import lombok.Data;

import java.util.List;

@Data
public class DomainRequestResult extends CommonBean {

    private List<DomainRequestBean> cdn_a8_domains;

}
