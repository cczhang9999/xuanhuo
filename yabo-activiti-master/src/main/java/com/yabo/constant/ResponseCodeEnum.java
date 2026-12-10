package com.yabo.constant;

public enum ResponseCodeEnum {
    SUCCESS(0, "请求成功！"),
	EMPTY(0,"请求成功，但数据为空"),

	NO_VALID_PROCINSTID(0,"时间区间内的procInstId不存在"),
    FAIL(-1, "操作失败！"),
    FILE_NULL(0, "文件内容为空！"),
    SAVE_SUCCESS(0, "保存成功！"),
    COPY_SUCCESS(0, "克隆成功！"),
    DELETE_SUCCESS(0, "删除成功！"),
    UPDATE_SUCCESS(0, "修改成功！"),
    GET_SUCCESS(0, "获取成功！"),
    QUERY_SUCCESS(0, "查询成功！"),
    DEPLOY_SUCCESS(0, "部署成功！"),
    TERMINATE_SUCCESS(0, "终止成功！"),
    START_SUCCESS(0, "启动成功！"),
    EXECUTE_SUCCESS(0, "执行成功！"),
    LOCKED_SUCCESS(0, "锁定成功！"),
    UNLOCKED_SUCCESS(0, "解除锁定成功！"),
    INDEX_SUCCESS(0, "获取首页数据成功！"),
    ALLOCATE_ROLE_SUCCESS(0, "分配角色成功！"),
    ALLOCATE_GROUP_SUCCESS(0, "分配审批用户组成功！"),
    ALLOCATE_PERMISSION_SUCCESS(0, "分配权限成功！"),
    ALLOCATE_BUTTON_SUCCESS(0, "分配按钮权限成功！"),
    MODIFY_PASSWORD_SUCCESS(0, "修改密码成功！"),
    RESET_PASSWORD_SUCCESS(0, "重置密码成功，默认密码为：123456！"),
    DELEGATE_SUCCESS(0, "任务委托成功！"),
    CONFIG_EXISTS(91, "该配置属性已存在！"),
    CONFIG_ID_CAN_NOT_EMPTY(92, "配置属性ID不能为空！"),
    TASK_IS_DOING(0, "任务正在处理中！"),
    TASK_DOING_ERROR(121, "任务正在审批或审批出错！"),
    CANDIDATE_ADD_SUCCESS(0, "任务审批人添加成功！"),
    ROLE_GROUP_USERS_IMPORT_SUCCESS(0, "角色组用户导入成功"),
    ILLEGAL_PARAMETERS(-10, "非法的参数"),

    USER_EXISTS(21,"该用户在数据库中已存在！"),

    USER_ID_CAN_NOT_EMPTY(22,"用户ID不能为空!"),

    OLD_PASSWORD_NOT_CORRECT(23,"修改密码失败，旧密码输入不正确！"),

    ROLE_GROUP_USERS_NULL(24,"角色组没有要导入的用户"),


    ROLE_ID_IS_EMPTY(32,"角色ID不能为空！"),

    ROLE_NAME_IS_EMPTY(32,"角色名不能为空！"),

    ROLE_EXISTS(31,"该角色在数据库中已存在！"),

    ROLE_NOT_EXISTS(32,"克隆角色在数据库中不存在！"),

    MENU_EXISTS(41,"该菜单在数据库中已存在！"),

    MENU_ID_CAN_NOT_EMPTY(42,"菜单ID不能为空！"),

    BUTTON_EXISTS(71,"该按钮在数据库中已存在！"),

    BUTTON_ID_CAN_NOT_EMPTY(72,"按钮ID不能为空！"),

    GROUP_EXISTS(51,"该用户组在数据库中已存在！"),

    GROUP_ID_CAN_NOT_EMPTY(52,"用户组ID不能为空！"),

    COUNTER_SIGN_EXISTS(81,"该会签在数据库中已存在！"),

    COUNTER_SIGN_ID_CAN_NOT_EMPTY(82,"会签ID不能为空！"),

