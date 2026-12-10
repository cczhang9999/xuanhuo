
import config from "@/assets/js/baseUrl";
/**
 * 这里调整菜单位置
 * 2022-07-01
 */
const baseMenus = [{
	  "id": "process_stati",
	  "name": "统计管理",
	  "url": "/stati",
	  "icon": "代理流程",
	  "children": [
		 {
			"id": "process_stati_home",
			"name": "统计首页",
			"url": "/home/GetHomeInfo",
			"icon": "首页",
		 },
		 {
			"id": "process_stati_report",
			"name": "报表统计",
			"url": "/stati/report",
			"icon": "明细管理",
		 },
		 {
			"id": "chart",
			"name": "数据展示",
			"url": "/stati/chart",
			"icon": "明细管理",
		 },
		 {
			"id": "oa-work",
			"name": "工作量统计",
			"url": "/stati/work",
			"icon": "明细管理",
		 },
		 {
			"id": "process_stati_overview",
			"name": "数据概览",
			"url": "/stati/overview",
			"icon": "明细管理",
		 },
		 {
			"id": "process_stati_distribution",
			"name": "分配统计",
			"url": "/stati/distribution_statistics",
			"icon": "分配统计",
		 },
		 {
			"id": "process_stati_processNode",
			"name": "运维操作统计",
			"url": "/stati/processNode",
			"icon": "明细管理",
		 },
		 { // add 2023-12-04
			"id": "process_report_all",
			"name": "运维工单报表",
			"url": "/report/all",
			"icon": "代理流程",
		 },
		 { // add 2023-12-15
			"id": "process_report_system",
			"name": "系统报表",
			"url": "/report/system",
			"icon": "代理流程",
		 },
		 { 
			"id": "temporary-permissions-page",
			"name": "临时权限流程统计",
			"url": "/temporaryTermissions",
			"icon": "明细管理",
		 },
	  ]
	},
	{
	  "id": "process_process",
	  "name": "流程管理",
	  "url": "/list",
	  "icon": "流程管理",
	  "children": [
		 {
			"id": "process_process_list",
			"name": "流程列表",
			"url": "/processList",
			"icon": "流程列表",
		 },
		 {
			"id": "process_process_record",
			"name": "分配记录",
			"url": "/processRecord",
			"icon": "分配记录",
		 },
		 {
			"id": "process_process_my",
			"name": "我的流程",
			"url": "/processMy",
			"icon": "我的流程",
		 },
		 {
			"id": "process_process_part",
			"name": "参与流程",
			"url": "/processParticipate",
			"icon": "参与流程",
		 },
		 {
			"id": "process_process_all",
			"name": "所有流程",
			"url": "/processAll",
			"icon": "所有流程",
		 },
		 {
			"id": "process_process_draft",
			"name": "草稿箱",
			"url": "/processDraft",
			"icon": "草稿箱",
		 }
	  ]
	},
	{
	  "id": "process_delegate",
	  "name": "代理流程",
	  "url": "/delegate",
	  "icon": "代理流程",
	  "children": [
		 {
			"id": "process_delegate_process",
			"name": "代理流程",
			"url": "/Mydelegate",
			"icon": "我的代理",
		 },
		 {
			"id": "process_delegate_entrust",
			"name": "代理委托",
			"url": "/proxyAll",
			"icon": "参与代理",
		 },
		 {
			"id": "process_delegate_approval",
			"name": "代理审批",
			"url": "/delegateList",
			"icon": "代理审批",
		 },
		 {
			"id": "process_delegate_user",
			"name": "代理用户",
			"url": "/proxyUser",
			"icon": "代理用户",
		 }
	  ]
	},
	{
	  "id": "process_approval",
	  "name": "审批管理",
	  "url": "/shenpi",
	  "icon": "审批管理",
	  "children": [
		 {
			"id": "process_approval_my",
			"name": "我的审批",
			"url": "/myTaskList",
			"icon": "我的审批",
		 },
		 {
			"id": "process_approval_carboncopy",
			"name": "我的抄送",
			"url": "/carbonCopy",
			"icon": "我的审批",
		 },
		 {
			"id": "process_approval_activity",
			"name": "活动任务",
			"url": "/activityTask",
			"icon": "活动任务",
		 },
		 {
			"id": "process_approval_withdraw",
			"name": "审批撤回",
			"url": "/myWithdraw",
			"icon": "活动任务",
		 },
		 {
			"id": "process_approval_score",
			"name": "流程评分",
			"url": "/shenpi/score",
			"icon": "审批管理",
		 }
	  ]
	// }, {
	// 	"id": "process_report",
	// 	"name": "运维工单报表",
	// 	"url": "/report",
	// 	"icon": "代理流程",
	// 	"children": [{
	// 			"id": "process_report_shenpi",
	// 			"name": "审批节点",
	// 			"url": "/report/shenpi",
	// 			"icon": "代理流程",
	// 		}, {
	// 			"id": "process_report_thismonth",
	// 			"name": "本月超时流程",
	// 			"url": "/report/thisMonth",
	// 			"icon": "代理流程",
	// 		}, {
	// 			"id": "process_report_lastmonth",
	// 			"name": "上月超时流程",
	// 			"url": "/report/lastMonth",
	// 			"icon": "代理流程",
	// 		}, {
	// 			"id": "process_report_tu",
	// 			"name": "报表图表",
	// 			"url": "/report/tu",
	// 			"icon": "代理流程",
	// 	},],
	}, {
		"id": "process_rollback",
		"name": "回滚管理",
		"url": "/rollback",
		"icon": "回滚管理",
		"children": [
		   {
			  "id": "process_backList",
			  "name": "回滚列表",
			  "url": "/backList",
			  "icon": "回滚列表",
		   },
		   {
			  "id": "process_myRollback",
			  "name": "我的回滚",
			  "url": "/myRollback",
			  "icon": "我的回滚",
		   },
		   {
			  "id": "process_backHistory",
			  "name": "回滚历史",
			  "url": "/backHistory",
			  "icon": "回滚历史",
		   },
		 
		//    {
		// 	"id": "process_rollbackStatistics",
		// 	"name": "回滚统计",
		// 	"url": "/rollbackStatistics",
		// 	"icon": "回滚统计",
		//  }
		]
	  },
	  {
		"id": "process_publish",
		"name": "发布管理",
		"url": "/publish",
		"icon": "流程管理",
		"children": [
		   {
			  "id": "process_myPublish",
			  "name": "我的发布",
			  "url": "/myPublish",
			  "icon": "流程管理",
		   },
		   {
			  "id": "process_PublishHistory",
			  "name": "发布历史",
			  "url": "/publishHistory",
			  "icon": "回滚历史",
		   },
		]
	  },
	{
	  "id": "process_model",
	  "name": "模型管理",
	  "url": "/ModelManager",
	  "icon": "模型管理",
	  "children": [
		 {
			"id": "process_model_list",
			"name": "模型列表",
			"url": "/ModelList",
			"icon": "模型列表",
		 },
		 {
			"id": "process_model_defend",
			"name": "模型维护",
			"url": "/ModelDefend",
			"icon": "模型维护",
		 },
		 {
			"id": "process_model_type",
			"name": "模型分类",
			"url": "/ModelType",
			"icon": "模型分类",
		 }
	  ]
	},
	{
	  "id": "process_notice",
	  "name": "消息通知",
	  "url": "/aotification/index",
	  "icon": "消息管理",
	},
	{
	  "id": "process_detail",
	  "name": "明细管理",
	  "url": "/detail",
	  "icon": "明细管理",
	  "children": [
		 {
			"id": "process_detail_serveronline",
			"name": "服务器上线",
			"url": "/onlineDetail",
			"icon": "上线明细",
		 },
		 {
			"id": "process_detail_serveroffline",
			"name": "服务器下线",
			"url": "/offlineDetail",
			"icon": "下线明细",
		 },
		 {
			"id": "process_detail_domainoffline",
			"name": "域名下线",
			"url": "/domain_offine_detail",
			"icon": "下线明细",
		 },
		 {
			"id": "process_detail_domainonline",
			"name": "域名上线",
			"url": "/domain_online_detail",
			"icon": "上线明细",
		 },
		 {
			"id": "process_detail_email",
			"name": "邮件外发",
			"url": "/home/email",
			"icon": "邮件外发申请记录",
		 },
		 {
			"id": "process_detail_port",
			"name": "端口映射",
			"url": "/home/portDetail",
			"icon": "端口映射明细",
		 },
		 {
			"id": "process_detail_communication",
			"name": "通讯工具",
			"url": "/home/communicationDetail",
			"icon": "通讯工具申请",
		 },
		 {
			"id": "process_detail_appdetail",
			"name": "应用发布",
			"url": "/appDetail",
			"icon": "应用明细",
		 },
		 {
			"id": "process_detail_worktime",
			"name": "工单耗时报表",
			"url": "/workTime",
			"icon": "参与代理",
		 }
	  ]
	},
	{
	  "id": "process_subsys",
	  "name": "子系统",
	  "url": "/subsys",
	  "icon": "流程管理",
	  "children": [
		 {
			"id": "process_subsys_domain",
			"name": "域名系统",
			"url": "/subsys/domain",
			"icon": "流程管理",
		 },
		 {
			"id": "process_subsys_dns",
			"name": "对抗系统",
			"url": "/subsys/dns",
			"icon": "流程管理",
		 }
	  ]
	},
	{
	  "id": "process_system",
	  "name": "系统管理",
	  "url": "/system",
	  "icon": "系统管理",
	  "children": [
		//  {
		// 	"id": "process_system_menu",
		// 	"name": "菜单管理",
		// 	"url": "/system",
		// 	"icon": "菜单管理",
		//  },
		 {
			"id": "process_system_role",
			"name": "角色管理",
			"url": "/admin/Role",
			"icon": "角色管理",
		 },
		 {
			"id": "process_system_buttom",
			"name": "按钮管理",
			"url": "/admin/buttom",
			"icon": "按钮管理",
		 },
		 {
			"id": "process_system_buttom_new",
			"name": "按钮管理测试",
			"url": "/admin/buttomlist",
			"icon": "按钮管理",
		 },
		 {
			"id": "process_system_countersign",
			"name": "会签管理",
			"url": "/admin/counterSign",
			"icon": "会签管理",
		 },
		 { // add 2023-05-16
			"id": "process_system_sensitivewords",
			"name": "敏感词管理",
			"url": "/admin/sensitiveWords",
			"icon": "明细管理",
		 },
		 {
			"id": "process_system_subsys",
			"name": "子系统管理",
			"url": "/admin/forwardlink",
			"icon": "子系统管理",
		 },
		 {
			"id": "process_system_log",
			"name": "操作日志",
			"url": "/admin/logging",
			"icon": "上线明细",
		 },
		 {
			"id": "process_system_config",
			"name": "流程配置",
			"url": "/admin/config",
			"icon": "系统管理",
		 },
		 {
			"id": "process_system_deploy",
			"name": "配置管理",
			"url": "/admin/deploy",
			"icon": "配置管理",
		 },
		 { // add 2023-12-15
			"id": "process_report_system_config",
			"name": "系统报表配置",
			"url": "/report/sysconf",
			"icon": "配置管理",
		 },
		 {
			"id": "process_domain_auto_config",
			"name": "域名购买参数",
			"url": "/admin/domainAutoConfig",
			"icon": "配置管理",
		 },
		 {
			  "id": "process_system_group",
			  "name": "用户组管理",
			  "url": "/admin/group",
			  "icon": "用户组管理",
		 },
		 {
			  "id": "process_system_dxception",
			  "name": "异常日志",
			  "url": "/admin/dxception_log",
			  "icon": "上线明细",
		 },
		 {
			  "id": "process_system_rolegroup",
			  "name": "角色组管理",
			  "url": "/admin/roleGroup",
			  "icon": "用户组管理",
		 },
		 {
			  "id": "process_system_messageTemplate",
			  "name": "消息模板",
			  "url": "/admin/messageTemplate",
			  "icon": "配置管理",
		 }
	]
}];
/**
 * 因为变更权限控制部分，所以对登录部分进行了调整
 * 因为之前权限相关完整系统内容较多
 * 所以在这里做一个融合模型
 * 2022-06-30
 */
