package com.yabo.domainsPool.service;

import com.yabo.base.service.BaseService;
import com.yabo.domainsPool.entity.DomainAutoBuyPool;
import com.yabo.domainsPool.entity.DomainPoolVo;

import java.util.List;
import java.util.Map;

public interface DomainAutoBuyPoolService extends BaseService<DomainAutoBuyPool> {

    DomainPoolVo domainBuy(Integer domainType);

    List<DomainAutoBuyPool> saveAll(List<DomainAutoBuyPool> domainAutoBuyPoolList);

    List<DomainAutoBuyPool> findByStatusLimit(int status, int type);

    DomainAutoBuyPool findByDomain(String domain);

    Integer countByStatus(int stauts,int domainType);

    List<DomainAutoBuyPool> findByStatusAndDomainType(int status,int domainType);

    Map<String, Object> getDomainResult(String buyOrderNo);

    List<DomainAutoBuyPool> getDomainNS(List<String> listNS, Map<String, Object> params, Map<String, List<String>> domainMap,Integer domainType);

    String getWWWDomainsPoolSize();

    String getWWWYBFDomainsPoolSize();

    String getDomainsPoolSize();

  DomainAutoBuyPool getDomainByName(String domain);

    String getMeDomainsPoolSize();

    String getCcDomainsPoolSize();
}