    CUSTOM_ASSIGNEE_EXISTS(91,"该流程审批用户组在数据库中已存在！"),

    CUSTOM_ASSIGNEE_ID_CAN_NOT_EMPTY(82,"流程审批用户组ID不能为空！"),

    DELEGATE_USER_EXIST(122,"该流程已指定代理用户！"),

    CAN_NOT_GET_DELEGATE_USER_INFO(123,"指定代理用户信息无法获取！"),

    DRAFT_ID_CAN_NOT_EMPTY(95,"草稿ID不能为空！"),
	
	DEPLOY_MODEL_FAIL(61,"部署失败！"),
	MODEL_FORM_CONFIG_ERROR(63,"相关节点自定义表单未初始化或模型配置表单项未包含在自定义表单配置中！"),
	SAVE_MODEL_FAIL(62,"保存模型失败！"),

	PORT_MAPPING_RECORD_EXISTS(222, "端口映射记录存在！"),
	PORT_MAPPING_ID_CAN_NOT_EMPTY(223, "端口映射ID不能为空！"),
	COMMUNICATION_TOOL_RECORD_ID_CAN_NOT_EMPTY(223, "通讯工具开通申请记录ID不能为空！"),

	TASK_NOT_EXISTS(111, "任务不存在，或已被审批！"),
	USER_CAN_NOT_HANDLE_TASK(112, "该用户无法审批此任务！"),
	USER_CAN_NOT_LOCK_TASK(113, "该用户无法锁定此任务！"),
	TASK_ALREADY_LOCKED(114, "此任务已被锁定！"),
	TASK_ALREADY_COMPLETE(117, "此任务已被审批！"),
	TASK_CAN_NOT_UNLOCK(115, "解锁任务需任务锁定人执行！"),
	TASK_ONLY_ONE_USER(116, "当前任务只有一个审批人，无法进行解锁！"),

	// 模型权限
	MODEL_PERMISSION_NONE(700,"没有任何流程的权限"),

    // 模型分类
	MODEL_CATEGORY_KEY_EXISTS(801,"模型分类Key已被使用，尝试更换"),
	MODEL_CATEGORY_KEY_PREFIX_EXISTS(802,"分类下所有流程的编号使用Key首字母作为开头,该Key首字母已被占用"),
	MODEL_CATEGORY_NAME_EXISTS(803,"模型分类名称已被使用，尝试更换"),
	MODEL_CATEGORY_NOT_EXISTS(804,"模型分类不存在"),
	MODEL_CATEGORY_EXISTS_DATA(805,"该分类下存在模型定义数据，暂不能删除"),
	MODEL_CATEGORY_ID_EMPTY(806,"缺少分类ID"),
	MODEL_CATEGORY_ID_ERROR(807,"分类ID错误"),
	
	//委托代理
	DELEGATE_RECORD_EXISTS(35,"该委托代理记录已存在！"),
	DELEGATE_RECORD_ID_CAN_NOT_EMPTY(36,"委托代理记录ID不能为空！"),

	// 模型 - 模型分类 关系
	MODEL_CATEGORY_RELATION_MODEL_ID_ERROR(901,"模型ID错误"),

