package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ProcessPublishHisEntity;

import java.util.List;

public interface ProcessPublishHisService extends BaseService<ProcessPublishHisEntity> {
	List<ProcessPublishHisEntity> selectByProcInstId(String procInstId);
	
	String findLastTimeByProcInstId(String procInstId);

	List<String> findHistoryIdByProId(String proId);

	ProcessPublishHisEntity findByHistoryId(String historyId);

}
