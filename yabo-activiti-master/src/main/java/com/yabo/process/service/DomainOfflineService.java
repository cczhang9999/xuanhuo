package com.yabo.process.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.DomainOfflineEntity;

public interface DomainOfflineService extends BaseService<DomainOfflineEntity> {
	  void batchInsert(List<DomainOfflineEntity> list);
	  Page<DomainOfflineEntity> findAllByPageable(String project,String tagGroup,String domain,String tag,String processInstanceId,Date startTime,Date endTime,Pageable pageable);
	  // 根据项目查询
	  List<Map<String, String>> selectDomainOfflineTime(Date minDay,Date maxDay,List<String> projects);
	  // 根据标签分组查询，去重
	  List<Map<String, String>> selectDomainDistinctTagGroup(Date minDay,Date maxDay,List<String> tagGroups);
	  
	  // 根据标签查询,对标签进行去重
	  List<Map<String, String>> selectDomainDistinctTag(Date minDay,Date maxDay,List<String> tags);
	  
	  void updateStatusByProcessInstanceId(String processInstanceId,String status);
	  
	  List<Map<String, String>> selectDomainOfflineTimeExcel(String project,String tagGroup,String domain,String tag,Date startTime,Date endTime);
	  
	  List<DomainOfflineEntity> findByProcessInstanceId(String processInstanceId);
}
