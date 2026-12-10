package com.yabo.domainsPool.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.yabo.domainsPool.entity.CertificateEntity;
import com.yabo.domainsPool.forest.MangoClient;
import com.yabo.domainsPool.forest.TencentClient;
import com.yabo.domainsPool.service.CertificatePoolService;
import com.yabo.domainsPool.service.PoolAlertService;
import com.yabo.system.service.ConfigurationService;
import com.yabo.util.CMDBUtil;
import com.yabo.util.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.NameValuePair;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.net.URI;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PoolAlertServiceImpl implements PoolAlertService {

    @Autowired
    private CertificatePoolService certificatePoolService;

    @Resource
    private MangoClient mangoClient;

    @Resource
    private TencentClient tencentClient;

    @Autowired
    private ConfigurationService configurationService;


    @Value("${pool-robot.robot-id}")
    private int robotId;

    @Value("${pool-robot.robot-token}")
    private String robotToken;

    @Value("${pool-robot.mango-id}")
    private int mangoId;

    @Override
    public void executeTask() {
//        List<CertificateEntity> certificateEntityList = certificatePoolService.findAllByStatus(0);
//        List<String> domainList = certificateEntityList.stream().map(x -> x.getHostDomain()).collect(Collectors.toList());
//        String domain = String.join(",", domainList);
//        String domain2Url = configurationService.getValueByCode("domain.pool.domain2");
//        String token = configurationService.getValueByCode("cmdb.fetch.token");
////        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", token)};
////        log.info("域名池监控-domain2Url: " + domain2Url);
////        List<NameValuePair> params = new LinkedList<NameValuePair>();
////        NameValuePair param1 = new BasicNameValuePair("search", domain);
////        params.add(param1);
////        String result = remoteCall(domain2Url + "/v2/domains/", params, headers);
////        JSONObject jsonObject = JSONObject.parseObject(result);
////        List<Map> data =(List<Map>) jsonObject.get("data");
//
//
//        Map<String, Object> result = tencentClient.getDomains(domain, token, domain2Url);
//        log.info("域名池监控-域名系统数据返回值：" + result);
//        List<Map> data = (List<Map>) result.get("data");
//
//        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Date today = new Date();
//
//        //  构建芒果发送信息
//        StringBuilder sb = new StringBuilder();
//        sb.append("        _____域名池域名过期监控_____        ").append("\n");
//
//        int i = 0;
//
//        //  即将过期集合
//        for (Map map : data) {
//            String sExpireAt = map.get("s_expire_at").toString();
//
//            try {
//                Date expire = simpleDateFormat.parse(sExpireAt);
//                long time = expire.getTime() - today.getTime();
//                long day = TimeUnit.MILLISECONDS.toDays(time);
//                //  如果小于30天，视为即将过期
//                if (day < 30){
//                    i++;
//                    //  构建新的对象数据
//                    List<String> name = domainList.stream().filter(x -> x.contains(map.get("name").toString())).collect(Collectors.toList());
//                    sb.append(" 域名名称 : " + name.get(0)).append("\n");
//                    sb.append(" 过期时间 : " + sExpireAt).append("\n");
//                    sb.append(" 剩余天数 : " + day).append("\n");
//                    sb.append("----------------------------");
//                }
//            } catch (ParseException e) {
//                log.info("域名池监控-mango信息构建失败");
//                e.printStackTrace();
//            }
//        }
//
//        if (i <= 0){
//            log.info("域名池监控-没有即将过期的域名！");
//            return;
//        }
//
//        Map<String, Object> param = new HashMap<>();
//        param.put("user_id", robotId);    //机器人userid
//        param.put("token", robotToken);    //机器人Token
//        param.put("targetname", mangoId);      //芒果群id    1002672193全链路    1002461234YW-team域名证书监控群
//        param.put("uat_robot_key", System.getenv("MANGO_UAT_ROBOT_KEY"));    //不然会拦截
//        param.put("text", sb.toString());        //发送内容
//        try {
//            log.info("-------开始发送芒果");
//            mangoClient.sendMongo(param);
//            log.info("-------aws 芒果发送成功!!-----");
//        }catch (Exception e){
//            e.printStackTrace();
//            log.info("-------aws 芒果发送失败!!-----");
//        }
    }


    private String remoteCall(String url, List<NameValuePair> params, Header[] headers) {
        URI uri = null;
        HttpGet httpGet = null;
        CloseableHttpResponse response = null;
        try {
            //构建远程调用体
            uri = new URIBuilder(url).setParameters(params).build();
            httpGet = new HttpGet(uri);
            httpGet.setHeaders(headers);
            response = HttpClientUtil.getHttpClient().execute(httpGet);
            String result = EntityUtils.toString(response.getEntity(),"UTF-8");
            response.close();
            return result;
        } catch (Exception e) {
            log.error("http请求异常，{}", url, e);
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
    }
}
