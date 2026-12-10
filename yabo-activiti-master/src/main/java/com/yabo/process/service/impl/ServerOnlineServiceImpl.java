package com.yabo.process.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;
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
import com.yabo.process.entity.ServerOnlineEntity;
import com.yabo.process.repository.ServerOnlineRepository;
import com.yabo.process.service.ServerOnlineService;

@Service
public class ServerOnlineServiceImpl extends BaseServiceImpl<ServerOnlineEntity> implements ServerOnlineService {

	@PersistenceContext
	private EntityManager entityManager;
	 
	 
	@Autowired
	private ServerOnlineRepository serverOnlineRepository;
	
	@Override
	public List<ServerOnlineEntity> findByProcessInstanceId(String processInstanceId) {
		return serverOnlineRepository.findByProcessInstanceId(processInstanceId);
	}
	@Override
	public List<ServerOnlineEntity> selectServerApplyTime(Date applyTime) {
		return serverOnlineRepository.selectServerApplyTime(applyTime);
	}
	
	@Override
	public List<Map<String, String>> selectServerOnlineTimeExcel(String serverName,Date startTime,Date endTime) {
		return serverOnlineRepository.selectServerOnlineTimeExcel(serverName,startTime,endTime);
	}
	 /**
	  * 批量插入
	  */
	 @Transactional(readOnly = false, isolation = Isolation.DEFAULT, propagation = Propagation.REQUIRED, rollbackFor = {Exception.class})
	 @Override
	 public void batchInsert(List<ServerOnlineEntity> list) {
		   StringBuilder sb = new StringBuilder();
		   sb.append("INSERT INTO server_online(id, user_id, process_instance_id,user_name,server_name,server_inner_ip,server_outer_ip,apply_time,status,remark) VALUES ");
		   for(int i=0;i<list.size();i++) {
		     sb.append("(?, ?, ?, ?, ?, ?, ?, ?, ?, ?),");
		   }
		   String sql = sb.toString().substring(0, sb.length() - 1);
		   Query query = entityManager.createNativeQuery(sql);
		   int paramIndex = 1;
		   for(ServerOnlineEntity serverOnline : list) {
			 String uid=UUID.randomUUID().toString().replaceAll("-", "");
		     query.setParameter(paramIndex++, uid);
		     query.setParameter(paramIndex++, serverOnline.getUserId());
		     query.setParameter(paramIndex++, serverOnline.getProcessInstanceId());
		     query.setParameter(paramIndex++, serverOnline.getUserName());
		     query.setParameter(paramIndex++, serverOnline.getServerName());
		     query.setParameter(paramIndex++, serverOnline.getServerInnerIp());
		     query.setParameter(paramIndex++, serverOnline.getServerOuterIp());
		     query.setParameter(paramIndex++, serverOnline.getApplyTime());
		     query.setParameter(paramIndex++, serverOnline.getStatus());
		     query.setParameter(paramIndex++, serverOnline.getRemark());
		   }
		    query.executeUpdate();
		 }

}
