package com.yabo.constant;

public class ProcessStatusConstant {
	public static final String FINISH_PROCESS = "0";//"审批完成！"
	public final static String PROCESSING = "1";//"审批进行中！"
	public final static String TERMINATE_PROCESS = "2";//"审批终止！"
	public final static String CANCEL_PROCESS = "3";//取消申请
	
	public final static String TELEGRAM_TASK_WAIT_COMPLETE= "0";//小飞机任务待审批
	public final static String TELEGRAM_TASK_COMPLETE= "1";//小飞机任务已审批
	
	public final static int MODEL_CATEGORY_RELATION_DISPLAY= 1;//需要显示的流程

	public static final String FINISH_PROCESS_DOING = "-1";//"流程审批中"
	public static final String FINISH_PROCESS_USER = "0";//"人工结束！"
	public final static String FINISH_PROCESS_AUTO = "1";//"自动结束！"
	public final static String FINISH_PROCESS_FORCE = "2";//"强制结束！"

	/** 运维需求工单流程 **/
	public final static String YAN_FA_GONG_DAN_SHEN_PI = "yanFaGongDanShenPi";
	/** DBA组需求工单流程 **/
	public final static String DBA_ZHU_GONG_DAN_SHEN_PI = "dbaZhuGongDanShenPi";
	/** 正常 **/
	public final static String NORMAL = "正常";
	/** 预发环境 **/
	public final static String UAT = "UAT";
	/** 生产环境 **/
	public final static String PRD = "PRD";
	
	/** 前端组 **/
	public final static String FRONT = "前端组";
	/** 后端组 **/
	public final static String BACK = "后端组";
	
	/** 发布 **/
	public final static String DEPLOY = "deploy";
	/** 回滚 **/
	public final static String ROLLBACK = "rollback";
	
	/** 服务器已关停一周 **/
	public final static String SAVEN_FLAG_Y = "Y";
	
	/** 当前任务状态 **/
	public final static String PROCESS_STATUS= "0";//初始状态
	
	public final static String APPLY_BEING= "2";//流程审批状态
	
	public final static String EDIT_BEING= "1";//流程编辑状态
	
	public final static String EDIT = "EDIT";//编辑
	
	public final static String APPLY = "APPLY";//审批
	
	public final static String STATE_DEL="1"; //删除
	public final static String STATE_UN_DEL="0";//未删除
	public final static String STATE_UN_ENABLE="1";//启用
	public final static String STATE_ENABLE="0";//禁用

	public final static String TEAM_APPROVE = "1";//组长审批
	public final static String SUPERVISOR_APPROVE = "1";//主管审批
	public final static String DIRECTOR_APPROVE = "1";//总监审批
	public final static String NEED_APPROVAL = "1";//需要审批
	public final static String NO_NEED_APPROVAL = "0";//不需要审批
	public final static String YUN_WEI_BU ="运维部";
	
	public final static String ALLOCATE_STUTAS_ZERO = "0";
	public final static String ALLOCATE_STUTAS_ONE = "1";
	public final static String ALLOCATE_STUTAS_TWO = "2";
	
	/** 预发环境中文 **/
	public final static String UAT_CN = "预发环境";
	/** 生产环境 **/
	public final static String PRD_CN = "生产环境";
	/** 压测环境 **/
	public final static String YC_CN = "压测环境";
	
	/** 压测环境 **/
	public final static String UAT02 = "UAT02";
	/** 预发灰度 **/
	public static final String UAT_HD = "预发灰度";
	/** 生产灰度 **/
	public static final String PRO_HD = "生产灰度";
}
