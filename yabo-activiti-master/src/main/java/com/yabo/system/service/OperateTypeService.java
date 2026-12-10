package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.OperateTypeEntity;

import java.util.List;

public interface OperateTypeService extends BaseService<OperateTypeEntity> {

	OperateTypeEntity findByActionCode(String code);
	OperateTypeEntity findByUnProjectinterface(String actionCode,String reqMethod,String interfaceParam);

	/**
	 *
	 * @param projectCode
	 * @param reqMethod
	 * @return
	 */
	List<OperateTypeEntity> listByMethodAndProject(String projectCode, String reqMethod);


	OperateTypeEntity findByActionCodeAndEnable(String actionCode);
}
