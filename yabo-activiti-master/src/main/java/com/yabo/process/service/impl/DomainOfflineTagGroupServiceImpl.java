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
import com.yabo.process.entity.DomainOfflineTagGroupEntity;
import com.yabo.process.repository.DomainOfflineTagGroupRepository;
import com.yabo.process.service.DomainOfflineTagGroupService;

@Service
public class DomainOfflineTagGroupServiceImpl extends BaseServiceImpl<DomainOfflineTagGroupEntity> implements DomainOfflineTagGroupService{
	 @PersistenceContext
	 private EntityManager entityManager;
	 
	 @Autowired
	 private DomainOfflineTagGroupRepository domainOfflineTagGroupRepository;
	 
	 /**
	  * 批量插入
	  */
	 @Transactional(readOnly = false, isolation = Isolation.DEFAULT, propagation = Propagation.REQUIRED, rollbackFor = {Exception.class})
	 @Override
	 public void batchInsert(List<DomainOfflineTagGroupEntity> list) {
		   StringBuilder sb = new StringBuilder();
		   sb.append("INSERT INTO domain_offline_taggroup(id, domain, tag_group,offline_time,process_instance_id,status) VALUES ");
		   for(int i=0;i<list.size();i++) {
		     sb.append("(?, ?, ?, ?, ?, ?),");
		   }
		   String sql = sb.toString().substring(0, sb.length() - 1);
		   Query query = entityManager.createNativeQuery(sql);
		   int paramIndex = 1;
		   for(DomainOfflineTagGroupEntity domainOfflineTagGroup : list) {
			 String uid=UUID.randomUUID().toString().replaceAll("-", "");
		     query.setParameter(paramIndex++, uid);
		     query.setParameter(paramIndex++, domainOfflineTagGroup.getDomain());
		     query.setParameter(paramIndex++, domainOfflineTagGroup.getTagGroup());
		     query.setParameter(paramIndex++, domainOfflineTagGroup.getOfflineTime());
		     query.setParameter(paramIndex++, domainOfflineTagGroup.getProcessInstanceId());
		     query.setParameter(paramIndex++, domainOfflineTagGroup.getStatus());
		   }
		    query.executeUpdate();
		 }
	 
		@Override
		public void updateStatusByProcessInstanceId(String processInstanceId,String status) {
			domainOfflineTagGroupRepository.updateStatusByProcessInstanceId(processInstanceId,status);
		}
}
