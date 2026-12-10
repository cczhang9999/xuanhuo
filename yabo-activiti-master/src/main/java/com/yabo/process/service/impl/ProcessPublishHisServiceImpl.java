package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ProcessPublishHisEntity;
import com.yabo.process.repository.ProcessPublishHisRepository;
import com.yabo.process.service.ProcessPublishHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/7/19 17:14
 */
@Service
public class ProcessPublishHisServiceImpl extends BaseServiceImpl<ProcessPublishHisEntity>
		implements ProcessPublishHisService {
	@Autowired
	private ProcessPublishHisRepository processPublishHisRepository;

	@Override
	public List<ProcessPublishHisEntity> selectByProcInstId(String procInstId) {
		return processPublishHisRepository.selectByProcInstId(procInstId);
	}

	@Override
	public String findLastTimeByProcInstId(String procInstId) {
		return processPublishHisRepository.findLastTimeByProcInstId(procInstId);
	}

	@Override
	public List<String> findHistoryIdByProId(String proId) {
		return processPublishHisRepository.findHistoryIdByProId(proId);
	}

	@Override
	public ProcessPublishHisEntity findByHistoryId(String historyId) {
		return processPublishHisRepository.findByHistoryId(historyId);
	}
}
