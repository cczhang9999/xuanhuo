package com.yabo.domainsPool.kscloud.common;

import com.google.gson.Gson;

import com.yabo.domainsPool.kscloud.common.enums.HttpMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.HttpStatus;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.ContentType;
import org.apache.http.util.EntityUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

/**
 * KscApiCommon
 */
@Slf4j
public class KscApiCommon {

    private String endPoint;

    private String apiRegion;

    private String accessKey;

    private String secretAccessKey;

    private String apiServiceName;

    public KscApiCommon() {
    }

    public String getEndPoint() {
        return endPoint;
    }

    public void setEndPoint(String endPoint) {
        this.endPoint = endPoint;
    }

    public String getApiRegion() {
        return apiRegion;
    }

    public void setApiRegion(String apiRegion) {
        this.apiRegion = apiRegion;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public String getSecretAccessKey() {
        return secretAccessKey;
    }

    public void setSecretAccessKey(String secretAccessKey) {
        this.secretAccessKey = secretAccessKey;
    }

    public String getApiServiceName() {
        return apiServiceName;
    }

    public void setApiServiceName(String apiServiceName) {
        this.apiServiceName = apiServiceName;
    }

    /**
     * 构建openAPI headers
     *
     * @param version
     * @param action
     * @return
     */
    public Map<String, String> buildHeaders(String version, String action) {
        return buildHeaders(version, action, false);
    }

    /**
     * 构建openAPI headers
     *
     * @param version
     * @param action
     * @param contentTypeIsJson
     * @return
     */
    public Map<String, String> buildHeaders(String version, String action, boolean contentTypeIsJson) {
        Map<String, String> headers = new HashMap();
        headers.put("X-Version", version);
        headers.put("X-Action", action);
        if (contentTypeIsJson) {
            headers.put("content-type", ContentType.APPLICATION_JSON.getMimeType());
        }
        return headers;
    }

    /**
     * @param method
     * @param url
     * @param requestHeaders
     * @param <T>
     * @return
     * @author cuichengrui add at 2016/8/23
     * 返回泛型实例
     */
    public <T> T httpExecute(HttpMethod method, String url, Object requestContent, Map<String, String> requestHeaders, final Class<T> clazz) throws Exception {

        final String requestUrl = this.endPoint + url;
        URI uri = URI.create(requestUrl);

        Map<String, String> awsHeaders = new HashMap<String, String>();

        T t;

        switch (method) {
            case GET:
                awsHeaders = AwsSignerV4Util.getAuthHeaderForGet(uri, (Map<String, String>) requestContent, requestHeaders, apiServiceName, apiRegion, accessKey, secretAccessKey);
                t = HttpClientUtil.get(requestUrl, awsHeaders, (Map<String, String>) requestContent, new HttpResponseCallback<T>() {

                    @Override
                    public T doResult(CloseableHttpResponse response) throws Exception {
                        return handleResponse(requestUrl, response, clazz);
                    }

                });
                break;
            case POST:
                String requestBody;
                String contentType = requestHeaders.get("content-type");
                if (StringUtils.isNotBlank(contentType) && StringUtils.equals(contentType, ContentType.APPLICATION_JSON.getMimeType())) {
                    requestBody = new Gson().toJson(requestContent);
                    awsHeaders.put("content-type", ContentType.APPLICATION_JSON.getMimeType());
                } else if ((StringUtils.isNotBlank(contentType) && StringUtils.equals(contentType, ContentType.TEXT_XML.getMimeType()))) {
                    requestBody = (String) ((Map<String, Object>) requestContent).get("body");
                    awsHeaders.put("content-type", ContentType.TEXT_XML.getMimeType());
                } else {
                    requestBody = HttpClientUtil.getUrlEncodedString((Map<String, String>) requestContent);
                }
                awsHeaders = AwsSignerV4Util.getAuthHeaderForPost(uri, requestBody, requestHeaders, apiServiceName, apiRegion, accessKey, secretAccessKey);
                t = HttpClientUtil.post(requestUrl, awsHeaders, requestContent, new HttpResponseCallback<T>() {
                    @Override
                    public T doResult(CloseableHttpResponse response) throws Exception {
                        return handleResponse(requestUrl, response, clazz);
                    }
                });
                break;
            case DELETE:
                awsHeaders = AwsSignerV4Util.getAuthHeaderForDelete(uri, (Map<String, String>) requestContent, requestHeaders, apiServiceName, apiRegion, accessKey, secretAccessKey);
                t = HttpClientUtil.delete(requestUrl, awsHeaders, (Map<String, String>) requestContent, new HttpResponseCallback<T>() {

                    @Override
                    public T doResult(CloseableHttpResponse response) throws Exception {
                        return handleResponse(requestUrl, response, clazz);
                    }

                });
                break;
            default:
                throw new RuntimeException("Http execute method error. It must be GET or POST or DELETE.");
        }
        return t;

    }

    /**
     * 处理响应结果
     *
     * @param url
     * @param response
     * @param clazz
     * @param <T>
     * @return
     * @throws Exception
     */
    private <T> T handleResponse(String url, CloseableHttpResponse response, Class<T> clazz) throws Exception {
        int statusCode = response.getStatusLine().getStatusCode();
        String errorCode = "";
        String requestId = "";
        String responseString = "";

        Header[] headers = response.getHeaders("Content-type");
        if (headers.length > 0 && headers[0].getValue().equals("application/xml;charset=UTF-8") && statusCode != HttpStatus.SC_OK) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ((len = response.getEntity().getContent().read(buffer)) > -1) {
                baos.write(buffer, 0, len);
            }
            baos.flush();
            InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());

            if (log.isDebugEnabled()) {
                InputStream copy = new ByteArrayInputStream(baos.toByteArray());
                log.info(IOUtils.toString(copy));
            }

            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document dt = db.parse(inputStream);
            NodeList childNodes = dt.getDocumentElement().getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Node item = childNodes.item(i);
                if (item.getNodeName().equals("Error")) {
                    for (int j = 0; j < item.getChildNodes().getLength(); j++) {
                        if (item.getChildNodes().item(j).getNodeName().equals("Code"))
                            errorCode = item.getChildNodes().item(j).getTextContent();
                        if (item.getChildNodes().item(j).getNodeName().equals("Message")) {
                            responseString = item.getChildNodes().item(j).getTextContent();
                        }
                    }
                }
                if (item.getNodeName().equals("RequestId")) {
                    requestId = item.getTextContent();
                }
            }
            throw new RuntimeException(errorCode);

        }
        responseString = EntityUtils.toString(response.getEntity(), Charset.forName("UTF-8"));
        if (log.isDebugEnabled()) {
            log.info("openAPI url:{}, response code:{}, response content:{}", url, statusCode, responseString);
        }

        if (statusCode == HttpStatus.SC_OK || statusCode == HttpStatus.SC_CREATED) {
            T t;
            if (clazz.equals(String.class)) {
                t = (T) responseString;
            } else {
                t = new Gson().fromJson(responseString, clazz);
            }
            return t;
        } else {

            log.info("********************************KscApiCommon 252:"+responseString);

            Map error = new Gson().fromJson(responseString.toLowerCase(), Map.class);
            errorCode = ((Map) error.get("error")).get("code").toString();
            responseString = ((Map) error.get("error")).get("message").toString();
            requestId = error.get("requestid").toString();

            log.info("**************error:{},responseString:{},requestId:{}", errorCode, responseString, requestId);

            String errStr ="{\"statusCode\":500,\"error\":\""+responseString+"\"}";

            T t = new Gson().fromJson(errStr, clazz);

            return t;
        }
    }

}
