package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.SensitiveWordsEntity;

public interface SensitiveWordsService extends BaseService<SensitiveWordsEntity>{
	SensitiveWordsEntity findBySensitiveWord(String sensitiveWord);
}
