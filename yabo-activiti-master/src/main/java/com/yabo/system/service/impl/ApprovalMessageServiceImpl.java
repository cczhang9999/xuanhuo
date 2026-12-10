package com.yabo.system.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.ApprovalMessageEntity;
import com.yabo.system.repository.ApprovalMessageRepository;
import com.yabo.system.service.ApprovalMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApprovalMessageServiceImpl extends BaseServiceImpl<ApprovalMessageEntity> implements ApprovalMessageService {

    @Autowired
    private ApprovalMessageRepository ApprovalMessageRepository;

    @Override
    public int messageIgnore(List<String> ids) {
        return ApprovalMessageRepository.messageIgnore(ids);
    }

    @Override
    public int messageRemove(List<String> ids) {
        return ApprovalMessageRepository.messageRemove(ids);
    }
}
