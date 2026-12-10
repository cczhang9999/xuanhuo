package com.yabo.domainsPool.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Data
@Entity
@Table(name = "tk_domains")
@ApiModel("TK临时表")
public class TkDomainEntity extends BaseEntity {

    private String domain;

    private Date createTime;

    private String status;

    private String code;
}
