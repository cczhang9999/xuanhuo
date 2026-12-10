package com.yabo.system.repository;


import com.yabo.system.entity.UserConfigEntity;
import com.yabo.system.entity.YunProcessStatisticsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface YunProcessStatisticsRepository extends JpaRepository<YunProcessStatisticsEntity, String>, JpaSpecificationExecutor<YunProcessStatisticsEntity> {

}
