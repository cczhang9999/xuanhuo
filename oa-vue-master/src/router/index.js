import Vue from "vue";
import Router from "vue-router";

Vue.use(Router);

/**
 * 简化router文件
 * @param  {[String]} path          定义路由路径
 * @param  {[String]} name          挂在文件路径
 * @param  {[String]} title         页面title
 * @param  {[String]} icon          路由icon
 * @param  {Object} [other={}]      路由其他参数
 * @param  {Array}  [children=[]]   嵌套路由配置
 * @return {Object}                 返回router可用obj
 */
function path(path, folder, name, title, other = {}, children = []) {
    let basePath;
    let menuPath;
    if (Array.isArray(path)) {
        basePath = path[0];
        menuPath = path[1];
    } else {
        basePath = path;
        menuPath = path;
    }
    return Object.assign(
        {
            path: basePath,
            name: name,
            meta: {
                title: title,
                menuPath: menuPath,
            },
            component: (resolve) => {
                if (process.env.NODE_ENV !== 'development' && process.env.NODE_ENV !== 'ceshi') {
                    // 正式环境
                    return require(["../components" + folder + name + ".vue"], resolve); // 因为页面卡住问题，还原 2022-07-20
                } else {
                    // 非正式环境
                    return import("../components" + folder + name + ".vue");
                }
            },
            children: children,
        },
        other
    );
}

