package com.yabo.process.controller;

import com.yabo.process.listener.dcEbPayOnline.DcEbpayAlertSupport;

import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.constant.ProcessConstant;
import com.yabo.process.entity.*;
import com.yabo.process.forest.TelegramRobotClient;
import com.yabo.process.pagemodel.TaskModel;
import com.yabo.process.service.FormService;
import com.yabo.process.service.*;
import com.yabo.process.util.PublishStatusHelper;
import com.yabo.system.entity.ProjectEntity;
import com.yabo.system.entity.SensitiveWordsEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.SensitiveWordsService;
import com.yabo.util.*;
import com.yabo.vo.AppJobOaReleaseVo;
import com.yabo.vo.JenkinsJobHistoryVO;
import com.yabo.vo.JobOaReleaseVo;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.activiti.bpmn.model.BpmnModel;
import org.activiti.bpmn.model.StartEvent;
import org.activiti.engine.*;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.RepositoryServiceImpl;
import org.activiti.engine.impl.persistence.entity.IdentityLinkEntity;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.activiti.engine.repository.Model;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.IdentityLink;
import org.activiti.engine.task.NativeTaskQuery;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.web.PageableDefault;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Api(value = "activiti API", tags = "流程任务接口")
@RestController
@RequestMapping("/task")
public class TaskController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private TaskService taskService;

    @Autowired
    private ManagementService managementService;

    @Autowired
    private FormService formService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private IdentityService identityservice;

    @Autowired
    private RuntimeService runtimeservice;


    @Autowired
    private ActLogService actLogService;

    @Autowired
    private ProcessDelegateUserService processDelegateUserService;

    @Autowired
    private UserGroupRelationService userGroupRelationService;

    @Autowired
    private GroupService groupService;

    @Autowired
    private ActExecutionDefaultValueService actExecutionDefaultValueService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private DraftBoxService draftBoxService;

    @Autowired
    private DelegateUserService delegateUserService;

    @Autowired
    private ProcessPublishHisService processPublishHisService;

    @Autowired
    private ProcessApplyService processApplyService;

    @Autowired
    private ProcessNodeExpectTimeService processNodeExpectTimeService;

    @Autowired
    private SensitiveWordsService sensitiveWordsService;

    @ApiOperation("获取所有进行中的任务")
    @GetMapping("/runtime/list")
    public Result getRuntimeTaskList(
            @RequestParam(name = "processInstanceId", required = false) String processInstanceId,
            @RequestParam(name = "content", required = false) String content,
            @RequestParam(required = false) String processDefinitionKey,
            @RequestParam(required = true, defaultValue = "") String title,
            @RequestParam(required = false) Date startTime, @RequestParam(required = false) Date endTime,
            @RequestParam(required = false) String userName, @RequestParam(required = false) String detail,
            @PageableDefault(sort = {"createTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
        List<TaskModel> taskModels = new ArrayList<TaskModel>();
        Map<String, Object> parameters = new HashMap<>();
        StringBuffer sbtotal = new StringBuffer(
                "select count(1) from (select * from ACT_RU_TASK where NAME_<>'自动获取购买结果'");
        StringBuffer strSql = new StringBuffer("select * from (select * from ACT_RU_TASK where NAME_<>'自动获取购买结果'");
        if (StringUtils.isNotBlank(processInstanceId)) {
            strSql.append(" and PROC_INST_ID_ like #{processInstanceId}");
            sbtotal.append(" and PROC_INST_ID_ like #{processInstanceId}");
            parameters.put("processInstanceId", "%" + processInstanceId + "%");
        }
        strSql.append(") art");
        sbtotal.append(") art");

        if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
            strSql.append(" inner join (select * from ACT_HI_PROCINST where 1=1");
            sbtotal.append(" inner join (select * from ACT_HI_PROCINST where 1=1");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
            strSql.append(" and START_TIME_ > #{startTime}");
            sbtotal.append(" and START_TIME_ > #{startTime}");
            strSql.append(" and START_TIME_ <= #{endTime}");
            sbtotal.append(" and START_TIME_ <= #{endTime}");
            strSql.append(") ahp on art.PROC_INST_ID_=ahp.PROC_INST_ID_");
            sbtotal.append(") ahp on art.PROC_INST_ID_=ahp.PROC_INST_ID_");
            parameters.put("startTime", sdf.format(startTime));
            parameters.put("endTime", sdf.format(endTime));
        } else if (StringUtils.isNotBlank(content)) {
            LocalDateTime localDateTime = LocalDateTime.now();
            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String endTimeStr = df.format(localDateTime);
            String startTimeStr = df.format(localDateTime.minusMonths(3));
            strSql.append(" inner join (select * from ACT_HI_PROCINST where 1=1");
            sbtotal.append(" inner join (select * from ACT_HI_PROCINST where 1=1");
            strSql.append(" and START_TIME_ > #{startTime}");
            sbtotal.append(" and START_TIME_ > #{startTime}");
            strSql.append(" and START_TIME_ <= #{endTime}");
            sbtotal.append(" and START_TIME_ <= #{endTime}");
            strSql.append(") ahp on art.PROC_INST_ID_=ahp.PROC_INST_ID_");
            sbtotal.append(") ahp on art.PROC_INST_ID_=ahp.PROC_INST_ID_");
            parameters.put("startTime", startTimeStr);
            parameters.put("endTime", endTimeStr);
        }
        strSql.append(" inner join (select * from process_apply where 1=1");
        sbtotal.append(" inner join (select * from process_apply where 1=1");
        if (StringUtils.isNotBlank(content)) {
            strSql.append(" and detail like #{content}");
            sbtotal.append(" and detail like #{content}");
            parameters.put("content", "%" + content + "%");
        }
        if (StringUtils.isNotBlank(title)) {
            strSql.append(" and title like #{title}");
            sbtotal.append(" and title like #{title}");
            parameters.put("title", "%" + title + "%");
        }
        if (StringUtils.isNotBlank(userName)) {
            strSql.append(" and user_name like #{userName}");
            sbtotal.append(" and user_name like #{userName}");
            parameters.put("userName", "%" + userName + "%");
        }
        if (StringUtils.isNotBlank(detail)) {
            strSql.append(" and key_word like #{detail}");
            sbtotal.append(" and key_word like #{detail}");
            parameters.put("detail", "%" + detail + "%");
        }
        strSql.append(") pa on art.PROC_INST_ID_=pa.process_instance_id");
        sbtotal.append(") pa on art.PROC_INST_ID_=pa.process_instance_id");

        if (StringUtils.isNotBlank(processDefinitionKey)) {
            strSql.append(" inner join (select * from ACT_RE_PROCDEF where 1=1");
            sbtotal.append(" inner join (select * from ACT_RE_PROCDEF where 1=1");
            strSql.append(" and KEY_ = #{processDefinitionKey}");
            sbtotal.append(" and KEY_= #{processDefinitionKey}");
            strSql.append(") arp on art.PROC_DEF_ID_=arp.ID_");
            sbtotal.append(") arp on art.PROC_DEF_ID_=arp.ID_");
            parameters.put("processDefinitionKey", processDefinitionKey);
        }
        strSql.append(" order by art.CREATE_TIME_ desc");
        logger.info("========runtime task[{}]=======", sbtotal.toString());
        NativeTaskQuery countQuery = taskService.createNativeTaskQuery().sql(sbtotal.toString());
        NativeTaskQuery query = taskService.createNativeTaskQuery().sql(strSql.toString());
        for (String parameterName : parameters.keySet()) {
            query.parameter(parameterName, parameters.get(parameterName));
            countQuery.parameter(parameterName, parameters.get(parameterName));
        }
        long count = countQuery.count();
        List<Task> tasks = query.listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());
        for (Task task : tasks) {
            TaskModel taskModel = new TaskModel();
            taskModel.setId(task.getId());
            taskModel.setAssignee(task.getAssignee());
            taskModel.setName(task.getName());
            taskModel.setExecutionId(task.getExecutionId());
            taskModel.setProcessDefinitionId(task.getProcessDefinitionId());
            taskModel.setProcessInstanceId(task.getProcessInstanceId());
            taskModel.setTaskDefinitionKey(task.getTaskDefinitionKey());
            taskModel.setCreateTime(task.getCreateTime());
            taskModel.setDueDate(task.getDueDate());
            ProcessDefinition processDefinition = repositoryService.getProcessDefinition(task.getProcessDefinitionId());
            taskModel.setType(processDefinition.getName());
            ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(task.getProcessInstanceId());
            if (processApply != null) {
                taskModel.setProcessApply(processApply);
            }
            taskModels.add(taskModel);
        }
        Page<TaskModel> taskPage = new PageImpl<TaskModel>(taskModels, pageable, count);
        return ResultUtil.success(taskPage, ResponseCodeEnum.GET_SUCCESS);
    }

    @OperLog(operModul = "获取指派给我的任务和我能申领的任务", operType = "获取指派给我的任务和我能申领的任务", operDesc = "获取指派给我的任务和我能申领的任务", operFlag = false)
    @ApiOperation("获取指派给我的任务和我能申领的任务")
    @GetMapping("/list")
    public Result getMyTaskList(@RequestParam(name = "processInstanceId", required = false) String processInstanceId,
                                @RequestParam(name = "content", required = false) String content,
                                @RequestParam(required = false) String processDefinitionKey,
                                @RequestParam(required = true, defaultValue = "") String title,
                                @RequestParam(required = false) Date startTime, @RequestParam(required = false) Date endTime,
                                @RequestParam(required = false) String userName,
                                @RequestParam(name = "detail", required = false) String detail,
                                @PageableDefault(sort = {"createTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
        Optional<UserEntity> user = getUser();
        Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByUserId(user.get().getId());
        List<String> groupIds = ugs.parallelStream().map(ug -> ug.getGroupId()).distinct().collect(Collectors.toList());
        String gidStrs = groupIds.isEmpty() ? "" : "'" + StringUtils.join(groupIds, "','") + "'";
        Map<String, Object> parameters = new HashMap<>();
        StringBuffer sb = new StringBuffer();
        StringBuffer sbtotal = new StringBuffer();
        sb.append("SELECT a.* FROM ((SELECT  * FROM  ACT_RU_TASK res WHERE res.ASSIGNEE_ = #{userId}) UNION ");
        sbtotal.append("SELECT count(1) FROM ((SELECT  * FROM  ACT_RU_TASK res WHERE res.ASSIGNEE_ = #{userId}) UNION ");
        sb.append("(select distinct RES.* from ACT_RU_TASK RES inner join ACT_RU_IDENTITYLINK I on I.TASK_ID_ = RES.ID_  WHERE I.USER_ID_ = #{userId} ) ");
        sbtotal.append("(select distinct RES.* from ACT_RU_TASK RES inner join ACT_RU_IDENTITYLINK I on I.TASK_ID_ = RES.ID_  WHERE I.USER_ID_ = #{userId} ) ");
        sb.append("UNION (select distinct RES.* from ACT_RU_TASK RES inner join ACT_RU_IDENTITYLINK I on I.TASK_ID_ = RES.ID_ WHERE 1=1 ");
        sbtotal.append("UNION (select distinct RES.* from ACT_RU_TASK RES inner join ACT_RU_IDENTITYLINK I on I.TASK_ID_ = RES.ID_ WHERE 1=1 ");
        parameters.put("userId", user.get().getId());

        if (StringUtils.isNotBlank(gidStrs)) {
            sb.append("and ( I.GROUP_ID_ IN (" + gidStrs + ") )");
            sbtotal.append("and ( I.GROUP_ID_ IN (" + gidStrs + ") )");
        } else {
            sb.append("and ( I.GROUP_ID_ IN ('') )");
            sbtotal.append("and ( I.GROUP_ID_ IN ('') )");
        }

        sb.append(")) a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id  WHERE b.process_status<>'1' ");
        sbtotal.append(")) a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id WHERE b.process_status<>'1' ");
        if (StringUtils.isNotBlank(processInstanceId)) {
            sb.append("and a.PROC_INST_ID_ like #{processInstanceId}");
            sbtotal.append("and a.PROC_INST_ID_ like #{processInstanceId}");
            parameters.put("processInstanceId", "%" + processInstanceId + "%");
        }
        if (StringUtils.isNotBlank(userName)) {
            sb.append("and b.user_name like #{userName}");
            sbtotal.append("and b.user_name like #{userName}");
            parameters.put("userName", "%" + userName + "%");
        }
        if (StringUtils.isNotBlank(content)) {
            sb.append("and b.detail like #{content}");
            sbtotal.append("and b.detail like #{content}");
            parameters.put("content", "%" + content + "%");
        }
        if (StringUtils.isNotBlank(detail)) {
            String[] detailArr = detail.split(",");
            sb.append(" and (");
            sbtotal.append(" and (");
            for (int i = 0; i < detailArr.length; i++) {
                if (i == 0) {
                    sb.append(" b.key_word like #{detail" + i + "} ");
                    sbtotal.append(" b.key_word like #{detail" + i + "} ");
                    parameters.put("detail" + i, "%" + detailArr[i] + "%");
                } else {
                    sb.append(" or b.key_word like #{detail" + i + "} ");
                    sbtotal.append(" or b.key_word like #{detail" + i + "} ");
                    parameters.put("detail" + i, "%" + detailArr[i] + "%");
                }
            }
            sb.append(") ");
            sbtotal.append(") ");
        }
        if (StringUtils.isNotBlank(processDefinitionKey)) {
            sb.append("and b.type = #{processDefinitionKey}");
            sbtotal.append("and b.type = #{processDefinitionKey}");
            parameters.put("processDefinitionKey", processDefinitionKey);
        }
        if (StringUtils.isNotBlank(title)) {//按表单标题查询流程
            sb.append("and b.title like #{title}");
            sbtotal.append("and b.title like #{title}");
            parameters.put("title", "%" + title + "%");
        }
        if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
            String startTimeStr = DateFormateUtil.parseDateToStr(DateFormateUtil.YYYY_MM_DD_HH_MM_SS, startTime);
            String endTimeStr = DateFormateUtil.parseDateToStr(DateFormateUtil.YYYY_MM_DD_HH_MM_SS, endTime);
            sb.append("and b.apply_time BETWEEN #{startTime} and #{endTime} ");
            sbtotal.append("and b.apply_time BETWEEN #{startTime} and #{endTime} ");
            parameters.put("startTime", startTimeStr);
            parameters.put("endTime", endTimeStr);
        } else if (StringUtils.isNotBlank(content)) {
            LocalDateTime localDateTime = LocalDateTime.now();
            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String endTimeStr = df.format(localDateTime);
            String startTimeStr = df.format(localDateTime.minusMonths(3));
            sb.append("and b.apply_time BETWEEN #{startTime} and #{endTime} ");
            sbtotal.append("and b.apply_time BETWEEN #{startTime} and #{endTime} ");
            parameters.put("startTime", startTimeStr);
            parameters.put("endTime", endTimeStr);
        }
        sb.append(" order by b.apply_time desc ");
        NativeTaskQuery query = taskService.createNativeTaskQuery().sql(sb.toString());
        NativeTaskQuery countQuery = taskService.createNativeTaskQuery().sql(sbtotal.toString());
        for (String parameterName : parameters.keySet()) {
            query.parameter(parameterName, parameters.get(parameterName));
            countQuery.parameter(parameterName, parameters.get(parameterName));
        }
        long count = countQuery.count();
        List<Task> tasks = query.listPage(pageable.getPageSize() * pageable.getPageNumber(), pageable.getPageSize());
        List<TaskModel> taskModels = new ArrayList<TaskModel>();
        for (Task task : tasks) {
            TaskModel taskModel = new TaskModel();
            taskModel.setId(task.getId());
            taskModel.setAssignee(task.getAssignee());
            taskModel.setName(task.getName());
            taskModel.setExecutionId(task.getExecutionId());
            taskModel.setProcessDefinitionId(task.getProcessDefinitionId());
            taskModel.setProcessInstanceId(task.getProcessInstanceId());
            taskModel.setTaskDefinitionKey(task.getTaskDefinitionKey());
            taskModel.setCreateTime(task.getCreateTime());
            taskModel.setDueDate(task.getDueDate());
            ProcessDefinition processDefinition = repositoryService.getProcessDefinition(task.getProcessDefinitionId());
            taskModel.setType(processDefinition.getName());
            ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(task.getProcessInstanceId());
            if (processApply != null) {
                taskModel.setProcessApply(processApply);
                taskModel.setTitle(processApply.getTitle());
            }
            taskModels.add(taskModel);
        }
        taskModels.sort(Comparator.comparing(TaskModel::getCreateTime).reversed());
        Page<TaskModel> taskPage = new PageImpl<TaskModel>(taskModels, pageable, count);
        return ResultUtil.success(taskPage, ResponseCodeEnum.GET_SUCCESS);
    }

    @OperLog(operModul = "任务表单属性", operType = "任务表单属性", operDesc = "任务表单属性", operFlag = false)
    @ApiOperation("任务表单属性")
    @GetMapping("/form/{taskId}")
    public Result getTaskForm(@PathVariable(required = true) String taskId) {
        Optional<UserEntity> user = getUser();
        //		int hashCode = taskId.hashCode();
        //		redisTemplate.opsForValue().setIfAbsent(String.valueOf(hashCode), user.getName());
        Map<String, Object> result = new HashMap<String, Object>();
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();

        if (task == null) {
            HistoricTaskInstance historicTaskInstance = historyService.createHistoricTaskInstanceQuery().taskId(taskId)
                    .singleResult();
            if (historicTaskInstance == null) {
                return ResultUtil.error(ResponseCodeEnum.TASK_NOT_EXISTS);
            } else {
                return ResultUtil.error(ResponseCodeEnum.TASK_ALREADY_COMPLETE);
            }
        }

        if (StringUtils.isNotBlank(task.getAssignee()) && !user.get().getId().equals(task.getAssignee())) {
            Optional<UserEntity> assignee = userService.findById(task.getAssignee());
            return ResultUtil.error(ResponseCodeEnum.TASK_ALREADY_LOCKED,
                    "无法进行任务审批，任务正在被" + assignee.map(UserEntity::getName).orElse("") + "处理！");
        }

        ProcessDefinition processDefinition = repositoryService.getProcessDefinition(task.getProcessDefinitionId());
        //找到当前流程定义最新的发布版本ID
        ProcessDefinition latestProcessDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey(processDefinition.getKey()).latestVersion().singleResult();

        Model model = repositoryService.createModelQuery().deploymentId(latestProcessDefinition.getDeploymentId())
                .singleResult();//只有最新发布的才能找到model


        if (StringUtils.isNotBlank(task.getFormKey())) {//定制化表单
            result.put("modelKey", model.getKey());
            result.put("formKey", task.getFormKey());

        } else {//动态化表单

            FormEntity form = formService.findByModelKeyAndNodeId(model.getKey(), task.getTaskDefinitionKey());
            List<ActExecutionDefaultValueEntity> actExecutionDefaultValueEntity = actExecutionDefaultValueService
                    .findByExecutionId(task.getExecutionId());
            result.put("form", form == null ? "" : form.getConfiguration());
            result.put("defaultValue", actExecutionDefaultValueEntity);
        }
        // 节点预期完成时间（本流程全部 + 当前用户本节点已填）
        List<ProcessNodeExpectTimeEntity> nodeExpectTimes =
                processNodeExpectTimeService.findByProcessInstanceId(task.getProcessInstanceId());
        result.put("nodeExpectTimes", nodeExpectTimes);
        Optional<ProcessNodeExpectTimeEntity> myExpect = processNodeExpectTimeService
                .findByProcessInstanceIdAndTaskIdAndUserId(task.getProcessInstanceId(), taskId, user.get().getId());
        result.put("myExpectCompleteTime", myExpect.map(ProcessNodeExpectTimeEntity::getExpectCompleteTime).orElse(null));
        return ResultUtil.success(result, ResponseCodeEnum.GET_SUCCESS);
    }

    @OperLog(operModul = "获取流程模型", operType = "获取流程模型", operDesc = "获取流程模型", operFlag = false)
    @GetMapping("/history/{taskId}")
    public Result getTaskPng(@PathVariable(required = true) String taskId) {
        Map<String, Object> result = new HashMap<String, Object>();
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (ObjectUtils.isEmpty(task)) {
            return ResultUtil.success(ResponseCodeEnum.TASK_NOT_EXISTS);
        }
        ProcessInstance process = runtimeservice.createProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId()).singleResult();

        result.put("png", DiagramUtil.generatePngByProcessInstanceId(process.getId()));

        List<ActLogEntity> actLogs = actLogService.findByProcessInstanceIdOrderByOperateTimeAsc(process.getId());
        TimeSwitch.actLogUseTime(actLogs);
        result.put("actLog", actLogs);
        return ResultUtil.success(result, ResponseCodeEnum.GET_SUCCESS);
    }

    private ProcessApplyEntity convertEncode(ProcessApplyEntity processApplyEntity) {
        String result = "";
        String encode = "ISO8859-1";
        String detail = processApplyEntity.getDetail();
        try {
            if (detail != null) {
                if (new String(detail.getBytes("GB2312"), "UTF-8").indexOf("项目") != -1) {
                    logger.info("---------GB2312:{}", new String(detail.getBytes("GB2312"), "UTF-8"));
                    encode = "GB2312";
                } else if (new String(detail.getBytes("ISO8859-1"), "UTF-8").indexOf("项目") != -1) {
                    encode = "ISO8859-1";
                    logger.info("---------ISO8859-1:{}", new String(detail.getBytes("ISO8859-1"), "UTF-8"));
                } else if (new String(detail.getBytes("GBK"), "UTF-8").indexOf("项目") != -1) {
                    encode = "GBK";
                    logger.info("---------GBK:{}", new String(detail.getBytes("GBK"), "UTF-8"));
                } else if (new String(detail.getBytes("UTF-8"), "UTF-8").indexOf("项目") != -1) {
                    encode = "UTF-8";
                    logger.info("---------UTF-8:{}", new String(detail.getBytes("UTF-8"), "UTF-8"));
                }
                logger.info("---------encode:{},{}", encode, new String(detail.getBytes("ISO8859-1"), "UTF-8"));
                if (!encode.equals("UTF-8")) {
                    processApplyEntity.setDetail(new String(processApplyEntity.getDetail().getBytes(encode), "UTF-8"));
                    processApplyEntity.setTitle(new String(processApplyEntity.getTitle().getBytes(encode), "UTF-8"));
                }

            }
        } catch (Exception e) {
            logger.error("---------------convertEncode err:{}", e.getMessage());
            e.printStackTrace();
        }
        logger.info("---------result:{}", result);
        return processApplyEntity;

    }

    /**
     * 流程发布
     *
     * @param pid                流程定义id
     * @param processApplyEntity 申请单
     * @return
     * @throws NoSuchAlgorithmException
     * @throws UnsupportedEncodingException
     * @throws InvalidKeySpecException
     */
    @OperLog(operModul = "启动流程", operType = "启动流程", operDesc = "启动流程", operFlag = false)
    @ApiOperation(value = "启动流程")
    @PostMapping(value = "/start/{pid}")
    @CacheEvict(value = "process", allEntries = true)
    @Transactional
    public Result startProcess(@PathVariable(required = true) String pid, ProcessApplyEntity processApplyEntity)
            throws NoSuchAlgorithmException, UnsupportedEncodingException, InvalidKeySpecException {

        String processApplyLog = JSON.toJSONString(processApplyEntity);
        logger.info("-----------------------启动参数输出：" + processApplyLog);

        Map<String, Object> variables = new HashMap<String, Object>();
        //从流程申请单中获取用户id ---》得到用户信息
        Optional<UserEntity> user = userService.findById(processApplyEntity.getUserId());
        //判断用户是否存在
        if (!user.isPresent())
            return ResultUtil.error(ResponseCodeEnum.CAN_NOT_GET_USER_INFO);
        //获取并设置用户名
        processApplyEntity.setUserName(user.get().getName());

        /** 判断是否是域名自动购买与配置流程 **/
        //判断是否是域名自动购买与配置流程
        if (processApplyEntity.getType().equals("domainAutoBuyConfProcess") || processApplyEntity.getType().equals("UnicornConfProcess")) { //域名自动购买与配置流程，兼容远程被调用的编码问题
            //如果是把传入数据导入新的对象中  并设置title 和 detail（表单内容）
            ProcessApplyEntity newProcessApplyEntity = convertEncode(processApplyEntity);
            processApplyEntity.setTitle(newProcessApplyEntity.getTitle());
            processApplyEntity.setDetail(newProcessApplyEntity.getDetail());
        }


        /**敏感词替换 中文全替换，非中文完全匹配才替换 begin **/
        //获取铭感词
        List<SensitiveWordsEntity> sensitiveWordsEntities = sensitiveWordsService.getAll();
        RSAUtils.KeyStore keys = RSAUtils.createKeys();
        byte[] publicKey = RSAUtils.getPublicKey(keys);
        //解密敏感词
        List<Map<String, Object>> word = sensitiveWordsEntities.stream().map(v -> {
            Map<String, Object> tmp = new HashMap<String, Object>();
            byte[] sensitiveWord = Base64Decoder.decode(v.getSensitiveWord());
            byte[] replaceWord = Base64Decoder.decode(v.getReplaceWord());
            byte[] sensitiveWordByte = new byte[0];
            byte[] replaceWordByte = new byte[0];
            try {
                sensitiveWordByte = RSAUtils.decryptByPublicKey(sensitiveWord, publicKey);

                replaceWordByte = RSAUtils.decryptByPublicKey(replaceWord, publicKey);
            } catch (Exception e) {
                e.printStackTrace();
            }
            String encodeSensitiveWord = new String(sensitiveWordByte);
            String encodeReplaceWord = new String(replaceWordByte);
            tmp.put("sensitiveWord", encodeSensitiveWord);
            tmp.put("replaceWord", encodeReplaceWord);
            return tmp;

        }).collect(Collectors.toList());

        //替换标题
        word.stream().forEach(v -> {
            String title = processApplyEntity.getTitle().toLowerCase();
            String regex = "[\u4e00-\u9fa5]";
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(v.get("sensitiveWord").toString());
            if (matcher.find()) { //敏感词是中文
                title = title.replaceAll(v.get("sensitiveWord").toString(), (String) v.get("replaceWord"));
            } else {
                title = title.replaceAll("\\b" + v.get("sensitiveWord").toString().toLowerCase() + "\\b", (String) v.get("replaceWord"));
            }
            processApplyEntity.setTitle(title);
//			processApplyEntity.setTitle(processApplyEntity.getTitle().toLowerCase().replaceAll( v.get("sensitiveWord").toString().toLowerCase(),(String) v.get("replaceWord")));
        });
        //替换备注
        String details = processApplyEntity.getDetail();

        List<Object> detailArr = JSONObject.parseArray(details.substring(1, details.length() - 1));

        //先过滤第一层的备注信息
        detailArr.parallelStream().map(obj -> (Map<String, Object>) obj).forEach(v -> {
            word.stream().forEach(vv -> {
                if (StringUtils.equals("remark", (CharSequence) v.get("id")) || StringUtils.equals("remarks", (CharSequence) v.get("id")) ||
                        StringUtils.equals("sourceRemark", (CharSequence) v.get("id")) || StringUtils.equals("bz", (CharSequence) v.get("id")) ||
                        StringUtils.equals("备注", (CharSequence) v.get("id")) || StringUtils.equals("jiaBaiRemark", (CharSequence) v.get("id"))
                ) {
                    String needReplaceStr = v.get("value").toString().toLowerCase();
                    String regex = "[\u4e00-\u9fa5]";
                    Pattern pattern = Pattern.compile(regex);
                    Matcher matcher = pattern.matcher(vv.get("sensitiveWord").toString());
                    if (matcher.find()) { //敏感词是中文
                        needReplaceStr = needReplaceStr.replaceAll(vv.get("sensitiveWord").toString(), (String) vv.get("replaceWord"));
                    } else {
                        needReplaceStr = needReplaceStr.replaceAll("\\b" + vv.get("sensitiveWord").toString().toLowerCase() + "\\b", (String) vv.get("replaceWord"));
                    }
                    v.put("value", needReplaceStr);
//					v.put("value", v.get("value").toString().replaceAll("(?i)"+ vv.get("sensitiveWord").toString(),(String) vv.get("replaceWord")));
                }
            });

        });

        //过滤第二层的备注信息
        detailArr.parallelStream().map(obj -> (Map<String, Object>) obj).filter(detail -> (StringUtils.equals((CharSequence) detail.get("id"), "details") || StringUtils.equals((CharSequence) detail.get("id"), "domainList")) && detail.containsKey("children"))
                .map(detailObj -> (List<List<Map<String, Object>>>) detailObj.get("children"))
                .flatMap(List::stream)
                .forEach(child -> {
                    child.forEach(v -> {
                        word.stream().forEach(vv -> {
                            if (StringUtils.equals("remark", (CharSequence) v.get("id")) || StringUtils.equals("remarks", (CharSequence) v.get("id")) ||
                                    StringUtils.equals("sourceRemark", (CharSequence) v.get("id")) || StringUtils.equals("bz", (CharSequence) v.get("id")) ||
                                    StringUtils.equals("备注", (CharSequence) v.get("id")) || StringUtils.equals("jiaBaiRemark", (CharSequence) v.get("id"))
                            ) {
                                String needReplaceStr = v.get("value").toString().toLowerCase();
                                String regex = "[\u4e00-\u9fa5]";
                                Pattern pattern = Pattern.compile(regex);
                                Matcher matcher = pattern.matcher(vv.get("sensitiveWord").toString());
                                if (matcher.find()) { //敏感词是中文
                                    needReplaceStr = needReplaceStr.replaceAll(vv.get("sensitiveWord").toString(), (String) vv.get("replaceWord"));
                                } else {
                                    needReplaceStr = needReplaceStr.replaceAll("\\b" + vv.get("sensitiveWord").toString().toLowerCase() + "\\b", (String) vv.get("replaceWord"));
                                }
                                v.put("value", needReplaceStr);
//								v.put("value", v.get("value").toString().replaceAll("(?i)"+ vv.get("sensitiveWord").toString(),(String) vv.get("replaceWord")));
                            }

                        });
                    });

                    //return tmp;
                });


        List<List<Object>> detailList = new ArrayList<List<Object>>();
        detailList.add(detailArr);
        processApplyEntity.setDetail(detailList.toString());
        /**敏感词替换 end**/


        //设置申请时间
        //processApplyEntity.setApplyTime(LocalDateTime.now());
        processApplyEntity.setApplyTime(DateFormateUtil.getLocalDateNow());
        /** 保存流程申请信息 */
        ProcessApplyEntity processApply = processApplyService.save(processApplyEntity);


        //设置流程变量
        variables.put("processTitle", processApply.getTitle());
        //获取模型中起动用户定义的变量名，并赋值变量
        //	ProcessDefinition processDefinition = repositoryService.getProcessDefinition(pid);
        //最新版本流程定义
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey(processApplyEntity.getType()).latestVersion().singleResult();
        pid = processDefinition.getId();
        //上面是获取最新版本流程定义


        BpmnModel bmpModel = repositoryService.getBpmnModel(processDefinition.getId());
        //设置流程启动用户名
        bmpModel.getProcesses().get(0).getFlowElements().forEach(event -> {
            if (event instanceof StartEvent) {
                StartEvent sEvent = (StartEvent) event;
                String initiator = sEvent.getInitiator();
                String paramName = RegExUtils.removePattern(initiator, "[${}]");
                variables.put(paramName, processApplyEntity.getUserId());
            }
        });

        //设置流程启动表单参数
        String detail = processApplyEntity.getDetail();
        List<Object> detailJson = JSONArray.parseArray(detail);
        if (detailJson.size() == 1) {
            @SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
                    .get(0);//开始节点
            Map<String, String> entryList = detailListMap.stream().filter(x -> x.containsKey("id")).collect(Collectors
                    .toMap(k -> k.get("id").toString(), v -> v.get("value") == null ? "" : v.get("value").toString(),
                            (x, y) -> x));
            if (entryList.containsKey("releaseType")) {
                processApply.setReleaseType(entryList.get("releaseType"));
            }
            if (entryList.containsKey("projectName")) {
                processApply.setProjectName(entryList.get("projectName"));
            }
            if (entryList.containsKey("category")) {
                processApply.setCategory(entryList.get("category"));
            }
            if (entryList.containsKey("environment")) {
                processApply.setEnvironment(entryList.get("environment"));
            }
            if (entryList.containsKey("operationType")) {
                processApply.setOperationType(entryList.get("operationType"));
            }
            if (entryList.containsKey("urgency")) {
                processApply.setUrgency(entryList.get("urgency"));
            }
            String expectDateVal = entryList.get("expectDate");
            if (StringUtils.isBlank(expectDateVal)) {
                expectDateVal = entryList.get("expectTime");
            }
            if (StringUtils.isNotBlank(expectDateVal)) {
                try {
                    if (expectDateVal.length() <= 10 && expectDateVal.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        processApply.setExpectDate(DateUtil.parseLocalDateTime(expectDateVal + " 00:00:00"));
                    } else if (expectDateVal.length() > 10) {
                        processApply.setExpectDate(DateUtil.parseLocalDateTime(expectDateVal));
                    }
                } catch (Exception e) {
                    logger.warn("期望时间非日期格式，跳过写入 apply.expectDate: {}", expectDateVal);
                }
            }
            //2021-10-25新增更新apply entity增加查询用字段,detail字段为longtext，无法查询
            processApplyService.update(processApply);

            for (Map<String, Object> map : detailListMap) {
                //文件上传处理
                if (map.containsKey("type") && StringUtils.equals("upload", (String) map.get("type"))
                        && map.get("files") != null && !"".equals(map.get("files")) && !"null"
                        .equals(map.get("files"))) {//文件上传
                    @SuppressWarnings("unchecked") List<JSONObject> fileJsonArray = (List<JSONObject>) map.get("files");
                    List<String> fileList = new ArrayList<String>();
                    for (JSONObject fileObj : fileJsonArray) {
                        String filePath = (String) fileObj.get("link");
                        fileList.add(filePath);
                    }
                    variables.put((String) map.get("id"), StringUtils.join(fileList, ","));
                } else if (map.containsKey("id")) {
                    variables.put((String) map.get("id"),
                            (map.get("value") == null || "".equals(map.get("value"))) && (map.get("children") != null
                                    || !"".equals(map.get("children"))) ?
                                    JSON.toJSONString(map.get("children")) :
                                    map.get("value"));
                    if (map.get("label") != null && !"".equals(map.get("label"))) {
                        variables.put(map.get("id") + "label", map.get("label"));
                    }
                }

            }

        }
        //校验BW应用发布的应用参数
        if (processApplyEntity.getType().equals("appReleasePublishProcess")) {
            this.checkAppReleasePublishProcess(processApplyEntity, variables);
        }

        //使用processApply表的主键作为businesskey,连接业务数据和流程数据
        String businesskey = String.valueOf(processApply.getId());
        identityservice.setAuthenticatedUserId(String.valueOf(processApply.getUserId()));
        Map<String, Object> ret = new HashMap<String, Object>();
        try {
//            logger.info("-------------流程变量：" + businesskey + ":" + variables);
            /** 启动流程定义 **/
            ProcessInstance instance = runtimeservice.startProcessInstanceById(pid, businesskey, variables);
            String instanceid = instance.getId();
            processApply.setProcessInstanceId(instanceid);
            processApplyService.save(processApply);
            logPublishProcessApply(processApply);
            DcEbpayAlertSupport.notifySupport(
                    runtimeservice, instance.getProcessDefinitionId(), instanceid);

            /** 删除表单草稿 */
            if (StringUtils.isNotBlank(processApplyEntity.getDraftId())) {
                draftBoxService.deleteById(processApplyEntity.getDraftId());
            }

            //ProcessDefinitionEntity processDefinitionEntity = (ProcessDefinitionEntity)processDefinition;
            //获取流程定义对象
            ProcessDefinitionEntity processDefinitionEntity = (ProcessDefinitionEntity) ((RepositoryServiceImpl) repositoryService)

                    .getDeployedProcessDefinition(processDefinition.getId());
            //
            String taskDefinitionKey = processDefinitionEntity.getInitial().getId();
            //
            ret.put("taskDefinitionKey", taskDefinitionKey);
            ret.put("processInstanceId", instanceid);
        } catch (ActivitiException e) {
            throw new ActivitiException(e.getMessage().contains(":") ?
                    e.getMessage().split(":")[e.getMessage().split(":").length - 1] :
                    e.getMessage());
        } catch (Exception e) {
            return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE);
        }

        return ResultUtil.success(ret, ResponseCodeEnum.START_SUCCESS);
    }


    @OperLog(operModul = "启动流程", operType = "启动流程", operDesc = "启动流程", operFlag = false)
    @ApiOperation(value = "启动流程")
    @PostMapping(value = "/startnew/{pid}")
    @CacheEvict(value = "process", allEntries = true)
    @Transactional
    public Result startProcess2(@PathVariable(required = true) String pid, @RequestBody ProcessApplyEntity processApplyEntity)
            throws NoSuchAlgorithmException, UnsupportedEncodingException, InvalidKeySpecException {
        String processApplyLog = JSON.toJSONString(processApplyEntity);
        logger.info("-----------------------启动参数输出：" + processApplyLog);

        Map<String, Object> variables = new HashMap<String, Object>();
        //从流程申请单中获取用户id ---》得到用户信息
        Optional<UserEntity> user = userService.findById(processApplyEntity.getUserId());
        //判断用户是否存在
        if (!user.isPresent())
            return ResultUtil.error(ResponseCodeEnum.CAN_NOT_GET_USER_INFO);
        //获取并设置用户名
        processApplyEntity.setUserName(user.get().getName());

        /** 判断是否是域名自动购买与配置流程 **/
        //判断是否是域名自动购买与配置流程
        if (processApplyEntity.getType().equals("domainAutoBuyConfProcess") || processApplyEntity.getType().equals("UnicornConfProcess")) { //域名自动购买与配置流程，兼容远程被调用的编码问题
            //如果是把传入数据导入新的对象中  并设置title 和 detail（表单内容）
            ProcessApplyEntity newProcessApplyEntity = convertEncode(processApplyEntity);
            processApplyEntity.setTitle(newProcessApplyEntity.getTitle());
            processApplyEntity.setDetail(newProcessApplyEntity.getDetail());
        }


        /**敏感词替换 中文全替换，非中文完全匹配才替换 begin **/
        //获取铭感词
        List<SensitiveWordsEntity> sensitiveWordsEntities = sensitiveWordsService.getAll();
        RSAUtils.KeyStore keys = RSAUtils.createKeys();
        byte[] publicKey = RSAUtils.getPublicKey(keys);
        //解密敏感词
        List<Map<String, Object>> word = sensitiveWordsEntities.stream().map(v -> {
            Map<String, Object> tmp = new HashMap<String, Object>();
            byte[] sensitiveWord = Base64Decoder.decode(v.getSensitiveWord());
            byte[] replaceWord = Base64Decoder.decode(v.getReplaceWord());
            byte[] sensitiveWordByte = new byte[0];
            byte[] replaceWordByte = new byte[0];
            try {
                sensitiveWordByte = RSAUtils.decryptByPublicKey(sensitiveWord, publicKey);

                replaceWordByte = RSAUtils.decryptByPublicKey(replaceWord, publicKey);
            } catch (Exception e) {
                e.printStackTrace();
            }
            String encodeSensitiveWord = new String(sensitiveWordByte);
            String encodeReplaceWord = new String(replaceWordByte);
            tmp.put("sensitiveWord", encodeSensitiveWord);
            tmp.put("replaceWord", encodeReplaceWord);
            return tmp;

        }).collect(Collectors.toList());

        //替换标题
        word.stream().forEach(v -> {
            String title = processApplyEntity.getTitle().toLowerCase();
            String regex = "[\u4e00-\u9fa5]";
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(v.get("sensitiveWord").toString());
            if (matcher.find()) { //敏感词是中文
                title = title.replaceAll(v.get("sensitiveWord").toString(), (String) v.get("replaceWord"));
            } else {
                title = title.replaceAll("\\b" + v.get("sensitiveWord").toString().toLowerCase() + "\\b", (String) v.get("replaceWord"));
            }
            processApplyEntity.setTitle(title);
//			processApplyEntity.setTitle(processApplyEntity.getTitle().toLowerCase().replaceAll( v.get("sensitiveWord").toString().toLowerCase(),(String) v.get("replaceWord")));
        });
        //替换备注
        String details = processApplyEntity.getDetail();

        List<Object> detailArr = JSONObject.parseArray(details.substring(1, details.length() - 1));

        //先过滤第一层的备注信息
        detailArr.parallelStream().map(obj -> (Map<String, Object>) obj).forEach(v -> {
            word.stream().forEach(vv -> {
                if (StringUtils.equals("remark", (CharSequence) v.get("id")) || StringUtils.equals("remarks", (CharSequence) v.get("id")) ||
                        StringUtils.equals("sourceRemark", (CharSequence) v.get("id")) || StringUtils.equals("bz", (CharSequence) v.get("id")) ||
                        StringUtils.equals("备注", (CharSequence) v.get("id")) || StringUtils.equals("jiaBaiRemark", (CharSequence) v.get("id"))
                ) {
                    String needReplaceStr = v.get("value").toString().toLowerCase();
                    String regex = "[\u4e00-\u9fa5]";
                    Pattern pattern = Pattern.compile(regex);
                    Matcher matcher = pattern.matcher(vv.get("sensitiveWord").toString());
                    if (matcher.find()) { //敏感词是中文
                        needReplaceStr = needReplaceStr.replaceAll(vv.get("sensitiveWord").toString(), (String) vv.get("replaceWord"));
                    } else {
                        needReplaceStr = needReplaceStr.replaceAll("\\b" + vv.get("sensitiveWord").toString().toLowerCase() + "\\b", (String) vv.get("replaceWord"));
                    }
                    v.put("value", needReplaceStr);
//					v.put("value", v.get("value").toString().replaceAll("(?i)"+ vv.get("sensitiveWord").toString(),(String) vv.get("replaceWord")));
                }
            });

        });

        //过滤第二层的备注信息
        detailArr.parallelStream().map(obj -> (Map<String, Object>) obj).filter(detail -> (StringUtils.equals((CharSequence) detail.get("id"), "details") || StringUtils.equals((CharSequence) detail.get("id"), "domainList")) && detail.containsKey("children"))
                .map(detailObj -> (List<List<Map<String, Object>>>) detailObj.get("children"))
                .flatMap(List::stream)
                .forEach(child -> {
                    child.forEach(v -> {
                        word.stream().forEach(vv -> {
                            if (StringUtils.equals("remark", (CharSequence) v.get("id")) || StringUtils.equals("remarks", (CharSequence) v.get("id")) ||
                                    StringUtils.equals("sourceRemark", (CharSequence) v.get("id")) || StringUtils.equals("bz", (CharSequence) v.get("id")) ||
                                    StringUtils.equals("备注", (CharSequence) v.get("id")) || StringUtils.equals("jiaBaiRemark", (CharSequence) v.get("id"))
                            ) {
                                String needReplaceStr = v.get("value").toString().toLowerCase();
                                String regex = "[\u4e00-\u9fa5]";
                                Pattern pattern = Pattern.compile(regex);
                                Matcher matcher = pattern.matcher(vv.get("sensitiveWord").toString());
                                if (matcher.find()) { //敏感词是中文
                                    needReplaceStr = needReplaceStr.replaceAll(vv.get("sensitiveWord").toString(), (String) vv.get("replaceWord"));
                                } else {
                                    needReplaceStr = needReplaceStr.replaceAll("\\b" + vv.get("sensitiveWord").toString().toLowerCase() + "\\b", (String) vv.get("replaceWord"));
                                }
                                v.put("value", needReplaceStr);
//								v.put("value", v.get("value").toString().replaceAll("(?i)"+ vv.get("sensitiveWord").toString(),(String) vv.get("replaceWord")));
                            }

                        });
                    });

                    //return tmp;
                });


        List<List<Object>> detailList = new ArrayList<List<Object>>();
        detailList.add(detailArr);
        processApplyEntity.setDetail(detailList.toString());
        /**敏感词替换 end**/


        //设置申请时间
        //processApplyEntity.setApplyTime(LocalDateTime.now());
        processApplyEntity.setApplyTime(DateFormateUtil.getLocalDateNow());
        /** 保存流程申请信息 */
        ProcessApplyEntity processApply = processApplyService.save(processApplyEntity);


        //设置流程变量
        variables.put("processTitle", processApply.getTitle());
        //获取模型中起动用户定义的变量名，并赋值变量
        //	ProcessDefinition processDefinition = repositoryService.getProcessDefinition(pid);
        //最新版本流程定义
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey(processApplyEntity.getType()).latestVersion().singleResult();
        pid = processDefinition.getId();
        //上面是获取最新版本流程定义


        BpmnModel bmpModel = repositoryService.getBpmnModel(processDefinition.getId());
        //设置流程启动用户名
        bmpModel.getProcesses().get(0).getFlowElements().forEach(event -> {
            if (event instanceof StartEvent) {
                StartEvent sEvent = (StartEvent) event;
                String initiator = sEvent.getInitiator();
                String paramName = RegExUtils.removePattern(initiator, "[${}]");
                variables.put(paramName, processApplyEntity.getUserId());
            }
        });

        //设置流程启动表单参数
        String detail = processApplyEntity.getDetail();
        List<Object> detailJson = JSONArray.parseArray(detail);
        if (detailJson.size() == 1) {
            @SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
                    .get(0);//开始节点
            Map<String, String> entryList = detailListMap.stream().filter(x -> x.containsKey("id")).collect(Collectors
                    .toMap(k -> k.get("id").toString(), v -> v.get("value") == null ? "" : v.get("value").toString(),
                            (x, y) -> x));
            if (entryList.containsKey("releaseType")) {
                processApply.setReleaseType(entryList.get("releaseType"));
            }
            if (entryList.containsKey("projectName")) {
                processApply.setProjectName(entryList.get("projectName"));
            }
            if (entryList.containsKey("category")) {
                processApply.setCategory(entryList.get("category"));
            }
            if (entryList.containsKey("environment")) {
                processApply.setEnvironment(entryList.get("environment"));
            }
            if (entryList.containsKey("operationType")) {
                processApply.setOperationType(entryList.get("operationType"));
            }
            if (entryList.containsKey("urgency")) {
                processApply.setUrgency(entryList.get("urgency"));
            }
            String expectDateVal = entryList.get("expectDate");
            if (StringUtils.isBlank(expectDateVal)) {
                expectDateVal = entryList.get("expectTime");
            }
            if (StringUtils.isNotBlank(expectDateVal)) {
                try {
                    if (expectDateVal.length() <= 10 && expectDateVal.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        processApply.setExpectDate(DateUtil.parseLocalDateTime(expectDateVal + " 00:00:00"));
                    } else if (expectDateVal.length() > 10) {
                        processApply.setExpectDate(DateUtil.parseLocalDateTime(expectDateVal));
                    }
                } catch (Exception e) {
                    logger.warn("期望时间非日期格式，跳过写入 apply.expectDate: {}", expectDateVal);
                }
            }
            //2021-10-25新增更新apply entity增加查询用字段,detail字段为longtext，无法查询
            processApplyService.update(processApply);

            for (Map<String, Object> map : detailListMap) {
                //文件上传处理
                if (map.containsKey("type") && StringUtils.equals("upload", (String) map.get("type"))
                        && map.get("files") != null && !"".equals(map.get("files")) && !"null"
                        .equals(map.get("files"))) {//文件上传
                    @SuppressWarnings("unchecked") List<JSONObject> fileJsonArray = (List<JSONObject>) map.get("files");
                    List<String> fileList = new ArrayList<String>();
                    for (JSONObject fileObj : fileJsonArray) {
                        String filePath = (String) fileObj.get("link");
                        fileList.add(filePath);
                    }
                    variables.put((String) map.get("id"), StringUtils.join(fileList, ","));
                } else if (map.containsKey("id")) {
                    variables.put((String) map.get("id"),
                            (map.get("value") == null || "".equals(map.get("value"))) && (map.get("children") != null
                                    || !"".equals(map.get("children"))) ?
                                    JSON.toJSONString(map.get("children")) :
                                    map.get("value"));
                    if (map.get("label") != null && !"".equals(map.get("label"))) {
                        variables.put(map.get("id") + "label", map.get("label"));
                    }
                }

            }

        }
        //校验BW应用发布的应用参数
        if (processApplyEntity.getType().equals("appReleasePublishProcess")) {
            this.checkAppReleasePublishProcess(processApplyEntity, variables);
        }

        //使用processApply表的主键作为businesskey,连接业务数据和流程数据
        String businesskey = String.valueOf(processApply.getId());
        identityservice.setAuthenticatedUserId(String.valueOf(processApply.getUserId()));
        Map<String, Object> ret = new HashMap<String, Object>();
        try {
//            logger.info("-------------流程变量：" + businesskey + ":" + variables);
            /** 启动流程定义 **/
            ProcessInstance instance = runtimeservice.startProcessInstanceById(pid, businesskey, variables);
            String instanceid = instance.getId();
            processApply.setProcessInstanceId(instanceid);
            processApplyService.save(processApply);
            logPublishProcessApply(processApply);
            DcEbpayAlertSupport.notifySupport(
                    runtimeservice, instance.getProcessDefinitionId(), instanceid);

            /** 删除表单草稿 */
            if (StringUtils.isNotBlank(processApplyEntity.getDraftId())) {
                draftBoxService.deleteById(processApplyEntity.getDraftId());
            }

            //ProcessDefinitionEntity processDefinitionEntity = (ProcessDefinitionEntity)processDefinition;
            //获取流程定义对象
            ProcessDefinitionEntity processDefinitionEntity = (ProcessDefinitionEntity) ((RepositoryServiceImpl) repositoryService)

                    .getDeployedProcessDefinition(processDefinition.getId());
            //
            String taskDefinitionKey = processDefinitionEntity.getInitial().getId();
            //
            ret.put("taskDefinitionKey", taskDefinitionKey);
            ret.put("processInstanceId", instanceid);
        } catch (ActivitiException e) {
            throw new ActivitiException(e.getMessage().contains(":") ?
                    e.getMessage().split(":")[e.getMessage().split(":").length - 1] :
                    e.getMessage());
        } catch (Exception e) {
            return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE);
        }

        return ResultUtil.success(ret, ResponseCodeEnum.START_SUCCESS);
    }

    /**
     * Activiti/Joda 解析日期变量时只认 ISO（含 T），前端可读格式 yyyy-MM-dd HH:mm:ss 会报 malformed。
     * 操作日志仍用原始 params，此处仅转换流程变量。
     */
    private void normalizeActivitiDateVariables(Map<String, Object> variables) {
        if (variables == null || variables.isEmpty()) {
            return;
        }
        Object raw = variables.get("dateTime");
        if (!(raw instanceof String) || StringUtils.isBlank((String) raw)) {
            return;
        }
        String s = ((String) raw).trim();
        if (!s.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
            return;
        }
        try {
            LocalDateTime ldt = LocalDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String iso = ldt.atZone(ZoneId.of("Asia/Shanghai"))
                    .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            variables.put("dateTime", iso);
        } catch (Exception e) {
            logger.warn("normalizeActivitiDateVariables failed, keep original dateTime={}", s, e);
        }
    }

    /**
     * 校验BW应用发布的应用参数
     *
     * @param processApplyEntity
     * @param variables
     */
    private void checkAppReleasePublishProcess(ProcessApplyEntity processApplyEntity, Map<String, Object> variables) {
        String categroy = variables.get("category").toString();
        String environment = variables.get("environment").toString();
        List<String> application = JSONObject.parseArray((String) variables.get("application"), String.class);
        List<String> jobs = JSONObject.parseArray(application.get(0), String.class);
        String url = "/publish/jenkinsJob/";
        if (categroy.equals("后端组")) {
            url += "queryOaSameJob";
        } else {
            url += "queryOaJob";
        }
        if (environment.equals("生产环境")) {
            url += "?env=PRD&projects=";
        } else {
            url += "?env=UAT&projects=";
        }
        for (String b : jobs) {
            JSONObject app = JSONObject.parseObject(b);
            String jobName = (String) app.get("name");
            String projectName = (String) app.get("project_name");
            String content = CMDBUtil.getApiValue("publish-new-java", url + projectName);
            Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(content);
            if (String.valueOf(jsonMap.get("code")).equals("0")) {
                List<String> allJob = JSON.parseArray(jsonMap.get("data").toString(), String.class);
                Set<String> apiJobNames = new HashSet<>();
                for (String jobObj : allJob) {
                    apiJobNames.add((String) JSON.parseObject(jobObj).get("jobName"));
                }
                if (!apiJobNames.contains(jobName)) {
                    throw new ActivitiException("该上线环境/应用分类不存在:" + jobName);
                }
            }
        }
    }

    @OperLog(operModul = "任务锁定", operType = "任务锁定", operDesc = "任务锁定", operFlag = false)
    @ApiOperation("任务锁定")
    @PostMapping("/lock/{taskId}")
    public Result lockTask(@PathVariable(required = true) String taskId) {
        Optional<UserEntity> user = getUser();
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        HistoricTaskInstance historicTask = historyService.createHistoricTaskInstanceQuery().taskId(taskId)
                .singleResult();

        //任务有可能在执行锁定操作之前被审批
        if (ObjectUtils.isEmpty(task)) {
            if (!ObjectUtils.isEmpty(historicTask)) {
                StringBuilder strBuilder = new StringBuilder("该任务已被");
                Optional<UserEntity> completeUser = userService.findById(historicTask.getAssignee());
                strBuilder.append(completeUser.map(UserEntity::getName).orElse(""));
                strBuilder.append("审批！");
                return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, strBuilder.toString());
            } else {
                return ResultUtil.error(ResponseCodeEnum.TASK_NOT_EXISTS);
            }
        }

        //查询所有任务审批人，看操作人是否有锁定权限
        String assignee = task.getAssignee();
        List<IdentityLink> IdentityLinks = taskService.getIdentityLinksForTask(taskId);
        Set<String> cUsers = new HashSet<String>();
        cUsers.add(assignee);
        for (IdentityLink identity : IdentityLinks) {
            if (StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId())) {
                cUsers.add(identity.getUserId());
            }
            if (StringUtils.isNotEmpty(identity.getGroupId())) {
                String groupId = identity.getGroupId();
                Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
                if (ugs.size() > 0) {
                    Set<UserEntity> users = ugs.parallelStream().map(ug -> userService.findById(ug.getUserId()))
                            .filter(userOption -> userOption.isPresent()).map(uo -> uo.get())
                            .collect(Collectors.toSet());
                    users.forEach(fuser -> cUsers.add(fuser.getId()));
                }
            }
        }

        if (cUsers.contains(user.get().getId())) {
            try {
                if (StringUtils.isBlank(assignee)) {
                    taskService.claim(taskId, user.get().getId());
                } else {
                    return ResultUtil.error(ResponseCodeEnum.TASK_ALREADY_LOCKED);
                }
            } catch (ActivitiObjectNotFoundException e) {//执行锁定操作时任务已被审批
                if (historicTask != null) {
                    StringBuilder strBuilder = new StringBuilder("该任务已被");
                    Optional<UserEntity> completeUser = userService.findById(historicTask.getAssignee());
                    strBuilder.append(completeUser.map(UserEntity::getName).orElse(""));
                    strBuilder.append("审批！");
                    return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, strBuilder.toString());
                } else {
                    return ResultUtil.error(ResponseCodeEnum.TASK_NOT_EXISTS);
                }
            } catch (Exception e) {
                return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE);
            }
        } else {
            return ResultUtil.error(ResponseCodeEnum.USER_CAN_NOT_LOCK_TASK);
        }

        return ResultUtil.success(ResponseCodeEnum.LOCKED_SUCCESS);
    }

    @OperLog(operModul = "解锁任务", operType = "解锁任务", operDesc = "解锁任务", operFlag = false)
    @ApiOperation("解锁任务！")
    @PostMapping("/unlock/{taskId}")
    public Result unlockTask(@PathVariable(required = true) String taskId) throws Exception {
        Optional<UserEntity> user = getUser();
        Task task = Optional.ofNullable(taskService.createTaskQuery().taskId(taskId).singleResult())
                .orElseThrow(() -> new RuntimeException("解锁失败，任务未找到！"));

        //查询所有任务审批人，看操作人是否有锁定权限
        String assignee = task.getAssignee();
        List<IdentityLink> IdentityLinks = taskService.getIdentityLinksForTask(taskId);
        Set<String> cUsers = new HashSet<String>();
        cUsers.add(assignee);
        for (IdentityLink identity : IdentityLinks) {
            if (StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId())) {
                cUsers.add(identity.getUserId());
            }
            if (StringUtils.isNotEmpty(identity.getGroupId())) {
                String groupId = identity.getGroupId();
                Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
                if (ugs.size() > 0) {
                    Set<UserEntity> users = ugs.parallelStream().map(ug -> userService.findById(ug.getUserId()))
                            .filter(u -> u.isPresent()).map(u -> u.get()).collect(Collectors.toSet());
                    users.forEach(fuser -> cUsers.add(fuser.getId()));
                }
            }
        }

        if (cUsers.size() == 1 && cUsers.contains(user.get().getId())) {
            return ResultUtil.error(ResponseCodeEnum.TASK_ONLY_ONE_USER);
        }

        if (user.get().getId().equals(task.getAssignee()))
            taskService.unclaim(taskId);
        else
            return ResultUtil.error(ResponseCodeEnum.TASK_CAN_NOT_UNLOCK);
        return ResultUtil.success(ResponseCodeEnum.UNLOCKED_SUCCESS);
    }

    @OperLog(operModul = "提交预期完成时间", operType = "提交预期完成时间", operDesc = "接单人单独提交本段预期完成时间", operFlag = false)
    @ApiOperation("接单人单独提交预期完成时间（不推进流程）")
    @PostMapping("/expectCompleteTime/{taskId}")
    public Result submitExpectCompleteTime(@PathVariable(required = true) String taskId,
                                           @RequestParam(name = "uid", required = true) String uid,
                                           @RequestParam(name = "expectCompleteTime", required = false) String expectCompleteTime) {
        if (StringUtils.isBlank(expectCompleteTime)) {
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL, "请填写预期完成时间后再提交");
        }
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (ObjectUtils.isEmpty(task)) {
            HistoricTaskInstance historicTask = historyService.createHistoricTaskInstanceQuery().taskId(taskId)
                    .singleResult();
            if (!ObjectUtils.isEmpty(historicTask)) {
                return ResultUtil.error(ResponseCodeEnum.TASK_ALREADY_COMPLETE);
            }
            return ResultUtil.error(ResponseCodeEnum.TASK_NOT_EXISTS);
        }

        Set<String> cUsers = new HashSet<String>();
        if (StringUtils.isNotBlank(task.getAssignee())) {
            cUsers.add(task.getAssignee());
        }
        List<IdentityLink> identityLinks = taskService.getIdentityLinksForTask(taskId);
        for (IdentityLink identity : identityLinks) {
            if (StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId())) {
                cUsers.add(identity.getUserId());
            }
            if (StringUtils.isNotEmpty(identity.getGroupId())) {
                Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(identity.getGroupId());
                if (ugs != null && !ugs.isEmpty()) {
                    ugs.stream().map(UserGroupRelationEntity::getUserId).filter(StringUtils::isNotBlank)
                            .forEach(cUsers::add);
                }
            }
        }
        ProcessDelegateUserEntity processDelegateUsers = processDelegateUserService
                .findByProcessInstanceIdAndUserId(task.getProcessInstanceId(), uid);
        if (processDelegateUsers != null) {
            cUsers.add(uid);
        }
        if (!cUsers.contains(uid)) {
            return ResultUtil.error(ResponseCodeEnum.ILLEGAL_PARAMETERS, "当前用户无权填写本任务预期完成时间");
        }

        Optional<UserEntity> userOpt = userService.findById(uid);
        LocalDateTime completeTime;
        if (expectCompleteTime.length() <= 10) {
            completeTime = DateUtil.parseLocalDateTime(expectCompleteTime + " 00:00:00");
        } else {
            completeTime = DateUtil.parseLocalDateTime(expectCompleteTime);
        }

        ProcessNodeExpectTimeEntity entity = new ProcessNodeExpectTimeEntity();
        entity.setProcessInstanceId(task.getProcessInstanceId());
        entity.setTaskId(taskId);
        entity.setTaskDefinitionKey(task.getTaskDefinitionKey());
        entity.setTaskName(task.getName());
        entity.setUserId(uid);
        entity.setUserName(userOpt.map(UserEntity::getName).orElse(uid));
        entity.setExpectCompleteTime(completeTime);
        ProcessNodeExpectTimeEntity saved = processNodeExpectTimeService.upsert(entity);
        return ResultUtil.success(saved, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("查询流程节点预期完成时间列表")
    @GetMapping("/expectCompleteTime/list/{processInstanceId}")
    public Result listExpectCompleteTime(@PathVariable String processInstanceId) {
        List<ProcessNodeExpectTimeEntity> list =
                processNodeExpectTimeService.findByProcessInstanceId(processInstanceId);
        return ResultUtil.success(list, ResponseCodeEnum.GET_SUCCESS);
    }

    @OperLog(operModul = "执行任务", operType = "执行任务", operDesc = "执行任务", operFlag = false)
    @ApiOperation("执行任务！")
    @PostMapping("/execute/{taskId}")
    @CacheEvict(value = "process", allEntries = true)
    public Result executeTask(@PathVariable(required = true) String taskId,
                              @RequestParam(name = "uid", required = true) String uid,
                              @RequestParam(name = "params", required = true) String params) {
        Map<String, Object> ret = new HashMap<String, Object>();

        if (StringUtils.isBlank(redisTemplate.opsForValue().get(taskId))) {//任务ID缓存值为空，进行后续处理
            redisTemplate.opsForValue().setIfAbsent(taskId, uid, Duration.ofMinutes(10));//缓存数据库保存十分钟
            Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
            HistoricTaskInstance historicTask = historyService.createHistoricTaskInstanceQuery().taskId(taskId)
                    .singleResult();

            if (ObjectUtils.isEmpty(task)) {
                if (!ObjectUtils.isEmpty(historicTask)) {
                    StringBuilder strBuilder = new StringBuilder("该任务已被");
                    Optional<UserEntity> completeUser = userService.findById(historicTask.getAssignee());
                    strBuilder.append(completeUser.map(UserEntity::getName).orElse(""));
                    strBuilder.append("审批！");
                    return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, strBuilder.toString());
                } else {
                    return ResultUtil.error(ResponseCodeEnum.TASK_NOT_EXISTS);
                }
            }

            /** 查询能审批的人 **/
            //查询该任务审批人
            String assignee = task.getAssignee();
            //能够审批的人集合
            Set<String> cUsers = new HashSet<String>();
            if (StringUtils.isNotBlank(assignee))
                cUsers.add(assignee);

            //查出对应任务的组审批人
            List<IdentityLink> IdentityLinks = taskService.getIdentityLinksForTask(taskId);
            for (IdentityLink identity : IdentityLinks) {
                //有参与人的情况
                if (StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId())) {
                    cUsers.add(identity.getUserId());
                }
                //用户组的情况
                if (StringUtils.isNotEmpty(identity.getGroupId())) {
                    String groupId = identity.getGroupId();
                    //从user_group_relation里查询 组和用户的关系
                    Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(groupId);
                    //如果有值
                    if (ugs.size() > 0) {
                        //获取所有的用户id
                        Set<UserEntity> users = ugs.parallelStream().map(ug -> userService.findById(ug.getUserId()))
                                .filter(u -> u.isPresent()).map(u -> u.get()).collect(Collectors.toSet());
                        users.forEach(fuser -> cUsers.add(fuser.getId()));
                    }
                }
            }


            //判断当前登陆用户是否是被委托人 是-加入可以审批用户集合
            //流程代理用户 根据登录代理人获取委托人ID
            ProcessDelegateUserEntity processDelegateUsers = processDelegateUserService
                    .findByProcessInstanceIdAndUserId(task.getProcessInstanceId(), uid);
            if (processDelegateUsers != null)
                cUsers.add(uid);

            //代理用户
            //获取当前时间
            LocalDateTime nowTime = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String now = nowTime.format(formatter);
            //代理人信息
            List<DelegateUserEntity> delegateUsers = delegateUserService
                    .findByDelegateUserIdAndDelegateLastTimeAfter(uid, now);
            Set<String> delegateUserIds = delegateUsers.stream().map(DelegateUserEntity::getTaskUserId)
                    .collect(Collectors.toSet());
            delegateUserIds.retainAll(cUsers);
            if (delegateUserIds.size() > 0) {
                cUsers.add(uid);//添加代理用户进允许审批列表中
            }

            if (cUsers.contains(uid)) {
                //如果assignee为空 设置当前用户为审批人
                if (StringUtils.isBlank(assignee)) {
                    if (assignee != null) {
                        taskService.unclaim(taskId);
                    }
                    taskService.claim(taskId, uid);
                }
                //神经病写法 以上写法均没用
                if (StringUtils.isNotBlank(task.getAssignee()) && !uid.equals(task.getAssignee())) {//任务已被其他人申领
                    Optional<UserEntity> claimUser = userService.findById(task.getAssignee());
                    redisTemplate.delete(taskId);
                    return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE,
                            "任务审批失败，任务已被" + claimUser.map(UserEntity::getName)
                                    .orElse("用户ID为" + task.getAssignee() + "的用户") + "锁定！");
                }

                Map<String, Object> variables = new HashMap<String, Object>();
                JSONArray arr = JSONObject.parseArray(params);
                boolean reapply = false;
                for (Object obj : arr) {
                    @SuppressWarnings("unchecked") Map<String, Object> mapValue = (Map<String, Object>) obj;
                    //文件上传处理
                    if (mapValue.containsKey("type") && StringUtils.equals("upload", (String) mapValue.get("type"))
                            && mapValue.get("files") != null && !"".equals(mapValue.get("files")) && !"null"
                            .equals(mapValue.get("files"))) {
                        @SuppressWarnings("unchecked") List<JSONObject> fileJsonArray = (List<JSONObject>) mapValue
                                .get("files");
                        List<String> fileList = new ArrayList<String>();
                        for (JSONObject fileObj : fileJsonArray) {
                            String filePath = (String) fileObj.get("link");
                            fileList.add(filePath);
                        }
                        variables.put((String) mapValue.get("id"), StringUtils.join(fileList, ","));
                    } else if (mapValue.containsKey("id"))
                        variables.put((String) mapValue.get("id"),
                                (mapValue.get("value") == null || "".equals(mapValue.get("value"))) && (
                                        mapValue.get("children") != null || !"".equals(mapValue.get("children"))) ?
                                        JSON.toJSONString(mapValue.get("children")) :
                                        mapValue.get("value"));
                    else {
                        continue;
                    }

                    if (ProcessConstant.REAPPLY.equals(mapValue.get("id")))
                        reapply = true;
                }


                if (reapply) {
                    ProcessApplyEntity processApply = processApplyService
                            .findByProcessInstanceId(task.getProcessInstanceId());
                    if (!ObjectUtils.isEmpty(processApply)) {
                        String detail = processApply.getDetail();
                        JSONArray jsonArr = JSONObject.parseArray(detail);
                        jsonArr.add(arr);
                        detail = JSONObject.toJSONString(jsonArr);
                        processApply.setDetail(detail);
                        processApplyService.save(processApply);
                    }
                }

                ret.put("taskDefinitionKey", task.getTaskDefinitionKey());
                ret.put("processInstanceId", task.getProcessInstanceId());
                // 前端可能提交 yyyy-MM-dd HH:mm:ss；Activiti/Joda 只认 ISO，提交前转换流程变量
                normalizeActivitiDateVariables(variables);
                try {
                    taskService.complete(taskId, variables);
                } catch (ActivitiTaskAlreadyClaimedException e) {
                    Optional<UserEntity> claimUser = userService.findById(task.getAssignee());
                    StringBuilder stringBuilder = new StringBuilder("本任务正在由");
                    stringBuilder.append(claimUser.map(UserEntity::getName).orElse("用户ID为" + task.getAssignee() + "的用户")
                            + "审批！");
                    return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, stringBuilder.toString());
                } catch (ActivitiObjectNotFoundException e) {
                    if (historicTask != null) {
                        StringBuilder strBuilder = new StringBuilder("该任务已被");
                        Optional<UserEntity> completeUser = userService.findById(historicTask.getAssignee());
                        strBuilder.append(completeUser.map(UserEntity::getName)
                                .orElse("用户ID为" + historicTask.getAssignee() + "的用户"));
                        strBuilder.append("审批！");
                        return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, strBuilder.toString());
                    } else {
                        return ResultUtil.error(ResponseCodeEnum.TASK_NOT_EXISTS);
                    }
                } catch (ActivitiException e) {
                    redisTemplate.delete(taskId);
                    Throwable root = e;
                    while (root.getCause() != null && root.getCause() != root) {
                        root = root.getCause();
                    }
                    String rootMsg = root.getMessage();
                    String fullMsg = e.getMessage();
                    logger.error("executeTask ActivitiException, taskId={}, rootType={}, rootMsg={}, fullMsg={}",
                            taskId,
                            root.getClass().getName(),
                            rootMsg,
                            fullMsg,
                            e);
                    String tip;
                    if (StringUtils.isNotBlank(rootMsg) && !"null".equalsIgnoreCase(rootMsg.trim())) {
                        tip = rootMsg.trim();
                    } else if (StringUtils.isNotBlank(fullMsg) && !"null".equalsIgnoreCase(fullMsg.trim())) {
                        // Activiti 常包装为 "Exception while invoking TaskListener: xxx"
                        String[] parts = fullMsg.split(":");
                        tip = parts[parts.length - 1].trim();
                        if (StringUtils.isBlank(tip) || "null".equalsIgnoreCase(tip)) {
                            tip = "审批流转失败（任务监听器异常），请查看后端日志";
                        }
                    } else {
                        tip = "审批流转失败（" + root.getClass().getSimpleName() + "），请查看后端日志";
                    }
                    return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, tip);
                } catch (Exception e) {
                    redisTemplate.delete(taskId);
                    logger.error("executeTask Exception, taskId={}", taskId, e);
                    return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE,
                            StringUtils.isNotBlank(e.getMessage()) ? e.getMessage() : "审批执行异常");
                }
            } else {
                redisTemplate.delete(taskId);
                return ResultUtil.error(ResponseCodeEnum.USER_CAN_NOT_HANDLE_TASK);
            }
        } else {
            String userId = redisTemplate.opsForValue().get(taskId);
            Optional<UserEntity> claimUser = userService.findById(userId);
            StringBuilder stringBuilder = new StringBuilder("此任务正在由");
            stringBuilder.append(claimUser.map(UserEntity::getName).orElse("用户ID为" + userId + "的用户"));
            stringBuilder.append("审批，请稍后查看结果！");
            redisTemplate.delete(taskId);
            return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE, stringBuilder.toString());
        }
        return ResultUtil.success(ret, ResponseCodeEnum.EXECUTE_SUCCESS);
    }

    @ApiOperation("代理任务列表")
    @GetMapping("/delegate/list")
    public Result delegateTask(@RequestParam(name = "executionId", required = false) String executionId,
                               @PageableDefault(sort = {"startTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
        Optional<UserEntity> user = getUser();
        List<ProcessDelegateUserEntity> processDelegateUsers = processDelegateUserService
                .findByUserId(user.get().getId());
        List<String> processInstanceIds = processDelegateUsers.parallelStream()
                .map(ProcessDelegateUserEntity::getProcessInstanceId).collect(Collectors.toList());
        List<Task> tasks = processInstanceIds.isEmpty() ?
                new ArrayList<Task>() :
                taskService.createTaskQuery().processInstanceIdIn(processInstanceIds).list();//当前用户的代理流程的任务
        Set<String> taskIds = tasks.parallelStream().map(Task::getId).collect(Collectors.toSet());

        //任务指定人
        Set<String> uids = processDelegateUsers.parallelStream().map(ProcessDelegateUserEntity::getCreateUser)
                .collect(Collectors.toSet());

        Set<Task> sTask = new HashSet<Task>();
        //指派任务
        Set<Task> assignTask = tasks.parallelStream().filter(task -> uids.contains(task.getAssignee()))
                .collect(Collectors.toSet());//任务指定审批人 assign

        ExecutorService executor = Executors.newCachedThreadPool();
        //当前用户代理人所在的组的集合
        List<String> gids = uids.parallelStream()
                .map(uid -> CompletableFuture.supplyAsync(() -> userService.findById(uid), executor))
                .filter(ur -> ur.join().isPresent()).map(future -> future.thenApply(u -> u.get()))
                .map(future -> future.thenApply(u -> userGroupRelationService.findByUserId(u.getId())))
                .flatMap(future -> {
                    try {
                        return future.get().stream();
                    } catch (InterruptedException e1) {
                        e1.printStackTrace();
                    } catch (ExecutionException e1) {
                        e1.printStackTrace();
                    }
                    return null;
                }).map(ug -> groupService.findById(ug.getGroupId())).filter(g -> g != null).map(GroupEntity::getId)
                .distinct().collect(Collectors.toList());

        //组任务
        List<Task> gTask = gids.isEmpty() ?
                new ArrayList<Task>() :
                taskService.createTaskQuery().taskCandidateGroupIn(gids).list();
        List<Task> groupTask = gTask.parallelStream().filter(task -> taskIds.contains(task.getId()))
                .collect(Collectors.toList());

        //候选人任务
        String userIds = String.join(",", uids);
        List<Task> cTask = taskService.createNativeTaskQuery()
                .sql("select distinct RES.* from " + managementService.getTableName(TaskEntity.class)
                        + " RES inner join " + managementService.getTableName(IdentityLinkEntity.class)
                        + " I on I.TASK_ID_ = RES.ID_ WHERE I.TYPE_ = 'candidate' and ( I.USER_ID_ in (#{userIds}) ) order by RES.ID_ asc")
                .parameter("userIds", userIds).list();
        List<Task> candidateTask = cTask.parallelStream().filter(task -> taskIds.contains(task.getId()))
                .collect(Collectors.toList());

        sTask.addAll(assignTask);
        sTask.addAll(candidateTask);
        sTask.addAll(groupTask);

        //委托代理人
        LocalDateTime nowTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String now = nowTime.format(formatter);

        List<DelegateUserEntity> delegateUsers = delegateUserService
                .findByDelegateUserIdAndDelegateLastTimeAfter(user.get().getId(), now);
        Set<String> delegateUids = delegateUsers.parallelStream().map(DelegateUserEntity::getTaskUserId)
                .collect(Collectors.toSet());

        List<Task> activitiTasks = taskService.createTaskQuery().active().list();//当前活动的任务

        //指派任务
        Set<Task> assignDelegateTask = activitiTasks.parallelStream()
                .filter(task -> delegateUids.contains(task.getAssignee())).collect(Collectors.toSet());//任务指定审批人 assign

        //当前用户代理人所在的组的集合
        List<String> delegateUserGids = delegateUids.parallelStream()
                .map(uid -> CompletableFuture.supplyAsync(() -> userService.findById(uid), executor))
                .filter(ur -> ur.join().isPresent()).map(future -> future.thenApply(u -> u.get()))
                .map(future -> future.thenApply(u -> userGroupRelationService.findByUserId(u.getId())))
                .flatMap(future -> {
                    try {
                        return future.get().stream();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    } catch (ExecutionException e) {
                        e.printStackTrace();
                    }
                    return null;
                }).map(ug -> groupService.findById(ug.getGroupId())).filter(g -> g != null).map(GroupEntity::getId)
                .distinct().collect(Collectors.toList());

        //组任务
        List<Task> delegateGroupTask = delegateUserGids.isEmpty() ?
                new ArrayList<Task>() :
                taskService.createTaskQuery().taskCandidateGroupIn(delegateUserGids).list();

        //候选人任务
        String delegateUserIds = String.join(",", delegateUids);
        List<Task> delegateCandidateTask = taskService.createNativeTaskQuery()
                .sql("select distinct RES.* from " + managementService.getTableName(TaskEntity.class)
                        + " RES inner join " + managementService.getTableName(IdentityLinkEntity.class)
                        + " I on I.TASK_ID_ = RES.ID_ WHERE I.TYPE_ = 'candidate' and ( I.USER_ID_ in (#{userIds}) ) order by RES.ID_ asc")
                .parameter("userIds", delegateUserIds).list();

        sTask.addAll(assignDelegateTask);
        sTask.addAll(delegateGroupTask);
        sTask.addAll(delegateCandidateTask);
        List<TaskModel> taskModels = sTask.parallelStream().map(task -> {
            TaskModel taskModel = new TaskModel();
            taskModel.setId(task.getId());
            taskModel.setAssignee(task.getAssignee());
            taskModel.setName(task.getName());
            taskModel.setExecutionId(task.getExecutionId());
            taskModel.setProcessDefinitionId(task.getProcessDefinitionId());
            taskModel.setProcessInstanceId(task.getProcessInstanceId());
            taskModel.setTaskDefinitionKey(task.getTaskDefinitionKey());
            taskModel.setCreateTime(task.getCreateTime());
            taskModel.setDueDate(task.getDueDate());

            ProcessDefinition processDefinition = repositoryService.getProcessDefinition(task.getProcessDefinitionId());
            taskModel.setType(processDefinition.getName());

            ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(task.getProcessInstanceId());
            if (processApply != null) {
                taskModel.setProcessApply(processApply);
            }
            return taskModel;
        }).sorted(Comparator.comparing(TaskModel::getCreateTime).reversed()).collect(Collectors.toList());

        taskModels = (List<TaskModel>) CollectionUtil.removeDuplicateElement(taskModels, "id");

        if (StringUtils.isNotBlank(executionId)) {
            List<TaskModel> ts = taskModels.parallelStream().filter(task -> task.getExecutionId().contains(executionId))
                    .collect(Collectors.toList());
            return ResultUtil.success(ts, ResponseCodeEnum.GET_SUCCESS);
        }
        return ResultUtil.success(taskModels, ResponseCodeEnum.GET_SUCCESS);
    }

    /**
     * 审批任务委托（任务委托）
     *
     * @return
     */
    @PostMapping("/delegate/{taskId}/{userId}")
    public Result changeAssign(@PathVariable(required = true) String taskId,
                               @PathVariable(required = true) String userId) {
        taskService.delegateTask(taskId, userId);
        return ResultUtil.success(ResponseCodeEnum.DELEGATE_SUCCESS);
    }

    /**
     * 临时添加任务审批候选人
     */
    @OperLog(operModul = "任务管理-临时添加任务审批候选人", operType = "添加任务审批候选人", operDesc = "临时添加任务审批候选人")
    @PostMapping("/{taskId}/candidate/add/{userId}")
    public Result addTaskCandidates(@PathVariable(required = true) String taskId,
                                    @PathVariable(required = true) String userId) {
        taskService.addCandidateUser(taskId, userId);

        return ResultUtil.success(ResponseCodeEnum.CANDIDATE_ADD_SUCCESS);
    }

    /**
     * 提供给发布系统的接口，查询包网发布信息的
     *
     * @param processInstanceId
     * @return
     * @throws UnsupportedEncodingException
     */
    @OperLog(operModul = "提供给发布系统查询任务详情的接口", operType = "提供给发布系统查询任务详情的接口", operDesc = "提供给发布系统查询任务详情的接口", operFlag = false)
    @ApiOperation("提供给发布系统查询任务详情的接口")
    @GetMapping("/publish/taskInfo")
    public Result publishTask(String processInstanceId, String project_name) throws UnsupportedEncodingException {
        if (StringUtils.isEmpty(processInstanceId) || StringUtils.isEmpty(project_name)) {
            return ResultUtil.success(ResponseCodeEnum.ILLEGAL_PARAMETERS);
        }

        //如果中文乱码，线解决乱码
        Pattern p = Pattern.compile("[\u4e00-\u9fa5]");
        Matcher m = p.matcher(project_name);
        if (!m.find()) {
            project_name = new String(project_name.getBytes("ISO-8859-1"), "UTF-8");
            project_name = java.net.URLDecoder.decode(project_name, "UTF-8");
        }

        ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
        //设置流程启动表单参数
        String detail = processApplyEntity.getDetail();
        List<Object> detailJson = JSONArray.parseArray(detail);
        if (detailJson.size() == 1) {
            @SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
                    .get(0);//开始节点
            for (Map<String, Object> map : detailListMap) {
                //获取发布信息
                if ("application".equals(map.get("id"))) {//获取发布信息
                    if (map.keySet().contains("children") && map.get("children") != null) {
                        List<Object> json = MapUtil.publishJson(map.get("children").toString(), project_name);
                        return ResultUtil.success(json, ResponseCodeEnum.GET_SUCCESS);
                    } else {
                        return ResultUtil.success("获取失败", ResponseCodeEnum.ERROR);
                    }
                }
            }
        }
        return ResultUtil.success("获取失败", ResponseCodeEnum.ERROR);
    }

    /**
     * 提供给发布系统的接口，查询包网发布信息的
     *
     * @param processInstanceId
     * @return
     */
    @OperLog(operModul = "根据流程实例获取发布项目", operType = "根据流程实例获取发布项目", operDesc = "根据流程实例获取发布项目", operFlag = false)
    @ApiOperation("根据流程实例获取发布项目")
    @GetMapping("/publish/getPublishProjectName")
    public Result getProjectName(String processInstanceId) {
        ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
        //设置流程启动表单参数
        String detail = processApplyEntity.getDetail();
        List<Object> detailJson = JSONArray.parseArray(detail);
        if (detailJson.size() == 1) {
            @SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
                    .get(0);//开始节点
            for (Map<String, Object> map : detailListMap) {
                //获取发布项目信息
                if ("application".equals(map.get("id"))) {//获取发布项目信息
                    List<ProjectEntity> jsonList = MapUtil.publishProject(map.get("children").toString());
                    return ResultUtil.success(jsonList, ResponseCodeEnum.GET_SUCCESS);
                }
            }
        }
        return ResultUtil.success("获取失败", ResponseCodeEnum.ERROR);
    }

    @OperLog(operModul = "应用发布流程发布", operType = "应用发布流程发布", operDesc = "应用发布流程发布", operFlag = false)
    @ApiOperation("应用发布流程发布")
    @PostMapping("/publish/releaseJob")
    public Result releaseJob(@RequestBody AppJobOaReleaseVo appJobOaReleaseVo) {
        logger.info("--------appJobOaReleaseVo" + appJobOaReleaseVo);
        if (appJobOaReleaseVo == null || StringUtils.isBlank(appJobOaReleaseVo.getProcInstId())) {
            return ResultUtil.error(ResponseCodeEnum.ILLEGAL_PARAMETERS);
        }
        String procInstId = appJobOaReleaseVo.getProcInstId();
        Optional<UserEntity> user = getUser();
        appJobOaReleaseVo.setUserName(user.get().getName());
        appJobOaReleaseVo.setUserId(user.get().getId());
        ProcessApplyEntity process = processApplyService.findByProcessInstanceId(appJobOaReleaseVo.getProcInstId());
        appJobOaReleaseVo.setProcessType(process.getType());
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest();
        String initiatorIp = IPUtils.getIpAddr(request);
        String resultMsg = CMDBUtil
                .postApiValue("publish-new-java", "/publish/jenkinsJob/oa/buildMultiByProcInstId", appJobOaReleaseVo);


        cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(resultMsg);
        int code = (Integer) jsonObject.get("code");
        if (code == 0) {
            cn.hutool.json.JSONArray hisIds = (cn.hutool.json.JSONArray) jsonObject.get("data");
            if (hisIds == null || hisIds.size() == 0) {
                return ResultUtil.error(ResponseCodeEnum.ERROR, "发布失败");
            }
            for (int i = 0; i < hisIds.size(); i++) {
                Object hisIdObj = hisIds.get(i);
                String publishId = hisIdObj.toString();
                JobOaReleaseVo job = PublishTraceHelper.resolveJob(appJobOaReleaseVo, i);
                String jobName = job == null ? null : job.getJobName();
                String commitHash = job == null ? null : PublishTraceHelper.resolveCommitHash(job.getParamMap());
                String rollbackHash = job == null ? null : PublishTraceHelper.resolveRollbackHash(job.getParamMap());
                PublishTraceHelper.logReleaseSubmit(procInstId, publishId, jobName, commitHash, rollbackHash,
                        user.get().getId(), user.get().getName(), initiatorIp);
                ProcessPublishHisEntity entity = new ProcessPublishHisEntity();
                entity.setHistoryId(publishId);
                entity.setProcInstId(procInstId);
                entity.setDeployTime(LocalDateTime.now());
                int hisId = (Integer) hisIdObj;
                logger.info("====ProcInstId:[{}]====", procInstId);
                logger.info("====hisId:[{}]====", hisId);
                processPublishHisService.save(entity);
            }
        }
        return ResultUtil.success(resultMsg, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("流程实例发布应用历史记录")
    @GetMapping("/publish/history/{procInstId}")
    public Result queryProcInstPublishHistory(@PathVariable(name = "procInstId", required = true) String procInstId) {


        Boolean currentUndertakeStatus = getCurrentUndertakeStatus(procInstId);

        logger.info("********************发布详情：" + currentUndertakeStatus);

        List<ProcessPublishHisEntity> publishHies = processPublishHisService.selectByProcInstId(procInstId);
        if (publishHies == null || publishHies.size() == 0) {
            return ResultUtil.success(ResponseCodeEnum.QUERY_SUCCESS);
        }
        List<ProcessPublishHisEntity> hisIds = processPublishHisService.selectByProcInstId(procInstId);
        if (hisIds == null || hisIds.size() == 0) {
            return ResultUtil.error(ResponseCodeEnum.ERROR, "发布记录为空");
        }
        List<String> publishHisIds = hisIds.stream().map(ProcessPublishHisEntity::getHistoryId)
                .collect(Collectors.toList());
        String ids = cn.hutool.core.collection.CollectionUtil.join(publishHisIds, ",");
        logger.info("=========procInstId:[{}]====publishHisIds:[{}]==========", procInstId, hisIds);
        Map<String, Object> param = new HashMap<>();
        param.put("ids", ids);
        String responseData = CMDBUtil.executeApiRequest("publish-new-java", "/publish/history/muilt", "GET", param);
        if (StrUtil.isEmpty(responseData)) {
            return ResultUtil.error(ResponseCodeEnum.ERROR);
        }
        List<JenkinsJobHistoryVO> histories = JSONUtil
                .toList(JSONUtil.parseArray(responseData), JenkinsJobHistoryVO.class);

        histories.forEach(historie -> {
            historie.setCurrentUndertakeStatus(currentUndertakeStatus);
            boolean publishing = PublishStatusHelper.isPublishing(historie.getPublishStatus());
            historie.setPublishing(publishing);
            historie.setCanCancelPublish(publishing && Boolean.TRUE.equals(currentUndertakeStatus));
        });

        return ResultUtil.success(histories, ResponseCodeEnum.SUCCESS);
    }

    @OperLog(operModul = "应用发布流程终止发布", operType = "应用发布流程终止发布", operDesc = "应用发布流程终止发布", operFlag = false)
    @ApiOperation("应用发布流程终止发布")
    @GetMapping("/publish/terminateJob/{hisId}")
    public Result terminateJob(@PathVariable(value = "hisId") Integer hisId) {
        Optional<UserEntity> user = getUser();
        String userName = user.get().getName();
        String userId = user.get().getId();
        String url = "/publish/jenkinsJob/oa/terminate/" + hisId + "?userId=" + userId + "&userName=" + userName;
        String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
        return ResultUtil.success(resultMsg, ResponseCodeEnum.SUCCESS);
    }

    @OperLog(operModul = "应用发布流程取消发布", operType = "应用发布流程取消发布", operDesc = "终止当前流程实例下所有进行中的发布", operFlag = false)
    @ApiOperation("取消发布（终止当前流程实例下所有进行中的发布任务）")
    @PostMapping("/publish/cancel/{procInstId}")
    public Result cancelPublish(@PathVariable(name = "procInstId") String procInstId) {
        if (StringUtils.isBlank(procInstId)) {
            return ResultUtil.error(ResponseCodeEnum.ILLEGAL_PARAMETERS);
        }
        Optional<UserEntity> user = getUser();
        List<JenkinsJobHistoryVO> histories = loadJenkinsJobHistories(procInstId);
        List<Integer> publishingIds = histories.stream()
                .filter(h -> PublishStatusHelper.isPublishing(h.getPublishStatus()))
                .map(JenkinsJobHistoryVO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (publishingIds.isEmpty()) {
            return ResultUtil.error(ResponseCodeEnum.ERROR, "当前没有进行中的发布任务");
        }
        logger.info("取消发布 procInstId={}, publishingIds={}", procInstId, publishingIds);
        List<String> terminateResults = new ArrayList<>();
        for (Integer hisId : publishingIds) {
            terminateResults.add(invokeTerminatePublishJob(hisId, user.get()));
        }
        return ResultUtil.success(terminateResults, ResponseCodeEnum.SUCCESS);
    }

    private List<JenkinsJobHistoryVO> loadJenkinsJobHistories(String procInstId) {
        List<ProcessPublishHisEntity> publishHies = processPublishHisService.selectByProcInstId(procInstId);
        if (publishHies == null || publishHies.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> publishHisIds = publishHies.stream().map(ProcessPublishHisEntity::getHistoryId)
                .collect(Collectors.toList());
        String ids = cn.hutool.core.collection.CollectionUtil.join(publishHisIds, ",");
        logger.info("=========procInstId:[{}]====publishHisIds:[{}]==========", procInstId, publishHisIds);
        Map<String, Object> param = new HashMap<>();
        param.put("ids", ids);
        String responseData = CMDBUtil.executeApiRequest("publish-new-java", "/publish/history/muilt", "GET", param);
        if (StrUtil.isEmpty(responseData)) {
            return Collections.emptyList();
        }
        return JSONUtil.toList(JSONUtil.parseArray(responseData), JenkinsJobHistoryVO.class);
    }

    private void logPublishProcessApply(ProcessApplyEntity processApply) {
        if (processApply == null || StringUtils.isBlank(processApply.getProcessInstanceId())) {
            return;
        }
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                    .getRequest();
            PublishTraceHelper.logProcessApply(processApply.getProcessInstanceId(), processApply.getUserId(),
                    processApply.getUserName(), IPUtils.getIpAddr(request), processApply.getProjectName(),
                    processApply.getDetail());
        } catch (Exception e) {
            logger.debug("logPublishProcessApply skipped: {}", e.getMessage());
        }
    }

    private String invokeTerminatePublishJob(Integer hisId, UserEntity user) {
        String url = "/publish/jenkinsJob/oa/terminate/" + hisId + "?userId=" + user.getId() + "&userName="
                + user.getName();
        return CMDBUtil.getApiValue("publish-new-java", url);
    }

    public Boolean getCurrentUndertakeStatus(String procInstId) {

        Optional<UserEntity> userEntity = getUser();

        String userName = "";
        if (userEntity.isPresent()) {
            UserEntity user = userEntity.get();

            userName = user.getName();

        }

        logger.info("********************登录用户名：" + userName);

        List<Task> tasks = taskService.createTaskQuery().processInstanceId(procInstId).active().list();

        for (Task task : tasks) {

            Map<String, Object> element = new HashMap<String, Object>();

            String assign = task.getAssignee();

            //获取当前任务可参与人

            logger.info("******************assign:{}", assign);
            logger.info("******************task:{}", task);

            if (StringUtils.isNotBlank(assign) && !StringUtils.equals("流程系统", assign)) {
                //任务被申领，只显示任务锁定人
                Optional<UserEntity> user = userService.findById(assign);
                logger.info("**************user:{}", user);
                if (!user.isPresent()) {
                    return true;
                }
                String name = user.get().getName();

                if (userName.equals(name)) {
                    return true;
                }
            } else {
                Set<String> runTaskUserNames = TaskUtil.findRunTaskUserNames(task);

                if (runTaskUserNames.contains(userName)) {

                    return true;
                }

            }
        }

        return false;
    }

    @Autowired
    private RedisUtils redisUtils;

    @Resource
    private TelegramRobotClient telegramRobotClient;
    /**
     * 开发人员专用接口  已注册  清理一些系统数据
     */
//    @GetMapping("/proxy")
    public Result testProxy() {

        return ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }


}
