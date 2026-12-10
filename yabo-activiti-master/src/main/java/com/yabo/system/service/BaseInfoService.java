package com.yabo.system.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.BaseInfoEntity;

public interface BaseInfoService extends BaseService<BaseInfoEntity> {
	List<BaseInfoEntity> findByCodeOrderBySeqAsc(String code);
	List<BaseInfoEntity> findByCodeAndBaseName(String code,String baseName);
}
