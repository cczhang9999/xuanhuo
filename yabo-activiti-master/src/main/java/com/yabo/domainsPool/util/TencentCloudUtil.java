package com.yabo.domainsPool.util;

import com.yabo.domainsPool.entity.TencentCloudEntity;
import com.yabo.util.HttpClientUtil;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Consts;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.StringEntity;
import org.apache.http.util.EntityUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

@Slf4j
public class TencentCloudUtil {

    private final static Charset UTF8 = StandardCharsets.UTF_8;
    // 需要设置环境变量 TENCENTCLOUD_SECRET_ID，值为示例的 AKIDz8krbsJ5yKBZQpn74WFkmLPx3*******
    private final static String SECRET_ID = "AKIDC65jdCsK2vO1NtOroj6YFauYJ6KwVF6r";
    // 需要设置环境变量 TENCENTCLOUD_SECRET_KEY，值为示例的 Gu5t9xGARNpq86cd98joQYCN3*******
    private final static String SECRET_KEY = "oSG3qfUiBf7rJpY9axDLLCxYaaSA0KnI";

    public static byte[] hmac256(byte[] key, String msg) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, mac.getAlgorithm());
        mac.init(secretKeySpec);
        return mac.doFinal(msg.getBytes(UTF8));
    }

    public static String sha256Hex(String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] d = md.digest(s.getBytes(UTF8));
        return DatatypeConverter.printHexBinary(d).toLowerCase();
    }

    public static String sendGETRequest(TencentCloudEntity entity)throws Exception {

        String service = entity.getService();
        String host = entity.getHost();
        String region = entity.getRegion();
        String action = entity.getAction();
        String version = entity.getVersion();
        String algorithm = entity.getAlgorithm();
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        // 注意时区，否则容易出错
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String date = sdf.format(new Date(Long.valueOf(timestamp + "000")));

        // ************* 步骤 1：拼接规范请求串 *************
        String httpRequestMethod = entity.getHttpRequestMethod();
        String canonicalUri = "/";
//        String canonicalQueryString = "";
        String canonicalQueryString = entity.getCanonicalQueryString();
        String canonicalHeaders = "content-type:" + entity.getContentType() + "\n"
                + "host:" + host + "\n" + "x-tc-action:" + action.toLowerCase() + "\n";
        String signedHeaders = "content-type;host;x-tc-action";

        String payload = entity.getPayload();

        String hashedRequestPayload = sha256Hex(payload);
        String canonicalRequest = httpRequestMethod + "\n" + canonicalUri + "\n" + canonicalQueryString + "\n"
                + canonicalHeaders + "\n" + signedHeaders + "\n" + hashedRequestPayload;

        // ************* 步骤 2：拼接待签名字符串 *************
        String credentialScope = date + "/" + service + "/" + "tc3_request";
        String hashedCanonicalRequest = sha256Hex(canonicalRequest);
        String stringToSign = algorithm + "\n" + timestamp + "\n" + credentialScope + "\n" + hashedCanonicalRequest;

        // ************* 步骤 3：计算签名 *************
        byte[] secretDate = hmac256(("TC3" + SECRET_KEY).getBytes(UTF8), date);
        byte[] secretService = hmac256(secretDate, service);
        byte[] secretSigning = hmac256(secretService, "tc3_request");
        String signature = DatatypeConverter.printHexBinary(hmac256(secretSigning, stringToSign)).toLowerCase();


        // ************* 步骤 4：拼接 Authorization *************
        String authorization = algorithm + " " + "Credential=" + SECRET_ID + "/" + credentialScope + ", "
                + "SignedHeaders=" + signedHeaders + ", " + "Signature=" + signature;
//        log.info("Authorization："+ authorization);
        String url = "";
        if (!StringUtil.equals(entity.getCanonicalQueryString(),"")){
            url = "https://billing.tencentcloudapi.com?" + entity.getCanonicalQueryString();
        }else {
            url = "https://billing.tencentcloudapi.com";
        }
//        log.info("-----url:" + url);
        URI uri = null;
        HttpGet httpGet = null;
        CloseableHttpResponse response = null;
        String result ="";
        try {
            //构建远程调用体
            uri = new URIBuilder(url).build();
//            HttpHost httpHost = HttpHost.create("http://10.108.16.222:13080");
//            RequestConfig config = RequestConfig.custom().setProxy(httpHost).build();

            httpGet = new HttpGet(uri);
            httpGet.setHeader("Authorization", authorization);
            httpGet.setHeader("Content-Type", entity.getContentType());
            httpGet.setHeader("Host", host);
            httpGet.setHeader("X-TC-Action", action);
            httpGet.setHeader("X-TC-Timestamp", timestamp);
            httpGet.setHeader("X-TC-Version", version);
//            httpGet.setConfig(config);
            response = HttpClientUtil.getHttpClient().execute(httpGet);
            result = EntityUtils.toString(response.getEntity(), "UTF-8");
//            log.info("腾讯云结果："+result);
            response.close();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return result;
    }


    public static String sendPostRequest(TencentCloudEntity entity)throws Exception {
        String service = entity.getService();
        String host = entity.getHost();
        String action = entity.getAction();
        String version = entity.getVersion();
        String algorithm = entity.getAlgorithm();
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        // 注意时区，否则容易出错
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String date = sdf.format(new Date(Long.valueOf(timestamp + "000")));
        // ************* 步骤 1：拼接规范请求串 *************
        String httpRequestMethod = entity.getHttpRequestMethod();
        String canonicalUri = "/";
        String canonicalQueryString = "";
        String canonicalHeaders = "content-type:" + entity.getContentType() + "\n"
                + "host:" + host + "\n" + "x-tc-action:" + action.toLowerCase() + "\n";

        String signedHeaders = "content-type;host;x-tc-action";

        String payload = entity.getPayload();


        String hashedRequestPayload = sha256Hex(payload);
        String canonicalRequest = httpRequestMethod + "\n" + canonicalUri + "\n" + canonicalQueryString + "\n"
                + canonicalHeaders + "\n" + signedHeaders + "\n" + hashedRequestPayload;

        // ************* 步骤 2：拼接待签名字符串 *************
        String credentialScope = date + "/" + service + "/" + "tc3_request";
        String hashedCanonicalRequest = sha256Hex(canonicalRequest);
        String stringToSign = algorithm + "\n" + timestamp + "\n" + credentialScope + "\n" + hashedCanonicalRequest;
        // ************* 步骤 3：计算签名 *************
        byte[] secretDate = hmac256(("TC3" + SECRET_KEY).getBytes(UTF8), date);
        byte[] secretService = hmac256(secretDate, service);
        byte[] secretSigning = hmac256(secretService, "tc3_request");
        String signature = DatatypeConverter.printHexBinary(hmac256(secretSigning, stringToSign)).toLowerCase();
        // ************* 步骤 4：拼接 Authorization *************
        String authorization = algorithm + " " + "Credential=" + SECRET_ID + "/" + credentialScope + ", "
                + "SignedHeaders=" + signedHeaders + ", " + "Signature=" + signature;
//        log.info("Authorization："+ authorization);

        String url = "https://billing.tencentcloudapi.com";
        CloseableHttpResponse response = null;
        String result = "";
        try {
            HttpPost httpPost = new HttpPost(url);
//            HttpHost httpHost = HttpHost.create("http://10.108.16.222:13080");
//            RequestConfig config = RequestConfig.custom().setProxy(httpHost).build();
            httpPost.setHeader("Authorization", authorization);
            httpPost.setHeader("Content-Type", entity.getContentType());
            httpPost.setHeader("Host", host);
            httpPost.setHeader("X-TC-Action", action);
            httpPost.setHeader("X-TC-Timestamp", timestamp);
            httpPost.setHeader("X-TC-Version", version);
//            httpPost.setConfig(config);
            StringEntity se = new StringEntity(payload, Consts.UTF_8);
            httpPost.setEntity(se);
            response = HttpClientUtil.getHttpClient().execute(httpPost);
            // int code = response.getStatusLine().getStatusCode();
            result = EntityUtils.toString(response.getEntity());
//            log.info("腾讯云结果："+result);
            response.close();
        } catch (IOException e) {
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return result;
    }
}
