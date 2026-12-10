package com.yabo.process.forest;


import com.dtflys.forest.annotation.*;

import java.util.Map;

public interface RotaChangeClient {

    @Put(url = "{url}/v1/schedules/modify",
            headers = {"Auth-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> update(@Var("url") String url, @Var("token") String token, @JSONBody Map param);

    @Get(url = "{url}/v1/schedules/all",
            headers = {"Auth-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> getRotaMessage(@Var("url") String url, @Var("token") String token,@Query("user_id") int userId, @Query("year") int year, @Query("month") int month, @Query("day") int day);

}
