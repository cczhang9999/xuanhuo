package com.yabo.util;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.CommonConstants;
import com.yabo.system.entity.ProjectEntity;
import com.yabo.system.entity.UserEntity;
import io.jsonwebtoken.Claims;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.NameValuePair;
import org.apache.http.ParseException;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.*;

/**
 * 连接CMDB服务的工具类
 *
 * @author Administrator
 */
@Component
public class CMDBUtil {
    private static final Logger logger = LoggerFactory.getLogger(CMDBUtil.class);

    /**
     * 同步CMDB服务器
     *
     * @param params
     * @return
     * @throws IOException
     * @throws ClientProtocolException
     */
    public static String upServer(Map<String, Object> params) throws Exception {
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
        String content = HttpClientUtil.sendPost(ConfigurationPrestrain.configurations.get("cmdb.server.url"), params,
                headers
        );
        logger.info(content);
        return content;
    }

    /**
     * 计算服务器价格
     *
     * @param params
     * @return
     * @throws Exception
     */
    public static String getServerPrice(Map<String, Object> params) throws Exception {
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
        String content = HttpClientUtil.sendPost(ConfigurationPrestrain.configurations.get("cmdb.server.price.url"),
                params, headers
        );
        logger.info(content);
        return content;
    }

    /**
     * 更改服务器购买状态
     *
     * @param url
     * @param params
     * @return
     * @throws Exception
     */
    public static String changServerOrderStatus(String url, Map<String, Object> params) throws Exception {
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
        String content = HttpClientUtil.sendPut(url, params, headers);
        logger.info(content);
        return content;
    }

    /**
     * 查询CMDB服务器
     *
     * @param hostname
     * @param internal_ip
     * @param external_ip
     * @return
     * @throws IOException
     * @throws ClientProtocolException
     * @throws URISyntaxException
     * @throws ParseException
     */
    public static String searchServerByInfo(String hostname, String internal_ip, String external_ip) throws Exception {
        String searchs ="";
        if (StringUtils.isNoneBlank(hostname)) {
        	searchs =hostname;
        }
        if (StringUtils.isNoneBlank(internal_ip)) {
        	if (StringUtils.isNotEmpty(searchs)) {
        		searchs=searchs.concat(",").concat(internal_ip);
			}else {
				searchs = internal_ip;
			}
        }
        if (StringUtils.isNoneBlank(external_ip)) {
        	if (StringUtils.isNotEmpty(searchs)) {
        		searchs=searchs.concat(",").concat(external_ip);
			}else {
				searchs = external_ip;
			}
        }
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair param = new BasicNameValuePair("search", searchs);
        params.add(param);
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
        String content = HttpClientUtil.get(ConfigurationPrestrain.configurations.get("cmdb.server.url"), params,
                headers
        );
        logger.info(content);
        return content;
    }
    
    

//    /**
//     * 查询CMDB服务器
//     *
//     * @param hostname
//     * @param external_ip
//     * @return
//     * @throws Exception
//     */
//    public static String searchServerByInfo(String hostname, String external_ip) throws Exception {
//    	//external_ip 没用到
////        List<String> searchs = new ArrayList<String>();
////        if (StringUtils.isNoneBlank(hostname)) {
////            searchs.add(hostname);
////        }
//        List<NameValuePair> params = new LinkedList<NameValuePair>();
//        NameValuePair param = new BasicNameValuePair("search", JSON.toJSONString(searchs));
//        params.add(param);
//        Header[] headers = new BasicHeader[]{
//                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
//        String content = HttpClientUtil.get(ConfigurationPrestrain.configurations.get("cmdb.server.url"), params,
//                headers
//        );
//        logger.info(content);
//        return content;
//    }

//    /**
//     * 查询CMDB服务器
//     *
//     * @param hostname
//     * @return
//     * @throws Exception
//     */
//    public static String searchServerByInfo(String hostname) throws Exception {
//        List<NameValuePair> params = new LinkedList<NameValuePair>();
//        NameValuePair param = new BasicNameValuePair("search", hostname);
//        params.add(param);
//        Header[] headers = new BasicHeader[]{
//                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
//        String content = HttpClientUtil.get(ConfigurationPrestrain.configurations.get("cmdb.server.url"), params,
//                headers
//        );
//        logger.info(content);
//        return content;
//    }
    
