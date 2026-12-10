package com.yabo.ipAddWhite.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.controller.BaseController;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.ipAddWhite.constant.IpAddWhiteConstant;
import com.yabo.ipAddWhite.entity.IpJob;
import com.yabo.ipAddWhite.entity.IpProject;
import com.yabo.ipAddWhite.service.IpAddWhiteService;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.HttpClientUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import jodd.util.StringUtil;
import org.apache.http.Header;
import org.apache.http.NameValuePair;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URI;
import java.util.*;

@Api(value = "ipAddWhite API", tags = "ip加白管理接口")
@RestController
@RequestMapping("/ipAddWhite")
public class IpAddWhiteController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private IpAddWhiteService ipAddWhiteService;


    /**
     * 获取所有project列表
     * @return
     */
    @ApiOperation("获取所有project列表")
    @GetMapping("/list")
    public Result projects(@RequestParam String projectId){
        //构建远程调用参数
        String url = ConfigurationPrestrain.configurations.get("ipAddWhite.select.url");
        String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", token)};

        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair param1 = new BasicNameValuePair("id", projectId);
        params.add(param1);
        //远程调用 get请求
        String result = remoteCall(url,params ,headers);
        //解析返回值
        JSONObject jsonObject = JSONObject.parseObject(result);
        if (jsonObject.isEmpty()){
            return null;
        }
        Map data =(Map) jsonObject.get("data");
        if (data.isEmpty()){
            return null;
        }
        return ResultUtil.success(data, ResponseCodeEnum.SUCCESS);

    }




    /**
     * 远程调用 get请求
     * @param url
     * @param headers
     * @return
     */
    private String remoteCall(String url,List<NameValuePair> params, Header[] headers) {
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
            logger.info("调用发布系统结束！！！"+result);
            response.close();
            return result;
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

    /**
     * 解析返回值
     * @param result
     */
    private static List<IpProject> parseJsonGet(String result) {
        JSONObject jsonObject = JSONObject.parseObject(result);
        if (jsonObject.isEmpty()){
            return null;
        }
        Map data =(Map) jsonObject.get("data");
        if (data.isEmpty()){
            return null;
        }
        List<IpProject> projects =(List<IpProject>) data.get("data");
        return projects;
    }


    /**
     * 获取文件路径
     * @return
     */
    @ApiOperation("获取文件路径")
    @GetMapping("/fileUrl")
    public Result fileUrl(@RequestParam String projectId){
        String url = ConfigurationPrestrain.configurations.get("ipAddWhite.select2.url");
        String token = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");

        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", token)};
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair param1 = new BasicNameValuePair("project_id", projectId);
        params.add(param1);
        //远程调用
        String result = remoteCall(url,params ,headers);
        //解析返回值
        JSONObject jsonObject = JSONObject.parseObject(result);
        if (jsonObject.isEmpty()){
            return null;
        }
        Map data =(Map) jsonObject.get("data");
        if (data.isEmpty()){
            return null;
        }
        List<Map<String,String>> list =(List) data.get("data");
        return ResultUtil.success(list,ResponseCodeEnum.SUCCESS);
    }


    /**
     * 获取发布应用
     * @param projectId
     * @param environment
     * @param groupId
     * @return
     */
    @ApiOperation("获取发布应用")
    @GetMapping("/getPushApps")
    public Result getPushApps(@RequestParam String projectId,@RequestParam String environment,@RequestParam String groupId,@RequestParam String pushJobId){
        String url = ConfigurationPrestrain.configurations.get("ipAddWhite.jenkinsJob.one.url")+pushJobId;
        logger.info("获取发布应用----开始----");
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        //token
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
        //构建参数
        List<NameValuePair> params = new LinkedList<NameValuePair>();
        NameValuePair param1 = new BasicNameValuePair("projectId", projectId);
        NameValuePair param2 = new BasicNameValuePair("environment", environment);
        NameValuePair param3 = new BasicNameValuePair("groupId", groupId);
        params.add(param1);
        params.add(param2);
        params.add(param3);
        logger.info("开始调用发布系统："+url+",参数："+params);
        //远程调用
        String result = remoteCall(url,params ,headers);
        //解析返回值
        JSONObject jsonObject = JSONObject.parseObject(result);
        if (jsonObject.isEmpty()){
            return null;
        }
        Map<String,Object> data = (Map<String,Object>) jsonObject.get("data");
        logger.info("返回值："+data);
        if (data.isEmpty()){
            return null;
        }
        return ResultUtil.success(data,ResponseCodeEnum.SUCCESS);
    }

    /**
     * 获取最后结果
     * @param proInsId
     * @return
     */
    @ApiOperation("获取结果")
    @GetMapping("/getResult")
    public Result getResult(@RequestParam String proInsId){
        Map map = ipAddWhiteService.findByProcessInstanceId(proInsId);
        return ResultUtil.success(map,ResponseCodeEnum.SUCCESS);
    }


//
//    /**
//     * 新增project
//     * @param ipProject
//     * @return
//     */
//    @ApiOperation("增加project")
//    @PostMapping("/addProject")
//    public Result addProject(@RequestBody IpProject ipProject){
//        String url = ConfigurationPrestrain.configurations.get("ipAddWhite.add.url");
//        String userToken = getUserToken();
//        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
//        Map<String,Object> map = new HashMap<>();
//        map.put("page",ipProject);
//        //发送post请求
//        sendHttpPost(url, headers, map);
//
//        //toSave
//        List<IpProject> list = new ArrayList<>();
//        list.add(ipProject);
//        toSave(list,IpAddWhiteConstant.ADD);
//
//        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
//    }

    /**
     * 获取gitlab文件内容
     * @param address
     * @return
     */
    @ApiOperation("获取gitlab文件内容")
    @GetMapping("/getGitLabFile")
    public Result getGitLabFile(@RequestParam String address,@RequestParam String projectId){
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        String file = ipAddWhiteService.getGitLabFile(address, projectId, userToken);
        return ResultUtil.success(file,ResponseCodeEnum.SUCCESS);
    }

    /**
     * 判断ip是否重复
     * @return
     */
    @ApiOperation("判断ip是否重复")
    @GetMapping("/checkIps")
    public Result checkIps(@RequestParam String file,@RequestParam String ip){
        if (StringUtil.isEmpty(ip)){
            throw new RuntimeException("参数ip不能为空");
        }
        Boolean aBoolean = ipAddWhiteService.checkIps(file, ip);
        return ResultUtil.success(aBoolean,ResponseCodeEnum.SUCCESS);
    }

    /**
     *  获取项目 环境 标签（总）
     */
    @ApiOperation("获取项目 环境 标签（总）")
    @GetMapping("/getProjectMapping")
    public Result getProjectMapping(){
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        List mapping = ipAddWhiteService.getProjectMapping(userToken);
        return ResultUtil.success(mapping,ResponseCodeEnum.SUCCESS);
    }
}
