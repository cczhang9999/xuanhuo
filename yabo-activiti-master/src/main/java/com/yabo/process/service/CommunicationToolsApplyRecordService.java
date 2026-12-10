package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.CommunicationToolsApplyRecordEntity;

public interface CommunicationToolsApplyRecordService extends BaseService<CommunicationToolsApplyRecordEntity> {

	List<CommunicationToolsApplyRecordEntity> findByProcessInstanceId(String processInstanceId);

}
