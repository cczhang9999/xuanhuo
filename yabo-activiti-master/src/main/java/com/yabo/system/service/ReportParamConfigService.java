package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.ReportParamConfigEntity;

import java.util.List;


public interface ReportParamConfigService extends BaseService<ReportParamConfigEntity>{
    ReportParamConfigEntity findByUuid(String uuid);
    List<ReportParamConfigEntity> findIsDel(int isDel);

}
