package com.yabo.process.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.EmailContentEntity;
import com.yabo.process.repository.EmailContentRepository;
import com.yabo.process.service.EmailContentService;

@Transactional(propagation=Propagation.REQUIRED,isolation=Isolation.DEFAULT,timeout=20)
@Service
public class EmailContentServiceImpl extends BaseServiceImpl<EmailContentEntity> implements EmailContentService {
	
	@Autowired
	private EmailContentRepository emailContentRepository;

	@Override
	public List<EmailContentEntity> findByProcessInstanceIdAndNodeIdOrderByCreateTimeDesc(String processInstanceId, String nodeId) {
		return emailContentRepository.findByProcessInstanceIdAndNodeIdOrderByCreateTimeDesc(processInstanceId, nodeId);
	}

}
