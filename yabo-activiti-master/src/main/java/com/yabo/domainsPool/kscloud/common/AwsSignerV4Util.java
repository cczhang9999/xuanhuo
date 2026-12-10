package com.yabo.domainsPool.kscloud.common;

import com.yabo.domainsPool.kscloud.common.enums.HttpMethodName;
import com.yabo.domainsPool.kscloud.common.interfaces.AWSCredentials;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Map.Entry;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

/**
 * AwsSignerV4Util
 * kop 签名工具类
 * @author jiangran@kingsoft.com
 * @date 04/11/2016
 */
public class AwsSignerV4Util {

    /**
     * 计算GET请求的签名信息，并将签名信息放到HTTP Header中发送给服务器端，该方法即返回包含签名信息的HTTP Header
     *
     * @param uri        请求地址, ex: http://cdn.api.ksyun.com/service/createService
     * @param parameters GET请求时，请求参数
     * @param headers    GET请求时，不包含签名的原有HTTP Header，可以为null
     * @param service 需要调用的OpenAPI的服务，如：cdn,iam 等
     * @param ak         计算签名使用的AccessKey的值
     * @param sk         计算签名使用的SecretAccessKey的值
     * @return 包含签名信息的HTTP Header. 包含参数headers的内容
     * @throws Exception
     */
    public static Map<String, String> getAuthHeaderForGet(URI uri, Map<String, String> parameters, Map<String, String> headers, String service, String region,
                                                          String ak, String sk) throws Exception {

        Map<String, List<String>> _parameters = new HashMap<String, List<String>>();
        filterEmptyParams(_parameters,parameters);


        Request<String> request = new DefaultRequest<String>(service);
        request.setHttpMethod(HttpMethodName.GET);

        String scheme = uri.getScheme();
        String beforeAuthority = scheme == null ? "" : scheme + "://";
        String authority = uri.getAuthority();
        String path = uri.getPath();
        request.setEndpoint(URI.create(beforeAuthority + authority));
        request.setResourcePath(path);

        headers = headers == null ? new HashMap<String, String>() : headers;
        if (headers.containsKey("X-Amz-Date")) {
            headers.remove("X-Amz-Date");
        }
        if (headers.containsKey("X-KSC-SERVICE")) {
            headers.remove("X-KSC-SERVICE");
        }
        if (headers.containsKey("X-KSC-REGION")) {
            headers.remove("X-KSC-REGION");
        }
        if (headers.containsKey("Authorization")) {
            headers.remove("Authorization");
        }
        request.setHeaders(headers);
        request.setParameters(_parameters);
        request.setContent(null);

        AWSCredentials credentials = new BasicAWSCredentials(ak, sk);
        AWS4Signer aws4Signer = new AWS4Signer();
        aws4Signer.setServiceName(service);
        aws4Signer.setRegionName(region);
        aws4Signer.sign(request, credentials);


        headers.put("Authorization", request.getHeaders().get(SignerConstants.AUTHORIZATION));
        headers.put("X-Amz-Date", request.getHeaders().get(SignerConstants.X_AMZ_DATE));
        headers.put("X-KSC-SERVICE", service);
        headers.put("X-KSC-REGION", region);
        return headers;
    }

