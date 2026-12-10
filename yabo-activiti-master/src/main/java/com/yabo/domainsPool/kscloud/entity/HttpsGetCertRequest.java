package com.yabo.domainsPool.kscloud.entity;

import com.yabo.domainsPool.kscloud.common.GeneralRequest;
import com.yabo.domainsPool.kscloud.common.GeneralRequestParam;
import com.yabo.domainsPool.kscloud.common.KscClientException;

import java.text.ParseException;
import java.util.Map;

/**
 * 分页获得用户证书列表参数
 * <p>
 */
public class HttpsGetCertRequest implements GeneralRequest {

    /**
     * 一页展示条数
     */

    private Long PageSize;

    /**
     * 当前页码
     */

    private Long PageNum;


    public GeneralRequestParam getGeneralRequestParam() {
        return new GeneralRequestParam("GetCertificates", "2016-09-01", "/2016-09-01/cert/GetCertificates");
    }


    public Map<String, String> buildParams() throws KscClientException, ParseException {
        return null;
    }

    public Long getPageSize() {
        return PageSize;
    }

    public void setPageSize(Long pageSize) {
        PageSize = pageSize;
    }

    public Long getPageNum() {
        return PageNum;
    }

    public void setPageNum(Long pageNum) {
        PageNum = pageNum;
    }


}
