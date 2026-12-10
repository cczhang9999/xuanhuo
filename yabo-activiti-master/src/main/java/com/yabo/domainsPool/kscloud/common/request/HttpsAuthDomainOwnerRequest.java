package com.yabo.domainsPool.kscloud.common.request;
import com.yabo.domainsPool.kscloud.common.GeneralRequest;
import com.yabo.domainsPool.kscloud.common.GeneralRequestParam;
import lombok.Data;

import java.text.ParseException;
import java.util.Map;

@Data
public class HttpsAuthDomainOwnerRequest implements GeneralRequest {

    private String DomainName;

    private String AuthType;

    private String Content;

    private String Result;

    private Integer statusCode;

    private String RequestId;

    private String error;

    @Override
    public GeneralRequestParam getGeneralRequestParam() {
        return new GeneralRequestParam("AuthDomainOwner", "2020-06-30", "/2020-06-30/domain/AuthDomainOwner");
    }

    @Override
    public Map<String, String> buildParams() throws ParseException {
        return null;
    }

}