export default new Router({
    mode: "history",
    routes: [
        path(
            "/",
            "/common/",
            "Home",
            "运维审批管理系统",
            {redirect: "/home/GetHomeInfo"},
            [
                /** 首页 */
                /**/path("/home/GetHomeInfo", "/page/Index/", "index", "首页"),

                /** 子系统 add 2022-03-01 */
                path('/subsys', '/page/SubSystem/', 'index', '子系统', {}, [
                    /**/path('/subsys/domain', '/page/SubSystem/', 'subBase', '域名系统'),
                    path('/subsys/dns', '/page/SubSystem/', 'subBase', '对抗系统'),
                ]),

                /** 流程管理 */
                path("/list", "/page/Process/", "index", "流程管理", {}, [
                    /**/path("/processList", "/page/Process/", "processList", "流程列表"),
                    /**/path("/processRecord", "/page/Process/", "record", "分配记录"),
                    /**/path("/processMy", "/page/Process/", "processMy", "我的流程"),
                    /**/path(
                        "/processParticipate",
                        "/page/Process/",
                        "processParticipate",
                        "参与流程"
                    ),
                    /**/path("/processAll", "/page/Process/", "processAll", "所有流程"),
                    /**/path("/processDrawer", "/page/Process/", "processDrawer", "流程详情"),
                    // path("/processDrawerForMessage", "/page/Process/", "processDrawerForMessage", "流程详情"),
                    /**/path("/processDraft", "/page/Process/", "processDraft", "流程草稿"),
                    /**/path("/drawer", "/page/Drawer/", "drawer", "流程发布"),
                    path("/temporaryTermissions", "/page/temporaryTermissions/", "index", "临时权限流程统计"),
                ]),

                /** 报表相关 */
                path('/report', '/page/Report/', 'index', '报表', {}, [
                    // path("/report/shenpi", "/page/Report/", "shenpiNode", "审批节点"),
                    // path("/report/thisMonth", "/page/Report/", "timeoutProcessThis", "本月超时流程"),
                    // path("/report/lastMonth", "/page/Report/", "timeoutProcessLast", "上月超时流程"),
                    // path("/report/tu", "/page/Report/", "tu", "报表图表"),
                    path("/report/all", "/page/Report/", "all", "运维工单报表"),
                    path("/report/system", "/page/Report/", "system", "系统报表"),
                    path("/report/sysconf", "/page/Report/", "systemConf", "系统报表配置"),
                ]), // 运维工单报表
                
                /** 代理流程 */
                path("/delegate", "/page/Proxy/", "index", "代理流程", {}, [
                    /**/path("/Mydelegate", "/page/Proxy/", "Mydelegate", "我的代理"),
                    /**/path("/delegateList", "/page/Proxy/", "delegateList", "代理审批"),
                    /**/path("/proxyUser", "/page/Proxy/", "proxyUser", "代理用户"),
                    /**/path("/proxyAll", "/page/Proxy/", "proxyAll", "参与代理"),
                ]),

                /** 审批管理 */
                path("/shenpi", "/page/Approval/", "index", "审批管理", {}, [
                    /**/path("/myTaskList", "/page/Approval/", "myTaskList", "我的审批"),
                    /**/path("/myWithdraw", "/page/Approval/", "myWithdraw", "审批撤回"),
                    /**/path("/carbonCopy", "/page/Approval/", "carbonCopy", "我的抄送"),
                    /**/path("/activityTask", "/page/Approval/", "activityTask", "活动任务"),
                    /**/path("/taskForm", "/page/Approval/", "taskForm", "审批详情"),
                    /**/path("/processApprove", "/page/Approval/Renew/", "processApprove", "流程审批"),
                    /**/path("/shenpi/score", "/page/Approval/", "processScore", "流程评分"),
                    path("/processPublish", "/page/Approval/Renew/", "processPublish", "流程发布"),
                    path("/processPublishDetail", "/page/Approval/Renew/", "processPublishDetail", "流程发布详情"),
                ]),
                /** 回滚管理 rollback */
                path("/rollback", "/page/Rollback/", "index", "回滚管理", {}, [
                    /**/path("/backList", "/page/Rollback/", "backList", "回滚列表"),
                    /**/path("/myRollback", "/page/Rollback/", "myRollback", "我的回滚"),
                    /**/path("/backHistory", "/page/Rollback/", "backHistory", "回滚历史"),
                    /**/path("/log_detail", "/page/Rollback/", "log_detail", "详情日志"),
                    /**/path("/rollbackStatistics", "/page/Rollback/", "rollbackStatistics", "回滚统计"),
                    /**/path("/processRollBack", "/page/Rollback/", "processRollBack", "回滚操作"),
                ]),
                 /** 发布管理 publish */
                 path("/publish", "/page/Publish/", "index", "发布管理", {}, [
                    /**/path("/myPublish", "/page/Publish/", "myPublish", "我的发布"),
                    /**/path("/publishHistory", "/page/Publish/", "publishHistory", "发布历史"),
                    /**/path("/publish_log_detail", "/page/Publish/", "publish_log_detail", "详情日志"),
                ]),
                /** 模型管理 */
                path("/ModelManager", "/page/Model/", "index", "模型管理", {}, [
                    // path("/ModelManager", "/page/Model/", "ModelManager", "模型管理"),
                    /**/path("/ModelList", "/page/Model/", "ModelList", "模型列表"),
                    /**/path("/ModelType", "/page/Model/", "ModelType", "模型分类"),
                    /**/path("/ModelDefend", "/page/Model/", "ModelDefend", "模型维护"),
                    /**/path(
                        "/NodeConfiguration",
                        "/page/Model/",
                        "NodeConfiguration",
                        "节点配置"
                    ),
                ]),

                /** 明细管理 */
                path("/detail", "/page/Detail/", "index", "明细管理", {}, [
                    /**/path("/onlineDetail", "/page/Detail/", "onlineDetail", "上线明细"),
                    /**/path("/offlineDetail", "/page/Detail/", "offlineDetail", "下线明细"),
                    /**/path("/domain_online_detail", "/page/Detail/", "domain_online_detail", "域名上线明细"),
                    /**/path("/domain_offine_detail", "/page/Detail/", "domain_offine_detail", "域名下线明细"),
                    /**/path("/appDetail", "/page/Detail/", "appDetail", "应用明细"),
                    /**/path("/progressQuery", "/page/Detail/", "progressQuery", "明细列表"),
                    /**/path("/workTime", "/page/Detail/", "workTime", "工单耗时报表"),
                ]),

                // /** 统计管理 add 2021-11-03 */
                // path("/detail", "/page/Detail/", "index", "统计管理", {}, [
                //     /*--*/path("/onlineDetail", "/page/Detail/", "onlineDetail", "上线明细"),
                //     /*--*/path("/offlineDetail", "/page/Detail/", "offlineDetail", "下线明细"),
                //     /*--*/path("/domain_online_detail", "/page/Detail/", "domain_online_detail", "域名上线明细"),
                //     /*--*/path("/domain_offine_detail", "/page/Detail/", "domain_offine_detail", "域名下线明细"),
                //     /*--*/path("/appDetail", "/page/Detail/", "appDetail", "应用明细"),
                //     /*--*/path("/progressQuery", "/page/Detail/", "progressQuery", "明细列表"), // (未见入口)
                //     /*--*/path("/workTime", "/page/Detail/", "workTime", "工单耗时报表"),
                // ]),

                /** 统计报表 */
                path("/stati", "/page/Statistics/", "index", "统计管理", {}, [
                    // path("/static/workTime", "/page/Statistics/", "workTime", "工单耗时表"),
                    /**/path("/stati/overview", "/page/Statistics/", "dataOverview", "数据概览"),
                    /**/path("/stati/report", "/page/Statistics/", "reportStatistics", "报表统计"),
                    /**/path("/stati/workOrder", "/page/Statistics/", "workOrderStatistics", "运维工单统计"), // (未见入口)
                    /**/path("/stati/distribution_statistics", "/page/Statistics/", "distribution_statistics", "分配统计"),
                    /**/path("/stati/processNode", "/page/Statistics/", "process_node_stati", "运维操作统计"), // add 2022-06-14
                    /**/path("/stati/chart", "/page/chart/", "index", "数据展示"), // add 2022-06-14
                    /**/path("/stati/work", "/page/work/", "index", "工作量统计"), // add 2025-03-18
                ]),

                /** 系统管理  Forward link */
                path("/system", "/page/System/", "index", "系统管理", {}, [
                    /**/path("/admin/config", "/page/System/", "config", "流程配置"),
                    /**/path("/System", "/page/System/", "menu", "菜单管理"),
                    /**/path("/admin/deploy", "/page/System/", "deploy", "配置管理"),
                    path("/admin/domainAutoConfig", "/page/System/", "autoBuyConfParamConfig", "域名购买参数"), // 域名自动购买及自动配置流程参数配置 2023-07-01
                    /**/path("/admin/forwardlink", "/page/System/", "forwardlink", "子系统管理"),
                    /**/path("/admin/roleGroup", "/page/System/", "roleGroup", "角色组管理"),
                    /**/path("/admin/Role", "/page/System/", "role", "角色管理"),
                    // 新页面
                    /**/path("/admin/buttom", "/page/System/", "buttom", "按钮管理"),
                    /**/path("/admin/group", "/page/System/", "group", "用户组管理"),
                    /**/path("/admin/logging", "/page/System/", "logging", "操作日志"),
                    /**/path("/admin/dxception_log", "/page/System/", "dxception_log", "异常操作日志"),
                    /**/path(
                        "/admin/counterSign",
                        "/page/System/",
                        "counterSign",
                        "会签管理"
                    ),
                    /**/path("/admin/sensitiveWords", "/page/System/", "sensitiveWords", "敏感词管理"), // 2023-05-16
                    /**/path("/admin/messageTemplate", "/page/System/", "messageTemplate", "消息模板"),
                ]),

                /** 消息信息  Forward link */
                /**/path("/aotification/index", "/page/Notification/", "aotification", "消息信息"),

                /** 端口映射明细 */
                /**/path("/home/portDetail", "/page/Port/", "portDetail", "端口映射明细"),

                /** 通讯工具申请 */
                /**/path(
                    "/home/communicationDetail",
                    "/page/Tool/",
                    "communicationDetail",
                    "通讯工具申请"
                ),

                /** 用户组定制 */
                /**/path("/home/userMade", "/page/Group/", "userMade", "用户组定制"),

                /** 邮件外发申请 */
                /**/path("/home/email", "/page/E-mail/", "email", "邮件外发申请"),

                /** 错误页面 */
                path("/404", "/page/Error/", "404", "404"),
                path("/403", "/page/Error/", "403", "403"),
            ]
        ),
        path("*", "", "", "", {redirect: "/404"}),
    ],
});
