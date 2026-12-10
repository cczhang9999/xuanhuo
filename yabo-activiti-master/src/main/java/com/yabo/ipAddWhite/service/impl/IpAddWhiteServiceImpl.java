package com.yabo.ipAddWhite.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.controller.BaseController;
import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.ipAddWhite.constant.IpAddWhiteConstant;
import com.yabo.ipAddWhite.entity.IpAddWhiteLog;
import com.yabo.ipAddWhite.entity.IpJob;
import com.yabo.ipAddWhite.repository.IpAddWhiteRepository;
import com.yabo.ipAddWhite.service.IpAddWhiteService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import jodd.util.StringUtil;
import org.activiti.engine.RepositoryService;
import org.apache.http.Consts;
import org.apache.http.Header;
import org.apache.http.NameValuePair;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.StringEntity;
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
public class IpAddWhiteServiceImpl extends BaseServiceImpl<IpAddWhiteLog> implements IpAddWhiteService {

    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);
    @Autowired
    private IpAddWhiteRepository ipAddWhiteRepository;


    /**
     * 添加ip job
     * @param ipJob
     * @param user
     */
    @Override
    public int addJob(IpJob ipJob, Map<String,String> user,String processInstanceId) {
        //url
        String url = ConfigurationPrestrain.configurations.get("ipAddWhite.addJob.url");
        //token
        String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", token)};
        //构建参数
        Map<String,Object> map = new HashMap<>();
        int projectId = ipJob.getProjectId();
        List ips = ipJob.getIps();
        String filePath = ipJob.getFilePath();
        String codeComment = ipJob.getCodeComment();
        String remark = ipJob.getRemark();
        map.put("project_id",projectId);
        map.put("ips",ips);
        map.put("file_path",filePath);
        map.put("code_comment",codeComment);
        map.put("remark",remark);

        //把操作人等保存到数据库
        List<IpJob> list = new ArrayList<>();
        list.add(ipJob);
        //发送post请求
        int id = sendHttpPost(url, headers, map, 1,list,IpAddWhiteConstant.ADD,user,processInstanceId);
        if (id > 0) {
            toSave(list, IpAddWhiteConstant.ADD, user, processInstanceId, IpAddWhiteConstant.SUCCESS,"",id);
        }
        return id;
    }



    /**
     *  把请求的用户及数据存入数据库
     * @param list
     */
    private void toSave(List<IpJob> list,String type,Map<String,String> user,String processInstanceId,String mes,String exception,int id) {
        //请求的用户
        IpAddWhiteLog ipAddWhiteLog = new IpAddWhiteLog();

        String userId = user.get("userId");
        String s = JSON.toJSONString(list);
        String name = user.get("userName");
        ipAddWhiteLog.setProcessInstanceId(processInstanceId);
        ipAddWhiteLog.setUserId(userId);
        ipAddWhiteLog.setUserName(name);
        ipAddWhiteLog.setType(type);
        ipAddWhiteLog.setMessage(s);
        ipAddWhiteLog.setReqTime(new Date());
        ipAddWhiteLog.setMes(mes);
        ipAddWhiteLog.setException(exception);
        ipAddWhiteLog.setPushId(id);

        save(ipAddWhiteLog);
        logger.info("加白--log日志信息写入成功");
    }



    /**
     *  发送post请求
     */
    private int sendHttpPost(String url, Header[] headers, Map<String, Object> map, int times,List<IpJob> list,String type,Map<String,String> user,String processInstanceId) {
        if (times <= 0) return 0;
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
            logger.info("参数："+map);
            //启动远程调用
            response = HttpClientUtil.getHttpClient().execute(httpPost);
            String result = EntityUtils.toString(response.getEntity());
            JSONObject jb = JSONObject.parseObject(result);
            int codeResult = jb == null ? -1 : jb.getIntValue("code");
            logger.info("ip加白返回code:"+codeResult);
            if (codeResult != 0) {
                String msg =String.valueOf(jb.get("msg"));
                toSave(list, IpAddWhiteConstant.ADD,user,processInstanceId,IpAddWhiteConstant.FAILURE,msg,0);
                logger.info("错误信息为msg:"+msg);
                return 0;
            }
            Map<String,Object> data =(Map<String,Object>) jb.get("data");
            String id1 = data.get("parent").toString();
            int id =Integer.parseInt(id1);
            logger.info("ip加白成功，返回值对应parent："+id);
            response.close();
            return id;

        } catch (Exception e) {
            logger.info("ip加白系统访问异常");
            throw new RuntimeException(e);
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
     * 查询返回是否成功
     * @param proInsId
     */
    @Override
    public Map findByProcessInstanceId(String proInsId) {
        int pushId = 0;
        int parent = 0;
        List<IpAddWhiteLog> logList = ipAddWhiteRepository.findPushIdByProcessInstanceId(proInsId);
        if (logList.size()==0){
            return null;
        }
        for (IpAddWhiteLog log : logList) {
            if ("add".equals(log.getType())){
                parent = log.getPushId();
            }
            if ("push".equals(log.getType())){
                pushId = log.getPushId();
            }
        }
        if (pushId!=0){
            String url = ConfigurationPrestrain.configurations.get("ipAddWhite.result.url")+pushId;
            String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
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
            logger.info("查询jenkins-返回result数据"+jb);
            int codeResult = jb == null ? -1 : jb.getIntValue("code");
            if (codeResult != 0) {
                logger.info(result + "------发布异常------");
                throw new RuntimeException(""+jb.getIntValue("mesg"));
            }
            Map<String,Object> data =(Map<String,Object>) jb.get("data");
            logger.info("查询jenkins-返回data数据"+data+"，流程号："+proInsId+"，版本号："+pushId);
            String status = data.get("publishStatus").toString();
            String jobName = data.get("jobName").toString();
            String projectName = data.get("projectName").toString();
            String environment = data.get("environment").toString();
            logger.info(proInsId+"-发布状态--查询结果："+status);
            //如果发布成功或失败告知IP加白系统   并   把信息存入ipAddWhiteLog表
            if (StringUtil.equals(IpAddWhiteConstant.SUCCESS,status) || StringUtil.equals(IpAddWhiteConstant.FAILURE,status)){
                IpAddWhiteService ipAddWhiteService = ApplicationContextUtil.getObject(IpAddWhiteService.class);
                Boolean aBoolean = ipAddWhiteService.putStatus(parent, pushId, status,jobName,projectName,environment);
                //如果ip系统修改成功那么保存信息
                if (aBoolean == true){
                    IpAddWhiteLog ipAddWhiteLog = ipAddWhiteService.findByProcessInstanceIdAndType(proInsId, IpAddWhiteConstant.PUSH);
                    ipAddWhiteLog.setMes(status);
                    ipAddWhiteLog.setPushId(pushId);
                    ipAddWhiteService.update(ipAddWhiteLog);
                    logger.info("ip加白系统发布结果修改及信息表修改成功！！！！状态为："+ status);
                }
                logger.info(proInsId+"查询成功");
            }

        }
        List<IpAddWhiteLog> list = ipAddWhiteRepository.findByProcessInstanceId(proInsId);
        HashMap<String , Object> resultMap = new HashMap<>();
        for (IpAddWhiteLog ipAddWhiteLog : list) {
            String type = ipAddWhiteLog.getType();
            String reStatus = ipAddWhiteLog.getMes();
            String exception = ipAddWhiteLog.getException();
            HashMap<String , Object> m = new HashMap<>();
            m.put(type,reStatus);
            m.put("exception",exception);
            resultMap.put(type,m);
        }
        return resultMap;
    }

    /**
     * 向IP加白系统传值--修改IP加白系统值
     * @param id
     * @param data
     */
    @Override
    public Boolean putStatus(int id, int data,String status,String jobName,String projectName,String environment) {
        String ipUrl = ConfigurationPrestrain.configurations.get("ipAddWhite.deleteAndPut.url");
        String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", token)};
        HashMap<String, Object> params = new HashMap<>();
        params.put("id",id);
        params.put("push_id",data);
        params.put("push_project_name",projectName);
        params.put("push_environment",environment);
        params.put("push_job_name",jobName);
        params.put("msg",status);
        String result = HttpClientUtil.sendPut(ipUrl, params, headers);
        JSONObject jb = JSONObject.parseObject(result);
        int codeResult = jb == null ? -1 : jb.getIntValue("code");
        if (codeResult != 0) {
            logger.info(result + "------修改IP加白系统值错误------");
            throw new RuntimeException("------修改IP加白系统值错误------");
        }
        logger.info(result + "------修改IP加白系统值 成功------");
        return true;
    }

    @Override
    public IpAddWhiteLog findByProcessInstanceIdAndType(String processInstanceId, String push) {
        return ipAddWhiteRepository.findByProcessInstanceIdAndType(processInstanceId,push);
    }

    /**
     * 获取gitlab文件内容
     * @param address
     * @return
     */
    @Override
    public String getGitLabFile(String address,String projectId,String token) {
        String gitFileUrl = ConfigurationPrestrain.configurations.get("ipAddWhite.gitfile.url");
        //参数
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair param1 = new BasicNameValuePair("project_id", projectId);
        NameValuePair param2 = new BasicNameValuePair("file_path", address);
        params.add(param1);
        params.add(param2);
        //token
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", token)};
        String file = HttpClientUtil.get(gitFileUrl, params, headers);
        logger.info("gitlab文件内容:"+file);
        JSONObject jsonObject = JSONObject.parseObject(file);
        if (jsonObject.isEmpty()){
            return null;
        }
        Map<String,String> data =(Map<String,String>) jsonObject.get("data");
        String fileResult = data.get("data");
        return fileResult;
    }

    /**
     *
     * @return
     */
    @Override
    public Boolean checkIps(String file, String ip) {
        //如果file为空那么为一个新文件
        if (StringUtil.isEmpty(file)){
            return true;
        }
        String s = file.replaceAll(";", "");
        boolean result = s.contains(ip + " " + 1);
        return result;
    }


    /**
     * 获取项目 环境 标签（总）
     */
    @Override
    public List getProjectMapping(String token) {
        //url
        String url = ConfigurationPrestrain.configurations.get("ipAddWhite.mapping.url");
        //参数--当前为空
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        //token
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", token)};
        String result = HttpClientUtil.get(url, params, headers);
        logger.info("-------result:" +result);
        JSONObject jsonObject = JSONObject.parseObject(result);
        if (jsonObject.isEmpty()){
            return null;
        }
        Map<String, Object> data = (Map<String, Object>) jsonObject.get("data");
        logger.info("-------data:" + String.valueOf(data));
        if (data.size()<=0){
            return null;
        }
        List<Map<String,Object>> mappings = (List<Map<String,Object>>) data.get("project_mappings");
        return mappings;
    }


}
