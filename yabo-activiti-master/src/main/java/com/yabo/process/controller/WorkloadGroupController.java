package com.yabo.process.controller;



import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.service.WorkloadGroupService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import com.yabo.vo.WorkloadGroupUserVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/workloadGroup")
@Api(value = "工作量分组功能", tags = "工作量分组功能")
public class WorkloadGroupController {

    @Autowired
    private WorkloadGroupService workloadGroupService;


    @ApiOperation("查询分组及用户")
    @GetMapping("/getWorkload")
    public Result getWorkload(@RequestParam(required = false) String groupIdList){
        List<WorkloadGroupUserVo> workload = workloadGroupService.getWorkload(groupIdList);
        return ResultUtil.success(workload,ResponseCodeEnum.GET_SUCCESS);
    }


    @ApiOperation("新增分组及添加用户")
    @PostMapping("/saveWorkload")
    public Result saveWorkload(@RequestBody Map<String, String> data){
        if (data == null || data.size() <= 0 ){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        List<String> result = workloadGroupService.saveWorkload(data);
        return ResultUtil.success(result,ResponseCodeEnum.SAVE_SUCCESS);
    }

    @ApiOperation("新增分组及添加用户")
    @PostMapping("/updateWorkload")
    public Result updateWorkload(@RequestBody Map<String, String> data){
        if (data == null || data.size() <= 0 ){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        List<String> result = workloadGroupService.updateWorkload(data);
        return ResultUtil.success(result, ResponseCodeEnum.UPDATE_SUCCESS);
    }


    @ApiOperation("新增分组及添加用户")
    @GetMapping("/delWorkload")
    public Result delWorkload(@RequestParam String groupId){
        if (groupId == null || groupId.length() <= 0){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        List<String> result = workloadGroupService.delWorkload(groupId);
        return ResultUtil.success(result, ResponseCodeEnum.UPDATE_SUCCESS);
    }

}
