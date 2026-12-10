import Vue from "vue";
import axios from "axios";
import qs from "qs";
import {
  Message
} from 'element-ui'
import { mergeCommonFieldsIntoStartParams } from '@/components/page/Drawer/commonProcessFields';

axios.defaults.timeout = 50000; //超时响应
//  axios.defaults.headers.post['Content-Type'] = 'application/json';
// Vue.prototype.baseURL = 'https://c.zfit999.com';
// Vue.prototype.angularUrl = "http://172.18.15.94:8082/"
// Vue.prototype.angularUrl = "http://172.18.15.95:8082/"
// Vue.prototype.angularUrl = "http://flow.itcom888.com/ang/"
// Vue.prototype.baseURL = 'http://flow.itcom888.com/api';
// Vue.prototype.JumpURL = 'http://flow.itcom888.com';
// Vue.prototype.baseURL = 'http://172.18.15.95:8080';

Vue.prototype.interiorURL = "";
Vue.prototype.S_CODE = 0;
Vue.prototype.inside = {
    Login: "/login/validate",
    Logout: "/api/Login/Logout",
};
Vue.prototype.site = {
    publishCancel:'/task/publish/cancel',
    zfServerOnlineUpdate:'/zfServerOnline/update',
    hybridCloudDepartmentList:"/v2/hybridCloud/departmentList",
    hybridCloudIpsList:"/v2/hybridCloud/ipsList",
    hybridCloudProgramList:"/v2/hybridCloud/programList",
    hybridCloudScriptList:"/v2/hybridCloud/scriptList",
    hybridCloudTemplates:"/v2/hybridCloud/templates",
    hybridCloudCheck:'/v2/hybridCloud/check',
    findRota: "/rotaChange/findRota",
    findAppPerStatus:'/appPer/findAppPerStatus',
    ////// Token: "/oauth/token", //token
    /**/index: "/index", //获取首页数据接口
    ssoAuth: '/api/sso/v2/auth', // 2022-06-30 改为统一sso权限接口数据，仅针对获得权限，且是sso地址前缀
    // ssoAuth: '/api/sso/v2/auth', // 2022-06-30 改为统一sso权限接口数据，仅针对获得权限，且是sso地址前缀
    /**/offlineSaven: "/server/offline/saven", //首页服务器列表
    /**/updateOfflineResourceStatus: "/server/offline/updateOfflineResourceStatus", //修改服务器列表状态
    //  Login:'/login/validate',   //后台登陆
    Logout: "/api/sso/v2/logout/", //退出 2024-06-28
    //  GetHomeInfo:'/api/Home/GetHomeInfo',  //获取首页展示信息
    /**/GetUsers: "/permission/list", //查询菜单列表
    /**/addMenu: "/permission/add", //新增菜单
    /**/removeMenu: "/permission/delete", //删除菜单
    /**/updateMenu: "/permission/update", // 更新菜单接口

    /**/getUserConf: '/user/getConfig/', // get，得到用户配置 2022-06-15
    /**/putUserConf: '/user/updateConfig/', // post，保存用户配置 2022-06-15

    /**/roleList: "/role/pageList", //角色列表接口
    ////// roleListAll: "/role/list", //全部角色列表接口
    /**/roleAdd: "/role/add", //新增角色接口
    /**/roleDelete: "/role/delete", //删除角色接口
    /**/roleCopy: "/role/copy", //克隆角色
    /**/allocatePermission: "/role/allocatePermission", //给角色分配权限接口
    /**/roleupdate: "/role/update", //更新角色接口
    /**/allocateUser: "/role/allocateUser", //给角色添加用户接口
    /**/progressPermission: "/role/allocateProcessToRole", //给角色添加流程权限

    /**/addRoleGroup: "/role/addRoleGroup", // 添加角色组
    /**/roleGroupList: "/roleGroup/list", // 获取所有角色组
    role: { // add 2021-10-09
        /**/batchImport: '/role/batchAddUsersToRole/', // 批量导入用户 add 2021-10-09
        /**/groupBatchImport: '/roleGroup/batchAddUserToRoleGroup/', // {gid} 角色组批量添加用户 add 2021-10-10
        /**/allGroup: '/roleGroup/listForSelect', // 得到所有用户组 add 2021-10-10
        /**/importGroupPre: '/group/importByRoleGroup/', // 导入用户组请求前缀 /{gid}/{rGid}gid:用户组id；rGid：角色组id； add 2021-10-10
        /**/usersgroupBatchImport: '/group/batchAddUsersToGroup', // 项目用户组批量添加用户 add 2021-11-02
        /**/cloneUserGroup: '/group/copyUserGroup', // 克隆人员 参数 copyUserId：被克隆人员id   userId：克隆人员id add 2021-12-04
        /**/copyUserRole: '/role/copyUserRole', // 克隆校色 参数 copyUserId：被克隆人员id   userId：克隆人员id add 2021-12-04
    }, // role
    static: { // 统计报表相关 2021-10-24
        /**/workTime: '/statisticsReport/workOrderTimeOut', // 工单耗时统计 2021-10-24
        /**/importWorkTime: '/statisticsReport/workOrderTimeOutExcel', // 工单耗时统计导出 2021-10-24
        /**/reportOverview: '/statisticsReport/publishReportOverview', // 发布系统报表概览 2021-11-03
        /**/getProjects: '/statisticsReport/getPublishReportAllProject', // 获取发布系统报表所有的项目 2021-11-03
        /**/envReport: '/statisticsReport/publishReportByEnv', // 按环境统计报表 2021-11-03
        /**/projectReport: '/statisticsReport/publishReportByProject', // 按项目统计报表 2021-11-03
        /**/envImportReport: '/statisticsReport/publishReportByEnvExcel', // 按环境统计报表导出 2021-11-03
        /**/projectImportReport: '/statisticsReport/publishReportByProjectExcel', // 按项目统计报表导出 2021-11-03
        /**/workOrderReport: '/statistics/workOrderReport',//运维工单统计报表2022-04-13
        /**/workloadStatistics: '/statisticsReport/workloadStatistics',//运维工单统计工作量2025-03-18
            workSaveStatistics:'/workloadGroup/saveWorkload',
            workGetStatistics:'/workloadGroup/getWorkload',
            workEditStatistics:'/workloadGroup/updateWorkload',
            workdelStatistics:'/workloadGroup/delWorkload',
            workexportStatistics:'/statisticsReport/exportExcel',
        // 流程节点统计相关
        /**/processNodeTree: '/model/statisticNodeTree', // get，得到配置 2022-06-14
        /**/processNodeConf: '/model/statisticNodeConfig', // post，进行配置设置 2022-06-14
        /**/processOperator: '/statistics/processNode/operator', // get，得到流程操作数据列表 2022-06-14
        /**/processUserOperator: '/statistics/processNode/operatorDetails', // get，得到用户流程操作列表 2022-06-15

         /**/envRollbackReport: '/rollback/publishReportByEnv', // 按环境统计报表 2022-09-3
        /**/projectRollbackReport: '/rollback/publishReportByProject', // 按项目统计报表2022-09-3
        /**/categoryRollbackReport: '/rollback/publishReportByCategory', // 按分类统计报表 2022-09-3
        /**/categoryRollbackImportReport: '/rollback/publishReportByCategoryExcel', // 按环境统计报表导出 2022-09-3
        /**/envRollbackImportReport: '/rollback/publishReportByEnvExcel', // 按环境统计报表导出 2022-09-3
        /**/projectRollbackImportReport: '/rollback/publishReportByProjectExcel', // 按项目统计报表导出 2022-09-3
        /**/publishReportDetail: '/rollback/publishReportDetail', // get，获取详情 2022-09-3
    }, // static
    operateTypeStatic:{
        /**/addExcelTemplate: '/operateType/excel/template', // 导出模板
        /**/exportExcelData: '/operateType/excel/export',   // 导出数据
        /**/importExcelData: '/operateType/excel/import',   // 数据导入
    },
    process: { // 流程相关 2021-10-24
        /**/edit: '/process/edit', // 内容再编辑请求 2021-12-20
        /**/lockProcess: '/process/lockTask/', // 锁上还能被编辑的流程 2021-12-20
        // unlockProcess: '/process/unLockTask/', // 解锁不能被编辑的流程 2021-12-20
        /**/score: '/process/score/page', // 流程评分列表 2021-10-24
        /**/toScore: '/process/score', // 进行评分请求 2021-10-24
        /**/processList: '/process/list/pageNew', // 条件查询 2021-10-29
        /**/processImport: '/process/export/excel', // 条件导出 2021-10-29
        ////// multiUpload: '/file/multiNetFile', // 新版文件上传 2021-10-31
        /**/multiUploadNew: '/file/uploadBase', // 新版文件上传 haaland版本 2021-10-31
        // -----
        ////// domainProjectList: '/baseInfo/code?code=domainProject', // 获得项目组选项列表 2021-11-09
        /**/processRecord:"/process/list/allocateRecord",  // 分配记录
        /**/processRecordExcelExport:"/process/list/allocateRecordExcel",  // 分配记录excel导出
        /**/allocateReport: '/process/list/allocateReport', // 分配统计
        /**/downloadTemp: '/batch/downloadTemplate/', // 下载模板 /{type} 2022-04-28
        ////// uploadTemp: '/batch/uploadIdc/', // 上传模板 /{type} 2022-04-28
        directProcess: '/task/publish/releaseJob', // 直接进行应用发布 2022-07-15
        publishedRelase: '/task/publish/history/', // 发布历史结果 2022-07-15
        processTask: '/task/publish/taskInfo', // 流程发布任务状态获取  2022-07-16
        proecssTerminate: `/task/publish/terminateJob/`, // 流程发布终止 2022-07-18
        overProcess: '/actCopyTask/endRunProcessInstance', // 结束流程 2022-08-09
    }, // process

    myProcess: { // 我的流程 2021-12-19
        /**/validEdit: '/process/showEdit/', // 是否可编辑验证 2021-12-19
    }, // myProcess


    /**/groupAdd: "/group/add", // /group/add新增用户组接口
    /**/groupAddClone: "/group/addClone", // 复制用户组
    /**/groupDelete: "/group/delete", // /group/delete/{id}删除用户组接口
    /**/groupList: "/group/list", // /group/list用户组列表接口
    /**/groupPageList: "/group/pageList", // /group/pageList用户组列表接口
    /**/groupUpdate: "/group/update", // /group/update 更新用户组接口

    ////// userAdd: "/user/add", //新增用户接口
    ////// userAllocateRole: "/user/allocateRole", //给用户分配角色 2022-06-27 认为作废
    ////// userDelete: "/user/delete", //删除用户接口
     userGet: "/user/get", //获取用户详情接口
    /**/userAllList: "/user/list", //全部用户列表接口
    ////// userList: "/user/pageList", //用户列表接口
    /**/userupdate: "/user/update", //更新用户接口
    ////// userchangePassword: "/user/changePassword", //修改密码
    ////// userAllocateGroup: "/user/allocateGroup", //给用户分配审批组
    ////// userreset: "/user/reset", //重置密码

    /**/buttonAdd: "/button/add", //新增按钮接口
    /**/buttonDelete: "/button/delete", //删除按钮接口
    /**/buttonList: "/button/list", //按钮列表接口
    /**/buttonPageList: "/button/pageList", //按钮列表分页接口
    /**/buttonUpdate: "/button/update", //更新按钮接口
    /**/allocateButton: "/role/allocateButton", //给角色分配按钮接口

    /**/counterSignAdd: "/counterSign/add", //新增会签
    /**/counterSignAllocateGroup: "/counterSign/allocateGroup", //给会签分配组
    /**/counterSignDelete: "/counterSign/delete", //删除会签接口
    /**/counterSignOList: "/counterSign/pageList", //会签列表接口
    /**/counterSignUpdate: "/counterSign/update", //编辑会签接口

    sensword: { // 敏感词 2023-05-16
        list: '/sensitiveWords/pageList', // get 列表
        add: '/sensitiveWords/addWords', // post 新增
        upd: '/sensitiveWords/update', // post 修改
        del: '/sensitiveWords/delete/', // delete 删除+{id}
        info: '/sensitiveWords/details', // post 详情
    }, //
    msgTemplate: { // 消息模板
        list: '/messageTemplate/pageList',
        add: '/messageTemplate/add',
        upd: '/messageTemplate/update',
        del: '/messageTemplate/delete/',
        detail: '/messageTemplate/detail/',
        preview: '/messageTemplate/preview/',
    }, 

    ////// modelList: "/model/pageList", //模型列表接口(分页)
    /**/modelListn: "/model/all", //模型列表所有接口 2022-09-26新增
    /**/modelList: "/model/list", //模型列表接口(分页)
    ////// modelUpdate: "/model/update", //更新模型接口
    /**/modelDeploy: "/model/deploy", //部署模型接口
    /**/modelDelete: "/model/delete", //删除模型接口
    /**/modelCreate: "/model/create", //创建模型接口
    /**/processList: "/process/listPage", //流程定义列表接口
    /**/keyList: "/process/list", //流程定义
    ////// roleProgress: "/process/list", //根据角色ID获取流程定义列表
    /**/mine: "/process/list/mine", //我的流程
    /**/involved: "/process/list/involved", //参与流程
    ////// processModel: "/process/model", //获取流程定义接口
    ////// modelPng: "/model/png", //查看模型图片接口
    /**/importModel: "/model/importModel", //导入模型
    /**/exportModel: "/model/exportModel", //导出模型

    model: { // 模型相关 2021-10-25
        /**/exportNode: '/model/exportUserTask/', // 导出节点 2021-10-25
        /**/importNode: '/model/importUserTask/', // 导入节点 2021-10-25
    },

    // processStart: "/task/start", //启动流程
    /**/processFormData: "/process/formData", //获取启动表单属性
    /**/taskStart: "/task/start", //启动流程
    /**/expectCompleteTime: "/task/expectCompleteTime", //接单人提交预期完成时间
    /**/expectCompleteTimeList: "/task/expectCompleteTime/list", //流程节点预期完成时间列表
    /**/processPng: "/process/png", //获取流程图片
    /**/highlightPng: "/process/highlight", //获取流程高亮图片
    /**/processDetail: "/process/detail", //流程操作详情
    /**/processlistPage: "/process/list/page", //所有审批
    /**/getParamsData:"/appPer/appPerList",
    /**/taskExecute: "/task/execute", //审核任务
    /**/taskForm: "/task/form", //审核表单属性
    /**/taskList: "/task/list", //获取指派给我的任务和我能申领的任务
    /**/taskCurrent: "/task/runtime/list", //获取当前所有活动中的任务

    /**/taskLock: "/task/lock", // 锁定当前审核任务
    /**/taskUnlock: "/task/unlock", // 解锁当前审核任务

    /**/taskHistory: "/task/history", //审批历史
    /**/undertake: "/process/undertake", //获取当前任务审批人列表

    /**/groupallocateUser: "/group/allocateUser", //给用户组添加用户接口

    /**/terminate: "/process/terminate", //结束流程 procInstId
    /**/delTerminate: "/process/delProcess", //结束流程 procInstId


    /**/processFlow: "/model/flow", //{id}获取启动表单属性
    /**/formadd: "/form/add", //新增表单接口
    /**/formPageList: "/form", //表单列表接口

    ////// downloadTemplate: "/batch/downloadTemplate", //模板下载
    /**/machineOffline: "/batch/machineOffline", //服务器下线批量导入
    /**/machineOnline: "/batch/machineOnline", //服务器上线批量导入
    /**/onlineService: "/batch/onlineService", //服务器上线初始化批量导入
    /**/domainOnline: "/batch/domainOnline", //域名上线初始化批量导入
    /**/serverValidate: "/server/validate", //服务器上线初始化批量导入校验器


    ////// applyStatistics: "/statistics/apply/process", //流程申请统计
    ////// categoryStatistics: "/statistics/category/process", //流程分类申请统计
    /**/multiStatistics: "/statistics/category/process/multi", //流程分类申请统计
    ////// baowangStatistics: "/release/statistics/baowang", //应用上线统计接口
    ////// yaboStatistics: "/release/statistics/yabo", //应用上线统计接口
    ////// serverOnlineStatistics: "/server/online/statistics", //上线机器统计
    ////// serverOfflineStatistics: "/server/offline/statistics", //上线机器统计
    /**/appReleaseDetails: "/release/pageList", //应用发布明细


    /**/monthdayStatistics: "/statistics/category/process/monthday", // 流程分类统计数据
    /**/serverStatistics: "/server/offlineAndOnline/statistics", // 服务器上下线统计数据
    /**/domainStatistics: "/statistics/domainOfflineAndOnline/process", // 服务器上下线统计数据
    /**/processStatistics: "/statistics/various/process", // 用户信息统计数据
    /**/quarterlyStatistics: "/statistics/quarterCompletion", // 季节工单完成率


    /**/addDraftProcess: "/draft/add", //流程草稿保存接口
    /**/deleteDraftProcess: "/draft/delete", //流程草稿删除接口
    /**/pageListDraftProcess: "/draft/pageList", //流程草稿列表接口
    ////// updateDraftProcess: "/draft/update", //流程草稿修改接口

    /**/serverOnlinePageList: "/server/online/pageList", //上线机器分页列表接口
    /**/serverOfflinePageList: "/server/offline/pageList", //下线机器分页列表接口
    /**/progressKey: "/process/searchProcesses", //查询流程


    /* */ ipWhiteAdd:'/ipAddWhite/list',//ip 加白
    /* */ ipAddWhiteFileUrl:'/ipAddWhite/fileUrl',//ip 加白
    /* */ ipAddWhiteGetPushApps:'/ipAddWhite/getPushApps',//ip 加白
    /* */ ipAddGetProjectMapping:'/ipAddWhite/getProjectMapping',//ip 加白
    /* */ ipAddWhiteGetResult:'/ipAddWhite/getResult',//ip 成功与否
    /* */ ipAddWhiteGetGitLabFile:'/ipAddWhite/getGitLabFile',//ip 文件ips


    

    /* */ domainOnline:'/releaseTimes/getDomainOnlineCount',//域名上线展示
    /* */ domainOffline:'/releaseTimes/getDomainOfflineCount',//域名下线展示
    /* */ releaseTimesCount:'/releaseTimes/count',//每月发版次数
          appCountStatistics:'/appPer/appCountStatistics',//临时权限流程统计

    /* */ serverOnline:'/releaseTimes/getServerOnlineCount',//服务器上线展示
    /* */ serverOffline:'/releaseTimes/getServerOfflineCount',//服务器下线展示



    ////// fileupload: "/file/upload", //单文件上传
    /**/multiUpload: "/file/multiUpload", //多文件上传
    /**/filedownload: "/file/download", //文件下载

    /**/delegateUser: "/process/delegateUser", //设置当前流程代理人
    /**/delegateTask: "/task/delegate/list", //代理任务列表
    /**/delegateList: "/process/delegate/list", //获取我的代理流程

    /**/proxyAll: "/process/delegate/all", //获取参与代理列表
    /**/proxyAdd: "/delegate/add", //新增代理用户记录
    /**/proxyDelete: "/delegate/delete", //删除委托代理记录
    /**/proxyList: "/delegate/pageList", //获取代理用户列表
    /**/proxyUpdate: "/delegate/update", //更新委托代理记录

    ////// dayLog: "/actLog/modify", //编辑日志

    /**/deployList: "/configuration/pageList", //配置列表接口
    /**/operateType: "/operateType/pageList", //转发链接列表接口
    /**/addDeploy: "/configuration/add", //添加配置
    /**/deleteDeploy: "/configuration/delete", //删除配置
    /**/updateDeploy: "/configuration/update", //更新配置接口
    /**/operateTypeUpdate: "/operateType/update", //更新转发链接
    /**/operateTypeAdd: "/operateType/add", //添加转发链接
    /**/operateTypeDelete: "/operateType/delete/", //添加转发链接

    /**/portList: "/portMapping/pageList", //端口映射列表
    /**/addPort: "/portMapping/add", //新增端口映射
    /**/deletePort: "/portMapping/delete/", //删除端口映射
    /**/updatePort: "/portMapping/update", //更新端口映射

    /**/communicationList: "/communication/pageList", //通讯工具申请列表
    /**/deleteCommunication: "/communication/delete", //删除工具申请记录
    /**/addCommunication: "/communication/add", //新增通讯工具
    /**/editCommunication: "/communication/update", //更新通讯工具

    /**/notificationPageList: "/approval/msg/pageList",
    /**/notificationDeleteBath: "/approval/msg/remove",
    /**/notificationDeleteAll: "/approval/msg/removeAll",
    /**/notificationIgnoreBath: "/approval/msg/ignore",
    /**/notificationIgnoreAll: "/approval/msg/ignoreAll",

    /**/userSearch: "/user/search",
    /**/userUpdate: "/user/update", //用户资料修改

    /**/addCustomAssignee: "/customAssignee/add", //新增流程审批用户组
    /**/deleteCustomAssignee: "/customAssignee/delete", //删除流程审批用户组
    /**/customAssigneeList: "/customAssignee/pageList", //流程审批用户组列表
    /**/updateCustomAssignee: "/customAssignee/update", //更新流程审批用户组

    ////// privateFromConfig: "/rds/api/ecs/order/config/",

    ////// privatePrice: "/rds/api/ecs/order/price/",

    ////// privateOrder: "/rds/api/ecs/order/",

    /**/modalTypeList: "/modelCategory/list", //模型分类列表
    /**/addModalType: "/modelCategory/add", // 添加模型类型
    /**/deleteModalType: "/modelCategory/delete/", // 删除模型类型
    /**/editModalType: "/modelCategory/modify", // 修改模型类型

    /**/modalList: "/modelCategoryRelation/list", //模型-模型分类列表
    /**/editModal: "/modelCategoryRelation/modify", //修改模型所属分类

    /**/emailList: "/emailSendOutRecord/list", // 邮件外发申请记录列表
    ////// emailSearch: "/emailSendOutRecord/search", //邮件外发申请记录查询

    ////// safeAreaList: "/baseInfo/code", // 获取流程配置信息
    /**/roleGroupAdd: "/roleGroup/add", // 角色组添加
    /**/roleGroupAddUser: "/roleGroup/addRoleGropuUser", // 角色添加
    /**/roleGroupPageList: "/roleGroup/pageList", // 角色组查询
    /**/roleGroupUpdate: "/roleGroup/update", // 角色组编辑
    /**/roleGroupDelete: "/roleGroup/delete", // 角色组删除

    /**/basicConfigAdd: "/baseInfo/add", //新增配置
    /**/basicConfigCode: "/baseInfo/code", //根据code获取基础信息
    /**/basicConfigDelete: "/baseInfo/delete", //删除基础信息配置
    /**/basicConfigList: "/baseInfo/list", //获取基础信息
    /**/basicConfigUpdate: "/baseInfo/update", //更新基础信息

    //outNetWhiteningTemplate: "/batch/downloadTemplate/outNetWhitening", // 下载出网加白模板
    //intNetWhiteningTemplate: "/batch/downloadTemplate/intNetWhitening", // 下载进网加白模板
    //intranetThroughTemplate: "/batch/downloadTemplate/intranetThrough", // 下载内网网段打通模板
    //networkApplyTemplate: "/batch/downloadTemplate/networkApply",    // 下载访问公网申请模板
    //portMappingTemplate: "/batch/downloadTemplate/portMapping",    // 下载端口映射模板
    //exportMappingTemplate: "/batch/downloadTemplate/exportMapping",    // 下载出口映射模板

    ////// ImportOutNetWhitening: "/batch/outNetWhitening", // 导入出网加白模板
    ////// ImportIntNetWhitening: "/batch/intNetWhitening", // 导入进网加白模板
    ////// ImportIntranetThrough: "/batch/intranetThrough", // 导入内网网段打通模板
    ////// ImportNetworkApply: "/batch/networkApply", // 导入访问公网申请模板
    ////// ImportPortMapping:"/batch/portMapping", //导入端口映射模板
    ////// ImportExportMapping:"/batch/exportMapping", //导入出口映射模板

    ////// ImportUpload: "/batch/upload", //上传模板公共接口
    ImportUploadIdc: "/batch/uploadIdc", //IDC上传模板接口
    ImportDownIdc: "/batch/downloadIdc", //IDC下载模板接口

    // applicationStandardFront: "/publish2/v2/jks_job2/",
    // applicationStandardRear: "/publish2/v2/same_pro_job/",
    // applicationProject: "/publish2/v2/project/",
    /**/applicationJump: "/task/publish/getPublishProjectName", //BW应用审批-运维操作-发布跳转到发布系统

    /**/getConfiguration: "/configuration/api", // 获取内网接口
    /**/getConfigurationPost: "/configuration/queryThirdApi", // 获取内网接口

    /**/dowServiceOffExcel: "/batch/get/serviceOfflineExcel", // 服务器下线明细导出
    /**/dowServiceOnlExcel: "/batch/get/serverOnlineExcel", // 服务器上线明细导出

    ////// domainOnlExcel: "/domainOffline/pageList", // 域名下线明细
    /**/dowDomOnlExcel: "/batch/get/domainOfflineExcel", // 域名下线明细导出
    /**/domainOffMonthday_P: "/domainOffline/project/monthday", // 域名下线分析图表-项目
    /**/domainOffMonthday_T: "/domainOffline/taggroup/monthday", // 域名下线分析图表-标签分组
    /**/domainOffMonthday_Tag: "/domainOffline/tag/monthday", // 域名下线分析图表-标签

    /**/domainOfflineDetail: "/domainOffline/pageList", //域名下线明细
    /**/domainOnlineDetail: "/domainOnline/pageList", //域名上线明细
    /**/domainOnlineExcel: "/batch/get/domainOnlineExcel", //域名上线明细导出

    /**/systemLog: "/operationLog/pageList", //操作日志

    ////// server_upload_template: "/batch/uploadIdc/9", //服务器上线明细上传模板
    ////// server_download_template: "/batch/downloadIdc/9", //服务器上线明细下载模板
    /**/server_upload_batch_template: "/server/online/import", //服务器上线明细导入模板

    /**/carbon_copy: "/actCopyTask/list", // 抄送任务
    /**/have_read: "/actCopyTask/modifyRead", // 抄送任务是否已读

    /**/historic_task: "/callBackPeocess/historicTask", //获取可驳回节点列表
    /**/cbtask_to_any: "/callBackPeocess/cbTaskToAny",  //流程驳回

    /**/voluntarily_end: "/actCopyTask/endRunProcessInstance", //申请人主动结束流程

    /**/alreadyApprove_list: "/callBackPeocess/alreadyApprove", //审批撤回列表
    /**/cbTaskTo_return: "/callBackPeocess/cbTaskTo", //提交审批撤回

    ////// getModelList: "/model/list", //获取所有流程名称
    /**/excePageList: "/operationLog/excePageList", //异常操作日志
    /**
     * 子系统相关
     */
    subSys: { // 子系统相关 2022-03-04
        /**/processLastId: '/process/getSubSysLatestId', // 查询子流程流程最新ID
        /**/processOperates: '/subSysOperate/getByProcessInstanceId', // 根据流程ID获取操作列表
        /**/getProcessTitle: '/subSysOperate/getProcessTitle', // 根据子系统类型获取标题
    },
    rollbacklist:"/rollback/list",// 回滚列表
    rollbackMyList:"/rollback/myList",// 我的回滚
    rollbackhistoryList:"/rollback/history/list",// 回滚历史
    rollbackhistoryProject:"/rollback/history/project",// 查询项目
    rollbackhistoryGroup:"/rollback/history/group",// 回滚分组
    rollbackDetailList:"/rollback/detailList",// 回滚详情列表
    rollbackDetailLog:"/rollback/queryDetailLog",// 回滚日志
    rollbacktaskInfo:"/rollback/taskInfo",// 流程ID回滚与项目查询应用信息
    rollbackreleaseJob: '/rollback/releaseJob', // 直接进行应用回滚 2022-08-8
    rollbackProjectName: '/rollback/getPublishProjectName', // 直接进行应用回滚 2022-08-8
    
    domainOfflineCheck: '/domainOffline/checkList',// 域名下线校验 2022-08-29
   
    publish:{// 发布管理 2022-09-14
        publishHisitory:"/publish/hisitory/pageOa",// 发布历史 type：0-所有，1-我的发布
        publishDetail:"/publish/hisitory/buildDetail",// 发布详情
        publishDetailLog:"/publish/hisitory/releaseLog",// 发布日志
    },

    domainConf: { // 域名系统相关 2023-07-01
        projects: '/gitlabConfig/projectList', // get 配置用项目列表 2023-07-01
        list: '/gitlabConfig/pageList', // get 配置列表 2023-07-01
        add: '/gitlabConfig/addConfig', // post 新增配置 2023-07-01
        upd: '/gitlabConfig/update', // post 修改配置，id在参数中 2023-07-01
        del: '/gitlabConfig/delete/', // post 删除配置，id在url中 2023-07-01
    }, // domain

    report: { // 报表相关 2023-12-01
        shenpi: '/orderStatistics/getAuditNodeStatistics', // 审批节点用时统计
        thisMonth: '/orderStatistics/getOverTimeList/month', // 本月超时流程
        lastMonth: '/orderStatistics/getOverTimeList/lastMonth', // 上月超时流程
        tuAll: '/orderStatistics/getCategoryStatistics/all', // 统计图表全部
    }, // report

    sysReport: { // 系统报表相关 2023-12-15
        confList: '/reportParamConfig/all', // 报表指标配置列表
        confAdd: '/reportParamConfig/add', // 新增报表指标配置
        confUpd: '/reportParamConfig/update', // 修改报表指标配置
        confDel: '/reportParamConfig/delete/', // 删除报表指标配置
        reportYears: '/systemParamStatistics/getYear', // 获取年份
        monthData: '/systemParamStatistics/systemCurrentMonthData', // 各系统当前月数据指标
        historyData: '/systemParamStatistics/systemHistoryData', // 各系统历史指标
        hisUpd: '/systemParamStatistics/dataCorrect', // 历史数据修正
    }, // sysReport

};


