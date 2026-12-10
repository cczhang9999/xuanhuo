package com.yabo.system.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.ButtonEntity;
import com.yabo.system.repository.ButtonRepository;
import com.yabo.system.service.ButtonService;

@Service
public class ButtonServiceImpl extends BaseServiceImpl<ButtonEntity> implements ButtonService {

	@Autowired
	private ButtonRepository buttonRepository;
	
	@Override
	public ButtonEntity findByCode(String code) {
		return buttonRepository.findByCode(code);
	}

}
