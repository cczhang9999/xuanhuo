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
import com.yabo.process.entity.DomainOfflineProjectEntity;
import com.yabo.process.repository.DomainOfflineProjectRepository;
import com.yabo.process.service.DomainOfflineProjectService;

@Service
public class DomainOfflineProjectServiceImpl extends BaseServiceImpl<DomainOfflineProjectEntity> implements DomainOfflineProjectService{
	 @PersistenceContext
	 private EntityManager entityManager;
	 @Autowired
	 private DomainOfflineProjectRepository domainOfflineProjectRepository;
	 /**
	  * 批量插入
	  */
	 @Transactional(readOnly = false, isolation = Isolation.DEFAULT, propagation = Propagation.REQUIRED, rollbackFor = {Exception.class})
	 @Override
	 public void batchInsert(List<DomainOfflineProjectEntity> list) {
		   StringBuilder sb = new StringBuilder();
		   sb.append("INSERT INTO domain_offline_project(id, domain, project,offline_time,process_instance_id,status) VALUES ");
		   for(int i=0;i<list.size();i++) {
		     sb.append("(?, ?, ?, ?,?,?),");
		   }
		   String sql = sb.toString().substring(0, sb.length() - 1);
		   Query query = entityManager.createNativeQuery(sql);
		   int paramIndex = 1;
		   for(DomainOfflineProjectEntity domainOfflineProject : list) {
			 String uid=UUID.randomUUID().toString().replaceAll("-", "");
		     query.setParameter(paramIndex++, uid);
		     query.setParameter(paramIndex++, domainOfflineProject.getDomain());
		     query.setParameter(paramIndex++, domainOfflineProject.getProject());
		     query.setParameter(paramIndex++, domainOfflineProject.getOfflineTime());
		     query.setParameter(paramIndex++, domainOfflineProject.getProcessInstanceId());
		     query.setParameter(paramIndex++, domainOfflineProject.getStatus());
		   }
		    query.executeUpdate();
		 }
	 
		@Override
		public void updateStatusByProcessInstanceId(String processInstanceId,String status) {
			domainOfflineProjectRepository.updateStatusByProcessInstanceId(processInstanceId,status);
		}
}
