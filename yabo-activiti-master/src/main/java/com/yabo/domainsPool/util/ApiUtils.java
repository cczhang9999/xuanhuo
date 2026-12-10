package com.yabo.domainsPool.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.domainsPool.apeirocdn.entity.CertRequestBean;
import com.yabo.domainsPool.apeirocdn.entity.CommonBean;
import com.yabo.util.CMDBUtil;
import com.yabo.util.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.http.Header;
import org.apache.http.NameValuePair;
import org.apache.http.ParseException;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;

import java.util.*;

@Slf4j
public class ApiUtils {

    private static final String domianHost = ConfigurationPrestrain.configurations.get("domain2");

    private static final String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");

    /**
     * 根据域名查询所有证书
     */
    public static Integer getCertificateIdByDomain(String domain) {

        String certUrl = ConfigurationPrestrain.configurations.get("certificate.pool.queryById");

        log.info("*************证书系统根据domain查询接口：" + certUrl);

        try {
            Map<String, Object> parmMap = new HashedMap<>();

            parmMap.put("domain", domain);

            String result = CMDBUtil.executeApiRequest("cert.url", certUrl, "GET", parmMap);

            JSONObject resultObject = JSON.parseObject(result);

            log.info("*************************ProfilesRequestResult:" + resultObject);

            if (resultObject.getIntValue("code") == 0) {

                String dataObject = resultObject.getString("data");

                List<CertRequestBean> certList = JSON.parseArray(dataObject, CertRequestBean.class);

                if (!certList.isEmpty()) {
                    CertRequestBean certResult = certList.stream().filter(cert -> cert.getCommon().equals(domain)).max(Comparator.comparing(CertRequestBean::getEnd_date)).orElse(null);

                    log.info("**************************证书过滤后结果：" + certResult);

                    Integer certResultId = certResult.getId();

                    return certResultId;

                }
            }

            return null;

        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException("查询证书ID获取返回结果异常，无法提取信息！");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("网络异常！");
        }
    }

    /**
     * 根据证书ID查询
     */
    public static Map<String, Object> getCertificate(Integer cerId) {

        String certUrl = ConfigurationPrestrain.configurations.get("certificate.pool.queryById");

        String methodUrl = certUrl + cerId;

        log.info("*************证书系统根据id查询证书接口：" + methodUrl);

        try {

            String result = CMDBUtil.executeApiRequest("cert.url", methodUrl, "POST", null);

            JSONObject resultObject = JSON.parseObject(result);

            Map<String, Object> paramMap = new HashedMap<>();

            if (resultObject.getIntValue("code") == 0) {

                JSONObject certObject = JSON.parseObject(resultObject.getString("data"));

                paramMap.put("cert_key_raw", certObject.getString("key"));

                paramMap.put("cert_pem_raw", certObject.getString("cert"));

            }
            log.info("*************************证书返回paramMap:" + paramMap);

            return paramMap;

        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException("获取返回结果异常，无法提取信息！");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("网络异常！");
        }
    }

    /**
     * 根据域名查询id
     */
    /**
     * 查询CMDB域名
     *
     * @param domainName
     * @return
     * @throws Exception
     */
    public static String getDomainIDByName(String domainName) {

        String domainId = "";

        List<NameValuePair> params = new LinkedList<NameValuePair>();

        NameValuePair paramDomainName = new BasicNameValuePair("name__icontains", domainName);
        params.add(paramDomainName);
        NameValuePair paramLimit = new BasicNameValuePair("limit", "10");
        NameValuePair paramPage = new BasicNameValuePair("page", "1");
        params.add(paramLimit);
        params.add(paramPage);
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};

        String queryResult = HttpClientUtil.get(
                ConfigurationPrestrain.configurations.get("domain.pool.domain2") + "/v2/domains/", params, headers);

        log.info("************* 根据域名查询id接口：" + queryResult);

        Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(queryResult);

        if (String.valueOf(jsonMap.get("code")).equals("0")) {

            JSONArray domainArr = JSON.parseArray(jsonMap.get("data").toString());

            if (domainArr.size() > 0) {

                JSONObject domainObject = domainArr.getJSONObject(0);

                domainId = domainObject.getString("id");
            }
        }

        return domainId;
    }

    public static String parseCDNTXT(String authContent, String domainID) {

        String cdnUrl = "/v2/records/";

        String url = domianHost + cdnUrl;

        log.info("*************parseCDNTXT查询接口：" + url);

        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};

        try {

            Map<String, Object> map = new HashMap<>();

            map.put("domain_id", domainID);

            map.put("record", "ksy-cdnauth");

            map.put("typ", "TXT");

            map.put("value", authContent);

            String response = HttpClientUtil.sendPost(url, map, headers);

            log.info("调用接口参数{},{},响应{}", domainID, url + cdnUrl, response);

            return response;

        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException("获取返回结果异常，无法提取信息！");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("网络异常！");
        }
    }

    /**
     * 远程调用请求
     *
     * @return
     */
    public static <T> T remoteRequest(String projectcode, String url, String method, Map<String, Object> parmMap, Class<T> clazz) {

        log.info("************************远程调用人口{}  -{}  参数{}", projectcode, url, parmMap);

        T t;
        String result = null;

        try {
            result = CMDBUtil.executeApiRequest(projectcode, url, method, parmMap);

            log.info("*******************远程调用请求结果：" + result);

            if (!clazz.equals(String.class)) {

                t = new Gson().fromJson(result, clazz);

            } else {
                t = (T) result;
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("****************三方接口网络异常！" + projectcode + ":" + url);
        }

        if (t instanceof CommonBean) {

            JSONObject resultObject = JSON.parseObject(result);

            log.info("*************************ProfilesRequestResult:" + resultObject);

            if (resultObject.getIntValue("code") == 0) {

                String dataObject = resultObject.getString("data");

                t = new Gson().fromJson(dataObject, clazz);

                return t;

            } else {

                return null;
            }
        }else if (clazz.equals(JSONObject.class)) {

            JSONObject jsonObject = JSON.parseObject(result);

            t = (T) jsonObject;

        } else if (!clazz.equals(String.class)) {

            t = new Gson().fromJson(result, clazz);
        }

        return t;
    }

}
