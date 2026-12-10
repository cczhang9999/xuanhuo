package com.yabo.process.controller;


import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.entity.ServerOnlineEntity;
import com.yabo.process.pagemodel.ProcessModel;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.service.ReleaseTimesService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.NativeHistoricProcessInstanceQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Api(value = "activiti API", tags = "数据展示")
@RestController
@RequestMapping("/releaseTimes")
public class ReleaseTimesController extends BaseController {



    @Autowired
    private ReleaseTimesService releaseTimesService;

    /**
     * 发版次数展示
     * @param 
     * @return
     */
    @PostMapping("/count")
    @ApiOperation(value = "发版次数展示")
    public Result getReleaseTimes(@RequestBody Map<String,String> time) {
        if (time.size() == 0){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        String startTime = time.get("startTime");
        String endTime = time.get("endTime");
        Map releaseTimes = releaseTimesService.getReleaseTimes(null,startTime, endTime);
        return ResultUtil.success(releaseTimes,ResponseCodeEnum.GET_SUCCESS);
    }

    /**
     * 域名下线展示
     * @param time
     * @return
     */
    @PostMapping("/getDomainOfflineCount")
    public Result getDomainOfflineCount(@RequestBody Map<String,String> time) {
        if (time.size() == 0){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        String startTime = time.get("startTime");
        String endTime = time.get("endTime");
        Map map = releaseTimesService.getDomainOfflineCount(startTime, endTime);
        return ResultUtil.success(map,ResponseCodeEnum.GET_SUCCESS);
    }

    /**
     * 域名上线展示
     * @param time
     * @return
     */
    @PostMapping("/getDomainOnlineCount")
    public Result getDomainOnlineCount(@RequestBody Map<String,String> time) {
        if (time.size() == 0){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        String startTime = time.get("startTime");
        String endTime = time.get("endTime");
        Map map = releaseTimesService.getDomainOnlineCount(startTime, endTime);
        return ResultUtil.success(map,ResponseCodeEnum.GET_SUCCESS);
    }


    /**
     * 服务器上线展示
     * @param time
     * @return
     */
    @PostMapping("/getServerOnlineCount")
    public Result getServerOnlineCount(@RequestBody Map<String,String> time) {
        if (time.size() == 0){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        String startTime = time.get("startTime");
        String endTime = time.get("endTime");
        Map map = releaseTimesService.getServerOnlineCount(startTime, endTime);
        return ResultUtil.success(map,ResponseCodeEnum.GET_SUCCESS);
    }


    /**
     * 服务器下线展示
     * @param time
     * @return
     */
    @PostMapping("/getServerOfflineCount")
    public Result getServerOfflineCount(@RequestBody Map<String,String> time) {
        if (time.size() == 0){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        String startTime = time.get("startTime");
        String endTime = time.get("endTime");
        Map map = releaseTimesService.getServerOfflineCount(startTime, endTime);
        return ResultUtil.success(map,ResponseCodeEnum.GET_SUCCESS);
    }
}
