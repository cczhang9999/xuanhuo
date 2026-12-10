package com.yabo.process.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/6/12 18:00
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProcessNodeAssigeeHisVO {
	@ApiModelProperty(name = "审批数量", value = "1.2.3.4")
	private Integer approvalCount;
	@ApiModelProperty(name = "用户id", value = "2102")
	private String userId;
	private String userName;
}
