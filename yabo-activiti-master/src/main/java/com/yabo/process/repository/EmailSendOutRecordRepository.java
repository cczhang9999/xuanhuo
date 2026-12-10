package com.yabo.process.repository;

import com.yabo.process.entity.EmailSendOutRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * @author dennis
 */
@Repository
public interface EmailSendOutRecordRepository extends JpaRepository<EmailSendOutRecordEntity, String>, JpaSpecificationExecutor<EmailSendOutRecordEntity> {
    EmailSendOutRecordEntity findByProcessInstanceId(String processInstanceId);
}
