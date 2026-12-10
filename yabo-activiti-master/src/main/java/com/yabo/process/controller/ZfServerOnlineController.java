package com.yabo.process.controller;


import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.service.ZfServerOnlineService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/zfServerOnline")
public class ZfServerOnlineController extends BaseController {

    @Autowired
    private ZfServerOnlineService zfServerOnlineService;


    @PutMapping("/update")
    public Result update(@RequestBody Map<String, Object> data){
        if (data == null || data.size() <= 0){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        if (data.get("proInsId") == null || "".equals(data.get("proInsId"))){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        UserEntity userEntity = getUser().get();
        return zfServerOnlineService.update(data, userEntity);
    }

}
