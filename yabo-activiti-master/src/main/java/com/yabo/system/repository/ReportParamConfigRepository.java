package com.yabo.system.repository;

import com.yabo.system.entity.ReportParamConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportParamConfigRepository extends JpaRepository<ReportParamConfigEntity, String>, JpaSpecificationExecutor<ReportParamConfigEntity>{
    ReportParamConfigEntity findByUuid(String uuid);
    List<ReportParamConfigEntity> findByIsDel(int isDel);

}