const ws = (document.location.protocol === 'https:') ? 'wss' : 'ws'
let theDomain = Vue.prototype.baseURL;
// let wsName = 'apiws';
let wsName = 'ws';
let theDomain1 = Vue.prototype.privateURL;
if (process.env.NODE_ENV == 'development') {
    // 这里请手动修改
    theDomain = '172.31.175.201:28081/';
    theDomain1 = "https://dev.itcom888.com/api"
    wsName = 'ws';
} else if (process.env.NODE_ENV == 'ceshi') {
  theDomain = Vue.prototype.baseURL;
  theDomain1 = Vue.prototype.privateURL;
}
if (theDomain && theDomain.replace) {
  theDomain = theDomain.replace('https://', '').replace('http://', '');
}
if (theDomain1 && theDomain1.replace) {
    theDomain1 = theDomain1.replace('https://', '').replace('http://', '');
}

Vue.prototype.execWS = ws + '://' + theDomain + (theDomain.endsWith('/') ? wsName : `/${wsName}`);
Vue.prototype.publish3execWS = ws +'://' + theDomain1+"/publish3" + (theDomain1.endsWith('/') ? wsName : `/${wsName}`);

/**
 * 请求配置数据
 * @param {*} code 
 * @param {*} pageSelf 
 * @param {*} paramName 
 */
