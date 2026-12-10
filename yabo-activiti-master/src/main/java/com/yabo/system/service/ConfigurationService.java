package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.ConfigurationEntity;

public interface ConfigurationService extends BaseService<ConfigurationEntity> {

	ConfigurationEntity findByCode(String code);

	String getValueByCode(String code);
	
	public String getRequiredValueByCode(String code) throws Exception;

}
