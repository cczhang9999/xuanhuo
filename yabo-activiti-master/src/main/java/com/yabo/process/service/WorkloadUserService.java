package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.WorkloadUserEntity;

import java.util.List;

public interface WorkloadUserService extends BaseService<WorkloadUserEntity> {
    List<WorkloadUserEntity> findByGroupId(String groupId);

    List<String> findUserIdByGroupId(String groupId);

}