export function getConfCode(code, pageSelf, paramName, holderName) {
    let params = {
        code: code,
    };
    let url = pageSelf.baseURL + pageSelf.site.basicConfigCode;
    this.$get(url, params).then((res) => {
    if (res && res.code === 0 && res.object) {
        if (Array.isArray(res.object)) {
            let options = [];
            let optPHolder = '';
            res.object.forEach((d)=>{
                options.push({
                    label: d.baseName,
                    value: d.baseName
                });
                if (optPHolder) {
                    optPHolder += '、' + d.baseName;
                } else {
                    optPHolder = '筛选' + d.baseName;
                }
            });
            pageSelf[paramName] = options;
            if (holderName) {
                pageSelf[holderName] = optPHolder;
            }
        } else {
            pageSelf[paramName] = [];
        }
    } else {
        pageSelf[paramName] = [];
    }
    }).catch(()=>{
        pageSelf[paramName] = [];
    });
}

// get请求
export function get(url, params) {
    return new Promise((resolve, reject) => {
        axios
            .get(url, {
                params: params,
            })
            .then((res) => {
                resolve(res.data);
            })
            .catch((err) => {
                errBak(err, reject);
            });
    });
}

/**
 * 代理请求
 * 2023-02-28
 */
export const proxy = {
    /**
     * 到混合云的代理请求
     * 2023-02-28
     * @param {*} proxyUrl 
     * @returns 
     */
    cloud(proxyUrl) {
        if (proxyUrl.startsWith('/api/cloud/')) {
            proxyUrl = proxyUrl.substring(10);
        }
        // console.log(` proxyUrl ... `, proxyUrl);
        // return;
        const params = {
            code: 'cloud',
            url: proxyUrl,
        };
        const url = Vue.prototype.baseURL + Vue.prototype.site.getConfiguration;
        return new Promise((resolve, reject) => {
            axios.get(url, { params: params }).then((res) => {
                if (res.data.code === 0) {
                    if (res.data.object) {
                        const bak = JSON.parse(res.data.object);
                        resolve(bak);
                        return;
                    }
                }
                resolve(res.data);
            }).catch((err) => {
                errBak(err, reject);
            });
        });
    }, // cloud
    /**
     * 到混合云的代理请求
     * 2023-03-31
     * @param {*} proxyUrl 
     * @returns 
     */
    cloudPost(proxyUrl, data) {
        if (proxyUrl.startsWith('/api/cloud/')) {
            proxyUrl = proxyUrl.substring(10);
        }
        // console.log(` proxyUrl ... `, proxyUrl);
        // return;
        const params = {
            projectCode: 'cloud',
            url: proxyUrl,
            actionCode: '',
            paramMap: data,
            method: 'POST',
        };
        const url = Vue.prototype.baseURL + Vue.prototype.site.getConfigurationPost;
        return new Promise((resolve, reject) => {
            axios.post(url, params).then((res) => {
                // console.log(` bak cloudPost [${proxyUrl}] ...`, data, res);
                if (res.data.code === 0) {
                    if (res.data.object) {
                        const bak = JSON.parse(res.data.object);
                        resolve(bak);
                        return;
                    }
                }
                resolve(res.data);
            }).catch((err) => {
                errBak(err, reject);
            });
        });
    }, // cloudPost
    /**
     * 到混合云的代理请求
     * 2023-03-31
     * @param {*} proxyUrl 
     * @returns 
     */
    cloudPost2(proxyUrl, data) {
        if (proxyUrl.startsWith('/api/cloud/')) {
            proxyUrl = proxyUrl.substring(10);
        }
        // console.log(` proxyUrl ... `, proxyUrl);
        // return;
        const params = {
            code: 'cloud',
            url: proxyUrl,
            map:data
        };
        const url = Vue.prototype.baseURL + Vue.prototype.site.getConfigurationPost;
        return new Promise((resolve, reject) => {
            axios.post(url, { data: params }).then((res) => {
                // console.log(` bak cloudPost [${proxyUrl}] ...`, data, res);
                if (res.data.code === 0) {
                    if (res.data.object) {
                        const bak = JSON.parse(res.data.object);
                        resolve(bak);
                        return;
                    }
                }
                resolve(res.data);
            }).catch((err) => {
                errBak(err, reject);
            });
        });
    }, // cloudPost2
    /**
     * 请求
     * @param {*} proxyUrl 
     */
    cloudBlob(proxyUrl) {
        if (proxyUrl.startsWith('/api/cloud/')) {
            proxyUrl = proxyUrl.substring(10);
        }
        const params = {
            code: 'cloud',
            url: proxyUrl,
        };
        const url = Vue.prototype.baseURL + Vue.prototype.site.getConfiguration;
        return new Promise((resolve, reject) => {
            axios.get(url, { params: params }).then((res) => {
                // console.log(` bak cloudBlob [${proxyUrl}] ...`, res);
                // if (res.data.code === 0) {
                //     if (res.data.object) {
                //         const bak = JSON.parse(res.data.object);
                //         resolve(bak);
                //         return;
                //     }
                // }
                resolve(res.data);
            }).catch((err) => {
                errBak(err, reject);
            });
        });
    }, // cloudDown
};

