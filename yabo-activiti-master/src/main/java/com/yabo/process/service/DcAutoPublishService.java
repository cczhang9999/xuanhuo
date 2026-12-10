package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.DcAutoPublishResultEntity;

public interface DcAutoPublishService extends BaseService<DcAutoPublishResultEntity> {

    DcAutoPublishResultEntity findByPublishId(String publishId);
}
