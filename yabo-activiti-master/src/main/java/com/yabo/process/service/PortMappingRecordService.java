package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.PortMappingRecordEntity;

public interface PortMappingRecordService extends BaseService<PortMappingRecordEntity> {

	List<PortMappingRecordEntity> findByProcessInstanceId(String processInstanceId);

	PortMappingRecordEntity findByOriginIpAndOuterIp(String originIp, String outerIp);

}
