package com.yabo.process.constant;

import java.util.HashMap;

public final class ProcessConstant {
	public final static String REAPPLY = "reapply";//是否重新申请标志
	public final static String FINISHED = "1";//流程完成
	public final static String UNFINISHED = "0";//流程未完成
	public final static String STARTER = "0";//流程发起
	public final static String INVOLVED = "1";//流程参与人
	public final static String OVERTIME = "1";
	public final static String NORMAL = "0";
	/**
	 * 未评分
	 */
	public final static String UNSCORE = "0";
	/**
	 * 已评分
	 */
	public final static String SCODED = "1";
	/**
	 * 流程节点统计redis key
	 */
	public final static String PROCESS_NODE_ASSIGN_STATISTIC_REDIS_KEY = "process_node_assign_statistic_redis_key";
	/**
	 * 子系统类型
	 */
	public final static HashMap<String, String> SUB_SYS_TYPE = new HashMap<>();

	static {
		SUB_SYS_TYPE.put("domain2", "域名系统");
		//        SUB_SYS_TYPE.put("domain2","预案系统");
	}
}
