package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.ServiceOrderRecordEntity;

public interface ServiceOrderRecordService extends BaseService<ServiceOrderRecordEntity> {

	ServiceOrderRecordEntity findByProcessInstanceId(String processInstanceId);

}