	EXCEPTION_CODE(555,"程序出错，请联系开发员！"),
	INVALID_TOKEN(999,"token无效！"),
	INVALID_GRANT(777,"用户名或密码错误"),
	METHOD_NOT_ALLOWED(888,"请求不被允许"),
	USER_NOT_FOUND_EXCEPTION_CODE(666,"无法获取当前登录用户信息！"),
	CAN_NOT_GET_USER_INFO(667,"无法获取用户信息！"),
	TASK_ROBOT_SIGN(668,"签名错误！"),
	USER_STAFF_NO(669,"工号不能为空！"),
	TASK_APPOVAL_ID(670,"审批（任务id）不能为空！"),
	TASK_APPOVAL_STATUS(671,"审批状态不能为空！"),
	TASK_APPOVAL_SIGN(672,"签名不能为空！"),
	TASK_VERSION(673,"该流程已经发布最新版本，原版本流程不能复制！"),
	ERROR(500,"错误"),
	FILE_IMAGE(674,"只能上传图片！"),
	TASK_APPOVAL_ALREADY(675,"该流程已经被审批，或正在审批中，不能编辑！"),
	TASK_EDIT_ALREADY(676,"该流程申请人正在修改流程，不能审批！"),
	MODEL_TASK_NOT_CONFIG(677,"流程节点尚未配置统计！"),
	MODEL_TASK_CONFIG_ERROR(679,"流程节点配置统计错误！"),
	PRECCESS_TASK_IS_NULL(1000,"流程任务节点不存在！"),
	DOMAIN_AUTO_BUY_BILL_IS_NULL(1000,"域名自动购买订单号为空！"),
	DOMAIN_AUTO_BUY_RESULT_WROKING(1000,"域名自动购买任务进行中！"),
	DOMAIN_AUTO_BUY_FAIL(1000,"域名自动购买接口异常！"),
	DOMAIN_AUTO_CONFIGURATE_FAIL(2000,"域名自动配置接口异常！"),
	DOMAIN_AUTO_BUY_RESULT_FAIL(1000,"域名自动购买查询接口异常！"),
	DOMAIN_AUTO_BUY_RESULT_NULL(1000,"域名自动购买查询接口异常！返回数据为空"),
	DOMAIN_AUTO_BUY_RESULT_STATUS_FAIL(1000,"域名自动购买查询接口异常！返回状态错误"),



	DATE_FORMAT_FAIL(4001,"日期格式错误"),

	SYSTEM_API_NEED_APPROVELED(4002,"系统接口需要审核"),
	CONFIG_CAN_NOT_EMPTY(4010,"配置必填属性不能为空！"),
	NOT_FIND_CONFIG(4011,"该配置项不存在！"),
	PROJECT_INTERFACE_REPEAT(4012,"项目编码/接口参数/请求方式,组合不能重复！"),
	ACTION_CODE_EXISTS(4013, "操作值不能重复！"),
	THIRD_API_UNSURPPORT_METHOD(4012,"项目接口重复！"),
	THIRD_API_WS(4099,"WS连接"),
	DATE_CANNOT_NULL(4100,"时间不能为空"),

	BASE_INFO_NOT_FOUND(4101,"基础信息未配置"),
	SENSITIVE_WORDS_EXISTS(271,"该敏感词在数据库中已存在！"),
	SENSITIVE_WORDS_NOT_NULL(272,"敏感词不能为空！"),
	REPLACE_WORDS_NOT_NULL(273,"替换词不能为空！"),
	KEY_NOT_MATCH(274,"密钥错误！"),
	MSG_TEMPLATE_EXISTS(281,"该消息模板名称已存在！"),
	MSG_TEMPLATE_CAN_NOT_EMPTY(282,"模板名称、模板内容不能为空！"),
	MSG_TEMPLATE_ID_CAN_NOT_EMPTY(283,"消息模板ID不能为空！"),
	MSG_TEMPLATE_NOT_FOUND(284,"消息模板不存在！"),

	PROJECT_EXISTS(275,"项目在数据库中已存在！"),
	INVALID_APP(276,"无效的应用！"),
	PARAMS_NOT_NULL(277,"参数不能为空！"),
	INVALID_GITLAB_PATH(278,"无效的gitlab地址！"),
	INTERFACE_PERMISSION_NONE(279,"没有权限操作！"),
	COPY_TASK_NOT_EXISTS(280, "抄送任务不存在！"),
	PUBLISH_IN_PROGRESS(681, "当前正在发布中"),





	;

	ResponseCodeEnum(int code, String message) {
		this.code = code;
		this.message = message;
	}

	private int code;
	private String message;

	public int getCode() {
		return code;
	}

	public String getMessage() {
		return message;
	}
}
