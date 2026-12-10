package com.yabo.process.entity;


import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name="workload_group")
public class WorkloadGroupEntity extends BaseEntity {

    private String groupName;

    private Date createTime;

    private Date updateTime;

}
