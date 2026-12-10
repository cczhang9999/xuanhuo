package com.yabo.system.repository;

import com.yabo.system.entity.SystemParamMonthSummaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface SystemParamMonthSummaryRepository extends JpaRepository<SystemParamMonthSummaryEntity, String>, JpaSpecificationExecutor<SystemParamMonthSummaryEntity>{
    @Query(value = "SELECT * FROM system_param_month_summary WHERE uuid=:uuid AND year = :year AND month = :month",nativeQuery = true)
    SystemParamMonthSummaryEntity findByUuidAndDate(String uuid,String year,String month);

    @Query(value = "SELECT year FROM system_param_month_summary GROUP BY year",nativeQuery = true)
    List<String> getYearList();

    @Query(value = "SELECT * FROM system_param_month_summary WHERE uuid=:uuid limit 1",nativeQuery = true)
    SystemParamMonthSummaryEntity findByUuid(String uuid);
}
