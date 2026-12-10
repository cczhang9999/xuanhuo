package com.yabo.system.service.impl;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.ConfigurationEntity;
import com.yabo.system.service.ConfigurationService;
import com.yabo.system.repository.ConfigurationRepository;

@Service
public class ConfigurationServiceImpl extends BaseServiceImpl<ConfigurationEntity> implements ConfigurationService {

	@Autowired
	private ConfigurationRepository configurationRepository;
	
	@Override
	public ConfigurationEntity findByCode(String code) {
		return configurationRepository.findByCode(code);
	}

	@Override
	public String getValueByCode(String code) {
		ConfigurationEntity configuration = findByCode(code);
		return configuration==null?null:configuration.getValue();
	}

	@Override
	public String getRequiredValueByCode(String code) throws Exception {
		ConfigurationEntity configuration = findByCode(code);
		if(configuration==null ||StringUtils.isEmpty(configuration.getValue())) {
			throw new Exception("必要值没有配置！");
		}
		return configuration.getValue();
	}


}
