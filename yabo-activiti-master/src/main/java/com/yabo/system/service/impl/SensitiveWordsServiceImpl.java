package com.yabo.system.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.SensitiveWordsEntity;
import com.yabo.system.repository.SensitiveWordsRepository;
import com.yabo.system.service.SensitiveWordsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SensitiveWordsServiceImpl extends BaseServiceImpl<SensitiveWordsEntity> implements SensitiveWordsService {
	@Autowired
	private SensitiveWordsRepository sensitiveWordsRepository;
	
	@Override
	public SensitiveWordsEntity findBySensitiveWord(String sensitiveWord) {
		return sensitiveWordsRepository.findBySensitiveWord(sensitiveWord);
	}

	//SensitiveWordsEntity findBySensitiveWord(String sensitiveWord);
}