    /**
     * 删除CMDB服务器
     *
     * @param id_list
     * @return
     * @throws Exception
     */
    public static String deleteServerById(List<String> id_list) throws Exception {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("id_list", id_list);
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token")),
                new BasicHeader("Content-Type", "application/json;charset=UTF-8")};
        String content = HttpClientUtil.delete(ConfigurationPrestrain.configurations.get("cmdb.server.url"), params,
                headers
        );
        logger.info(content);
        return content;
    }

    /**
     * 根据用户ID获取用户
     *
     * @param userId
     * @return
     * @throws Exception
     */
    public static Optional<UserEntity> getUserById(String userId) {
        if (StringUtils.isBlank(userId)) {
            return Optional.empty();
        }
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
      //  Claims claims = JwtUtil.verifyJwt(userToken);
     //   Map<?, ?> userData = (Map<?, ?>) claims.get("data");
       // logger.debug("系统长期token解析数据" + userData);
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair param = new BasicNameValuePair("id", userId);
        params.add(param);
        String content = "";
        try {
//            logger.info("请求用户id：" + userId);
            content = HttpClientUtil.get(ConfigurationPrestrain.configurations.get("cmdb.sso.url"), params, headers);
//            logger.info("返回值： " + content);
            boolean isJson = JSONUtil.isJson(content);
            if(isJson) {
                Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(content);
                List<UserEntity> users = new ArrayList<UserEntity>();
                if (String.valueOf(jsonMap.get("code")).equals("0")) {
                    users = JSON.parseArray(jsonMap.get("data").toString(), UserEntity.class);
                }
                return Optional.ofNullable(users.size() > 0 ? users.get(0) : null);
            }
            else
            {
                return Optional.empty();
            }
        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException("获取用户返回结果异常，无法提取用户信息！【" + content + "】");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("网络异常！");
        }
    }

    /**
     * 根据用户名获取用户信息
     *
     * @param username
     * @return
     * @throws Exception
     */
    public static Optional<UserEntity> getUserByUsername(String username) {
        if (StringUtils.isBlank(username)) {
            return Optional.empty();
        }
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};

        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair param = new BasicNameValuePair("name", username);
        params.add(param);
        String content = "";
        try {
            content = HttpClientUtil.get(ConfigurationPrestrain.configurations.get("cmdb.sso.url"), params, headers);
            Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(content);

            List<UserEntity> users = new ArrayList<UserEntity>();
            if (String.valueOf(jsonMap.get("code")).equals("0")) {
                users = JSON.parseArray(jsonMap.get("data").toString(), UserEntity.class);
            }
            return Optional.ofNullable(users.size() > 0 ? users.get(0) : null);
        } catch (ParseException e) {
            throw new RuntimeException("获取用户返回结果异常，无法提取用户信息！【" + content + "】");
        } catch (Exception e) {
            throw new RuntimeException("网络异常！");
        }

    }

    /**
     * 获取用户列表
     *
     * @return
     * @throws Exception
     */
    public static List<UserEntity> getAllUser() {
        StringRedisTemplate redisTemplate = ApplicationContextUtil.getObject(StringRedisTemplate.class);
        if (redisTemplate.opsForValue().get("users") != null) {
            String users = redisTemplate.opsForValue().get("users");
            List<UserEntity> list = JSON.parseArray(users, UserEntity.class);
            return list;
        }
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
        List<UserEntity> users = null;
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        //一次查询所有的
        NameValuePair paramAll = new BasicNameValuePair("all", "1");
        NameValuePair paramPage = new BasicNameValuePair("page", "1");
        NameValuePair paramLimit = new BasicNameValuePair("limit", "9999");
        //只查启用的
//        NameValuePair paramStatus = new BasicNameValuePair("status", "1");
        params.add(paramAll);
        params.add(paramPage);
        params.add(paramLimit);
//        params.add(paramStatus);
        String content = "";
        try {
            content = HttpClientUtil.get(ConfigurationPrestrain.configurations.get("cmdb.sso.url.new"), params, headers);
            Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(content);
            if (String.valueOf(jsonMap.get("code")).equals("0")) {
                users = JSON.parseArray(jsonMap.get("data").toString(), UserEntity.class);
            }
        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException("获取用户返回结果异常，无法提取用户信息！【" + content + "】");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("网络异常！");
        }

        // 存入缓存第一次
        redisTemplate.opsForValue().set("users", JSONObject.toJSONString(users), Duration.ofMinutes(30));
        return users;
    }

    public static Optional<UserEntity> findByNo(String no) {
        if (StringUtils.isBlank(no)) {
            return Optional.empty();
        }
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};

        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair param = new BasicNameValuePair("no", no);
        params.add(param);
        String content = "";
        try {
            content = HttpClientUtil.get(ConfigurationPrestrain.configurations.get("cmdb.sso.url"), params, headers);
            Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(content);

            List<UserEntity> users = new ArrayList<UserEntity>();
            if (String.valueOf(jsonMap.get("code")).equals("0")) {
                users = JSON.parseArray(jsonMap.get("data").toString(), UserEntity.class);
            }
            return Optional.ofNullable(users.size() > 0 ? users.get(0) : null);
        } catch (ParseException e) {
            throw new RuntimeException("获取用户返回结果异常，无法提取用户信息！【" + content + "】");
        } catch (Exception e) {
            throw new RuntimeException("网络异常！");
        }
    }

    /**
     * @param staffUid
     * @return
     */
    public static Optional<UserEntity> findByStaffUid(String staffUid) {
        if (StringUtils.isBlank(staffUid)) {
            return Optional.empty();
        }
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair param = new BasicNameValuePair("staff_uid", staffUid);
        NameValuePair param1 = new BasicNameValuePair("all", "0");
        params.add(param);
        params.add(param1);
        String content = "";
        try {
            content = HttpClientUtil.get(ConfigurationPrestrain.configurations.get("cmdb.sso.url"), params, headers);
            Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(content);

            List<UserEntity> users = new ArrayList<UserEntity>();
            if (String.valueOf(jsonMap.get("code")).equals("0")) {
                users = JSON.parseArray(jsonMap.get("data").toString(), UserEntity.class);
            }
            return Optional.ofNullable(users.size() > 0 ? users.get(0) : null);
        } catch (ParseException e) {
            throw new RuntimeException("获取用户返回结果异常，无法提取用户信息！【" + content + "】");
        } catch (Exception e) {
            throw new RuntimeException("网络异常！");
        }
    }

    public static List<UserEntity> searchUser(String search) {
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};

        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair param = new BasicNameValuePair("limit", "1000");
        params.add(param);
        NameValuePair paramSearch = new BasicNameValuePair("search", search);
        params.add(paramSearch);
        String content = "";
        try {
            content = HttpClientUtil.get(ConfigurationPrestrain.configurations.get("cmdb.sso.url"), params, headers);
            Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(content);

            List<UserEntity> users = new ArrayList<UserEntity>();
            if (String.valueOf(jsonMap.get("code")).equals("0")) {
                users = JSON.parseArray(jsonMap.get("data").toString(), UserEntity.class);
            }
            return users;
        } catch (ParseException e) {
            throw new RuntimeException("获取用户返回结果异常，无法提取用户信息！【" + content + "】");
        } catch (Exception e) {
            throw new RuntimeException("网络异常！");
        }
    }

    /**
     * 更新用户资料
     *
     * @param user
     * @return
     * @throws Exception
     */
    public static String update(UserEntity user) {
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};

        Map<String, Object> params = new HashMap<String, Object>();
        params.put("name", user.getName());
        params.put("email", user.getEmail());
        params.put("work_tel", user.getTel());
        params.put("no", user.getNo());
        params.put("department", user.getDepartment());

        String content = "";
        try {
            content = HttpClientUtil.sendPut(
                    ConfigurationPrestrain.configurations.get("cmdb.sso.url") + "/" + user.getId(), params, headers);
            return content;
        } catch (Exception e) {
            throw new RuntimeException("网络异常！");
        }
    }

    /**
     * 创建堡垒机账号
     *
     * @param params
     * @return
     * @throws IOException
     * @throws ClientProtocolException
     */
    public static String bastionAccountCreate(Map<String, Object> params) {
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
        String content;
        try {
            content = HttpClientUtil.sendPost(ConfigurationPrestrain.configurations.get("cmdb.bastion.user.url"),
                    params, headers
            );
            logger.info(content);
            return content;
        } catch (Exception e) {
            throw new RuntimeException("网络异常！");
        }

    }

    /**
     * 查询CMDB域名
     *
     * @param domainName
     * @return
     * @throws Exception
     */
    public static String searchDomainByName(String domainName) throws ParseException, URISyntaxException, IOException {
//		https://dev.itcom888.com/api/domain2/v2/domains/?limit=10&name__icontains=d1w5v.com&page=1
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair paramDomainName = new BasicNameValuePair("name__icontains", domainName);
        params.add(paramDomainName);
        NameValuePair paramLimit = new BasicNameValuePair("limit", "10");
        NameValuePair paramPage = new BasicNameValuePair("page", "1");
        params.add(paramLimit);
        params.add(paramPage);
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
        String content = HttpClientUtil.get(
                ConfigurationPrestrain.configurations.get("domain.pool.domain2") + "/v2/domains/", params,
                headers
        );
        return content;
    }

    /**
     * @param domainId
     * @param tagId
     * @return
     * @throws IOException
     */
    public static String updateDomain(String domainId, String tagId) throws IOException {
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};

        Map<String, Object> params = new HashMap<String, Object>();
        String[] domainIds = {domainId};
        params.put("domain_id_list", domainIds);
        params.put("id", tagId);

        String content = HttpClientUtil.sendPut(
                ConfigurationPrestrain.configurations.get("domain.pool.domain2") + "/v2/tags/", params, headers);
        return content;
    }

    /**
     * 获取发布系统中走审批流程的项目
     *
     * @return
     * @throws Exception
     */
    public static List<ProjectEntity> getPublishProject() {
        String content = "";
        List<ProjectEntity> projects = null;
        try {
           // content = getApiValue("publish-new", "/v2/project/?process=1&order_by=sort&all=1");
            content = getApiValue("publish-new-java", "/publish/project/all");
            Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(content);
            if (String.valueOf(jsonMap.get("code")).equals("0")) {
                projects = JSON.parseArray(jsonMap.get("data").toString(), ProjectEntity.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("网络异常！");
        }

        return projects;
    }

    public static String test(String code, String url, String... token) {
        String userToken = "test";
        System.out.println(token.length);
        if (token.length > 0) {
            userToken = token[0];
        }
        return userToken;
    }

    /**
     * 参数获取信息
     *
     * @param code 系统 比如 domain2
     * @param url  参数链接
     * @return
     * @throws Exception
     */
    public static String getApiValue(String code, String url, String... token) {
        logger.info("========getApiValue code:[{}]==url:[{}]=======",code,url);
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
//        if(token.length > 0){
//            userToken = token[0];
//        }
       // logger.info("调用接口参数{}:{},{},{}",code,ConfigurationPrestrain.configurations.get(code), url,userToken);
        logger.info("调用接口参数{}:{}",code,url);
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        String[] urlArray = url.split("\\?");
        if (urlArray.length > 1) {
            String[] paramArray = urlArray[1].split("&");
            for (String str : paramArray) {
                String[] strArray = str.split("=");
                String valueStr = strArray.length > 1 ? strArray[1].trim() : "";
                NameValuePair param = new BasicNameValuePair(strArray[0].trim(), valueStr);
                params.add(param);
            }
        }
        String content = "";
        try {
            content = HttpClientUtil.get(ConfigurationPrestrain.configurations.get(code) + urlArray[0].trim(), params, headers);
            logJenkinsGitRevisionFromLogResponse(code, url, content);
            return content;
        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException("获取返回结果异常，无法提取信息！【" + content + "】");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("网络异常！"+code+":"+url);
        }
    }

    public static String postApiValue(String code, String url, Object bodyValue, String... token) {
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");

        logger.info("调用接口参数{}:{}",code,url);
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
        try {
            String relativeUrl = url;
            url = ConfigurationPrestrain.configurations.get(code) + url;
            String response = HttpClientUtil.sendPost(url, bodyValue, headers);
            logPublishJenkinsHash(code, relativeUrl, response);
            return response;

        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException("获取返回结果异常，无法提取信息！");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("网络异常！");
        }
    }

    private static void logPublishJenkinsHash(String code, String url, String response) {
        if (!"publish-new-java".equals(code) || url == null || !url.contains("/publish/jenkinsJob/")) {
            return;
        }
        try {
            cn.hutool.json.JSONObject json = JSONUtil.parseObj(response);
            logger.info("[发布系统Jenkins] api={} code={} publishId={}", url, json.get("code"), json.get("data"));
        } catch (Exception e) {
            logger.info("[发布系统Jenkins] api={} response={}", url, response);
        }
    }

    private static void logJenkinsGitRevisionFromLogResponse(String code, String url, String response) {
        if (!"publish-new-java".equals(code) || url == null || !url.contains("/publish/history/log/")) {
            return;
        }
        String publishId = url.replaceAll(".*/publish/history/log/([^/?]+).*", "$1");
        try {
            cn.hutool.json.JSONObject json = JSONUtil.parseObj(response);
            if (json.getInt("code", -1) != 0) {
                return;
            }
            cn.hutool.json.JSONObject data = JSONUtil.parseObj(json.getStr("data"));
            String gitRevision = PublishTraceHelper.extractGitRevision(data.getStr("consoleLog"));
            if (StringUtils.isNotBlank(gitRevision)) {
                PublishTraceHelper.logJenkinsGitRevision(publishId, gitRevision);
            }
        } catch (Exception e) {
            logger.debug("{} parse log failed publishId={} msg={}", PublishTraceHelper.logPrefix(), publishId,
                    e.getMessage());
        }
    }

    public static String postApiValueWithoutToken(String code, String url, Object bodyValue, String... token) {
    	//logger.info("调用接口参数{}:{},{},{}",code,ConfigurationPrestrain.configurations.get(code), url);
        logger.info("调用接口参数{}:{}",code, url);
        Header[] headers = new BasicHeader[]{};
        try {
            url = ConfigurationPrestrain.configurations.get(code) + url;
            logger.info("------------url:{}",url);
            String response = HttpClientUtil.sendPost(url, bodyValue, headers);
            logger.info("调用接口参数{},{},响应{}",
                    code, url, response
            );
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
     * @param code
     * @param url
     * @param bodyValue
     * @return
     */
    public static String deleteApiValue(String code, String url, Map<String, Object> bodyValue, String... token) {
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
//        if(token.length > 0){
//            userToken = token[0];
//        }
      //  logger.info("调用接口参数{}:{},{},{}",code,ConfigurationPrestrain.configurations.get(code), url,userToken);
        logger.info("调用接口参数{}:{}",code, url);
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
        try {
            url = ConfigurationPrestrain.configurations.get(code) + url;
            String response = HttpClientUtil.delete(url, bodyValue, headers);
            logger.info("调用接口参数{},{},响应{}",
                    code, url, response
            );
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
     * @param code
     * @param url
     * @param params
     * @return
     */
    public static String putApiValue(String code, String url, Map<String, Object> params, String... token) {
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
//        if(token.length > 0){
//            userToken = token[0];
//        }
      //  logger.info("调用接口参数{}:{},{},{}",code,ConfigurationPrestrain.configurations.get(code), url,userToken);
        logger.info("调用接口参数{}:{}",code, url);
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
        try {
            url = ConfigurationPrestrain.configurations.get(code) + url;
            String response = HttpClientUtil.sendPut(url, params, headers);
            logger.info("调用接口参数{},{},响应{}",
                    code, url, response
            );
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
     * @param code
     * @param url
     * @param params
     * @return
     */
    public static String patchApiValue(String code, String url, Map<String, Object> params, String... token) {
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
//        if(token.length > 0){
//            userToken = token[0];
//        }
      //  logger.info("调用接口参数{}:{},{},{}",code,ConfigurationPrestrain.configurations.get(code), url,userToken);
        logger.info("调用接口参数{}:{}",code, url);
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
        try {
            url = ConfigurationPrestrain.configurations.get(code) + url;
            String response = HttpClientUtil.sendPatch(url, params, headers);
            logger.info("调用接口参数{},{},响应{}",
                    code, url, response
            );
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
     * @param code
     * @param url
     * @return
     */
    public static void getDownloadApiValue(String code, String url, String filePath) {
        logger.info("getDownloadApiValue 调用接口参数 {},{}", code, url);
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
        try {
            url = ConfigurationPrestrain.configurations.get(code) + url;
            HttpClientUtil.sendGetDownload(url, filePath, headers);
            logger.info("调用接口参数{},{},响应{}", code, url, filePath);
        } catch (ParseException e) {
            throw new RuntimeException("获取返回结果异常，无法提取信息！");
        } catch (Exception e) {
            throw new RuntimeException("网络异常！");
        }
    }

    public static Map<String,String> syncDataToSubSys(String code, String realUrl, String method, Map param) {
    //    String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        Map<String,String> resultMap = new HashMap<>();
        resultMap.put("status", CommonConstants.SUB_SYS_STATUS_ERROR);
        resultMap.put("message", "接口调用失败");
        try {
            String result = CMDBUtil.executeApiRequest(code, realUrl, method, param);
            logger.info("====syncData{},{},响应{}====",code,realUrl,result);
            if(StringUtils.isBlank(result)){
                return resultMap;
            }
            try{
                Map returnMap = JSONUtil.toBean(result, HashMap.class);
                resultMap.put("message", (String)returnMap.get("msg"));
                Integer returnCode = (Integer)returnMap.get("code");
                if(returnCode == 0){
                    resultMap.put("status", CommonConstants.SUB_SYS_STATUS_SUCCESS);
                }
            }catch (Exception e){
                resultMap.put("message", result);
            }
            return resultMap;
        }catch (Exception e){
            logger.error("=====syncData error======",e);
        }
        return resultMap;
    }

    public static String executeApiRequest(String projectCode, String url, String method, Map<String, Object> requestParam) {
        String domainResult = "";
        switch (method) {
            case "GET":
                String urlParam = UrlUtils.urlWithParam(url, requestParam, true);
                domainResult = CMDBUtil.getApiValue(projectCode, urlParam);
                break;
            case "POST":
                domainResult = CMDBUtil.postApiValue(projectCode, url, requestParam);
                break;
            case "PUT":
                domainResult = CMDBUtil.putApiValue(projectCode, url, requestParam);
                break;
            case "DELETE":
                domainResult = CMDBUtil.deleteApiValue(projectCode, url, requestParam);
                break;
            case "PATCH":
                domainResult = CMDBUtil.patchApiValue(projectCode, url, requestParam);
                break;
            case "TRACE":
            case "OPTIONS":
            case "HEAD":
            default:
                return domainResult;
        }
        return domainResult;
    }

    /**
     * @param href
     * @param url
     * @return
     */
    public static String getApiOnlineValue(String href, String url) {
        String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", token)};
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        String[] urlArray = url.split("\\?");
        if (urlArray.length > 1) {
            String[] paramArray = urlArray[1].split("&");
            for (String str : paramArray) {
                String[] strArray = str.split("=");
                NameValuePair param = new BasicNameValuePair(strArray[0].trim(), strArray[1].trim());
                params.add(param);
            }
        }
        String content = "";
        try {
            content = HttpClientUtil.get(href + urlArray[0].trim(), params, headers);
            return content;
        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException("获取返回结果异常，无法提取信息！【" + content + "】");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("网络异常！");
        }
    }
    
    /**
     * 自动创建机器
     *
     * @param params
     * @return
     * @throws IOException
     * @throws ClientProtocolException
     */
    public static String buyFromCloud(Map<String, Object> params) throws Exception {
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Auth-Token", ConfigurationPrestrain.configurations.get("cmdb.fetch.token"))};
        String url = ConfigurationPrestrain.configurations.get("cloud")+"/v1/instances/instance/bulk_create";
        logger.info("请求的URL:"+url);
        
        String content = HttpClientUtil.sendPost(url, params,
                headers
        );
        logger.info(content);
        return content;
    }
}
