package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.GroupProcessEntity;
import com.yabo.process.repository.GroupProcessRepository;
import com.yabo.process.service.GroupProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroupProcessServiceImpl extends BaseServiceImpl<GroupProcessEntity> implements GroupProcessService {

    @Autowired
    private GroupProcessRepository groupProcessRepository;

    @Override
    public List<String> findGroupByGroupName() {
        return groupProcessRepository.findGroupByGroupName();
    }

    @Override
    public List<String> findByGroupName(String group) {
        return groupProcessRepository.findByGroupName(group);
    }
}
