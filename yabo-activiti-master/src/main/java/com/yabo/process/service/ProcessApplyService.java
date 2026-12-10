package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ProcessApplyEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ProcessApplyService extends BaseService<ProcessApplyEntity> {

	public ProcessApplyEntity findByProcessInstanceId(String processInstanceId);

	// 根据单一类型查询
	public Page<ProcessApplyEntity> listByType(String processKey,Pageable pageable);

	// 根据类型集合查询并分页
	public Page<ProcessApplyEntity> listByTypeIn(Set<String> processKeys,Pageable pageable);

	// 根据关键字(标题、用户名、详细中)查询
	public Page<ProcessApplyEntity> listByDefaultTypeAndKeyWord(Set<String> processKeys,String keyWord, Pageable pageable);

	// 根据类型和关键字(标题、用户名、详细中)查询
	public Page<ProcessApplyEntity> listByTypeAndKeyWord(String processKey,String keyWord,Pageable pageable);

	// 自定义查询条件并分页
	public Page<ProcessApplyEntity> listBySpecification(Specification<ProcessApplyEntity> specification, Pageable pageable);
	
	public List<ProcessApplyEntity> findByTitleLikeOrDetailLike(String title, String detail);

	public List<ProcessApplyEntity> findByTitleLike(String title);
	
	public List<ProcessApplyEntity> findByDetailLike(String detail);

	public List<ProcessApplyEntity> selectDetailInfo(String title) ;
	
	public List<ProcessApplyEntity> findByUserNameLike(String userName);
	
	// 根据分类查询
	public List<ProcessApplyEntity> findByType(String processKey);
	
	// 根据分类查询最新一个月的
	public List<ProcessApplyEntity> selectProcessApplyTypeApplyTime(String processKey,Date applyTime);
	//获取时间内工单完成率
	public String quarterCompletion(String start,String end);
	
	// 根据开始时间和结束时间查询指定的数据
	public List<ProcessApplyEntity> selectProcessApplyTypeApplyTimeSort(String processKey,Date startTime,Date endTime);

	public List<String> findProcessInstanceIdByType();

	public List<String> findProcessInstanceIdOnlineByType();

	public List<String> findServerOnlineProcessInstanceIdByType(Date selectMonthFirstDay,Date selectMonthLastDay);

	public List<String> findServerOfflineProcessInstanceIdByType(Date selectMonthFirstDay,Date selectMonthLastDay);

	List<String> findDomainOnlineProcessInstanceIdByType(Date selectMonthFirst, Date selectMonthLast);


	List<String> findDomainOfflineProcessInstanceIdByType(Date selectMonthFirst, Date selectMonthLast);

	List<Map<String,String>> findByTime(String startTime, String endTime ,String type);

	List<Map<String, String>> findByTimeNoDetail(String startTime, String endTime, String proKey);

    void delData(int day);

	List<Map<String, Object>> findListByTime(String startDate,String endDate);

    List<ProcessApplyEntity> findByTypeAndTime(String appPermissionProcess,String startTime, String endTime);
}
