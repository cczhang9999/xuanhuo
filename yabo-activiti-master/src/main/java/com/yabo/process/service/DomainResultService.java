package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.DomainResultEntity;

import java.util.List;

public interface DomainResultService extends BaseService<DomainResultEntity> {

    List<DomainResultEntity> findByBuyOrderNo(String id);

    List<DomainResultEntity> findByProcessInstanceId(String id);
}