package com.yabo.domainsPool.forest;

import com.dtflys.forest.annotation.*;
import com.yabo.configuration.ConfigurationPrestrain;

import java.util.List;
import java.util.Map;

public interface TkClient {

    @Post(url = "{tkUrl}/v2/domains/available_list",
            headers = {"Auth-Token:${token}"})
    Map<String, Object> getTkDomainList(@JSONBody Map<String, List<String>> map, @Var("token") String token ,@Var("tkUrl") String tkUrl);
}
