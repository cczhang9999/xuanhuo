package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.DomainResultEntity;
import com.yabo.process.repository.DomainResultRepository;
import com.yabo.process.service.DomainResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DomainResultServiceImpl extends BaseServiceImpl<DomainResultEntity> implements DomainResultService {

    @Autowired
    private DomainResultRepository domainResultRepository;

    @Override
    public List<DomainResultEntity> findByBuyOrderNo(String id) {
        return domainResultRepository.findByBuyOrderNo(id);
    }

    @Override
    public List<DomainResultEntity> findByProcessInstanceId(String id) {
        return domainResultRepository.findByProcessInstanceId(id);
    }
}