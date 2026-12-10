package com.yabo.domainsPool.apeirocdn.entity;

import com.yabo.domainsPool.kscloud.common.GeneralRequest;
import com.yabo.domainsPool.kscloud.common.GeneralRequestParam;
import lombok.Data;

import java.util.Map;

/**
 * 查询加速域名结果
 *
 */
@Data
public class DomainResultBean implements GeneralRequest {

    private Integer id;

    private String current_name;

    private String group_name;   //分组名称

    private String service_group_name; //服务分组名称

    private String profile_id;       //专案ID

    private String[] origins;

    private Integer status;     //1：已完成 2：部署中

    private Boolean use_system_cert;

    @Override
    public GeneralRequestParam getGeneralRequestParam() {
        return new GeneralRequestParam("GET", "", "cdn-a8-domain/");
    }

    @Override
    public Map<String, String> buildParams() {
        return null;
    }

}
