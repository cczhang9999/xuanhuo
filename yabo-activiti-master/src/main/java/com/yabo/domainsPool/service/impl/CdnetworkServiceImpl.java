package com.yabo.domainsPool.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.XML;
import com.yabo.domainsPool.service.CdnetworkService;
import com.yabo.domainsPool.util.cnc.wplus.auth.AkSkAuth;
import com.yabo.domainsPool.util.cnc.wplus.model.AkSkConfig;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

@Service
public class CdnetworkServiceImpl implements CdnetworkService {
    @Value("${cdnetwork.access-key:}")
    private String accessKey;

    @Value("${cdnetwork.secret-key:}")
    private String secretKey;

    @Override
    public String getBack2OriginReWrite(String domain) {
        AkSkConfig akskConfig = new AkSkConfig();
        // start: you can edit the value
        akskConfig.setAccessKey(accessKey);
        akskConfig.setSecretKey(secretKey);
        akskConfig.setEndPoint("api.cdnetworks.com");
        akskConfig.setUri("/api/config/back2originrewrite/" + domain);
        akskConfig.setMethod("PUT");
        // end: you can edit the value

        // see com.cnc.wplus.auth.AkSkAuth for more methods, you can edit
        String requestBody = "{\n" +
                "    \"backToOriginRewriteRule\": {\n" +
                "        \"protocol\": \"http\",\n" +
                "        \"port\": \"80\"\n" +
                "    }\n" +
                "}";
        String response = AkSkAuth.invoke(akskConfig, requestBody);
        JSONObject jsonObject = XML.toJSONObject(response);
        return jsonObject.toString();
    }
}