    /**
     * 计算POST请求的签名信息，并将签名信息放到HTTP Header中发送给服务器端，该方法即返回包含签名信息的HTTP Header
     *
     * @param uri     请求地址, ex: http://cdn.api.ksyun.com/service/createService
     * @param body    POST请求时，HTTP body的内容, ex: accountId=sdfs&region=cn-beijing-1&id=1231
     * @param headers POST请求时，不包含签名的原有HTTP Header
     * @param service 需要调用的OpenAPI的服务，如：cdn,iam 等
     * @param ak      计算签名使用的AccessKey的值
     * @param sk      计算签名使用的SecretAccessKey的值
     * @return 包含签名信息的HTTP Header. 包含参数headers的内容
     * @throws Exception
     */
    public static Map<String, String> getAuthHeaderForPost(URI uri, String body, Map<String, String> headers, String service, String region, String ak, String sk)
            throws Exception {
        Request<String> request = new DefaultRequest<String>(service);
        request.setHttpMethod(HttpMethodName.POST);

        String scheme = uri.getScheme();
        String beforeAuthority = scheme == null ? "" : scheme + "://";
        String authority = uri.getAuthority();
        String path = uri.getPath();
        request.setEndpoint(URI.create(beforeAuthority + authority));
        request.setResourcePath(path);

        headers = headers == null ? new HashMap<String, String>() : headers;
        if (headers.containsKey("X-Amz-Date")) {
            headers.remove("X-Amz-Date");
        }
        if (headers.containsKey("X-KSC-SERVICE")) {
            headers.remove("X-KSC-SERVICE");
        }
        if (headers.containsKey("X-KSC-REGION")) {
            headers.remove("X-KSC-REGION");
        }
        if (headers.containsKey("Authorization")) {
            headers.remove("Authorization");
        }
        request.setHeaders(headers);

        if (body == null) {
            request.setContent(null);
        } else {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(body.getBytes("UTF-8"));
            request.setContent(inputStream);
        }

        AWSCredentials credentials = new BasicAWSCredentials(ak, sk);
        AWS4Signer aws4Signer = new AWS4Signer();
        aws4Signer.setServiceName(service);
        aws4Signer.setRegionName(region);
        aws4Signer.sign(request, credentials);

        headers.put("Authorization", request.getHeaders().get(SignerConstants.AUTHORIZATION));
        headers.put("X-Amz-Date", request.getHeaders().get(SignerConstants.X_AMZ_DATE));
        headers.put("X-KSC-SERVICE", service);
        headers.put("X-KSC-REGION", region);

        return headers;
    }

    /**
     * Post请求签名。
     * 该方法支持既传输K-V参数，又传输body的请求。
     *
     * @param uri     不带参数的uri。如：http://cdn.api.ksyun.com/xxx/xxx
     * @param params  参数
     * @param body    post请求的body
     * @param headers head信息
     * @param service 需要调用的OpenAPI的服务，如：cdn,iam 等
     * @param region  数据中心名称，如：cn-beijing-1,cn-shanghai-2 等
     * @param ak      AccessKey
     * @param sk      SecretKey
     * @return 签过名的head头信息，需要追加到原始的request中
     * @throws Exception
     */
    public static List<Header> getAuthHeaderForPost(URI uri, Map<String, String> params, InputStream body, Map<String, String> headers, String service,
                                                    String region, String ak, String sk) throws Exception {
        Request<String> request = new DefaultRequest<String>(service);
        request.setHttpMethod(HttpMethodName.POST);

        String scheme = uri.getScheme();
        String beforeAuthority = scheme == null ? "" : scheme + "://";
        String authority = uri.getAuthority();
        String path = uri.getPath();
        request.setEndpoint(URI.create(beforeAuthority + authority));
        request.setResourcePath(path);

        headers = headers == null ? new HashMap<String, String>() : headers;
        if (headers.containsKey("X-Amz-Date")) {
            headers.remove("X-Amz-Date");
        }
        if (headers.containsKey("X-KSC-SERVICE")) {
            headers.remove("X-KSC-SERVICE");
        }
        if (headers.containsKey("X-KSC-REGION")) {
            headers.remove("X-KSC-REGION");
        }
        if (headers.containsKey("Authorization")) {
            headers.remove("Authorization");
        }
        request.setHeaders(headers);
        request.setContent(body);

        Map<String, List<String>> _parameters = new HashMap<String, List<String>>();
        filterEmptyParams(_parameters,params);

        request.setParameters(_parameters);

        AWSCredentials credentials = new BasicAWSCredentials(ak, sk);
        AWS4Signer aws4Signer = new AWS4Signer();
        aws4Signer.setServiceName(service);
        aws4Signer.setRegionName(region);
        aws4Signer.sign(request, credentials);

        List<Header> headers2 = new ArrayList<Header>();
        headers2.add(new Header("Authorization", request.getHeaders().get(SignerConstants.AUTHORIZATION)));
        headers2.add(new Header("X-Amz-Date", request.getHeaders().get(SignerConstants.X_AMZ_DATE)));
        headers2.add(new Header("X-KSC-SERVICE", service));
        headers2.add(new Header("X-KSC-REGION", region));
        for (Entry<String, String> entry : headers.entrySet()) {
            headers2.add(new Header(entry.getKey(), entry.getValue()));
        }
        return headers2;
    }

