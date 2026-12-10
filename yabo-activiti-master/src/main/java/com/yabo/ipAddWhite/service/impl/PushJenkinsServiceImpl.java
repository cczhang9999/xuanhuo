package com.yabo.ipAddWhite.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.ipAddWhite.constant.IpAddWhiteConstant;
import com.yabo.ipAddWhite.entity.IpAddWhiteLog;
import com.yabo.ipAddWhite.entity.IpJob;
import com.yabo.ipAddWhite.service.IpAddWhiteService;
import com.yabo.ipAddWhite.service.PushJenkinsService;
import com.yabo.ipAddWhite.vo.IpApplyVo;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.CustomerHttpDelete;
import com.yabo.util.HttpClientUtil;
import com.yabo.vo.Result;
import org.apache.http.Consts;
import org.apache.http.Header;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.util.*;

@Service
public class PushJenkinsServiceImpl implements PushJenkinsService {

    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);
    @Autowired
    private UserService userService;

    @Autowired
    private IpAddWhiteService ipAddWhiteService;

    /**
     * 发布
     */
    @Override
    public int pushJenkinsJob(Map<String,String> user,Map<String,Object> paramMap ,int id,String processInstanceId) {
        String url = ConfigurationPrestrain.configurations.get("ipAddWhite.jenkinsJob.url");

        //token
        String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", token)};

        //发送post请求
        int data = sendHttpPost(url, headers, paramMap, 5, id, IpAddWhiteConstant.PUSH, user, processInstanceId);
        //把操作人等保存到数据库
        if (data>0){
            toSave(paramMap, IpAddWhiteConstant.PUSH,user,processInstanceId,IpAddWhiteConstant.BUILDING,"",data);
        }else {
            toSave(paramMap, IpAddWhiteConstant.PUSH,user,processInstanceId,IpAddWhiteConstant.FAILURE,"发布连接异常或者发布失败，详细信息请咨询开发人员",data);
        }

        return data;
    }


    /**
     *  把请求的用户及数据存入数据库
     *
     */
    private void toSave(Map<String,Object> paramMap, String type, Map<String,String> user,String processInstanceId,String mes,String exception,int pushId) {
        //请求的用户
        IpAddWhiteLog ipAddWhiteLog = new IpAddWhiteLog();

        String userId = user.get("userId");
        String s = JSON.toJSONString(paramMap);
        String name = user.get("userName");
        ipAddWhiteLog.setUserId(userId);
        ipAddWhiteLog.setUserName(name);
        ipAddWhiteLog.setProcessInstanceId(processInstanceId);
        ipAddWhiteLog.setType(type);
        ipAddWhiteLog.setMessage(s);
        ipAddWhiteLog.setReqTime(new Date());
        ipAddWhiteLog.setMes(mes);
        ipAddWhiteLog.setException(exception);
        ipAddWhiteLog.setPushId(pushId);
        ipAddWhiteService.save(ipAddWhiteLog);
        logger.info("发布--log日志信息写入成功");
    }


    /**
     *  发送post请求
     */
    private int sendHttpPost(String url, Header[] headers, Map<String, Object> map ,int times,int id,String type,Map<String,String> user,String processInstanceId) {
        if (times <= 0){
//            //发布多次失败后，回滚IP加白
//            String ipUrl = ConfigurationPrestrain.configurations.get("ipAddWhite.delete.url");
//            HashMap<String, Object> params = new HashMap<>();
//            params.put("id",id);
//            HttpClientUtil.delete(ipUrl,params,headers);
//            throw new RuntimeException("请求发布系统尝试多次重试后失败，请手动执行");
            return 0;
        }
        logger.info("参数：---"+map+"-----");
        CloseableHttpResponse response = null;
        try {
            //构建httpPost
            StringEntity stringEntity = new StringEntity(JSONObject.toJSONString(map), Consts.UTF_8);
            stringEntity.setContentType("application/json");
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Authorization", "eXwdrXrvrjsHDs7F");
            httpPost.setHeader("Content-Type", "application/json;charset=UTF-8");
            httpPost.setEntity(stringEntity);
            httpPost.setHeaders(headers);
            //启动远程调用
            response = HttpClientUtil.getHttpClient().execute(httpPost);
            String result = EntityUtils.toString(response.getEntity());
            JSONObject jb = JSONObject.parseObject(result);
            int codeResult = jb == null ? -1 : jb.getIntValue("code");
            if (codeResult != 0) {
                logger.info(result + "------发布失败------");
                throw new RuntimeException(""+jb.getIntValue("mesg"));
            }
            String data = jb.get("data").toString();
            int a =Integer.parseInt(data);
            logger.info("发布--返回值pushId："+a);
            response.close();
            return a;
        } catch (Exception e) {
            /** 失败重试 **/
            //重试机制
            try {
                logger.error("http请求异常，10秒后重试{}", url, e);
                Thread.sleep(1000*10);
                int a = sendHttpPost(url, headers, map, times - 1, id, IpAddWhiteConstant.PUSH, user, processInstanceId);
                return a;
            } catch (InterruptedException interruptedException) {
                throw new RuntimeException("请求发布系统重试机制异常，请管理员检查----------");
            }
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



    /**
     * 获取审批表单发布数据
     */
    @Override
    public List<IpApplyVo> getJenkinsApplication(String userToken) {
        String url = ConfigurationPrestrain.configurations.get("ipAddWhite.jenkinsApp.url");
        //构建远程调用参数
        List<NameValuePair> params = new LinkedList<NameValuePair>();
//        NameValuePair param1 = new BasicNameValuePair("page", "1");
//        NameValuePair param2 = new BasicNameValuePair("total", "0");
//        params.add(param1);
//        params.add(param2);
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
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
            JSONObject jb = JSONObject.parseObject(result);
            int codeResult = jb == null ? -1 : jb.getIntValue("code");
            if (codeResult != 0) {
                logger.info(result + "------获取内容失败------");
                throw new RuntimeException(""+jb.getIntValue("mesg"));
            }
            Map<String,List<Map<String,Object>>> data =(Map) jb.get("data");
            List<Map<String, Object>> list = data.get("data");
//            Map<String, Object> map = list.get(0);
            List<IpApplyVo> ipApplyVos = new ArrayList<>();
            for (Map<String, Object> map : list) {

                Integer projectId =(Integer) map.get("project_id"); //ID
                String projectName = (String) map.get("project_name"); //项目名称 ZF
                String filePath = (String) map.get("file_path"); //文件路径 风信子
                Map<String,Object> projectSnapshoot =(Map) map.get("project_snapshoot");
                String gitUserName =(String) projectSnapshoot.get("git_user_name");//gitlab用户名
                String gitUrl =(String) projectSnapshoot.get("git_url");//git路径
                String gitBranch =(String) projectSnapshoot.get("git_branch");//git分支
                Integer gitProjectId =(Integer) projectSnapshoot.get("git_project_id");//项目ID
                //发布部分
                Integer pushProjectId =(Integer)projectSnapshoot.get("push_project_id");//项目选择id
                String pushProjectName =(String) projectSnapshoot.get("push_project_name");//项目选择名称
                Integer pushGroupId =(Integer) projectSnapshoot.get("push_group_id");//分组选择id
                String pushGroupName =(String) projectSnapshoot.get("push_group_name");//分组选择名称
                /* 构建返回参数 */
                IpApplyVo ipApplyVo = new IpApplyVo();
                ipApplyVo.setProjectId(projectId);
                ipApplyVo.setProjectName(projectName);
                ipApplyVo.setFilePath(filePath);
                ipApplyVo.setGitUserName(gitUserName);
                ipApplyVo.setGitUrl(gitUrl);
                ipApplyVo.setGitBranch(gitBranch);
                ipApplyVo.setGitProjectId(gitProjectId);
                ipApplyVo.setPushProjectId(pushProjectId);
                ipApplyVo.setPushProjectName(pushProjectName);
                ipApplyVo.setPushGroupId(pushGroupId);
                ipApplyVo.setPushGroupName(pushGroupName);
                ipApplyVos.add(ipApplyVo);
            }
            response.close();
            return ipApplyVos;
        } catch (Exception e) {
            logger.error("http请求异常，{}", url, e);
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
