package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.DomainOfflineTagEntity;

public interface DomainOfflineTagService extends BaseService<DomainOfflineTagEntity>{
	 void batchInsert(List<DomainOfflineTagEntity> list);
	 void updateStatusByProcessInstanceId(String processInstanceId,String status);
}