    /**
     * 计算DELETE请求的签名信息，并将签名信息放到HTTP Header中发送给服务器端，该方法即返回包含签名信息的HTTP Header
     *
     * @param uri        请求地址, ex: http://cdn.api.ksyun.com/service/createService
     * @param parameters DELETE请求时，请求参数
     * @param headers    DELETE请求时，不包含签名的原有HTTP Header，可以为null
     * @param service 需要调用的OpenAPI的服务，如：cdn,iam 等
     * @param ak         计算签名使用的AccessKey的值
     * @param sk         计算签名使用的SecretAccessKey的值
     * @return 包含签名信息的HTTP Header. 包含参数headers的内容
     * @throws Exception
     */
    public static Map<String, String> getAuthHeaderForDelete(URI uri, Map<String, String> parameters, Map<String, String> headers, String service, String region,
                                                             String ak, String sk) throws Exception {

        Map<String, List<String>> _parameters = new HashMap<String, List<String>>();
        filterEmptyParams(_parameters,parameters);

        Request<String> request = new DefaultRequest<String>(service);
        request.setHttpMethod(HttpMethodName.DELETE);

        String scheme = uri.getScheme();
        String beforeAuthority = scheme == null ? "" : scheme + "://";
        String authority = uri.getAuthority();
        String path = uri.getPath();
        request.setEndpoint(URI.create(beforeAuthority + authority));
        request.setResourcePath(path);

        headers = headers == null ? new HashMap<String, String>() : headers;
        if (headers.containsKey("X-Amz-Date")) {
            headers.remove("X-Amz-Date");
        }
        if (headers.containsKey("X-KSC-SERVICE")) {
            headers.remove("X-KSC-SERVICE");
        }
        if (headers.containsKey("X-KSC-REGION")) {
            headers.remove("X-KSC-REGION");
        }
        if (headers.containsKey("Authorization")) {
            headers.remove("Authorization");
        }
        request.setHeaders(headers);
        request.setParameters(_parameters);
        request.setContent(null);

        AWSCredentials credentials = new BasicAWSCredentials(ak, sk);
        AWS4Signer aws4Signer = new AWS4Signer();
        aws4Signer.setServiceName(service);
        aws4Signer.setRegionName(region);
        aws4Signer.sign(request, credentials);

        headers.put("Authorization", request.getHeaders().get(SignerConstants.AUTHORIZATION));
        headers.put("X-Amz-Date", request.getHeaders().get(SignerConstants.X_AMZ_DATE));
        headers.put("X-KSC-SERVICE", service);
        headers.put("X-KSC-REGION", region);

        return headers;
    }