//下载get
export function getdown(url, params) {
    return new Promise((resolve, reject) => {
        axios({
            method: "get", //请求方式
            url: url,
            params: params, //请求参数
            responseType: "blob", //服务器返回的数据类型
        })
            .then((res) => {
                if (res.data && res.data.type === 'application/json') {
                    let reader = new FileReader(); // 创建读取文件对象
                    reader.readAsText(res.data, 'utf-8'); // 设置读取的数据以及返回的数据类型为utf-8
                    reader.addEventListener("loadend", function () { // 
                        let bres = JSON.parse(reader.result); // 返回的数据
                        //   console.log(bres,'返回结果') // { name: "小花" }
                        resolve(bres);
                    });
                } else {
                    resolve(res.data);
                }
                // const content = response.data //返回的内容
                // const fileName = '文件.xls'//下载文件名
                // download(content,fileName)
            })
            .catch((err) => {
                errBak(err, reject);
            });
    });
}

/**
 * 下载post
 * add 2021-10-24
 */
export function postdown(url, params) {
    return new Promise((resolve, reject) => {
        axios({
            method: "post", //请求方式
            url: url,
            params: params, //请求参数
            responseType: "blob", //服务器返回的数据类型
        })
            .then((res) => {
                resolve(res.data);
                // const content = response.data //返回的内容
                // const fileName = '文件.xls'//下载文件名
                // download(content,fileName)
            })
            .catch((err) => {
                errBak(err, reject);
            });
    });
}

