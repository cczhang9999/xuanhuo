package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.GroupProcessEntity;

import java.util.List;

public interface GroupProcessService extends BaseService<GroupProcessEntity> {
    List<String> findGroupByGroupName();

    List<String> findByGroupName(String group);
}
