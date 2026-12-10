package com.yabo.system.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.SystemParamStatisticsEntity;
import com.yabo.system.repository.ReportParamConfigRepository;
import com.yabo.system.repository.SystemParamStatisticsRepository;
import com.yabo.system.service.SystemParamStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SystemParamStatisticsServiceImpl extends BaseServiceImpl<SystemParamStatisticsEntity> implements SystemParamStatisticsService {

    @Autowired
    SystemParamStatisticsRepository systemParamStatisticsRepository;

    public List<Map<String, String>> findByTime(String startTime,String endTime){
        return systemParamStatisticsRepository.findByTime(startTime,endTime);
    };
}

