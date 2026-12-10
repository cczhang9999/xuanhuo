package com.yabo.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AppJobOaReleaseVo {

	private String procInstId;

	private String userId;

	private String userName;
	
	private String category;
	private String processType;
	
	
	private List<JobOaReleaseVo> jobList;
}
