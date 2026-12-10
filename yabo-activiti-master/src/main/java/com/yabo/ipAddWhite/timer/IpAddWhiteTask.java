package com.yabo.ipAddWhite.timer;

import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.ipAddWhite.constant.IpAddWhiteConstant;
import com.yabo.ipAddWhite.entity.IpAddWhiteLog;
import com.yabo.ipAddWhite.service.IpAddWhiteService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import com.yabo.util.RedisUtils;
import jodd.util.StringUtil;
import org.apache.http.Header;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class IpAddWhiteTask {
    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);

    public final static String ipAndWhiteProcessPublish="process:ip_and_white_process_publish";
    public final static String ipAndWhiteProcessUserToken="process:ip_and_white_process_user_token";
    public final static String ipAndWhiteProcessParent="process:ip_and_white_process_parent";
    public final static String ipAndWhiteProcessPushID="process:ip_and_white_process_push_id";
    private final static String ipAndWhiteProcessLock="process:ip_and_white_process:lock";


    /**
     * 获取任务锁的key
     * @return
     */
    public static String getLock(String processInstanceId) {
        return  ipAndWhiteProcessLock.concat(":").concat(processInstanceId);
    }

    /**
     * 执行发布任务查询结果任务
     *  @param processInstanceId            任务id
     * @return 1查询完毕，0查询等待，-1查询异常
     */
    public static int executeTask(String processInstanceId){
        logger.info("定时器启动，流程id为："+processInstanceId);
        RedisUtils redisUtils= ApplicationContextUtil.getObject(RedisUtils.class);
        int parent = 0;
        int pushId = 0;
        try {
            //防止第一次启动 快于主业务线程
            Thread.sleep(3000);
            parent =(Integer) redisUtils.getObject(IpAddWhiteTask.ipAndWhiteProcessParent + processInstanceId);
            pushId =(Integer) redisUtils.getObject(IpAddWhiteTask.ipAndWhiteProcessPushID+processInstanceId);
        }catch (Exception e){
            e.printStackTrace();
            redisUtils.removeList(IpAddWhiteTask.ipAndWhiteProcessPublish,processInstanceId);
            return 0;
        }

        //获取发布系统 发布结果状态
        String url = ConfigurationPrestrain.configurations.get("ipAddWhite.result.url")+pushId;

        String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
//        logger.info("ip加白流程申请人token："+token);
        //token
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", token)};
        URI uri = null;
        HttpGet httpGet = null;
        CloseableHttpResponse response = null;
        String result = "";
        try {
            //构建远程调用体
            uri = new URIBuilder(url).build();
            httpGet = new HttpGet(uri);
            httpGet.setHeaders(headers);
            response = HttpClientUtil.getHttpClient().execute(httpGet);
            result = EntityUtils.toString(response.getEntity(),"UTF-8");
            response.close();
        } catch (Exception e) {
            logger.error("http请求异常，{}", url, e);
        }
        JSONObject jb = JSONObject.parseObject(result);
//        logger.info("查询jenkins-返回result数据"+jb);
        int codeResult = jb == null ? -1 : jb.getIntValue("code");
        if (codeResult != 0) {
            logger.info(result + "------发布异常------");
            throw new RuntimeException(""+jb.getIntValue("mesg"));
        }
        Map<String,Object> data =(Map<String,Object>) jb.get("data");
//        logger.info("查询jenkins-返回data数据"+data);
        String status = data.get("publishStatus").toString();
        String jobName = data.get("jobName").toString();
        String projectName = data.get("projectName").toString();
        String environment = data.get("environment").toString();
//        logger.info(processInstanceId+"-发布状态--查询结果："+status);

        //如果发布成功或失败告知IP加白系统   并   把信息存入ipAddWhiteLog表
        if (StringUtil.equals(IpAddWhiteConstant.SUCCESS,status) || StringUtil.equals(IpAddWhiteConstant.FAILURE,status)){
            IpAddWhiteService ipAddWhiteService = ApplicationContextUtil.getObject(IpAddWhiteService.class);
            Boolean aBoolean = ipAddWhiteService.putStatus(parent, pushId, status,jobName,projectName,environment);
            //如果ip系统修改成功那么保存信息
            if (aBoolean == true){
                IpAddWhiteLog ipAddWhiteLog = ipAddWhiteService.findByProcessInstanceIdAndType(processInstanceId, IpAddWhiteConstant.PUSH);
                ipAddWhiteLog.setMes(status);
                ipAddWhiteService.update(ipAddWhiteLog);
                logger.info("ip加白系统发布结果修改及信息表修改成功！！！！状态为："+ status);
            }
            logger.info(processInstanceId+"流程ip加白发布结束");
            return 1;
        }else {
            logger.info(processInstanceId+"流程ip加白发布结束");
            return 0;
        }
    }

}
