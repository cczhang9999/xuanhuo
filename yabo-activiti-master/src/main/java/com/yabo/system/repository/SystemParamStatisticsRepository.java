package com.yabo.system.repository;

import com.yabo.system.entity.SystemParamStatisticsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface SystemParamStatisticsRepository extends JpaRepository<SystemParamStatisticsEntity, String>, JpaSpecificationExecutor<SystemParamStatisticsEntity>{

    @Query(value = "SELECT s.uuid, s.statistics_time,s.number,s.metric_type,c.system_platform,c.module,c.param,c.description " +
            "FROM system_param_statistics s RIGHT JOIN report_param_config c ON s.uuid = c.uuid " +
            "WHERE s.statistics_time BETWEEN :startTime AND :endTime",nativeQuery = true)
    List<Map<String, String>> findByTime( String startTime, String endTime);
}