    /**
     * 计算PUT请求的签名信息，并将签名信息放到HTTP Header中发送给服务器端，该方法即返回包含签名信息的HTTP Header
     *
     * @param uri     请求地址, ex: http://cdn.api.ksyun.com/service/createService
     * @param body    PUT请求时，HTTP body的内容, ex: accountId=sdfs&region=cn-beijing-1&id=1231
     * @param headers PUT请求时，不包含签名的原有HTTP Header
     * @param service 需要调用的OpenAPI的服务，如：cdn,iam 等
     * @param ak      计算签名使用的AccessKey的值
     * @param sk      计算签名使用的SecretAccessKey的值
     * @return 包含签名信息的HTTP Header. 包含参数headers的内容
     * @throws Exception
     */
    public static List<Header> getAuthHeaderForPut(URI uri, String body, Map<String, String> headers, String service, String region, String ak, String sk)
            throws Exception {
        Request<String> request = new DefaultRequest<String>(service);
        request.setHttpMethod(HttpMethodName.PUT);

        String scheme = uri.getScheme();
        String beforeAuthority = scheme == null ? "" : scheme + "://";
        String authority = uri.getAuthority();
        String path = uri.getPath();
        request.setEndpoint(URI.create(beforeAuthority + authority));
        request.setResourcePath(path);

        headers = headers == null ? new HashMap<String, String>() : headers;
        if (headers.containsKey("X-Amz-Date")) {
            headers.remove("X-Amz-Date");
        }
        if (headers.containsKey("X-KSC-SERVICE")) {
            headers.remove("X-KSC-SERVICE");
        }
        if (headers.containsKey("X-KSC-REGION")) {
            headers.remove("X-KSC-REGION");
        }
        if (headers.containsKey("Authorization")) {
            headers.remove("Authorization");
        }
        request.setHeaders(headers);

        if (body == null) {
            request.setContent(null);
        } else {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(body.getBytes("UTF-8"));
            request.setContent(inputStream);
        }

        AWSCredentials credentials = new BasicAWSCredentials(ak, sk);
        AWS4Signer aws4Signer = new AWS4Signer();
        aws4Signer.setServiceName(service);
        aws4Signer.setRegionName(region);
        aws4Signer.sign(request, credentials);

        List<Header> headers2 = new ArrayList<Header>();
        headers2.add(new Header("Authorization", request.getHeaders().get(SignerConstants.AUTHORIZATION)));
        headers2.add(new Header("X-Amz-Date", request.getHeaders().get(SignerConstants.X_AMZ_DATE)));
        headers2.add(new Header("X-KSC-SERVICE", service));
        headers2.add(new Header("X-KSC-REGION", region));
        for (Entry<String, String> entry : headers.entrySet()) {
            headers2.add(new Header(entry.getKey(), entry.getValue()));
        }
        return headers2;
    }

