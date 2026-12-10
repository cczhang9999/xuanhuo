package com.yabo.process.entity;


import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Data
@Entity
@Table(name="workload_user")
@ApiModel("工单耗时信息")
public class WorkloadUserEntity extends BaseEntity {

    private String userId;

    private String userName;

    private String groupId;

    private Date createTime;

    private Date updateTime;
}
