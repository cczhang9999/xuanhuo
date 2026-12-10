package com.yabo.process.controller;


import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.constant.ProcessConstant;
import com.yabo.process.entity.OperateTypeLogEntity;
import com.yabo.process.service.SubSysOperateService;

import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.OperateTypeService;
import com.yabo.util.DateFormateUtil;
import com.yabo.util.DateUtils;
import com.yabo.util.RedisUtils;
import com.yabo.vo.ResultVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/subSysOperate")
@Api(value = "sub system operate API", tags = "子系统操作接口")
public class SubSysOperateController extends BaseController {

    public static Logger log = LoggerFactory.getLogger(SubSysOperateController.class);

    @Autowired
    SubSysOperateService subSysOperateService;
    @Autowired
    OperateTypeService operateTypeService;
    @Autowired
    RedisUtils redisUtils;

    @ApiOperation(value = "根据流程ID获取操作列表")
    @GetMapping("/getByProcessInstanceId")
    public ResultVo<List<OperateTypeLogEntity>> getByProcessInstanceId(@ApiParam(required = true, value = "流程ID") @RequestParam String processInstanceId) {
        List<OperateTypeLogEntity> operateList = subSysOperateService.findByProcessInstanceId(processInstanceId);
        operateList.forEach( operateTypeLogEntity -> {
            operateTypeLogEntity.setOperateTypeEntity(operateTypeService.findById(operateTypeLogEntity.getOperateTypeId()));
        });
        return ResultVo.success(operateList);
    }

    @ApiOperation(value = "根据子系统类型获取标题",notes = "type(域名系统：domain2)")
    @GetMapping("/getProcessTitle")
    public ResultVo<String> getProcessTitle(@ApiParam(required = true, value = "子流程类型") @RequestParam String type) {
        String typeName = ProcessConstant.SUB_SYS_TYPE.get(type);
        if(StringUtils.isBlank(typeName)){
            return ResultVo.error(ResponseCodeEnum.ILLEGAL_PARAMETERS);
        }
        Optional<UserEntity> user = super.getUser();
        String today = DateFormateUtil.dateTimeNow(DateFormateUtil.YYYYMMDD);
        long serialNumber = redisUtils.incr("title:" + type +":"+ today ,1);
        String title = typeName + "-" + today + "-" + serialNumber + "-" + user.get().getName();
        return ResultVo.success(title);
    }

}
