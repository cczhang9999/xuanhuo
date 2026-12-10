package com.yabo.ipAddWhite.controller;


import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.ipAddWhite.entity.IpJob;
import com.yabo.ipAddWhite.service.IpAddWhiteService;
import com.yabo.ipAddWhite.service.PushJenkinsService;
import com.yabo.ipAddWhite.vo.IpApplyVo;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Api(value = "jenkins", tags = "发布jenkins")
@RestController
@RequestMapping("/jenkins")
public class PushJenkinsController extends BaseController {

    @Autowired
    private PushJenkinsService pushJenkinsService;


//    @ApiOperation("发布jenkins")
//    @PostMapping("/pushJenkinsJob")
//    public Boolean pushJenkinsJob(@RequestBody Map<String,Object> paramMap){
//        String userToken = getUserToken();
//        Optional<UserEntity> user = getUser();
//        pushJenkinsService.pushJenkinsJob(userToken,user,paramMap);
//        return true;
//    }

    /**
     * 审批表单关于发布数据
     * @return
     */
    @ApiOperation("获取审批表单发布数据")
    @GetMapping("/getJenkinsApplication")
    public Result getJenkinsApplication(){
        String userToken = getUserToken();
        List<IpApplyVo> list = pushJenkinsService.getJenkinsApplication(userToken);
        return ResultUtil.success(list,ResponseCodeEnum.SUCCESS);
    }
}
