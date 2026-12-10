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

import com.yabo.process.entity.DomainOfflineEntity;





@Repository
public interface DomainOfflineRepository extends JpaRepository<DomainOfflineEntity, String>, JpaSpecificationExecutor<DomainOfflineEntity> {
	
	@Query(nativeQuery = true, value = "SELECT a.pk_id, a.id,a.user_id,a.user_name,a.process_instance_id,a.domain,a.domain_type,a.tag,a.offline_time,a.remark,a.status,b.project,c.tag_group FROM  domain_offline a INNER JOIN (select domain,group_concat(distinct  project) AS project   from domain_offline_project  WHERE if(?1 !='',  project like concat('%',?1,'%'),1=1) group by domain) b on a.domain=b.domain INNER JOIN (select domain,group_concat(distinct tag_group) AS tag_group   from domain_offline_taggroup  WHERE  if(?2 !='', tag_group like CONCAT('%',?2,'%'),1=1) group by domain) c ON a.domain=c.domain  WHERE if(?3 !='',  a.domain like CONCAT('%',?3,'%'),1=1) AND  if(?4 !='',  a.tag like CONCAT('%',?4,'%'),1=1) AND  if(?5 !='',a.process_instance_id=?5,1=1) AND if(?6 !='', a.offline_time >= ?6,1=1) AND if(?7 !='', a.offline_time <= ?7,1=1) order by a.offline_time desc ",
			countQuery = "SELECT  count(1) FROM  domain_offline a INNER JOIN (select domain,group_concat(distinct project) AS project   from domain_offline_project  WHERE if(?1 !='',  project like concat('%',?1,'%'),1=1) group by domain) b on a.domain=b.domain INNER JOIN (select domain,group_concat(distinct tag_group) AS tag_group   from domain_offline_taggroup  WHERE  if(?2 !='', tag_group like CONCAT('%',?2,'%'),1=1) group by domain) c ON a.domain=c.domain  WHERE if(?3 !='',  a.domain like CONCAT('%',?3,'%'),1=1) AND  if(?4 !='',  a.tag like CONCAT('%',?4,'%'),1=1) AND  if(?5 !='',a.process_instance_id=?5,1=1) AND if(?6 !='', a.offline_time >= ?6,1=1) AND if(?7 !='', a.offline_time <= ?7,1=1) ")
			Page<DomainOfflineEntity> findAllByPageable(String project,String tagGroup,String domain,String tag,String processInstanceId,Date startTime,Date endTime,Pageable pageable);
	
	@Query(value = "select u.project,u.offline_time from domain_offline_project u   WHERE   u.offline_time>=:minDay and u.offline_time<=:maxDay and u.status<>'2' and u.project in ( :projects ) ",nativeQuery = true)
	List<Map<String, String>> selectDomainOfflineTime(Date minDay,Date maxDay,List<String> projects);
	
	@Query(value = "select u.tag_group,u.offline_time from domain_offline_taggroup u where  u.offline_time>=:minDay and u.offline_time<=:maxDay and u.status<>'2' and u.tag_group in ( :tagGroups ) ",nativeQuery = true)
	List<Map<String, String>> selectDomainDistinctTagGroup(Date minDay,Date maxDay,List<String> tagGroups);
	
	@Query(value = "select u.tag,u.offline_time from domain_offline_tag u where  u.offline_time>=:minDay and u.offline_time<=:maxDay and u.status<>'2' and u.tag in ( :tags ) ",nativeQuery = true)
	List<Map<String, String>> selectDomainDistinctTag(Date minDay,Date maxDay,List<String> tags);
	
	@Modifying
	@Transactional
	@Query(value = "update domain_offline set status=:status  where  process_instance_id=:processInstanceId   ",nativeQuery = true)
	 void updateStatusByProcessInstanceId(String processInstanceId,String status);
	
	@Query(nativeQuery = true, value = "SELECT  a.domain as domain ,a.tag as tag,a.offline_time as offlineTime,a.remark as remark,b.project as project,c.tag_group as tagGroup FROM  domain_offline a INNER JOIN (select domain,group_concat(distinct project) AS project   from domain_offline_project  WHERE if(?1 !='',  project like concat('%',?1,'%'),1=1) group by domain) b on a.domain=b.domain INNER JOIN (select domain,group_concat(distinct tag_group) AS tag_group   from domain_offline_taggroup  WHERE  if(?2 !='', tag_group like CONCAT('%',?2,'%'),1=1) group by domain) c ON a.domain=c.domain  WHERE if(?3 !='',  a.domain like CONCAT('%',?3,'%'),1=1) AND  if(?4 !='',  a.tag like CONCAT('%',?4,'%'),1=1) AND if(?5 !='', a.offline_time >= ?5,1=1) AND if(?6 !='', a.offline_time <= ?6,1=1) and  a.status<>'2' ")
	List<Map<String, String>> selectDomainOfflineTimeExcel(String project,String tagGroup,String domain,String tag,Date startTime,Date endTime);
	
	List<DomainOfflineEntity> findByProcessInstanceId(String processInstanceId);
}

