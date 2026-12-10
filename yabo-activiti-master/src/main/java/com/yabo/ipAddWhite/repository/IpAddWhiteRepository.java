package com.yabo.ipAddWhite.repository;

import com.yabo.ipAddWhite.entity.IpAddWhiteLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface IpAddWhiteRepository extends JpaRepository<IpAddWhiteLog, String>, JpaSpecificationExecutor<IpAddWhiteLog>{

    @Query(nativeQuery = true,value = "SELECT * FROM ip_add_white_log WHERE process_instance_id = :proInsId")
    List<IpAddWhiteLog> findByProcessInstanceId(String proInsId);

    @Query(nativeQuery = true,value = "SELECT * FROM ip_add_white_log WHERE process_instance_id = :processInstanceId AND type = :push" )
    IpAddWhiteLog findByProcessInstanceIdAndType(String processInstanceId, String push);

    @Query(nativeQuery = true,value = "SELECT * FROM ip_add_white_log WHERE process_instance_id = :proInsId" )
    List<IpAddWhiteLog> findPushIdByProcessInstanceId(String proInsId);
}
