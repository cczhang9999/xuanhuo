package com.yabo.process.listener.domain.buy;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.exception.BusinessException;
import com.yabo.util.HttpClientUtils;
import com.yabo.util.ProcessUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 购买域名工具类
 */
public class DomainBuyUtil {

    public static Logger logger = LoggerFactory.getLogger(DomainBuyUtil.class);

    /**
     * 域名购买方法
     *
     * @return
     */
    public static String domainBuy(
            String starterName
            , List<String> listDomain
            , Integer vendorsAccountId
            , List<String> listNS
            , Integer domainLableId
            , Integer hosterAccountId
            , Integer parsingModelId
    ) {
        try {
            String domainBuyUrl = getDomainBuyUrl();
            String authToken = getToken();

            Map<String, Object> params = new HashMap<String, Object>();

            params.put("from_system", 1);
            params.put("from_user", starterName);
            params.put("names", listDomain);
            params.put("account_id", vendorsAccountId);
            params.put("name_servers", listNS);
            params.put("tag_id", domainLableId);
            params.put("hoster_id", hosterAccountId);
            params.put("template_id", parsingModelId);
            System.out.println("**************************************");
            System.out.println(JSON.toJSONString(params));
            System.out.println("**************************************");
            Map<String, String> headers = new HashMap<String, String>();
            headers.put("Auth-Token", authToken);
            String result = HttpClientUtils.sendPost(domainBuyUrl, params, headers);

            logger.info("*******************DomainBuyUtil.domainBuy:购买结果" + result);

            if (StringUtils.isBlank(result) || !checkJson(result)) {
                throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_FAIL);
            }
            JSONObject resultJson = JSON.parseObject(result);
            int code = resultJson.getIntValue("code");
            if (code != 0) {
                throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_FAIL, resultJson.getString("msg"));
            }
            return resultJson.getJSONObject("data").getString("task_id");
        } catch (BusinessException e) {
            e.printStackTrace();
            throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_FAIL);
        }
    }


    /**
     * 查询域名购买结果
     *
     * @param buyOrderNo 购买订单号
     * @return
     */
    public static String getDomainBuyResult(String buyOrderNo) {
        try {
            String domainBuyUrl = getDomainBuyResultUrl(buyOrderNo);
            String authToken = getToken();
            Map<String, Object> params = new HashMap<String, Object>();
            params.put("detail", 2);
            Map<String, String> headers = new HashMap<String, String>();
            headers.put("Auth-Token", authToken);
            String result = HttpClientUtils.sendGet(domainBuyUrl, params, headers);
            if (StringUtils.isBlank(result) || !checkJson(result)) {
                throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_RESULT_FAIL);
            }
            return result;
        } catch (BusinessException e) {
            e.printStackTrace();
            throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_RESULT_FAIL);
        }
    }

    /**
     * 返回结果统计分析结果
     *
     * @param buyOrderNo 查询订单号
     * @param result     接口结果数据
     * @return 1执行完毕, 0执行中
     */
    public static int formatDomainBuyResult(String buyOrderNo, String result) {
        JSONObject jsonObject = JSON.parseObject(result);
        String code = jsonObject.getString("code");
        if (StringUtils.isBlank(code) || !"0".equals(code)) {
            String msg = jsonObject.getString("msg");
            throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_RESULT_FAIL, msg);
        }
        String dataStr = jsonObject.getString("data");
        if (StringUtils.isBlank(dataStr)) {
            throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_RESULT_NULL);
        }
        Map<String, Object> data = JSON.parseObject(dataStr, Map.class);
        Iterator it = data.keySet().iterator();
        while (it.hasNext()) {
            String key = (String) it.next();
            String value = String.valueOf(data.get(key));
            if ("status".equals(key)) {
                if (StringUtils.isBlank(value)) {
                    throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_RESULT_STATUS_FAIL);
                }
                String[] values = value.split(":");
                if ("2".equals(values[0])) {
                    return 1;
                }
            }
        }
        logger.info("自动购买域名订单号:{},域名自动购买进行中!", buyOrderNo);
        return 0;
    }

    /**
     * 域名购买成功结果
     *
     * @param result 接口结果数据
     */
    public static Map<String, Object> getDomainBuySuccessResultMap(String result) {
        int domainBuySuccessNum = 0;
        int domainBuyErrorNum = 0;
        StringBuffer domainBuyErrorContent = new StringBuffer();

        int domainNSSuccessNum = 0;
        int domainNSErrorNum = 0;
        StringBuffer domainNSErrorContent = new StringBuffer();

        int domainHosterSuccessNum = 0;
        int domainHosterErrorNum = 0;
        StringBuffer domainHosterErrorContent = new StringBuffer();

        int domainParsingSuccessNum = 0;
        int domainParsingErrorNum = 0;
        StringBuffer domainParsingErrorContent = new StringBuffer();

        int agentTSSuccessNum = 0;
        int agentTSErrorNum = 0;
        StringBuffer agentTSErrorContent = new StringBuffer();

        //非域名key
        List<String> notIsDomainKey = Arrays.stream(new String[]{"status", "start_at", "domains_count", "domains_input", "username"}).collect(Collectors.toList());
        Map<String, Object> data = JSON.parseObject(JSON.parseObject(result).getString("data"), Map.class);
        Iterator it = data.keySet().iterator();
        while (it.hasNext()) {
            String key = (String) it.next();
            String value = String.valueOf(data.get(key));
            if (!notIsDomainKey.contains(key)) {
                String[] values = value.split(":");

                if ("12".equals(values[0]) || "22".equals(values[0]) || "23".equals(values[0])) {
                    domainBuySuccessNum++;
                    domainNSSuccessNum++;

                    domainHosterErrorNum++;
                    domainParsingErrorNum++;
                    agentTSErrorNum++;
                    domainHosterErrorContent.append(",").append(key);
                    domainParsingErrorContent.append(",").append(key);
                    agentTSErrorContent.append(",").append(key);
                } else if ("32".equals(values[0]) || "43".equals(values[0])) {
                    domainBuySuccessNum++;
                    domainNSSuccessNum++;
                    domainHosterSuccessNum++;

                    domainParsingErrorNum++;
                    agentTSErrorNum++;
                    domainParsingErrorContent.append(",").append(key);
                    agentTSErrorContent.append(",").append(key);
                } else if ("42".equals(values[0]) || "53".equals(values[0])) {
                    domainBuySuccessNum++;
                    domainNSSuccessNum++;
                    domainHosterSuccessNum++;
                    domainParsingSuccessNum++;

                    agentTSErrorNum++;
                    agentTSErrorContent.append(",").append(key);
                } else if ("52".equals(values[0])) {
                    domainBuySuccessNum++;
                    domainNSSuccessNum++;
                    domainHosterSuccessNum++;
                    domainParsingSuccessNum++;
                    agentTSSuccessNum++;
                } else {
                    domainBuyErrorNum++;
                    domainNSErrorNum++;
                    domainHosterErrorNum++;
                    domainParsingErrorNum++;
                    agentTSErrorNum++;
                    domainBuyErrorContent.append(",").append(key);
                    domainNSErrorContent.append(",").append(key);
                    domainHosterErrorContent.append(",").append(key);
                    domainParsingErrorContent.append(",").append(key);
                    agentTSErrorContent.append(",").append(key);
                }
            }
        }

        Map<String, Object> map = new HashMap<String, Object>();
        map.put("domainBuySuccessNum", domainBuySuccessNum);
        map.put("domainBuyErrorNum", domainBuyErrorNum);
        map.put("domainBuyErrorContent", formatErrorContent(domainBuyErrorContent.toString()));
        map.put("domainHosterSuccessNum", domainHosterSuccessNum);
        map.put("domainHosterErrorNum", domainHosterErrorNum);
        map.put("domainHosterErrorContent", formatErrorContent(domainHosterErrorContent.toString()));
        map.put("domainNSSuccessNum", domainNSSuccessNum);
        map.put("domainNSErrorNum", domainNSErrorNum);
        map.put("domainNSErrorContent", formatErrorContent(domainNSErrorContent.toString()));
        map.put("domainParsingSuccessNum", domainParsingSuccessNum);
        map.put("domainParsingErrorNum", domainParsingErrorNum);
        map.put("domainParsingErrorContent", formatErrorContent(domainParsingErrorContent.toString()));
        map.put("agentTSSuccessNum", agentTSSuccessNum);
        map.put("agentTSErrorNum", agentTSErrorNum);
        map.put("agentTSErrorContent", formatErrorContent(agentTSErrorContent.toString()));
        map.put("remarks", result);
        return map;
    }

    /**
     * 域名购买成功结果
     *
     * @param processInstanceId 流程实例Id
     */
    public static Map<String, Object> getDomainBuyFailResultMap(String processInstanceId) {
        Map<String, Object> map = new HashMap<String, Object>();

        int domainBuySuccessNum = 0;
        int domainBuyErrorNum = 0;
        StringBuffer domainBuyErrorContent = new StringBuffer();

        int domainNSSuccessNum = 0;
        int domainNSErrorNum = 0;
        StringBuffer domainNSErrorContent = new StringBuffer();

        int domainHosterSuccessNum = 0;
        int domainHosterErrorNum = 0;
        StringBuffer domainHosterErrorContent = new StringBuffer();


        int domainParsingSuccessNum = 0;
        int domainParsingErrorNum = 0;
        StringBuffer domainParsingErrorContent = new StringBuffer();

        int agentTSSuccessNum = 0;
        int agentTSErrorNum = 0;
        StringBuffer agentTSErrorContent = new StringBuffer();

        Map<String, Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
        Object domainContent = mapParam.get("domainContent");
        if (ObjectUtils.isEmpty(domainContent)) {
            return map;
        }
        String[] buyDomains = domainContent.toString().split(",");
        for (String buyDomain : buyDomains) {
            if (StringUtils.isBlank(buyDomain)) {
                continue;
            }
            domainBuyErrorNum++;
            domainNSErrorNum++;
            domainHosterErrorNum++;
            domainParsingErrorNum++;
            agentTSErrorNum++;
            domainBuyErrorContent.append(",").append(buyDomain);
            domainNSErrorContent.append(",").append(buyDomain);
            domainHosterErrorContent.append(",").append(buyDomain);
            domainParsingErrorContent.append(",").append(buyDomain);
            agentTSErrorContent.append(",").append(buyDomain);
        }
        map.put("domainBuySuccessNum", domainBuySuccessNum);
        map.put("domainBuyErrorNum", domainBuyErrorNum);
        map.put("domainBuyErrorContent", formatErrorContent(domainBuyErrorContent.toString()));
        map.put("domainHosterSuccessNum", domainHosterSuccessNum);
        map.put("domainHosterErrorNum", domainHosterErrorNum);
        map.put("domainHosterErrorContent", formatErrorContent(domainHosterErrorContent.toString()));
        map.put("domainNSSuccessNum", domainNSSuccessNum);
        map.put("domainNSErrorNum", domainNSErrorNum);
        map.put("domainNSErrorContent", formatErrorContent(domainNSErrorContent.toString()));
        map.put("domainParsingSuccessNum", domainParsingSuccessNum);
        map.put("domainParsingErrorNum", domainParsingErrorNum);
        map.put("domainParsingErrorContent", formatErrorContent(domainParsingErrorContent.toString()));
        map.put("agentTSSuccessNum", agentTSSuccessNum);
        map.put("agentTSErrorNum", agentTSErrorNum);
        map.put("agentTSErrorContent", formatErrorContent(agentTSErrorContent.toString()));
        return map;
    }

    /**
     * 整理错误内容
     *
     * @return
     */
    public static String formatErrorContent(String content) {
        if (StringUtils.isBlank(content)) {
            return "";
        }
        if (content.startsWith(",")) {
            return content.substring(1);
        }
        return content;
    }

    /**
     * 查询域名是否可用
     *
     * @param
     * @return
     */
    public static String getDomainAvailableResult(List<String> domainList) {
        try {
            String domainUrl = getAvailableUrl();
            String authToken = getToken();
            Map<String, Object> params = new HashMap<String, Object>();
            params.put("account_id", 207);
            params.put("domains", domainList);
            Map<String, String> headers = new HashMap<String, String>();
            headers.put("Auth-Token", authToken);

            String result = HttpClientUtils.sendPost(domainUrl, params, headers);

            logger.info("********************域名是否可用：" + result);

            if (StringUtils.isBlank(result) || !checkJson(result)) {
                throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_RESULT_FAIL);
            }
            return result;
        } catch (BusinessException e) {
            e.printStackTrace();
            throw new BusinessException(ResponseCodeEnum.DOMAIN_AUTO_BUY_RESULT_FAIL);
        }
    }

    /**
     * 获取购买域名接口
     */
    public static String getDomainBuyUrl() {
        return ConfigurationPrestrain.configurations.get("domain.buy.url");
    }

    /**
     * 获取购买域名结果查询接口
     */
    public static String getDomainBuyResultUrl(String buyOrderNo) {
        return ConfigurationPrestrain.configurations.get("domain.buy.result.url").concat("/").concat(buyOrderNo);
    }

    /**
     * 获取接口调用凭证token
     */
    public static String getToken() {
        return ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
    }

    public static String getAvailableUrl() {
        return "http://xops-dns-new-release.xops.svc.cluster.local/v2/domains/available";
    }

    /**
     * 检查返回的数据是否json
     */
    public static boolean checkJson(String text) {
        try {
            JSON.parseObject(text);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
