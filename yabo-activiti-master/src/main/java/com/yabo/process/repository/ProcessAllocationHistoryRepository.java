package com.yabo.process.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.ProcessAllocationHistory;




@Repository
public interface ProcessAllocationHistoryRepository extends JpaRepository<ProcessAllocationHistory, String>, JpaSpecificationExecutor<ProcessAllocationHistory> {

	@Query(value = "SELECT id,process_instance_id,task_definition_key,user_id,user_name,is_duty_no,handler_id,handler_name,handler_time,definition_key_status,task_definition_name,MAX(allocate_time) allocate_time  FROM process_allocation_history where user_name IN (:userNames) GROUP BY user_name  ORDER BY allocate_time ASC",nativeQuery = true)
	List<ProcessAllocationHistory> findUserByUserArr(List<String> userNames);
	List<ProcessAllocationHistory>  findByProcessInstanceIdAndTaskDefinitionKeyOrderByAllocateTimeDesc(String processInstanceId,String taskDefinitionKey);
	
	@Query(value = "SELECT a.userName,IFNULL(b.shenqi,0) AS allcateNum,IFNULL(c.chuli,0) AS handlerNum " +
			"from((SELECT any_value(user_id) AS userId,user_name AS userName FROM  process_allocation_history " +
			"WHERE allocate_time>= :start AND allocate_time<=:end  GROUP BY user_name)\r\n"
			+ "UNION \r\n"
			+ "(SELECT any_value(handler_id) AS userId,handler_name AS userName FROM  process_allocation_history " +
			"WHERE handler_time>= :start AND handler_time<=:end GROUP BY handler_name)) a\r\n"
			+ "left JOIN (SELECT COUNT(1) as shenqi ,any_value(user_id) AS user_id  FROM  process_allocation_history " +
			"WHERE allocate_time>= :start AND allocate_time<=:end  GROUP BY user_name) b ON a.userId=b.user_id\r\n"
			+ "left JOIN (SELECT COUNT(1) as chuli ,any_value(handler_id) as handler_id  FROM  process_allocation_history " +
			"WHERE handler_time>= :start AND handler_time<=:end  GROUP BY handler_name) c ON a.userId=c.handler_id " +
			"WHERE a.userName IS NOT  null ",nativeQuery = true)
	List findReport(String start,String end);
	
	List<ProcessAllocationHistory> findByProcessInstanceIdOrderByAllocateTimeDesc(String processInstanceId);
	
	@Query(nativeQuery = true, value = "select " +
			"a.*" +
			" from process_allocation_history a inner join process_apply b on a.process_instance_id=b.process_instance_id " +
					"where if (?1 !='',a.process_instance_id like concat('%',?1,'%'),1=1) " +
					"and if (?2 !='',b.type=?2,1=1) " +
					"and if(?3 !='',b.title like concat('%',?3,'%'),1=1) " +
					"and if(?4 !='',a.user_name like concat('%',?4,'%'),1=1) " +
					"and if(?5 !='',a.handler_name like concat('%',?5,'%'),1=1) " +
					"and if(?6 !='',a.allocate_time >= ?6,1=1) " +
					"and if(?7 !='',a.allocate_time <= ?7,1=1) " +
					"order by a.allocate_time desc ",
			countQuery = "select count(1) from process_allocation_history a inner join process_apply b on a.process_instance_id=b.process_instance_id    where if (?1 !='',a.process_instance_id like concat('%',?1,'%'),1=1) and if (?2 !='',b.type=?2,1=1) and if(?3 !='',b.title like concat('%',?3,'%'),1=1) and if(?4 !='',a.user_name like concat('%',?4,'%'),1=1) and if(?5 !='',a.handler_name like concat('%',?5,'%'),1=1) and if(?6 !='',a.allocate_time >= ?6,1=1) and if(?7 !='',a.allocate_time <= ?7,1=1)")
	Page<ProcessAllocationHistory> findAllByPageable(String processInstanceId, String processDefinitionKey, String title, String userName, String handlerName, Date start, Date end, Pageable pageable);
	
	@Query(nativeQuery = true, value = "select a.* from process_allocation_history a inner join process_apply b on a.process_instance_id=b.process_instance_id    where if (?1 !='',a.process_instance_id like concat('%',?1,'%'),1=1) and if (?2 !='',b.type=?2,1=1) and if(?3 !='',b.title like concat('%',?3,'%'),1=1) and if(?4 !='',a.user_name like concat('%',?4,'%'),1=1) and if(?5 !='',a.handler_name like concat('%',?5,'%'),1=1) and if(?6 !='',a.allocate_time >= ?6,1=1) and if(?7 !='',a.allocate_time <= ?7,1=1) order by a.allocate_time desc ")
	List<ProcessAllocationHistory> findAllForExcel(String processInstanceId,String processDefinitionKey,String title,String userName,String handlerName,String start,String end);
	
}
