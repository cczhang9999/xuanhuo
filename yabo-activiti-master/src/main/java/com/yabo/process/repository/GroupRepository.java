package com.yabo.process.repository;

import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.GroupEntity;

@Repository
public interface GroupRepository extends JpaRepository<GroupEntity, String>, JpaSpecificationExecutor<GroupEntity> {
	GroupEntity findByGroupName(String groupName);

	List<GroupEntity> findByModelKey(String modelKey);

	List<GroupEntity> findByModelKeyAndNodeIdAndLabel(String modelKey, String nodeId, String project);

	List<GroupEntity> findByModelKeyAndNodeId(String modelKey, String nodeId);
	
	List<GroupEntity> findByModelKeyAndDescriptionAndLabel(String modelKey, String description, String project);
	
	List<GroupEntity> findByModelKeyAndGroupName(String modelKey,String groupName);
	
	@Query(nativeQuery = true, value = " SELECT a.* FROM  act_group a INNER JOIN  user_group_relation b ON a.id=b.group_id WHERE b.user_id=:userId ")
	List<GroupEntity> selectGroupUserId(String userId);

	@Query(nativeQuery = true, value = "select ag.* from act_group ag ,user_group_relation ug where ag.id=ug.group_id and ug.user_id = :userId and ag.group_name IN (:groupNameList)")
    List<GroupEntity> findByModelKey(List<String> groupNameList, String userId);
}
