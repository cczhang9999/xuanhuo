package com.yabo.process.controller;

import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.BibAutoPublishResultEntity;
import com.yabo.process.entity.DcAutoPublishResultEntity;
import com.yabo.process.service.BibAutoPublishService;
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

import java.util.Date;

@Slf4j
@RestController
@RequestMapping("/bibAutoPublish")
public class BibAutoPublishController {

    @Autowired
    private BibAutoPublishService bibAutoPublishService;

    @ApiOperation(value = "bib发布结果查询")
    @RequestMapping(value = "/result", method = RequestMethod.GET)
    public Result domainAutoBuyResult(@RequestParam String processInstanceId) {
        BibAutoPublishResultEntity entity = bibAutoPublishService.findByProcessInstanceId(processInstanceId);
        return ResultUtil.success(entity, ResponseCodeEnum.GET_SUCCESS);
    }

}
