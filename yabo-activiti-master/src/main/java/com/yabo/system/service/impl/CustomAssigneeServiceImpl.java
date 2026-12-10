package com.yabo.system.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.CustomAssigneeEntity;
import com.yabo.system.repository.CustomAssigneeRepository;
import com.yabo.system.service.CustomAssigneeService;

@Service
public class CustomAssigneeServiceImpl extends BaseServiceImpl<CustomAssigneeEntity> implements CustomAssigneeService {

	@Autowired
	private CustomAssigneeRepository customAssigneeRepository;
	
	@Override
	public CustomAssigneeEntity findByProcessKeyAndNameAndGroupId(String processKey, String name, String groupId) {
		return customAssigneeRepository.findByProcessKeyAndNameAndGroupId(processKey, name, groupId);
	}

	@Override
	public CustomAssigneeEntity findByProcessKeyAndName(String processDefinitionKey, String name) {
		return customAssigneeRepository.findByProcessKeyAndName(processDefinitionKey, name);
	}

}
