package com.yabo.domainsPool.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.domainsPool.entity.TkDomainEntity;
import com.yabo.domainsPool.repository.CertificatePoolRepository;
import com.yabo.domainsPool.repository.TkDomainRepository;
import com.yabo.domainsPool.service.TkDomainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Slf4j
@Service
public class TkDomainServiceImpl extends BaseServiceImpl<TkDomainEntity> implements TkDomainService {

    @Autowired
    private TkDomainRepository tkDomainRepository;

    @Override
    public void saveEntity(TkDomainEntity tkDomainEntity) {
        saveAndFlush(tkDomainEntity);
        log.info("TK短域名购买成功");
    }

    @Override
    public void updateEntity(String domain) {
        TkDomainEntity entity = tkDomainRepository.findByDomain(domain);
        entity.setStatus("1");
        update(entity);
        log.info("TK短域名存储成功");
    }

    @Override
    public List<TkDomainEntity> findByStatusAndCode(String status, String code) {
        List<TkDomainEntity> list = tkDomainRepository.findByStatusAndCode(status, code);
        return list;
    }
}
