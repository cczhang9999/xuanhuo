package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.EmailSendOutRecordEntity;
import com.yabo.process.repository.EmailSendOutRecordRepository;
import com.yabo.process.service.EmailSendOutRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * @author dennis
 */
@Service
public class EmailSendOutRecordServiceImpl extends BaseServiceImpl<EmailSendOutRecordEntity> implements EmailSendOutRecordService {

    @Autowired
    EmailSendOutRecordRepository emailSendOutRecordRepository;

    @Override
    public Page<EmailSendOutRecordEntity> getAll(Pageable pageable) {
        return emailSendOutRecordRepository.findAll(pageable);
    }

    @Override
    public EmailSendOutRecordEntity getByProcessInstanceId(String processInstanceId) {
        return emailSendOutRecordRepository.findByProcessInstanceId(processInstanceId);
    }
}
