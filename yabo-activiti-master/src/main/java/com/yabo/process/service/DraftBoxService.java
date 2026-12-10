package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.DraftBoxEntity;

public interface DraftBoxService extends BaseService<DraftBoxEntity> {

	void deleteById(String id);

}
