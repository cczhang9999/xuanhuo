package com.yabo.process.repository;

import com.yabo.process.entity.OperateTypeLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

import static javax.transaction.Transactional.TxType.NOT_SUPPORTED;

@Repository
public interface SubSysOperateRepository extends JpaRepository<OperateTypeLogEntity, String>, JpaSpecificationExecutor<OperateTypeLogEntity>{

    List<OperateTypeLogEntity> findByProcessInstanceId(String processInstanceId);

    @Modifying
    @Transactional()
    @Query(value = "update operate_type_log set status=:status,return_message=:returnMessage  where id=:operateTypeId  ",nativeQuery = true)
    void updateMessage(String operateTypeId, String returnMessage, String status);
}
