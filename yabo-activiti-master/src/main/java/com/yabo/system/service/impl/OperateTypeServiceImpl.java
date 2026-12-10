package com.yabo.system.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.OperateTypeEntity;
import com.yabo.system.service.OperateTypeService;
import com.yabo.system.repository.OperateTypeRepository;

import java.util.List;

@Service
public class OperateTypeServiceImpl extends BaseServiceImpl<OperateTypeEntity> implements OperateTypeService {

    @Autowired
    private OperateTypeRepository operateTypeRepository;

    @Override
    public OperateTypeEntity findByActionCode(String code) {
        return operateTypeRepository.findByActionCode(code);
    }

    @Override
    public OperateTypeEntity findByUnProjectinterface(String actionCode, String reqMethod, String interfaceParam) {
        return operateTypeRepository.findByUnProjectinterface(actionCode, reqMethod, interfaceParam);
    }

    @Override
    public List<OperateTypeEntity> listByMethodAndProject(String projectCode, String reqMethod) {
        return operateTypeRepository.listByMethodAndProject(projectCode, reqMethod);
    }

    @Override
    public OperateTypeEntity findByActionCodeAndEnable(String actionCode) {
        return operateTypeRepository.findByActionCodeAndEnable(actionCode);
    }
}
