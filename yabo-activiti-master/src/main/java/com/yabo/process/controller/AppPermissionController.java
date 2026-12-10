package com.yabo.process.controller;


import com.yabo.process.service.AppPermissionService;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *  sso外部应用申请流程
 */
@RestController
@RequestMapping("/appPer")
public class AppPermissionController extends BaseController {

    @Autowired
    private AppPermissionService appPermissionService;

    /**
     *  流程页面使用
     *  查询外部应用平台
     * @return
     */
    @GetMapping("/appPerList")
    public Result appPerList(){
        UserEntity userEntity = getUser().get();
        String userId = userEntity.getId();
        int departmentId = userEntity.getDepartmentId();
        String departmentName = userEntity.getDepartmentName();
        List projectInfoList = appPermissionService.findApp(userId);

        Map<Object, Object> app = new HashMap<>();
        app.put("departmentId",departmentId);
        app.put("departmentName",departmentName);
        app.put("projectInfoList",projectInfoList);
        return ResultUtil.success(app, ResponseCodeEnum.SUCCESS);
    }


    /**
     *  统计使用
     *  按照部门 查询申请次数
     * @return
     */
    @GetMapping("/appCountStatistics")
    public Result appCountStatistics(@RequestParam String startTime, @RequestParam String endTime){
        Map result = appPermissionService.getAppCountStatistics(startTime, endTime);
        return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
    }

    /**
     *  查询有效期
     * @param processInstanceId
     * @return
     */
    @GetMapping("/findAppPerStatus")
    public Result findAppPerStatus(@RequestParam String processInstanceId){
        Map result = appPermissionService.getStatus(processInstanceId);
        return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
    }

    /**
     *  校验数据
     * @param processInstanceId
     * @return
     */
    @GetMapping("/check/message")
    public Result checkMessage(@RequestParam String processInstanceId){
        UserEntity userEntity = getUser().get();
        String userId = userEntity.getId();
        String result = appPermissionService.checkMessage(processInstanceId, userId);
        return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
    }
}