/** post 请求 */
export function post(url, params,bol=false) {
    // 发起流程：合并紧急度/期望时间到 detail
    if (url && String(url).indexOf('/task/start') >= 0 && params && typeof params === 'object' && !(params instanceof FormData)) {
        if (!mergeCommonFieldsIntoStartParams(params)) {
            return Promise.reject(new Error('common process fields invalid'));
        }
    }
    return new Promise((resolve, reject) => {
        axios
            .post(url, !bol?qs.stringify(params):params)
            .then((res) => {
                resolve(res.data);
            })
            .catch((err) => {
                errBak(err, reject);
            });
    });
}

/** 多文件上传 */
export function postUpload(url, params, header) {
    return new Promise((resolve, reject) => {
        axios
            .post(url, params, header)
            .then((res) => {
                resolve(res.data);
            })
            .catch((err) => {
                errBak(err, reject);
            });
    });
}

export function postNoQS(url, params) {
    return new Promise((resolve, reject) => {
        axios
            .post(url, params)
            .then((res) => {
                resolve(res.data);
            })
            .catch((err) => {
                errBak(err, reject);
            });
    });
}

/** delete 请求 */
export function Delete(url, params) {
    console.log('url, params',url, params)
    return new Promise((resolve, reject) => {
        if (params && (typeof(params) === 'string' || typeof(params) === 'number')) {
            url = url +(url.endsWith('/')?'': '/') + params
        }
        axios.delete(url).then((res) => {
            resolve(res.data);
        }).catch((err) => {
            errBak(err, reject);
        });
    });
}

