package com.yabo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: TODO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "长连接消息对象", description = "长连接消息")
public class WsMessageVO<T> implements Serializable {
    /**
     * 发送目标用户id
     */
    @ApiModelProperty(value = "目标用户ID")
    private String toUser;

    /**
     * 业务主键可以为id或者某种唯一标识
     */
    @ApiModelProperty(value = "业务标识,业务主键可以为id或者某种唯一标识")
    private String bizKey;
    /**
     *
     */
    @ApiModelProperty(value = "业务类型")
    private String bizType;

    private String ts;
    /**
     * 时间标签
     */
    private Date timestamp;
    /**
     * 提示信息
     */
    @ApiModelProperty(value = "提示信息")
    private String message;
    /**
     * 业务数据
     */
    @ApiModelProperty(value = "业务数据")
    private T data;
}
