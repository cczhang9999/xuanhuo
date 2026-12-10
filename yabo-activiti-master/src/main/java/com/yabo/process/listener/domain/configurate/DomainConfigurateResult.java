package com.yabo.process.listener.domain.configurate;


import com.alibaba.fastjson.annotation.JSONField;

import lombok.Data;

import java.util.List;

/**
 * @author leiz
 */
@Data
public class DomainConfigurateResult {

    private DomainConfigurateStatus status;
    @JSONField(name = "domains_ns_ok")
    private List<String> domainNsOk;
    @JSONField(name = "domains_ns_fail")
    private List<String> domainNsFail;
    @JSONField(name = "domains_add_ok")
    private List<String> domainAddOk;
    @JSONField(name = "domains_add_fail")
    private List<String> domainAddFail;
    @JSONField(name = "domains_ts_ok")
    private List<String> domainTsOk;

    @JSONField(name = "domains_ts_fail")
    private List<String> domainTsFail;
    @JSONField(name = "domains_not_added")
    private List<String> domainNotAdd;
    @JSONField(name = "domains_not_in")
    private List<String> domainNotIn;
    @JSONField(name = "domains_added")
    private List<String> domainAdd;
    @JSONField(name = "domains_ok")
    private List<String> domainOk;
    @JSONField(name = "domains_fail")
    private List<String> domainFail;
}
