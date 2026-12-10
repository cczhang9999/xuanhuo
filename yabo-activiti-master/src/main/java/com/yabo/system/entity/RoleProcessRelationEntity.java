package com.yabo.system.entity;

import com.yabo.base.entity.BaseEntity;

import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author dennis
 */
@Entity
@Table(name = "role_process_relation")
public class RoleProcessRelationEntity extends BaseEntity {
    private String roleId;
    private String processId;

    public String getRoleId() {
        return roleId;
    }
    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }
    public String getProcessId() {
        return processId;
    }
    public void setProcessId(String processId) {
        this.processId = processId;
    }
}
