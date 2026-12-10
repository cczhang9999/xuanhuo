package com.yabo.process.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ProcessAllocationHistory;
import com.yabo.process.repository.ProcessAllocationHistoryRepository;
import com.yabo.process.service.ProcessAllocationHistoryService;


@Service
public class ProcessAllocationHistoryServiceImpl extends BaseServiceImpl<ProcessAllocationHistory> implements ProcessAllocationHistoryService {

    @Autowired
    private ProcessAllocationHistoryRepository processAllocationHistoryRepository;

	@Override
	public List<ProcessAllocationHistory> findUserByUserArr(List<String> arr) {
		return processAllocationHistoryRepository.findUserByUserArr(arr);
	}

	@Override
	public List<ProcessAllocationHistory> findByProcessInstanceIdAndTaskDefinitionKeyOrderByAllocateTimeDesc(String processInstanceId,String taskDefinitionKey) {
		return processAllocationHistoryRepository.findByProcessInstanceIdAndTaskDefinitionKeyOrderByAllocateTimeDesc(processInstanceId,taskDefinitionKey);
	}

	@Override
	public List findReport(String start, String end) {
		return processAllocationHistoryRepository.findReport(start, end);
	}

	@Override
	public List<ProcessAllocationHistory> findByProcessInstanceIdOrderByAllocateTimeDesc(String processInstanceId) {
		return processAllocationHistoryRepository.findByProcessInstanceIdOrderByAllocateTimeDesc(processInstanceId);
	}
	
	@Override
	public Page<ProcessAllocationHistory> findAllByPageable(String processInstanceId, String processDefinitionKey, String title, String userName, String handlerName, Date start, Date end, Pageable pageable) {
		return processAllocationHistoryRepository.findAllByPageable( processInstanceId, processDefinitionKey, title, userName, handlerName,start,end,pageable);
	}

	@Override
	public List<ProcessAllocationHistory> findAllForExcel(String processInstanceId, String processDefinitionKey,
			String title, String userName, String handlerName,String start,String end) {
	
		return processAllocationHistoryRepository.findAllForExcel( processInstanceId, processDefinitionKey, title, userName, handlerName,start,end);
	}

}
