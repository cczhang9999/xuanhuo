package com.yabo.process.repository;

import com.yabo.process.entity.GroupProcessEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupProcessRepository extends JpaRepository<GroupProcessEntity, String>, JpaSpecificationExecutor<GroupProcessEntity> {


    @Query(nativeQuery = true,value = "SELECT group_name FROM process_group GROUP BY group_name ")
    List<String> findGroupByGroupName();

    @Query(nativeQuery = true,value = "SELECT process_def FROM process_group WHERE group_name = :group")
    List<String> findByGroupName(String group);
}
