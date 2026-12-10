package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.WorkloadGroupEntity;
import com.yabo.process.entity.WorkloadUserEntity;
import com.yabo.process.repository.WorkloadUserRepository;
import com.yabo.process.service.WorkloadGroupService;
import com.yabo.process.service.WorkloadUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkloadUserServiceImpl extends BaseServiceImpl<WorkloadUserEntity> implements WorkloadUserService {


    @Autowired
    private WorkloadUserRepository workloadUserRepository;

    @Override
    public List<WorkloadUserEntity> findByGroupId(String groupId) {
        return workloadUserRepository.findByGroupId(groupId);
    }

    @Override
    public List<String> findUserIdByGroupId(String groupId) {
        return workloadUserRepository.findUserIdByGroupId(groupId);
    }
}
