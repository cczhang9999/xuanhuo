package com.yabo.process.forest;

import com.dtflys.forest.annotation.*;

import java.util.Map;

public interface AppPermissionClient {

    @Get(url = "{url}/v1/user_external_projects/list",
            headers = {"Auth-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> getAppList(@Var("url") String url, @Var("token") String token, @Query("userId") String userId);

    @Post(url = "{url}/v1/permission/auto_assign_external_project",
            headers = {"Auth-Token:${token}"},
            contentType = "application/json")
    String addAutoExternalProject(@Var("url") String url, @Var("token") String token, @JSONBody Map<String, Object> param);
}
