package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.EmailContentEntity;

public interface EmailContentService extends BaseService<EmailContentEntity> {

	List<EmailContentEntity> findByProcessInstanceIdAndNodeIdOrderByCreateTimeDesc(String processInstanceId, String nodeId);

}
