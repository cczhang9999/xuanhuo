package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.DomainOfflineTagGroupEntity;

public interface DomainOfflineTagGroupService extends BaseService<DomainOfflineTagGroupEntity>{
	 void batchInsert(List<DomainOfflineTagGroupEntity> list);
	 void updateStatusByProcessInstanceId(String processInstanceId,String status);
}
