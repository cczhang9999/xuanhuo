package com.yabo.process.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Data
@Table(name="bib_auto_package_result")
@ApiModel("bib自动化发布结果")
public class BibAutoPublishResultEntity extends BaseEntity {

    public String processInstanceId;

    public String hubName;

    private Date createTime;
}
