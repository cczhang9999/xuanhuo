package com.yabo.domainsPool.repository;


import com.yabo.domainsPool.entity.TkDomainEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TkDomainRepository extends JpaRepository<TkDomainEntity, String>, JpaSpecificationExecutor<TkDomainEntity> {

    @Query(nativeQuery = true, value = "SELECT * FROM tk_domains WHERE `domain` = :domain ")
    TkDomainEntity findByDomain(String domain);

    @Query(nativeQuery = true, value = "SELECT * FROM tk_domains WHERE `status` = :status AND `code` = :code")
    List<TkDomainEntity> findByStatusAndCode(String status, String code);

}