    /**
     * 过滤请求中空参数例如value=
     * @param newParameters
     * @param parameters
     */
    private static void filterEmptyParams(Map<String, List<String>> newParameters,Map<String, String> parameters){
        for (Entry<String, String> entry : parameters.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value != null) {
                newParameters.put(key, Arrays.asList(value));
            }
        }
    }

    /**
     * Utilities for accessing joda-time.
     */
    public enum JodaTime {
        ;
        private static final boolean expectedBehavior = checkExpectedBehavior();

        /**
         * Returns the current version of joda-time used during runtime; or null
         * if it cannot be determined.
         */
        public static String getVersion() {
            return LazyHolder.version;
        }

        /**
         * Returns true if the current version of joda-time used during runtime
         * behaves as expected by the Java SDK; false otherwise.
         */
        public static boolean hasExpectedBehavior() {
            return expectedBehavior;
        }

        /**
         * A lazy holder class for retrieving the version of joda-time used during
         * runtime from the jar file discovered on the classpath.
         */
        private static class LazyHolder {
            static final String version = getVersion();

            private static String getVersion() {
                try {
                    JarFile jf = Classes.jarFileOf(DateTimeZone.class);
                    if (jf == null)
                        return null;
                    Manifest mf = jf.getManifest();
                    Attributes attrs = mf.getMainAttributes();
                    String name = attrs.getValue("Bundle-Name");
                    String version = attrs.getValue("Bundle-Version");
                    if ("Joda-Time".equals(name) && version != null) {
                        return version;
                    }
                } catch (Exception e) {
                    System.out.println("1111");
                }
                return null;
            }
        }

        private static boolean checkExpectedBehavior() {
            try {
                return checkTT0031561767()
                    && checkFormatIso8601Date()
                    && checkFormatRfc822Date()
                    && checkAlternateIso8601DateFormat()
                    && checkInvalidDate()
                    && checkParseCompressedIso8601Date()
                    && checkParseIso8601Date()
                    && checkParseIso8601DateUsingAlternativeFormat()
                    && checkParseRfc822Date()
                    ;
            } catch (Exception ignore) {
            }
            return false;
        }

        private static boolean checkTT0031561767() throws ParseException {
            String input = "Fri, 16 May 2014 23:56:46 GMT";

            Date date = new Date(DateUtils.rfc822DateFormat.parseMillis(input));
            return input.equals(DateUtils.rfc822DateFormat.print(date.getTime()));
        }

        private static boolean checkFormatIso8601Date() throws ParseException {
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            sdf.setTimeZone(new SimpleTimeZone(0, "GMT"));
            String expected = sdf.format(date);
            String actual = DateUtils.iso8601DateFormat.print(date.getTime());
            if (expected.equals(actual)) {
                Date expectedDate = sdf.parse(expected);
                Date actualDate = DateUtils.doParseISO8601Date(actual);
                return expectedDate.equals(actualDate);
            }
            return false;
        }

        private static boolean checkFormatRfc822Date() throws ParseException {
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat(
                    "EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
            sdf.setTimeZone(new SimpleTimeZone(0, "GMT"));
            String expected = sdf.format(date);
            String actual = DateUtils.rfc822DateFormat.print(date.getTime());
            if (expected.equals(actual)) {
                Date expectedDate = sdf.parse(expected);
                Date actualDate2 = new Date(DateUtils.rfc822DateFormat.parseMillis(actual));
                return expectedDate.equals(actualDate2);
            }
            return false;
        }

        private static boolean checkParseCompressedIso8601Date() throws ParseException {
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'");
            sdf.setTimeZone(new SimpleTimeZone(0, "GMT"));
            String formatted = sdf.format(date);
            Date expected = sdf.parse(formatted);
            Date actual = new Date(DateUtils.compressedIso8601DateFormat.parseMillis(formatted));
            return expected.equals(actual);
        }

        private static boolean checkParseRfc822Date() throws ParseException {
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat(
                    "EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
            sdf.setTimeZone(new SimpleTimeZone(0, "GMT"));
            String formatted = sdf.format(date);
            Date expected = sdf.parse(formatted);
            Date actual2 = new Date(DateUtils.rfc822DateFormat.parseMillis(formatted));
            return expected.equals(actual2);
        }

        private static boolean checkParseIso8601Date() throws ParseException {
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            sdf.setTimeZone(new SimpleTimeZone(0, "GMT"));
            String formatted = sdf.format(date);
            String alternative = DateUtils.iso8601DateFormat.print(date.getTime());
            if (formatted.equals(alternative)) {
                Date expectedDate = sdf.parse(formatted);
                Date actualDate = DateUtils.doParseISO8601Date(formatted);
                return expectedDate.equals(actualDate);
            }
            return false;
        }

        private static boolean checkParseIso8601DateUsingAlternativeFormat()
                throws ParseException {
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
            sdf.setTimeZone(new SimpleTimeZone(0, "GMT"));
            String formatted = sdf.format(date);
            String alternative = DateUtils.alternateIso8601DateFormat.print(date
                    .getTime());
            if (formatted.equals(alternative)) {
                Date expectedDate = sdf.parse(formatted);
                Date actualDate = DateUtils.parseISO8601Date(formatted);
                return expectedDate.equals(actualDate);
            }
            return false;
        }

        private static boolean checkAlternateIso8601DateFormat() throws ParseException {
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
            sdf.setTimeZone(new SimpleTimeZone(0, "GMT"));
            String expected = sdf.format(date);
            String actual = DateUtils.alternateIso8601DateFormat.print(date
                    .getTime());
            if (expected.equals(actual)) {
                Date expectedDate = sdf.parse(expected);
                DateTime actualDateTime = DateUtils.alternateIso8601DateFormat
                        .parseDateTime(actual);
                return expectedDate.getTime() == actualDateTime.getMillis();
            }
            return false;
        }

        private static boolean checkInvalidDate() {
            final String input = "2014-03-06T14:28:58.000Z.000Z";
            try {
                DateUtils.doParseISO8601Date(input);
                return false;
            } catch (RuntimeException expected) {
            }
            return true;
        }
    }
}
