package com.yabo.process.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/6/15 11:17
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatisticProcessOperatorVO {

	@ApiModelProperty(name = "流程类型", value = "包网应用发布流程")
	private String modelName;
	@ApiModelProperty(name = "流程标题", value = "包网应用发布流程1")
	private String processTitle;
	private String modelKey;
	private String processInstanceId;
	@ApiModelProperty(name = "节点名称", value = "运维操作")
	private String taskName;
	@ApiModelProperty(name = "操作时间", value = "2022-04-02 12:11.0")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime operateTime;
}
