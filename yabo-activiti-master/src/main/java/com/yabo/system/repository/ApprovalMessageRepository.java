package com.yabo.system.repository;

import com.yabo.system.entity.ApprovalMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

@Repository
public interface ApprovalMessageRepository extends JpaRepository<ApprovalMessageEntity, String>, JpaSpecificationExecutor<ApprovalMessageEntity> {


    @Modifying
    @Query(nativeQuery = true, value = "update approval_message p set p.ignored='1' where p.id in (:ids)")
    int messageIgnore(@Param("ids") Collection<String> ids);

    @Modifying
    @Query(nativeQuery = true, value = "update approval_message p set p.deleted='1' where p.id in (:ids)")
    int messageRemove(@Param("ids") Collection<String> ids);

}
