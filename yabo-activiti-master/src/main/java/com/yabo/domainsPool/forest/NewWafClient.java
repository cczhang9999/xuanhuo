package com.yabo.domainsPool.forest;


import com.dtflys.forest.annotation.Get;
import com.dtflys.forest.annotation.Query;
import com.dtflys.forest.annotation.Var;

import java.util.Map;

public interface NewWafClient {

    @Get(url = "{newWafUrl}/v1/cloud-groups",
            headers = {"Auth-Token:${token}"})
    Map<String, Object> getCloudGroups(@Var("token") String token, @Var("newWafUrl") String newWafUrl);


    @Get(url = "{newWafUrl}/v1/accounts",
            headers = {"Auth-Token:${token}"})
    Map<String, Object> getWafAccounts(@Var("token")String token,@Var("newWafUrl") String url);
}
