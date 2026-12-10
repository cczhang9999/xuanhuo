package com.yabo.process.service.impl;

import java.util.List;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.DomainOfflineTagEntity;
import com.yabo.process.repository.DomainOfflineTagRepository;
import com.yabo.process.service.DomainOfflineTagService;

@Service
public class DomainOfflineTagServiceImpl extends BaseServiceImpl<DomainOfflineTagEntity> implements DomainOfflineTagService{
	 @PersistenceContext
	 private EntityManager entityManager;
	 
	 @Autowired
	 private DomainOfflineTagRepository domainOfflineTagRepository;
	 
	 /**
	  * 批量插入
	  */
	 @Transactional(readOnly = false, isolation = Isolation.DEFAULT, propagation = Propagation.REQUIRED, rollbackFor = {Exception.class})
	 @Override
	 public void batchInsert(List<DomainOfflineTagEntity> list) {
		   StringBuilder sb = new StringBuilder();
		   sb.append("INSERT INTO domain_offline_tag(id, domain, tag,offline_time,process_instance_id,status) VALUES ");
		   for(int i=0;i<list.size();i++) {
		     sb.append("(?, ?, ?, ?, ?, ?),");
		   }
		   String sql = sb.toString().substring(0, sb.length() - 1);
		   Query query = entityManager.createNativeQuery(sql);
		   int paramIndex = 1;
		   for(DomainOfflineTagEntity domainOfflineTag : list) {
			 String uid=UUID.randomUUID().toString().replaceAll("-", "");
		     query.setParameter(paramIndex++, uid);
		     query.setParameter(paramIndex++, domainOfflineTag.getDomain());
		     query.setParameter(paramIndex++, domainOfflineTag.getTag());
		     query.setParameter(paramIndex++, domainOfflineTag.getOfflineTime());
		     query.setParameter(paramIndex++, domainOfflineTag.getProcessInstanceId());
		     query.setParameter(paramIndex++, domainOfflineTag.getStatus());
		   }
		    query.executeUpdate();
		 }
	 
		@Override
		public void updateStatusByProcessInstanceId(String processInstanceId,String status) {
			domainOfflineTagRepository.updateStatusByProcessInstanceId(processInstanceId,status);
		}
}

