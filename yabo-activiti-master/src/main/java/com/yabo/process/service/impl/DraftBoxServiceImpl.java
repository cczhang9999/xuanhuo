package com.yabo.process.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.DraftBoxEntity;
import com.yabo.process.repository.DraftBoxRepository;
import com.yabo.process.service.DraftBoxService;

@Service
public class DraftBoxServiceImpl extends BaseServiceImpl<DraftBoxEntity> implements DraftBoxService {

	@Autowired
	private DraftBoxRepository draftBoxRepository;
	
	@Override
	public void deleteById(String id) {
		draftBoxRepository.deleteById(id);
		
	}

}
