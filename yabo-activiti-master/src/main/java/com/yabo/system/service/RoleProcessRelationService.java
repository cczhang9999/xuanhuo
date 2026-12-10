package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.RoleProcessRelationEntity;

import java.util.List;
import java.util.Set;

/**
 * @author Administrator
 */
public interface RoleProcessRelationService extends BaseService<RoleProcessRelationEntity> {
    Set<RoleProcessRelationEntity> getByRoleId(String roleID);

    Set<RoleProcessRelationEntity> getByProcessId(String processID);

    void deleteByRoleId(String roleID);
    
    void deleteByProcessId(String processId);
    
    List<RoleProcessRelationEntity> selectRoleProcessRelationUserId(String userId);
}
