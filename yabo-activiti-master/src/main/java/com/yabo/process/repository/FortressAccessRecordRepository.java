package com.yabo.process.repository;

import com.yabo.process.entity.FortressAccessRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


/**
 * @author dennis
 */
@Repository
public interface FortressAccessRecordRepository extends JpaRepository<FortressAccessRecordEntity, String>,
        JpaSpecificationExecutor<FortressAccessRecordEntity> {

    FortressAccessRecordEntity findByProcessInstanceId(String processInstanceId);

}
