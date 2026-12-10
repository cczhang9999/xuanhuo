package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.FormEntity;

public interface FormService extends BaseService<FormEntity> {
	public FormEntity findByModelKeyAndNodeId(String modelKey, String nodeId);

	public List<FormEntity> findByModelKey(String modelKey);

	public void removeByModelKey(String modelKey);

	
}
