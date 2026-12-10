package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.DomainOfflineProjectEntity;

public interface DomainOfflineProjectService extends BaseService<DomainOfflineProjectEntity>{
	 void batchInsert(List<DomainOfflineProjectEntity> list);
	 void updateStatusByProcessInstanceId(String processInstanceId,String status);
}
