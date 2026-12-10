package com.yabo.domainsPool.forest;

import com.dtflys.forest.annotation.*;

import java.util.Map;

public interface TencentClient {

    @Get(url = "{domain2Url}/v2/domains/",
            headers = {"Auth-Token:${token}"})
    Map<String, Object> getDomainId(@Query("search") String search, @Var("token") String token, @Var("domain2Url") String domain2Url);

    @Post(url = "{domain2Url}/v2/records/",
            headers = {"Auth-Token:${token}"})
    Map<String, Object> getRecords(@JSONBody Map<String,Object> map,@Var("token") String token, @Var("domain2Url") String domain2Url);

    @Post(url = "{certUrl}/v1/ssl_cert/{certId}",
            headers = {"Auth-Token:${token}"})
    Map<String, Object> getCertMessage(@Var("certId") String certId,@Var("token") String token, @Var("certUrl") String certUrl);

    @Get(url = "{certUrl}/v1/ssl_cert/",
            headers = {"Auth-Token:${token}"})
    Map<String, Object> getCertIdByDomain(@Query("domain") String domain,@Var("token") String token, @Var("certUrl") String certUrl);

    @Get(url = "{domain2Url}/v2/records/",
            headers = {"Auth-Token:${token}"})
    Map<String, Object> getTxt(@Query("domain") String domain,@Var("token") String token,@Query("all") int i, @Var("domain2Url") String domain2Url);

    @Put(url = "{domain2Url}/v2/records/{txtId}",
            headers = {"Auth-Token:${token}"})
    Map<String, Object> updateTxt(@Var("txtId") String txtId,@JSONBody Map<String,Object> map,@Var("token") String token, @Var("domain2Url") String domain2Url);



    @Get(url = "{domain2Url}/v2/domains/",
            headers = {"Auth-Token:${token}"})
    Map<String, Object> getDomains(@Query("search") String search, @Var("token") String token, @Var("domain2Url") String domain2Url);
}
