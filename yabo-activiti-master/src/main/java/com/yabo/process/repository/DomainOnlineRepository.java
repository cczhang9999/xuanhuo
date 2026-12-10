package com.yabo.process.repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.DomainOnlineEntity;

@Repository
public interface DomainOnlineRepository extends JpaRepository<DomainOnlineEntity, String>, JpaSpecificationExecutor<DomainOnlineEntity> {
	@Query(nativeQuery = true, value = "SELECT  a.* FROM  domain_online a  WHERE if(?1 !='',  a.project like concat('%',?1,'%'),1=1) and if(?2 !='', a.domain like CONCAT('%',?2,'%'),1=1) and if(?3 !='',  a.tag like CONCAT('%',?3,'%'),1=1)  AND  if(?4 !='',a.process_instance_id=?4,1=1) AND if(?5 !='', a.online_time >= ?5,1=1) AND if(?6 !='', a.online_time <= ?6,1=1) order by a.online_time desc ",
			countQuery = "SELECT  count(1) FROM  domain_online a  WHERE if(?1 !='',  a.project like concat('%',?1,'%'),1=1) and if(?2 !='', a.domain like CONCAT('%',?2,'%'),1=1) and if(?3 !='',  a.tag like CONCAT('%',?3,'%'),1=1)  AND  if(?4 !='',a.process_instance_id=?4,1=1) AND if(?5 !='', a.online_time >= ?5,1=1) AND if(?6 !='', a.online_time <= ?6,1=1) ")
			Page<DomainOnlineEntity> findAllByPageable(String project,String domain,String tag,String processInstanceId,Date startTime,Date endTime,Pageable pageable);
	
	@Query(nativeQuery = true, value = "SELECT  a.domain as domain ,a.tag as tag,a.online_time as onlineTime,a.remark as remark,a.project as project FROM  domain_online a  WHERE if(?1 !='',  a.project like concat('%',?1,'%'),1=1) and if(?2 !='', a.domain like CONCAT('%',?2,'%'),1=1) and if(?3 !='',  a.tag like CONCAT('%',?3,'%'),1=1)   AND if(?4 !='', a.online_time >= ?4,1=1) AND if(?5 !='', a.online_time <= ?5,1=1) and a.status<>'2' order by a.online_time desc ")
	List<Map<String, String>> selectDomainOnlineTimeExcel(String project,String domain,String tag,Date startTime,Date endTime);
	
	@Modifying
	@Transactional
	@Query(value = "update domain_online set status=:status  where  process_instance_id=:processInstanceId   ",nativeQuery = true)
	 void updateStatusByProcessInstanceId(String processInstanceId,String status);
	
	List<DomainOnlineEntity> findByProcessInstanceId(String processInstanceId);
}
