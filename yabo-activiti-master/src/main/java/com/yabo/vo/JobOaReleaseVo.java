package com.yabo.vo;

import lombok.Data;

import java.util.Map;

@Data
public class JobOaReleaseVo {

	/**
	 * 环境
	 */
	private String env;
	/**
	 * 应用名称
	 */
	private String jobName;
	/**
	 * 项目名称
	 */
	private String projectName;
	/**
	 * 发布批次
	 */
	private String batch;
	/**
	 * 发布参数key-param中name，value-defaultvalue中的值
	 */
	private Map<String, Object> paramMap;
}
