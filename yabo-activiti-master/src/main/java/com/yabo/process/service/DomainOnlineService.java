package com.yabo.process.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.DomainOnlineEntity;


public interface DomainOnlineService extends BaseService<DomainOnlineEntity>{
	 void batchInsert(List<DomainOnlineEntity> list);
	 Page<DomainOnlineEntity> findAllByPageable(String project,String domain,String tag,String processInstanceId,Date startTime,Date endTime,Pageable pageable);
	 List<Map<String, String>> selectDomainOnlineTimeExcel(String project,String domain,String tag,Date startTime,Date endTime);
	 void updateStatusByProcessInstanceId(String processInstanceId,String status);
	 List<DomainOnlineEntity> findByProcessInstanceId(String processInstanceId);
}
