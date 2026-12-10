package com.yabo.process.service.impl;


import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ServerOfflineEntity;
import com.yabo.process.repository.ServerOfflineRepository;
import com.yabo.process.service.ServerOfflineService;

@Service
public class ServerOfflineServiceImpl extends BaseServiceImpl<ServerOfflineEntity> implements ServerOfflineService {

	@Autowired
	private ServerOfflineRepository serverOfflineRepository;
	
	@Override
	public List<ServerOfflineEntity> findByProcessInstanceId(String processInstanceId) {
		return serverOfflineRepository.findByProcessInstanceId(processInstanceId);
	}
	
	@Override
	public List<ServerOfflineEntity> selectServerApplyTime(Date applyTime) {
		return serverOfflineRepository.selectServerApplyTime(applyTime);
	}
	
	@Override
	public List<Map<String, String>> selectServerOfflineTimeExcel(String serverName,Date startTime,Date endTime) {
		return serverOfflineRepository.selectServerOfflineTimeExcel(serverName,startTime,endTime);
	}

	@Override
	public void updateResourceStatus(String id, String resourceStatus) {
		serverOfflineRepository.updateResourceStatus(id, resourceStatus);
	}
}
