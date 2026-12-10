package com.yabo.domainsPool.kscloud.common.request;

import com.yabo.domainsPool.kscloud.common.GeneralRequest;
import com.yabo.domainsPool.kscloud.common.GeneralRequestParam;
import lombok.Data;

import java.text.ParseException;
import java.util.Map;

/**
 * 分页获得用户证书列表参数
 * <p>
 * Created by YANGXUEYI on 2017/7/13.
 */
@Data
public class HttpsAuthDomainContentRequest implements GeneralRequest {

    private String DomainName;

    private String Content;

    private String Result;

    private String RequestId;

    private Integer statusCode;

    private String error;
    @Override
    public GeneralRequestParam getGeneralRequestParam() {
        return new GeneralRequestParam("GetDomainAuthContent", "2020-06-30", "/2020-06-30/domain/GetDomainAuthContent");
    }

    @Override
    public Map<String, String> buildParams() throws ParseException {
        return null;
    }


}
