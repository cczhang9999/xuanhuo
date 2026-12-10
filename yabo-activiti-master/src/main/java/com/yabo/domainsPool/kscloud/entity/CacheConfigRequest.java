package com.yabo.domainsPool.kscloud.entity;

import lombok.Data;
import java.util.List;

@Data
public class CacheConfigRequest {

    private String DomainId;
    /**
     * 由CacheRule组成的数组，表示缓存规则列表。注意：该数组是有序的。
     */

    private List<CacheRule> CacheRules;
    
}
