package com.yabo.constant;

/**
 * @Description: TODO
 */
public interface CommonConstants {
	/**
	 * 删除
	 */
	String STATUS_DEL = "1";
	/**
	 * 正常
	 */
	String STATUS_NORMAL = "0";

	/**
	 * 锁定
	 */
	String STATUS_LOCK = "9";

	/**
	 * 菜单
	 */
	String MENU = "0";

	/**
	 * 编码
	 */
	String UTF8 = "UTF-8";

	/**
	 * JSON 资源
	 */
	String CONTENT_TYPE = "application/json; charset=utf-8";
	/**
	 * 成功标记
	 */
	Integer SUCCESS = 0;
	/**
	 * 失败标记
	 */
	Integer FAIL = 1;
	/** 默认日期时间格式 */
	public static final String DEFAULT_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
	/** 默认日期格式 */
	public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
	/** 默认时间格式 */
	public static final String DEFAULT_TIME_FORMAT = "HH:mm:ss";


	/**
	 * 创建时间
	 */
	public static final String FIELD_SYS_CREATE_TIME = "createdAt";
	/**
	 * 修改时间
	 */
	public static final String FIELD_SYS_MODIFIED_TIME = "updatedAt";

	public final static String X_ACCESS_TOKEN = "X-Access-Token";

	public final static String AUTH_TOKEN = "Auth-Token";

	public final static String API_TYPE = "/api/json";

	public final static String USER_ID = "user_id";

	public final static String USER_NAME = "username";


	public final static String WS_APPROVAL_MSG_TYPE = "OA_ACTIVIT_APPROVAL";
	public final static String WS_APPROVAL_MSG_UPDATE = "OA_ACTIVIT_APPROVAL_MSG_UPDATE";
	/**
	 * 待办
	 */
	public final static String WS_APPROVAL_MSG_TYPE_TODO = "OA_ACTIVIT_APPROVAL_TODO";
	/**
	 * 发起
	 */
	public final static String WS_APPROVAL_MSG_SPONSOR = "OA_ACTIVIT_APPROVAL_SPONSOR";
	/**
	 * 经办
	 */
	public final static String WS_APPROVAL_MSG_HANDLE = "OA_ACTIVIT_APPROVAL_HANDLE";
	/**
	 * ALI 告警日报
	 */
	public final static String REDIS_LOCK_ALI_DAILY = "redis_lock_ali_daily";
	/**
	 * ALI 漏洞周报
	 */
	public final static String REDIS_LOCK_ALI_BUG_WEEK = "redis_lock_ali_bug_week";
	/**
	 * ALI 告警周报
	 */
	public final static String REDIS_LOCK_ALI_WEEK = "redis_lock_ali_week";
	/**
	 * ALI 告警月报
	 */
	public final static String REDIS_LOCK_ALI_MONTH = "redis_lock_ali_month";


	public final static String WS_HEATH_CHECK = "WS_CHECK";

	public final static String WS_MSG_STATUS_SUCCESS = "1";
	public final static String WS_MSG_STATUS_ERROR = "-1";
	public final static String WS_TYPE_WS = "ws";
	public final static String WS_TYPE_WSS = "wss";
	public final static String SUB_SYS_STATUS_UNPROCESSED = "0";
	public final static String SUB_SYS_STATUS_SUCCESS = "1";
	public final static String SUB_SYS_STATUS_ERROR = "2";
	public final static String PUBLISH_SDYW="publish-sdyw";
	public final static String STATUS_YES ="1";
	public final static String STATUS_NO ="0";
	public final static String TIMED_END_SWITCH_ENABLE ="1"; //开启定时关闭流程功能
}
