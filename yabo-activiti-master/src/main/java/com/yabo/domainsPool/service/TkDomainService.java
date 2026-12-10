package com.yabo.domainsPool.service;

import com.yabo.domainsPool.entity.DomainAutoBuyPool;
import com.yabo.domainsPool.entity.TkDomainEntity;

import java.util.List;

public interface TkDomainService {


    void saveEntity(TkDomainEntity tkDomainEntity);

    void updateEntity(String domain);

    List<TkDomainEntity> findByStatusAndCode(String status, String code);
}
