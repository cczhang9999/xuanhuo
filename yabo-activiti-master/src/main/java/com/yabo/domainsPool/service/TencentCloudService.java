package com.yabo.domainsPool.service;

import java.util.Map;

public interface TencentCloudService {

    String getCreateVerifyRecord(String domain);

    String getVerifyDomainRecord(String domain);


    String getAddCdnDomain(Map param);

    String getCname();

}
