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
import com.yabo.process.entity.DomainOnlineEntity;
import com.yabo.process.repository.DomainOnlineRepository;
import com.yabo.process.service.DomainOnlineService;

@Service
public class DomainOnlineServiceImpl extends BaseServiceImpl<DomainOnlineEntity> implements DomainOnlineService{
	 @PersistenceContext
	 private EntityManager entityManager;
	 @Autowired
	 private DomainOnlineRepository domainOnlineRepository;
	 /**
	  * 批量插入
	  */
	 @Transactional(readOnly = false, isolation = Isolation.DEFAULT, propagation = Propagation.REQUIRED, rollbackFor = {Exception.class})
	 @Override
	 public void batchInsert(List<DomainOnlineEntity> list) {
		   StringBuilder sb = new StringBuilder();
		   sb.append("INSERT INTO domain_online(id, user_id,user_name,process_instance_id,domain,domain_type,project,tag,online_time,remark,status) VALUES ");
		   for(int i=0;i<list.size();i++) {
		     sb.append("(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?),");
		   }
		   String sql = sb.toString().substring(0, sb.length() - 1);
		   Query query = entityManager.createNativeQuery(sql);
		   int paramIndex = 1;
		   for(DomainOnlineEntity domainOnlineEntity : list) {
			 String uid=UUID.randomUUID().toString().replaceAll("-", "");
		     query.setParameter(paramIndex++, uid);
		     query.setParameter(paramIndex++, domainOnlineEntity.getUserId());
		     query.setParameter(paramIndex++, domainOnlineEntity.getUserName());
		     query.setParameter(paramIndex++, domainOnlineEntity.getProcessInstanceId());
		     query.setParameter(paramIndex++, domainOnlineEntity.getDomain());
		     query.setParameter(paramIndex++, domainOnlineEntity.getDomainType());
		     query.setParameter(paramIndex++, domainOnlineEntity.getProject());
		     query.setParameter(paramIndex++, domainOnlineEntity.getTag());
		     query.setParameter(paramIndex++, domainOnlineEntity.getOnlineTime());
		     query.setParameter(paramIndex++, domainOnlineEntity.getRemark());
		     query.setParameter(paramIndex++, domainOnlineEntity.getStatus());
		   }
		    query.executeUpdate();
		 }
	        @Override
			public Page<DomainOnlineEntity> findAllByPageable(String project,String domain,String tag,String processInstanceId,Date startTime,Date endTime,Pageable pageable) {
				return domainOnlineRepository.findAllByPageable(project,domain,tag,processInstanceId,startTime,endTime,pageable);
			}
	        @Override
			public List<Map<String, String>> selectDomainOnlineTimeExcel(String project,String domain,String tag,Date startTime,Date endTime) {
				return domainOnlineRepository.selectDomainOnlineTimeExcel( project, domain, tag, startTime, endTime);
			}
	    	@Override
			public void updateStatusByProcessInstanceId(String processInstanceId,String status) {
	    		domainOnlineRepository.updateStatusByProcessInstanceId(processInstanceId,status);
			}
	    	@Override
			public List<DomainOnlineEntity> findByProcessInstanceId(String processInstanceId) {
				return domainOnlineRepository.findByProcessInstanceId(processInstanceId);
			}
}
