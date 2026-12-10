package com.yabo.vo;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;


@ApiModel(value = "自动创建机器接口VO")
@Data
@ToString(callSuper = true)
public class OnlineCmdbSendVo {
	private String process_instance_id;
	private List<Object> data;
	

}
