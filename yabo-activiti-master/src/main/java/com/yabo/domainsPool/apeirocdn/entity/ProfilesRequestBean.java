package com.yabo.domainsPool.apeirocdn.entity;

import com.yabo.domainsPool.kscloud.common.GeneralRequest;
import com.yabo.domainsPool.kscloud.common.GeneralRequestParam;
import lombok.Data;

import java.util.Map;
/**
 * 查询A8专案全部
 *
 */
@Data
public class ProfilesRequestBean implements GeneralRequest {

    private Integer id;

    private String profile_name; //专案名称

    private String group_name;   //分组名称

    private String service_group_name; //服务分组名称

    private String profile_id;       //专案ID

    private Integer count;

    @Override
    public GeneralRequestParam getGeneralRequestParam() {
        return new GeneralRequestParam("GET", "", "cdn-a8-profiles");
    }

    @Override
    public Map<String, String> buildParams() {
        return null;
    }

}
