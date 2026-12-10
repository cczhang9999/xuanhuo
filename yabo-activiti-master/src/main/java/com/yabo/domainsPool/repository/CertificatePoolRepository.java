package com.yabo.domainsPool.repository;

import com.yabo.domainsPool.entity.CertificateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CertificatePoolRepository extends JpaRepository<CertificateEntity, String>, JpaSpecificationExecutor<CertificateEntity> {

    @Query(nativeQuery = true,value = "SELECT COUNT(id) FROM domains_certificate_pool WHERE `status` = :i and `type` = :type ")
    int findByStatus(int i, String type);

    @Query(nativeQuery = true,value = "SELECT * FROM domains_certificate_pool WHERE `status` = :i and `type` = :domainType ORDER BY create_time ASC Limit :certCount")
    List<CertificateEntity> findListByStatus(int i, int certCount, String domainType);

    @Query(nativeQuery = true,value = "SELECT * FROM domains_certificate_pool WHERE `status` = :i AND `process_instance_id` = :processInstanceId")
    List<CertificateEntity> findListByStatusAndProcessInstanceId(int i, String processInstanceId);

    CertificateEntity findByHostDomain(String domain);

    List<CertificateEntity> findByProcessInstanceId(String processInstanceId);

    @Query(nativeQuery = true,value = "SELECT `value` FROM configuration WHERE `code` = :code")
    String getSize(String code);

    @Query(nativeQuery = true,value = "SELECT `host_domain` FROM domains_certificate_pool WHERE `domain` = :domain")
    List<String> findHostDomainByDomain(String domain);

    @Query(nativeQuery = true,value = "SELECT * FROM domains_certificate_pool WHERE `status` = :i")
    List<CertificateEntity> findAllByStatus(int i);
}
