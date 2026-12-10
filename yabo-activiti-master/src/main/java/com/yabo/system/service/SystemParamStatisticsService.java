package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.SystemParamStatisticsEntity;

import java.util.List;
import java.util.Map;


public interface SystemParamStatisticsService extends BaseService<SystemParamStatisticsEntity>{
    List<Map<String, String>> findByTime(String startTime, String endTime);

}
