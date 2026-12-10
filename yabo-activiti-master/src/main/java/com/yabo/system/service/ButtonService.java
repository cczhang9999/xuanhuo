package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.ButtonEntity;

public interface ButtonService extends BaseService<ButtonEntity> {

	ButtonEntity findByCode(String code);

}