/** put 请求 */
export function put(url, params) {
    return new Promise((resolve, reject) => {
        axios
            .put(url, qs.stringify(params))
            .then((res) => {
                resolve(res.data);
            })
            .catch((err) => {
                errBak(err, reject);
            });
    });
}

/** form-data 提交方式 */
export function putFormData(url, params) {
    return new Promise((resolve, reject) => {
        axios
            .put(url, params)
            .then((res) => {
                resolve(res.data);
            })
            .catch((err) => {
                errBak(err, reject);
            });
    });
}

/**
 * 统一异常处理
 * 2022-06-26
 * @param {*} err 
 * @param {*} reject 
 */
function errBak(err, reject) {
    if (err && err.response && err.response.data && err.response.data.startsWith('Permission')) {
        Message({
          message: `你没有权限, 请联系管理员`,
          type: 'error',
          duration: 5 * 1000
        });
    } else {
        reject(err);
    }
}

export function getNowFormatDate() {
    var date = new Date();
    var yesterday = new Date(date.getTime() - 24 * 60 * 60 * 1000);
    var year = date.getFullYear();
    var month = date.getMonth() + 1;
    var strDate = date.getDate();
    var hours = date.getHours();
    var minutes = date.getMinutes();
    var seconds = date.getSeconds();

    var year1 = yesterday.getFullYear();
    var month1 = yesterday.getMonth() + 1;
    var strDate1 = yesterday.getDate();
    var hours1 = yesterday.getHours();
    var minutes1 = yesterday.getMinutes();
    var seconds1 = yesterday.getSeconds();
    if (month >= 1 && month <= 9) {
        month = "0" + month;
    }
    if (strDate >= 0 && strDate <= 9) {
        strDate = "0" + strDate;
    }
    if (month1 >= 1 && month1 <= 9) {
        month1 = "0" + month1;
    }
    if (strDate1 >= 0 && strDate1 <= 9) {
        strDate1 = "0" + strDate1;
    }
    //  var currentdate = year + seperator1 + month + seperator1 + strDate;
    let currentdate = `${year}-${month}-${strDate} ${hours}:${minutes}:${seconds}`;
    let currentdates = `${year1}-${month1}-${strDate1} ${hours1}:${minutes1}:${seconds1}`;
    //  var currentdates = year1 + seperator1 + month1 + seperator1 + strDate1;
    var arr = [];
    arr.push(currentdates);
    arr.push(currentdate);
    return arr;
}
