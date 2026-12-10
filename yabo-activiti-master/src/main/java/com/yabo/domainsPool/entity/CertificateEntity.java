package com.yabo.domainsPool.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Data
@Entity
@Table(name = "domains_certificate_pool")
@ApiModel("证书表")
public class CertificateEntity extends BaseEntity {
    //证书名称
    private String certificateName;
    //证书id
    private String certificateId;
    //流程id
    private String processInstanceId;
    //域名
    private String domain;
    //带主机头的域名
    private String hostDomain;
    //状态
    private Integer status;
    //是否是www域名
    private String type;
    //存储时间
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    //使用时间
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date useTime;
    //过期时间
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expirationTime;
}
