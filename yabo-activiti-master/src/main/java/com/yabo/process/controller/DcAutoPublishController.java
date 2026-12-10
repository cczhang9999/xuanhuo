package com.yabo.process.controller;


import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.DcAutoPublishResultEntity;
import com.yabo.process.service.DcAutoPublishService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Api(value = "delegate API", tags = "代理用户接口")
@RestController
@RequestMapping("/dcAutoPublish")
public class DcAutoPublishController extends BaseController {
    @Autowired
    private DcAutoPublishService dcAutoPublishService;

    @ApiOperation(value = "域名自动购买结果查询接口")
    @RequestMapping(value = "/result", method = RequestMethod.GET)
    public Result domainAutoBuyResult(@RequestParam String publishId) {
        DcAutoPublishResultEntity entity = dcAutoPublishService.findByPublishId(publishId);
        return ResultUtil.success(entity, ResponseCodeEnum.GET_SUCCESS);
    }
}
