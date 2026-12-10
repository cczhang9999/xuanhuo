package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.CustomAssigneeEntity;

public interface CustomAssigneeService extends BaseService<CustomAssigneeEntity> {

	CustomAssigneeEntity findByProcessKeyAndNameAndGroupId(String processKey, String name, String groupId);

	CustomAssigneeEntity findByProcessKeyAndName(String processDefinitionKey, String name);

}
