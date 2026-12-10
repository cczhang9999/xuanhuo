package com.yabo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

@Data
@ApiModel(value = "第三方接口查询参数")
public class ThirdApiReqVo {

    @ApiModelProperty(name="项目代码", value = "域名系统:domain2")
    private String projectCode;

    @ApiModelProperty(name="接口地址", value = "第三方接口地址")
    private String url;

    @ApiModelProperty(name="请求方式", value = "GET,POST,PUT,DELETE,PATCH,WS")
    private String method;

    @ApiModelProperty(name="操作值", value = "页面操作唯一值")
    private String actionCode;

    @ApiModelProperty(name="接口参数")
    private Map<String, Object> paramMap;

}
