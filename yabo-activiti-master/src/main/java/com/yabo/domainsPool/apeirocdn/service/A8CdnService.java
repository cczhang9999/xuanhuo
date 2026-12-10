package com.yabo.domainsPool.apeirocdn.service;

import com.yabo.domainsPool.apeirocdn.entity.AddDomainRequestBean;
import com.yabo.domainsPool.apeirocdn.entity.DomainRequestBean;
import com.yabo.domainsPool.apeirocdn.entity.ProfilesRequestBean;

import java.util.List;

public interface A8CdnService {

    List<ProfilesRequestBean> getProfiles();

    List<DomainRequestBean> getDomians(String domain);

    Integer setCert(String domain);

    Integer addDomain(AddDomainRequestBean domainRequestBean);

    String getCnameStatus(Integer domainId);

    void deleteDomain(Integer domainId);

}
