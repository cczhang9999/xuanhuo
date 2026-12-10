package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.EmailSendOutRecordEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * @author dennis
 */
public interface EmailSendOutRecordService extends BaseService<EmailSendOutRecordEntity> {

    Page<EmailSendOutRecordEntity> getAll(Pageable pageable);

    EmailSendOutRecordEntity getByProcessInstanceId(String processInstanceId);

}
