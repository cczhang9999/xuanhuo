package com.yabo.process.controller;


import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.service.RotaChangeService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 *  调班流程申请
 */
@RestController
@RequestMapping("/rotaChange")
public class RotaChangeController extends BaseController {

    @Autowired
    private RotaChangeService rotaChangeService;

    /**
     *  查询班次时间
     * @return
     */
    @GetMapping(value = "/findRota")
    public Result getRotaMessage(@RequestParam String date){
        UserEntity userEntity = getUser().get();
        String userId = userEntity.getId();
        Map result = rotaChangeService.getRotaMessage(userId, date);
        return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
    }

}
