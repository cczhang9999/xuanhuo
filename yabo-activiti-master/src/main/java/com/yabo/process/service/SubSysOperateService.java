package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.OperateTypeLogEntity;

import java.util.List;

public interface SubSysOperateService extends BaseService<OperateTypeLogEntity> {

    List<OperateTypeLogEntity> findByProcessInstanceId(String processInstanceId);

    void updateMessage(OperateTypeLogEntity entity);

    OperateTypeLogEntity saveAndFlush2(OperateTypeLogEntity entity);

    void update2(OperateTypeLogEntity entity);
}
