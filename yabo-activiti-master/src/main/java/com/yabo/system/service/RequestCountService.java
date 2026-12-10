package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.RequestCountEntity;

import java.util.List;


public interface RequestCountService extends BaseService<RequestCountEntity> {

    void saveMessage();


    List<String> getExtraUri();
}
