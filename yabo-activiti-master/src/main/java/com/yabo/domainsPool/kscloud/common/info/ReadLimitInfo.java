package com.yabo.domainsPool.kscloud.common.info;

public interface ReadLimitInfo {
    /**
     * Returns the read limit for mark-and-reset during retries; or -1 if not
     * available.
     */
    public int getReadLimit();
}
