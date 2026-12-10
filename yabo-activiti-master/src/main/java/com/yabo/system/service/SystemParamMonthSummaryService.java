package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.ReportParamConfigEntity;
import com.yabo.system.entity.SystemParamMonthSummaryEntity;

import java.util.List;
import java.util.Map;


public interface SystemParamMonthSummaryService extends BaseService<SystemParamMonthSummaryEntity>{
    SystemParamMonthSummaryEntity findByUuidAndDate(String uuid,String year,String month);
    List<String> getYearList();
    SystemParamMonthSummaryEntity findByUuid(String uuid);
}