let loginTools = {
	getLoginData(vueThis, bakFun) {
		const url =  vueThis.site.ssoAuth;
		console.log(url,'urlurlurl')
		vueThis.$get(url).then((res) => {
			if (res && res.data && res.data.rules) {
				let bak = {};
				bak.user = {
					id: res.user_id,
					name: res.username,
				}
				bak.organizes = res.organizes; // add 2024-02-19
				let bakButtons = res.data.rules.component;
				let buttons = [];
				for (let bKey in bakButtons) {
					if (bakButtons[bKey]) {
						buttons.push({
							code: bKey,
						});
					}
				}
				bak.buttons = buttons;
				let bakMenus = res.data.rules.page;

// bakMenus.process_stati_home = true;
// // bakMenus.process_stati_report = true;
// // bakMenus.process_stati_overview = true;
// bakMenus.process_stati_distribution = true;
// bakMenus.process_stati_processNode = true;
// bakMenus.process_process_list = true;
// bakMenus.process_process_record = true;
// // bakMenus.process_process_my = true;
// // bakMenus.process_process_part = true;
// bakMenus.process_process_all = true;
// bakMenus.process_process_draft = true;
// bakMenus.process_delegate_process = true;
// bakMenus.process_delegate_entrust = true;
// bakMenus.process_delegate_approval = true;
// bakMenus.process_delegate_user = true;
// bakMenus.process_approval_my = true;
// bakMenus.process_approval_carboncopy = true;
// bakMenus.process_approval_activity = true;
// bakMenus.process_approval_withdraw = true;
// bakMenus.process_approval_score = true;
// bakMenus.process_model_list = true;
// bakMenus.process_model_defend = true;
// bakMenus.process_model_type = true;
// bakMenus.process_notice = true;
// bakMenus.process_detail_serveronline = true;
// bakMenus.process_detail_serveroffline = true;
// bakMenus.process_detail_domainoffline = true;
// bakMenus.process_detail_domainonline = true;
// bakMenus.process_detail_email = true;
// bakMenus.process_detail_port = true;
// bakMenus.process_detail_communication = true;
// bakMenus.process_detail_appdetail = true;
// bakMenus.process_detail_worktime = true;
// bakMenus.process_subsys_domain = true;
// bakMenus.process_subsys_dns = true;
// bakMenus.process_system_menu = true;
// bakMenus.process_system_role = true;
// bakMenus.process_system_buttom = true;
// bakMenus.process_system_countersign = true;
// bakMenus.process_system_subsys = true;
// bakMenus.process_system_log = true;
// bakMenus.process_system_config = true;
// bakMenus.process_system_deploy = true;
// bakMenus.process_system_group = true;
// bakMenus.process_system_dxception = true;
// bakMenus.process_system_rolegroup = true;

				let menus = [];
				let aKey = bakMenus['all'] ? true : false;
				for (let mInd in baseMenus) {
					let mMenu = baseMenus[mInd];
					if (mMenu.children) {
						// 有下级的
						let mChr = [];
						for (let mcInd in mMenu.children) {
							let mcMenu = mMenu.children[mcInd];
							if (aKey || bakMenus[mcMenu.id]) {
								// 存在目标菜单
								mChr.push(mcMenu);
							}
						}
						if (mChr.length) {
							// 存在子项，注意，需要复制一份
							mMenu = JSON.parse(JSON.stringify(mMenu));
							mMenu.children = mChr;
							menus.push(mMenu);
						}
					} else {
						// 只有一层
						if (aKey || bakMenus[mMenu.id]) {
							// 存在目标菜单
							menus.push(mMenu);
						}
					}
				}
				bak.menus = menus;
				if (bakFun) {
					bakFun(bak);
				}
			} else {
				vueThis.$message({
					showClose: true,
					message: `授权返回数据异常，请重试或联系管理员 ...`,
					type: 'error'
				});
				if (bakFun) {
					bakFun();
				}
			}
		}).catch(()=>{
			vueThis.$message({
				showClose: true,
				message: `授权请求异常，请重试或联系管理员 ...`,
				type: 'error'
			});
			if (bakFun) {
				bakFun();
			}
		});
		// sessionStorage.removeItem("user");
		// sessionStorage.setItem("user", JSON.stringify(res.object));
		// this.reload();
		
		
      // authorization()
      //   .then(res => {
      //     console.log(res)
      //     // if (parseInt(res.status) === 401) {
      //     //   reject(new Error('token error'))
      //     // } else {
      //     resolve(res.data.rules.page)
      //     commit('SET_RULES', res.data.rules.component)
      //     commit('SET_NAME', res.username)
      //     commit('SET_USER_ID', res.user_id)
      //     commit(
      //       'SET_AVATAR',
      //       'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif'
      //     )
      //     // commit('setNickName', res.data.username)
      //     // }
      //   })
      //   .catch(error => {
      //     reject(error)
      //   })
		// bak.menus = menus;
		// return bak;
	}, // getLoginData
}

export function createLocalDemoLoginData() {
	return {
		user: {
			id: "local-demo",
			name: "本地演示用户",
		},
		organizes: [],
		buttons: [],
		menus: JSON.parse(JSON.stringify(baseMenus)),
	};
}

export default loginTools;
