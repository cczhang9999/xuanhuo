package com.yabo.domainsPool.apeirocdn.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.domainsPool.apeirocdn.entity.*;
import com.yabo.domainsPool.apeirocdn.service.A8CdnService;
import com.yabo.domainsPool.util.ApiUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.HashedMap;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class A8CdnServiceImpl implements A8CdnService {

    final String ipAddWhiteURL = "ipAddWhite.url";

    @Override
    public List<ProfilesRequestBean> getProfiles() {

        ProfilesRequestBean profilesRequestBean = new ProfilesRequestBean();

        String url = profilesRequestBean.getGeneralRequestParam().getUrl();

        String method = profilesRequestBean.getGeneralRequestParam().getAction();

        ProfilesRequestResult profilesRequestResult = ApiUtils.remoteRequest(ipAddWhiteURL, url, method, null, ProfilesRequestResult.class);

        if (profilesRequestResult != null) {

            return profilesRequestResult.getCdn_a8_profiles();
        }

        return null;
    }

    @Override
    public List<DomainRequestBean> getDomians(String domain) {

        DomainRequestBean domainRequestBean = new DomainRequestBean();

        String url = domainRequestBean.getGeneralRequestParam().getUrl();

        String method = domainRequestBean.getGeneralRequestParam().getAction();

        Map<String, Object> paramMap = new HashedMap<>();

        paramMap.put("servername", domain);

        DomainRequestResult domainRequestResult = ApiUtils.remoteRequest(ipAddWhiteURL, url, method, paramMap, DomainRequestResult.class);

        if (domainRequestResult != null) {

            return domainRequestResult.getCdn_a8_domains();
        }

        return null;
    }

    @Override
    public Integer setCert(String domain) {
        log.info("******************A8-setCert入口：" + domain);

        Integer certificateId = ApiUtils.getCertificateIdByDomain(domain);

        if (certificateId == null) {

            log.info("**************A8-setCert证书ID获取失败！");

            return null;
        }

        Map<String, Object> certMap = ApiUtils.getCertificate(certificateId);

        CertRequestBean certRequestBean = new CertRequestBean();

        String method = certRequestBean.getGeneralRequestParam().getAction();

        String url = certRequestBean.getGeneralRequestParam().getUrl();

        certMap.put("keypairname", domain);

        JSONObject certA8Result = ApiUtils.remoteRequest(ipAddWhiteURL, url, method, certMap, JSONObject.class);

        log.info("**************A8-添加证书返回结果：" + certA8Result);

        Integer idCertA8 = null;

        if (certA8Result.getIntValue("code") == 0) {

            String dataObject = certA8Result.getString("data");

            JSONObject keyData = JSON.parseObject(dataObject);

            idCertA8 = keyData.getInteger("id");
        }

        return idCertA8;
    }

    @Override
    public Integer addDomain(AddDomainRequestBean domainRequestBean) {

        log.info("******************A8-addDomain入口：" + domainRequestBean);

        String url = domainRequestBean.getGeneralRequestParam().getUrl();

        String method = domainRequestBean.getGeneralRequestParam().getAction();

        Map<String, Object> certMap = new HashedMap<>();

        certMap.put("keypairname", domainRequestBean.getDomain());

        certMap.put("profile_id", domainRequestBean.getProfileId());

        certMap.put("servername", domainRequestBean.getDomain());

        certMap.put("use_system_cert", false);

        JSONObject domainResult = ApiUtils.remoteRequest(ipAddWhiteURL, url, method, certMap, JSONObject.class);

        log.info("**************A8-添加域名返回结果：" + domainResult);

        Integer idDomainA8 = null;

        if (domainResult.getIntValue("code") == 0) {

            String dataObject = domainResult.getString("data");

            JSONObject keyData = JSON.parseObject(dataObject);

            idDomainA8 = keyData.getInteger("id");
        }

        return idDomainA8;
    }

    @Override
    public String getCnameStatus(Integer domainId) {

        DomainResultBean domainResultBean = new DomainResultBean();

        String method = domainResultBean.getGeneralRequestParam().getAction();

        String url = domainResultBean.getGeneralRequestParam().getUrl();

        JSONObject domainResultResult = ApiUtils.remoteRequest(ipAddWhiteURL, url + domainId, method, null, JSONObject.class);

        log.info("**************A8-添加域名结果：" + domainResultResult);

        Integer status = null;

        String cname = null;

        if (domainResultResult.getIntValue("code") == 0) {

            String dataObject = domainResultResult.getString("data");

            JSONObject keyData = JSON.parseObject(dataObject);

            cname = keyData.getString("current_cname");

            status = keyData.getInteger("status");

            log.info("***************A8域名加速后查询结果：cname：{} status: {}", cname, status);

            if (status == 2) {
                try {
                    Thread.sleep(1000 * 60); //线程睡眠60s
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

        }

        return cname;
    }

    @Override
    public void deleteDomain(Integer domainId) {

        DomainResultBean domainResultBean = new DomainResultBean();

        String url = domainResultBean.getGeneralRequestParam().getUrl();

        JSONObject domainResultResult = ApiUtils.remoteRequest(ipAddWhiteURL, url + domainId, "DELETE", null, JSONObject.class);

        log.info("**************A8-删除域名结果：" + domainResultResult);

    }

}
