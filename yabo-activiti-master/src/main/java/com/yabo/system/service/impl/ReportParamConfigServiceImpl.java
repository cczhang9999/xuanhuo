package com.yabo.system.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.ReportParamConfigEntity;
import com.yabo.system.repository.ReportParamConfigRepository;
import com.yabo.system.service.ReportParamConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportParamConfigServiceImpl extends BaseServiceImpl<ReportParamConfigEntity> implements ReportParamConfigService {

    @Autowired
    ReportParamConfigRepository reportParamConfigRepository;

    public ReportParamConfigEntity findByUuid(String uuid){
        return reportParamConfigRepository.findByUuid(uuid);
    }

    public List<ReportParamConfigEntity> findIsDel(int isDel){
        return reportParamConfigRepository.findByIsDel(isDel);
    }

}

