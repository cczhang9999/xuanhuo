package com.yabo.domainsPool.forest;

import com.dtflys.forest.annotation.*;

import java.util.Map;

public interface MangoClient {

    @Post(url = "https://trobot.ymtio.com/api/robot/user1093530:d5cae6930f1a4a7699179350a57278de/sendmessage_v2")
    String sendMongo( @JSONBody Map<String, Object> map);

}
