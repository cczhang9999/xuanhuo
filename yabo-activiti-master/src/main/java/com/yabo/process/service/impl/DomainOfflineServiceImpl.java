package com.yabo.process.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.DomainOfflineEntity;
import com.yabo.process.repository.DomainOfflineRepository;
import com.yabo.process.service.DomainOfflineService;


@Service
public class DomainOfflineServiceImpl extends BaseServiceImpl<DomainOfflineEntity> implements DomainOfflineService{
	 @PersistenceContext
	 private EntityManager entityManager;
	 @Autowired
	 private DomainOfflineRepository domainOfflineRepository;
	 /**
	  * 批量插入
	  */
	 @Transactional(readOnly = false, isolation = Isolation.DEFAULT, propagation = Propagation.REQUIRED, rollbackFor = {Exception.class})
	 @Override
	 public void batchInsert(List<DomainOfflineEntity> list) {
		   StringBuilder sb = new StringBuilder();
		   sb.append("INSERT INTO domain_offline(id, user_id,user_name,process_instance_id,domain,domain_type,project,tag_group,tag,offline_time,remark,status) VALUES ");
		   for(int i=0;i<list.size();i++) {
		     sb.append("(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?),");
		   }
		   String sql = sb.toString().substring(0, sb.length() - 1);
		   Query query = entityManager.createNativeQuery(sql);
		   int paramIndex = 1;
		   for(DomainOfflineEntity domainOfflineEntity : list) {
			 String uid=UUID.randomUUID().toString().replaceAll("-", "");
		     query.setParameter(paramIndex++, uid);
		     query.setParameter(paramIndex++, domainOfflineEntity.getUserId());
		     query.setParameter(paramIndex++, domainOfflineEntity.getUserName());
		     query.setParameter(paramIndex++, domainOfflineEntity.getProcessInstanceId());
		     query.setParameter(paramIndex++, domainOfflineEntity.getDomain());
		     query.setParameter(paramIndex++, domainOfflineEntity.getDomainType());
		     query.setParameter(paramIndex++, domainOfflineEntity.getProject());
		     query.setParameter(paramIndex++, domainOfflineEntity.getTagGroup());
		     query.setParameter(paramIndex++, domainOfflineEntity.getTag());
		     query.setParameter(paramIndex++, domainOfflineEntity.getOfflineTime());
		     query.setParameter(paramIndex++, domainOfflineEntity.getRemark());
		     query.setParameter(paramIndex++, domainOfflineEntity.getStatus());
		   }
		    query.executeUpdate();
		 }
	 
	    @Override
		public Page<DomainOfflineEntity> findAllByPageable(String project,String tagGroup,String domain,String tag,String processInstanceId,Date startTime,Date endTime,Pageable pageable) {
			return domainOfflineRepository.findAllByPageable(project,tagGroup,domain,tag,processInstanceId,startTime,endTime,pageable);
		}
		@Override
		public List<Map<String, String>> selectDomainOfflineTime(Date minDay,Date maxDay,List<String> projects) {
			return domainOfflineRepository.selectDomainOfflineTime(minDay,maxDay,projects);
		}
		@Override
		public List<Map<String, String>> selectDomainDistinctTagGroup(Date minDay,Date maxDay,List<String> tagGroups) {
			return domainOfflineRepository.selectDomainDistinctTagGroup(minDay,maxDay,tagGroups);
		}
		@Override
		public List<Map<String, String>> selectDomainDistinctTag(Date minDay,Date maxDay,List<String> tags) {
			return domainOfflineRepository.selectDomainDistinctTag(minDay,maxDay,tags);
		}
		@Override
		public void updateStatusByProcessInstanceId(String processInstanceId,String status) {
			 domainOfflineRepository.updateStatusByProcessInstanceId(processInstanceId,status);
		}
		@Override
		public List<Map<String, String>> selectDomainOfflineTimeExcel(String project,String tagGroup,String domain,String tag,Date startTime,Date endTime) {
			return domainOfflineRepository.selectDomainOfflineTimeExcel( project, tagGroup, domain, tag, startTime, endTime);
		}
		@Override
		public List<DomainOfflineEntity> findByProcessInstanceId(String processInstanceId) {
			return domainOfflineRepository.findByProcessInstanceId(processInstanceId);
		}
}
