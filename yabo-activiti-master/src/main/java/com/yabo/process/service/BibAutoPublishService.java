package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.BibAutoPublishResultEntity;


public interface BibAutoPublishService extends BaseService<BibAutoPublishResultEntity> {

    BibAutoPublishResultEntity findByProcessInstanceId(String processInstanceId);

}
