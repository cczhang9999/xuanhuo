package com.yabo.system.service;


import com.yabo.base.service.BaseService;
import com.yabo.system.entity.UserConfigEntity;

public interface UserConfigService extends BaseService<UserConfigEntity>{

	UserConfigEntity findByUserId(String userId);
	
}
