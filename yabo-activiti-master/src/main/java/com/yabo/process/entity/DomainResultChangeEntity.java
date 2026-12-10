package com.yabo.process.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;
import java.util.List;

@Data
public class DomainResultChangeEntity extends BaseEntity {
    //流程实例
    private String processInstanceId;
    //购买订单号
    private String buyOrderNo;
    //成功域名集合
    private List successList;
    //失败的域名集合
    private List failList;
    //时间
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date time;
}
