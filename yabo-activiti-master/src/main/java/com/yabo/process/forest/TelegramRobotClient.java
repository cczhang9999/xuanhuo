package com.yabo.process.forest;

import com.dtflys.forest.annotation.JSONBody;
import com.dtflys.forest.annotation.Post;
import com.dtflys.forest.annotation.Var;

import java.util.Map;

public interface TelegramRobotClient {

    @Post(url = "{url}/v1/message",
            headers = {"Auth-Token:${token}"},
            contentType = "application/json")
    Map sendTelegram(@Var("url") String url, @Var("token") String token, @JSONBody Map<String,Object> map);
}
