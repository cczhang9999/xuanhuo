package com.yabo.domainsPool.repository;

import com.yabo.domainsPool.entity.DomainAutoBuyPool;
import io.swagger.models.auth.In;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DomainAutoBuyRepository extends JpaRepository<DomainAutoBuyPool, String>, JpaSpecificationExecutor<DomainAutoBuyPool> {
    /**
     * 一次购买5条
     * @param status
     * @param type
     * @return
     */
    @Query(nativeQuery = true, value = "SELECT * FROM domains_buy_pool WHERE `status` = :status and `domain_type` = :type ORDER BY create_time DESC limit 3")
    List<DomainAutoBuyPool> findByStatusLimit(int status, int type);

    DomainAutoBuyPool findByDomain(String domain);

    Integer countByStatusAndDomainType(int status, int domainType);

    List<DomainAutoBuyPool> findByStatusAndDomainType(int status, int domainType);

    @Query(nativeQuery = true, value = "SELECT count(id) FROM domains_buy_pool WHERE `domain` = :domain AND `domain_type` = :domainType")
    Integer findByDomainAndDomainType(String domain, int domainType);
}
