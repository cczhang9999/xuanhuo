package com.yabo.util;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.codehaus.groovy.control.ResolveVisitor.QUESTION_MARK;

/**
 * url tool
 */
public class UrlUtils {

    private final static Logger logger = LoggerFactory.getLogger(UrlUtils.class);

    public static final String QUESTION_MARK = "?";
    public static final String AND_MARK = "&";
    public static final String EQUAL_MARK = "=";
    /**
     * 向url链接追加参数（会覆盖已经有的参数）
     *
     * @param url        链接地址
     * @param params     LinkedHashMap<String, String> 参数
     * @param isOverride 是否覆盖参数，true表示将新参数覆盖链接原参数，false不覆盖
     * @return
     */
    public static String urlWithParam(String url, Map<String, Object> params, boolean isOverride) {
        if (StringUtils.isBlank(url)) {
            return "";
        } else if (params == null || params.size() < 1) {
            return url.trim();

        } else {

            url = url.trim();
            int index = url.indexOf(QUESTION_MARK);
            String baseUrl = "";

            if (index > -1) {
                baseUrl = url.substring(0, index);

            } else {
                baseUrl = url;
            }

            Map<String, Object> paramsMapInUrl = getParamsMap(url);

            if (paramsMapInUrl == null) {
                paramsMapInUrl = new HashMap<String, Object>(8);
            }

            if (!isOverride) {
                //移除Url链接已经存在的参数
                Map<String, Object> newParams = new HashMap<String, Object>(params.size());

                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    if (!StringUtils.isBlank(entry.getKey())) {
                        newParams.put(entry.getKey().trim(), entry.getValue());
                    }
                }

                for (Map.Entry<String, Object> entry : newParams.entrySet()) {
                    for (Map.Entry<String, Object> urlEntry : paramsMapInUrl.entrySet()) {
                        if (!StringUtils.isBlank(entry.getKey())) {
                            if (entry.getKey().trim().equals(urlEntry.getKey())) {
                                params.remove(entry.getKey().trim());
                            }
                        }
                    }
                }
            }


            for (Map.Entry<String, Object> entry : params.entrySet()) {
                paramsMapInUrl.put(entry.getKey().trim(), entry.getValue());
            }

            //重新拼接链接
            if (paramsMapInUrl != null && paramsMapInUrl.size() > 0) {
                StringBuffer paramBuffer = new StringBuffer(baseUrl);
                paramBuffer.append(QUESTION_MARK);
                Set<String> set = paramsMapInUrl.keySet();
                for (String paramName : set) {
                    paramBuffer.append(paramName).append(EQUAL_MARK)
                            .append(paramsMapInUrl.get(paramName) == null ? "" : paramsMapInUrl.get(paramName))
                            .append(AND_MARK);
                }
                paramBuffer.deleteCharAt(paramBuffer.length() - 1);
                return paramBuffer.toString();
            }
            return baseUrl;

        }
    }

    /**
     * 获取链接的参数
     *
     * @param url 链接
     * @return
     */
    public static Map<String, Object> getParamsMap(String url) {
        logger.info("url=" + url);
        if (StringUtils.isBlank(url)) {
            return null;
        }
        url = url.trim();
        int length = url.length();
        int index = url.indexOf(QUESTION_MARK);
        if (index > -1) {
            //url说明有问号
            if ((length - 1) == index) {
                //url最后一个符号为？，如：http://wwww.baidu.com?
                return null;

            } else {
                //情况为：http://wwww.baidu.com?aa=11或http://wwww.baidu.com?aa=或http://wwww.baidu.com?aa
                String baseUrl = url.substring(0, index);
                String paramsString = url.substring(index + 1);

                logger.info("baseUrl=" + baseUrl);
                logger.info("paramsString=" + paramsString);

                if (!StringUtils.isBlank(paramsString)) {
                    LinkedHashMap<String, Object> paramsMap = new LinkedHashMap<String, Object>();
                    String[] params = paramsString.split(AND_MARK);

                    for (String param : params) {
                        if (!StringUtils.isBlank(param)) {
                            String[] oneParam = param.split(EQUAL_MARK);
                            String paramName = oneParam[0];

                            if (!StringUtils.isBlank(paramName)) {
                                if (oneParam.length > 1) {
                                    paramsMap.put(paramName.trim(), oneParam[1]);
                                    //键可以去空格，值不能去空格

                                } else {
                                    paramsMap.put(paramName.trim(), "");
                                }
                            }

                        }
                    }
                    return paramsMap;
                }
            }
        }
        return null;
    }

}
