package com.yabo.process.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.repository.ProcessApplyRepository;
import com.yabo.process.service.ProcessApplyService;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ProcessApplyServiceImpl extends BaseServiceImpl<ProcessApplyEntity> implements ProcessApplyService {

	@Autowired
	private ProcessApplyRepository processApplyRepository;

	@Override
	public ProcessApplyEntity findByProcessInstanceId(String processInstanceId) {
		return processApplyRepository.findByProcessInstanceId(processInstanceId);
	}

	@Override
	public Page<ProcessApplyEntity> listByType(String processKey, Pageable pageable) {
		return processApplyRepository.findByTypeOrderByApplyTimeDesc(processKey,pageable);
	}

	@Override
	public Page<ProcessApplyEntity> listByTypeIn(Set<String> processKeys, Pageable pageable) {
		return processApplyRepository.findByTypeInOrderByApplyTimeDesc(processKeys,pageable);
	}

	@Override
	public Page<ProcessApplyEntity> listByDefaultTypeAndKeyWord(Set<String> processKeys,String keyWord, Pageable pageable) {
		return processApplyRepository.findByTypeInAndTitleLikeOrUserNameLikeOrDetailLikeOrderByApplyTimeDesc(processKeys,keyWord,keyWord,keyWord,pageable);
	}

	@Override
	public Page<ProcessApplyEntity> listByTypeAndKeyWord(String processKey, String keyWord, Pageable pageable) {
		return processApplyRepository.findByTypeAndTitleLikeOrUserNameLikeOrDetailLikeOrderByApplyTimeDesc(processKey,keyWord,keyWord,keyWord,pageable);
	}

	@Override
	public Page<ProcessApplyEntity> listBySpecification(Specification<ProcessApplyEntity> specification, Pageable pageable) {
		return processApplyRepository.findAll(specification,pageable);
	}

	@Override
	public List<ProcessApplyEntity> findByTitleLikeOrDetailLike(String title, String detail) {
		return processApplyRepository.findByTitleLikeOrDetailLike(title, detail);
	}

	@Override
	public List<ProcessApplyEntity> findByDetailLike(String detail) {
		return processApplyRepository.findByDetailLike(detail);
	}

	@Override
	public List<ProcessApplyEntity> findByTitleLike(String title) {
		return processApplyRepository.findByTitleLike(title);
	}
	
	@Override
	public List<ProcessApplyEntity> selectDetailInfo(String detail) {
		return processApplyRepository.selectDetailInfo(detail);
	}
	
	@Override
	public List<ProcessApplyEntity> findByUserNameLike(String userName) {
		return processApplyRepository.findByUserNameLike(userName);
	}
	@Override
	public List<ProcessApplyEntity> findByType(String processKey) {
		return processApplyRepository.findByType(processKey);
	}
	@Override
	public List<ProcessApplyEntity> selectProcessApplyTypeApplyTime(String processKey,Date applyTime) {
		return processApplyRepository.selectProcessApplyTypeApplyTime(processKey,applyTime);
	}
	
	@Override
	public List<ProcessApplyEntity> selectProcessApplyTypeApplyTimeSort(String processKey,Date startTime,Date endTime) {
		return processApplyRepository.selectProcessApplyTypeApplyTimeSort(processKey,startTime,endTime);
	}

	@Override
	public List<String> findProcessInstanceIdByType() {
		return processApplyRepository.findProcessInstanceIdByType();
	}

	@Override
	public List<String> findProcessInstanceIdOnlineByType() {
		return processApplyRepository.findProcessInstanceIdOnlineByType();
	}


	@Override
	public List<String> findServerOnlineProcessInstanceIdByType(Date selectMonthFirstDay,Date selectMonthLastDay) {
		return processApplyRepository.findServerOnlineProcessInstanceIdByType(selectMonthFirstDay,selectMonthLastDay);
	}

	@Override
	public List<String> findServerOfflineProcessInstanceIdByType(Date selectMonthFirstDay,Date selectMonthLastDay) {
		return processApplyRepository.findServerOfflineProcessInstanceIdByType(selectMonthFirstDay,selectMonthLastDay);
	}

	@Override
	public List<String> findDomainOnlineProcessInstanceIdByType(Date selectMonthFirst, Date selectMonthLast) {
		return processApplyRepository.findDomainOnlineProcessInstanceIdByType(selectMonthFirst,selectMonthLast);
	}

	@Override
	public List<String> findDomainOfflineProcessInstanceIdByType(Date selectMonthFirst, Date selectMonthLast) {
		return processApplyRepository.findDomainOfflineProcessInstanceIdByType(selectMonthFirst,selectMonthLast);
	}

	@Override
	public String quarterCompletion(String start, String end) {

		return processApplyRepository.quarterCompletion(start,end);
	}

	@Override
	public List<Map<String,String>> findByTime(String startTime, String endTime,String type) {
		return processApplyRepository.findByTime(startTime,endTime,type);
	}

	@Override
	public List<Map<String, String>> findByTimeNoDetail(String startTime, String endTime, String proKey) {
		return processApplyRepository.findByTimeNoDetail(startTime,endTime,proKey);
	}

	@Override
	public void delData(int day) {
		processApplyRepository.delData(day);
	}

	@Override
	public List<Map<String, Object>> findListByTime(String startDate, String endDate) {
		List<Map<String, Object>> entityList = processApplyRepository.findListByTime(startDate, endDate);
		return entityList;
	}

	@Override
	public List<ProcessApplyEntity> findByTypeAndTime(String appPermissionProcess, String startTime, String endTime) {
		List<ProcessApplyEntity> detailList = processApplyRepository.findByTypeAndTime(appPermissionProcess, startTime, endTime);
		return detailList;
	}

}
