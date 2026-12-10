package com.yabo.domainsPool.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Data
@Entity
@Table(name = "domains_buy_pool")
@ApiModel("域名池表")
public class DomainAutoBuyPool extends BaseEntity {

    private String domain;

    //0：已购买 1：配置中 2：已使用
    private Integer status;

    // 0:随机域名头  1：www域名头 2:S3域名头 3：网关 4：Ip高端口
    private Integer domainType;

    private Date createTime;

    private Date updateTime;

}
