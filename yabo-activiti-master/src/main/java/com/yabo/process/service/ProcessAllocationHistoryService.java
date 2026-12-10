package com.yabo.process.service;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ProcessAllocationHistory;


/**
 * 流程分配历史
 * @author xinzhao
 *
 */
public interface ProcessAllocationHistoryService extends BaseService<ProcessAllocationHistory>{
	
	//查询用户最后一次分配时间
	List<ProcessAllocationHistory> findUserByUserArr(List<String> arr);
	

	public List<ProcessAllocationHistory> findByProcessInstanceIdAndTaskDefinitionKeyOrderByAllocateTimeDesc(String processInstanceId,String taskDefinitionKey);
	
	List findReport(String start,String end);
	
	
	public List<ProcessAllocationHistory> findByProcessInstanceIdOrderByAllocateTimeDesc(String processInstanceId);
	
	
	public Page<ProcessAllocationHistory> findAllByPageable(String processInstanceId, String processDefinitionKey, String title, String userName, String handlerName, Date start, Date end, Pageable pageable);
	
	public List<ProcessAllocationHistory> findAllForExcel(String processInstanceId,String processDefinitionKey,String title,String userName,String handlerName,String start,String end);
}
