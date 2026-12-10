package com.yabo.system.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.BaseInfoEntity;
import com.yabo.system.repository.BaseInfoRepository;
import com.yabo.system.service.BaseInfoService;

@Service
public class BaseInfoServiceImpl extends BaseServiceImpl<BaseInfoEntity> implements BaseInfoService {
	@Autowired
	private BaseInfoRepository baseInfoRepository;
	
	@Override
	public List<BaseInfoEntity> findByCodeOrderBySeqAsc(String code) {
		return baseInfoRepository.findByCodeOrderBySeqAsc(code);
	}
	
	@Override
	public List<BaseInfoEntity> findByCodeAndBaseName(String code,String baseName) {
		return baseInfoRepository.findByCodeAndBaseName(code,baseName);
	}
}
