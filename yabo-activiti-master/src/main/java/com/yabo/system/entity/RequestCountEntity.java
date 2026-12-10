package com.yabo.system.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Data
@Entity
@Table(name="request_count")
public class RequestCountEntity extends BaseEntity {


    private String request;

    private int count;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;// 操作时间

}
