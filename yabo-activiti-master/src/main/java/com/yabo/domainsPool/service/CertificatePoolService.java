package com.yabo.domainsPool.service;


import com.yabo.base.service.BaseService;
import com.yabo.domainsPool.entity.CertificateEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface CertificatePoolService extends BaseService<CertificateEntity> {

    /**
     * 查询可用的数量
     */
    int findByStatus(int i, String type);

    List<CertificateEntity> saveAll(List<CertificateEntity> cerEntityListAll);

    List<CertificateEntity> findListByStatus(int i, int certCount, String domainType);

    List<CertificateEntity> findListByStatusAndProcessInstanceId(int i, String processInstanceId);

    CertificateEntity findByHostDomain(String domain);

    List<CertificateEntity> findAll();

    List<CertificateEntity> findByProcessInstanceId(String processInstanceId);

    String getSize(String code);

    int updateByIdList(List<String> list, int status);

    void saveByAll(Map<String,String> orderIdAndDomainMap, String type);

    List<String> findHostDomainByDomain(String d);

    List findAllByStatus(int i);
}
