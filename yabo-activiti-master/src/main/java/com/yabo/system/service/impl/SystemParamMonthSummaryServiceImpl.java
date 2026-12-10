package com.yabo.system.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.SystemParamMonthSummaryEntity;
import com.yabo.system.repository.SystemParamMonthSummaryRepository;
import com.yabo.system.service.SystemParamMonthSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SystemParamMonthSummaryServiceImpl extends BaseServiceImpl<SystemParamMonthSummaryEntity> implements SystemParamMonthSummaryService {

    @Autowired
    SystemParamMonthSummaryRepository systemParamMonthSummaryRepository;

    public List<String> getYearList(){
        return systemParamMonthSummaryRepository.getYearList();
    }

    public SystemParamMonthSummaryEntity findByUuidAndDate(String uuid,String year,String month){
        return systemParamMonthSummaryRepository.findByUuidAndDate(uuid,year,month);
    }
    public SystemParamMonthSummaryEntity findByUuid(String uuid){
        return systemParamMonthSummaryRepository.findByUuid(uuid);
    }


}

