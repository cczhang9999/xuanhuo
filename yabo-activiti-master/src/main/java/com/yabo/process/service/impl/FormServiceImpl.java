package com.yabo.process.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.repository.FormRepository;
import com.yabo.process.service.FormService;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

@Service
public class FormServiceImpl extends BaseServiceImpl<FormEntity> implements FormService {

	@Autowired
	private FormRepository formRepository;

	@Override
	public FormEntity findByModelKeyAndNodeId(String modelKey, String nodeId) {
		return formRepository.findByModelKeyAndNodeId(modelKey, nodeId);
	}

	@Override
	public List<FormEntity> findByModelKey(String modelKey) {
		return formRepository.findByModelKey(modelKey);
	}

	@Override
	public void removeByModelKey(String modelKey) {
		formRepository.deleteByModelKey(modelKey);
	}

}
