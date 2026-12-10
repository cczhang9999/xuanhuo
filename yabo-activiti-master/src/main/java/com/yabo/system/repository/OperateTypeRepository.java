package com.yabo.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.yabo.process.entity.OperateTypeEntity;

import java.util.List;

@Repository
public interface OperateTypeRepository extends JpaRepository<OperateTypeEntity, String>, JpaSpecificationExecutor<OperateTypeEntity> {

    @Query(nativeQuery = true, value = "SELECT * from operate_type op where op.action_code=:actionCode")
    OperateTypeEntity findByActionCode(String actionCode);

    @Query(nativeQuery = true, value = "SELECT * from operate_type op where op.action_code=:actionCode and op.req_mothed=:reqMethod and op.interface_param=:interfaceParam")
    OperateTypeEntity findByUnProjectinterface(String actionCode, String reqMethod, String interfaceParam);

    /**
     * 获取project对应method的api集合，用于处理匹配path参数请求
     * @param projectCode
     * @param reqMethod
     * @return
     */
    @Query(nativeQuery = true, value = "SELECT * from operate_type op where op.is_enable = '0' and op.is_del = '0' and op.project_code=:projectCode and op.req_mothed=:reqMethod")
    List<OperateTypeEntity> listByMethodAndProject(String projectCode, String reqMethod);

    @Query(nativeQuery = true, value = "SELECT * from operate_type op where op.is_enable = '0' and op.is_del = '0' and op.action_code=:actionCode")
    OperateTypeEntity findByActionCodeAndEnable(String actionCode);
}
