package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.BibAutoPublishResultEntity;
import com.yabo.process.entity.DcAutoPublishResultEntity;
import com.yabo.process.repository.BibAutoPublishRepository;
import com.yabo.process.service.BibAutoPublishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class BibAutoPublishServiceImpl extends BaseServiceImpl<BibAutoPublishResultEntity> implements BibAutoPublishService {
    @Autowired
    private BibAutoPublishRepository bibAutoPublishRepository;

    @Override
    public BibAutoPublishResultEntity findByProcessInstanceId(String processInstanceId) {
        BibAutoPublishResultEntity entity = bibAutoPublishRepository.findByProcessInstanceId(processInstanceId);
        return entity;
    }
}
