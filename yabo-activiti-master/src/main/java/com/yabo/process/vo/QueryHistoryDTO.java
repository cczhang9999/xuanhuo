package com.yabo.process.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/9/14 9:50
 */
@Data
public class QueryHistoryDTO implements Serializable {
	private String processInstanceId;

	private String type;

	private String operator;

	private String environment;

	private String jobName;

	private Integer projectId;

	private Integer groupId;

	private String status;

	private String batch;

	private String startTime;

	private String endTime;

	private CustomPlusPageVO page;
}
