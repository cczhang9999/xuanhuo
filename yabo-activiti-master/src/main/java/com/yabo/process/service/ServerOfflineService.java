package com.yabo.process.service;



import java.util.Date;
import java.util.List;
import java.util.Map;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ServerOfflineEntity;

public interface ServerOfflineService extends BaseService<ServerOfflineEntity> {

	List<ServerOfflineEntity> findByProcessInstanceId(String processInstanceId);
	
	List<ServerOfflineEntity> selectServerApplyTime(Date applyTime);
	
	List<Map<String, String>> selectServerOfflineTimeExcel(String serverName,Date startTime,Date endTime);

    void updateResourceStatus(String id, String resourceStatus);
}
