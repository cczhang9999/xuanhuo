package com.yabo.process.repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.yabo.process.entity.ServerOnlineEntity;

@Repository
public interface ServerOnlineRepository extends JpaRepository<ServerOnlineEntity, String>, JpaSpecificationExecutor<ServerOnlineEntity> {

	List<ServerOnlineEntity> findByProcessInstanceId(String processInstanceId);
	@Query(value = "select * from server_online u where u.apply_time >=:applyTime",nativeQuery = true)
	List<ServerOnlineEntity> selectServerApplyTime(Date applyTime);
	
	@Query(nativeQuery = true, value = "SELECT  a.server_name as serverName ,a.server_inner_ip as innerIP,a.server_outer_ip as outerIP,a.apply_time as offlineTime FROM  server_online a  WHERE if(?1 !='',  a.server_name like concat('%',?1,'%'),1=1)    AND if(?2 !='', a.apply_time >= ?2,1=1) AND if(?3 !='', a.apply_time <= ?3,1=1) and a.status<>'2' order by a.apply_time desc ")
	List<Map<String, String>> selectServerOnlineTimeExcel(String serverName,Date startTime,Date endTime);
}
