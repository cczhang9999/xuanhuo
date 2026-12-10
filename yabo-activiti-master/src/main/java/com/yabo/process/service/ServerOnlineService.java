package com.yabo.process.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ServerOnlineEntity;

public interface ServerOnlineService extends BaseService<ServerOnlineEntity> {

	List<ServerOnlineEntity> findByProcessInstanceId(String processInstanceId);
	List<ServerOnlineEntity> selectServerApplyTime(Date applyTime) ;
	List<Map<String, String>> selectServerOnlineTimeExcel(String serverName,Date startTime,Date endTime);
	void batchInsert(List<ServerOnlineEntity> list);
}
