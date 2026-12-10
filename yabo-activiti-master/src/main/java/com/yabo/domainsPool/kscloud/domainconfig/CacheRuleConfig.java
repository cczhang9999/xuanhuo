package com.yabo.domainsPool.kscloud.domainconfig;

public class CacheRuleConfig{
    /**
     * 由CacheRule组成的数组，表示缓存规则列表。
     * 注意：该数组是有序的。
     */
    private CacheRule[] CacheRules;

    public CacheRule[] getCacheRules() {
        return CacheRules;
    }

    public void setCacheRules(CacheRule[] cacheRules) {
        CacheRules = cacheRules;
    }
}