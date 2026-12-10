package com.yabo.process.forest;

import com.dtflys.forest.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Map;


public interface HybridCloudClient {
    /**
     *  登陆接口
     * @param url
     * @param param
     * @return
     */
    @Post(url = "{url}/v1/login",
            contentType = "application/json")
    Map<String, Object> login(@Var("url") String url, @JSONBody Map param);

    /**
     *  查询部门接口
     * @param url
     * @param token
     * @return
     */
    @Get(url = "{url}/v1/dict-groups",
            headers = {"Access-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> getDepartmentList(@Var("url") String url, @Var("token") String token);


    /**
     *  查询项目接口
     * @param url
     * @param token
     * @param groupId
     * @return
     */
    @Get(url = "{url}/v1/dict-projects",
            headers = {"Access-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> getProgramList(@Var("url") String url, @Var("token") String token, @Query("group_id") String groupId);


    /**
     *  查询网段接口
     * @param url
     * @param token
     * @param projectId
     * @return
     */
    @Get(url = "{url}/v1/dict-ips",
            headers = {"Access-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> getIpList(@Var("url") String url, @Var("token") String token, @Query("project_id") String projectId);


    /**
     *  查询脚本接口
     * @param url
     * @param token
     * @return
     */
    @Get(url = "{url}/v1/script-templates",
            headers = {"Access-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> getScriptTemplates(@Var("url") String url, @Var("token") String token);

    /**
     *  查询模版接口
     * @param url
     * @param token
     * @return
     */
    @Get(url = "{url}/v1/templates",
            headers = {"Access-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> getTemplates(@Var("url") String url, @Var("token") String token);


    /**
     *  装机接口
     * @param url
     * @param token
     * @param param
     * @return
     */
    @Post(url = "{url}/v1/vms",
            headers = {"Access-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> createVms(@Var("url") String url, @Var("token") String token, @JSONBody Map param);

    /**
     *  查询虚机状态
     * @param url
     * @param token
     * @param param
     * @return
     */
    @Post(url = "{url}/v1/vms_by_name",
            headers = {"Access-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> getVMSByName(@Var("url") String url, @Var("token") String token, @JSONBody Map param);


    /**
     *  修改虚机状态
     * @param url
     * @param token
     * @param param
     * @return
     */
    @Put(url = "{url}/v1/vm_source",
            headers = {"Access-Token:${token}"},
            contentType = "application/json")
    Map<String, Object> updateVm(@Var("url") String url, @Var("token") String token, @JSONBody Map param);
}
