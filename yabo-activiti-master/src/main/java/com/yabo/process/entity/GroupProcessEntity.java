package com.yabo.process.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;


@Data
@Entity
@Table(name="process_group")
@ApiModel("审批用户组")
public class GroupProcessEntity extends BaseEntity {
    private String groupName;
    private String processDef;
    private String processName;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
