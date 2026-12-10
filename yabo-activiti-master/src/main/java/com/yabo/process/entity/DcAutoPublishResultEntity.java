package com.yabo.process.entity;


import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Data
@Table(name="dc_auto_publish_result")
@ApiModel("dc自动化发布结果")
public class DcAutoPublishResultEntity extends BaseEntity {

    private String publishId;

    private String processId;

    private String publishResult;

    private Date createTime;

    private Date updateTime;
}
