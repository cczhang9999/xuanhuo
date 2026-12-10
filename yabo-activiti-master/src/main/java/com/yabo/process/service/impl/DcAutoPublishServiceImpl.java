package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.DcAutoPublishResultEntity;
import com.yabo.process.repository.DcAutoPublishRepository;
import com.yabo.process.service.DcAutoPublishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DcAutoPublishServiceImpl extends BaseServiceImpl<DcAutoPublishResultEntity> implements DcAutoPublishService {

    @Autowired
    private DcAutoPublishRepository dcAutoPublishRepository;

    @Override
    public DcAutoPublishResultEntity findByPublishId(String publishId) {
        return dcAutoPublishRepository.findByPublishId(publishId);
    }
}
