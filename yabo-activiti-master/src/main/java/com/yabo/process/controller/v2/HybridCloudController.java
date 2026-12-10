package com.yabo.process.controller.v2;


import com.alibaba.fastjson.JSONObject;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.HybridCloudService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@Slf4j
@Api(value = "hybridCloud API", tags = "混合云管理接口")
@RestController
@RequestMapping("/v2/hybridCloud")
public class HybridCloudController extends BaseController {


    @Autowired
    private HybridCloudService hybridCloudService;


    /**
     * 请求所有的混合云部门接口
     *
     * @return
     */
    @ApiOperation(value = "查询所有的混合云部门")
    @RequestMapping(value = "/departmentList", method = RequestMethod.GET)
    public Result getDepartmentList() {
        List<Map<String, Object>> departmentList = hybridCloudService.getDepartmentList();
        return ResultUtil.success(departmentList, ResponseCodeEnum.SUCCESS);
    }


    /**
     * 请求所有的混合云项目接口
     *
     * @return
     */
    @ApiOperation(value = "查询所有的混合云项目")
    @RequestMapping(value = "/programList", method = RequestMethod.GET)
    public Result getProgramList(@RequestParam String groupId) {
        List<Map<String, Object>> programList = hybridCloudService.getProgramList(groupId);
        return ResultUtil.success(programList, ResponseCodeEnum.SUCCESS);
    }


    /**
     * 请求所有的混合云网段接口
     *
     * @return
     */
    @ApiOperation(value = "查询所有的混合云网段")
    @RequestMapping(value = "/ipsList", method = RequestMethod.GET)
    public Result getIpsList(@RequestParam String projectId) {
        List<Map<String, Object>> ipsList = hybridCloudService.getIpsList(projectId);
        return ResultUtil.success(ipsList, ResponseCodeEnum.SUCCESS);
    }


    /**
     * 请求所有的混合云脚本模版接口
     *
     * @return
     */
    @ApiOperation(value = "查询所有的混合云脚本模版")
    @RequestMapping(value = "/scriptList", method = RequestMethod.GET)
    public Result getScriptList() {
        List<Map<String, Object>> scriptList = hybridCloudService.getScriptList();
        return ResultUtil.success(scriptList, ResponseCodeEnum.SUCCESS);
    }

    /**
     * 请求所有的混合云模版接口
     *
     * @return
     */
    @ApiOperation(value = "查询所有的混合云模版")
    @RequestMapping(value = "/templates", method = RequestMethod.GET)
    public Result getTemplates() {
        List<Map<String, Object>> templates = hybridCloudService.getTemplates();
        return ResultUtil.success(templates, ResponseCodeEnum.SUCCESS);
    }


    @ApiOperation(value = "校验接口")
    @RequestMapping(value = "/check", method = RequestMethod.GET)
    public Result check(@RequestParam String message) {
        boolean result = hybridCloudService.check(message);
        return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
    }

}
