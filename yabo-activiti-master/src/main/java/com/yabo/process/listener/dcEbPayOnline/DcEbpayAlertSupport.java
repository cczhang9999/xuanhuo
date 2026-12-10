package com.yabo.process.listener.dcEbPayOnline;

import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.process.forest.TelegramRobotClient;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.TelegramImResolveUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** DC-ebpay 专用通知，群路由由系统配置提供，不回退到其他业务群。 */
public final class DcEbpayAlertSupport {
    private static final Logger LOG = LoggerFactory.getLogger(DcEbpayAlertSupport.class);
    private static final String MODEL_KEY = "dcEbpayReleaseProcess";
    private static final int MESSAGE_SIZE = 3500;

    private DcEbpayAlertSupport() { }

    public static void notifySupport(DelegateTask task) {
        try {
            Map<String, Object> fields = new HashMap<>(task.getVariables());
            if (task instanceof org.activiti.engine.impl.persistence.entity.TaskEntity) {
                for (org.activiti.engine.impl.persistence.entity.IdentityLinkEntity link :
                        ((org.activiti.engine.impl.persistence.entity.TaskEntity) task).getProcessInstance().getIdentityLinks()) {
                    if ("starter".equals(link.getType())) fields.put("starterName", DcEbpayTaskContext.userName(link.getUserId()));
                }
            }
            notifySupport(task.getProcessDefinitionId(), task.getProcessInstanceId(),
                    fields, task::setVariable, DcEbpayTaskContext.describe(task));
        } catch (Exception e) {
            LOG.error("DC-ebpay 支持通知读取失败", e);
        }
    }

    public static void notifySupport(RuntimeService runtime, String definitionId, String processId) {
        if (!isEbpay(definitionId)) return;
        try {
            notifySupport(definitionId, processId, runtime.getVariables(processId),
                    (key, sent) -> runtime.setVariable(processId, key, sent), DcEbpayTaskContext.currentTasks(processId));
        } catch (Exception e) {
            LOG.error("DC-ebpay 支持通知读取失败, processInstanceId={}", processId, e);
        }
    }

    private static void notifySupport(String definitionId, String processId,
                                      Map<String, Object> fields, SentRecorder recorder, String taskContext) {
        if (!isEbpay(definitionId)) return;
        try {
            if (enabled(fields.get("needDbaSupport")) || enabled(fields.get("hasMiddlewareChange"))) {
                sendOnce("alert", DcEbpayAlertTemplate.render(processId, fields, taskContext),
                        "dcEbpaySupportAlert", fields, recorder);
            }
        } catch (Exception e) {
            LOG.error("DC-ebpay 支持通知失败, processInstanceId={}", processId, e);
        }
    }

    /** 在日志轮询确认服务失败时调用；按发布 ID 及消息分片记录已发送状态。 */
    public static void notifyFailure(TaskService taskService, Task task, String jobName,
                                     String publishId, String consoleLog) {
        if (!isEbpay(task.getProcessDefinitionId())) return;
        try {
            Map<String, Object> fields = taskService.getVariables(task.getId());
            String text = DcEbpayAlertTemplate.render(task.getProcessInstanceId(), fields,
                    DcEbpayTaskContext.describe(taskService, task))
                    + "服务发布失败\n应用：" + jobName + "\n发布 ID：" + publishId + "\n"
                    + documentLinks(fields) + "发布详情日志最后 100 行：\n" + tailLines(consoleLog, 100);
            sendOnce("failure", text, "dcEbpayFailureAlert_" + publishId, fields,
                    (key, sent) -> taskService.setVariable(task.getId(), key, sent));
        } catch (Exception e) {
            LOG.error("DC-ebpay 失败日志通知失败, processInstanceId={}, publishId={}",
                    task.getProcessInstanceId(), publishId, e);
        }
    }

    /** 发布接口拒绝、空结果或调用异常时，尚无构建日志，发送接口失败原因。 */
    public static void notifyStartFailure(DelegateTask task, String reason) {
        if (!isEbpay(task.getProcessDefinitionId())) return;
        try {
            Map<String, Object> fields = new HashMap<>(task.getVariables());
            String text = DcEbpayAlertTemplate.render(task.getProcessInstanceId(), fields,
                    DcEbpayTaskContext.describe(task))
                    + "发布启动失败\n失败阶段：Jenkins 配置 / 触发发布\n"
                    + "构建日志：本次启动未确认成功，无可用构建日志；如有部分任务已启动，请核对发布详情。\n"
                    + "失败原因 / 接口返回：\n" + (value(reason).isEmpty() ? "发布接口未返回有效结果" : reason);
            sendOnce("failure", text, "dcEbpayStartFailureAlert_" + task.getId(), fields, task::setVariable);
        } catch (Exception e) {
            LOG.error("DC-ebpay 发布启动失败通知异常, processInstanceId={}", task.getProcessInstanceId(), e);
        }
    }

    static boolean isEbpay(String definitionId) {
        return definitionId != null && MODEL_KEY.equals(definitionId.split(":", 2)[0]);
    }

    static boolean enabled(Object value) {
        return Boolean.TRUE.equals(value) || "true".equalsIgnoreCase(String.valueOf(value))
                || "是".equals(value);
    }

    private static String value(Object value) {
        return value == null || "null".equals(value) ? "" : String.valueOf(value).trim();
    }

    private static String header(String processId, Map<String, Object> fields) {
        return "DC-ebpay 应用发布\n流程编号：" + processId + "\n流程标题："
                + value(fields.get("processTitle")) + "\n";
    }

    public static String documentLinks(Map<String, Object> fields) {
        String url = value(fields.get("dbaDocumentUrl"));
        return enabled(fields.get("needDbaSupport")) && !url.isEmpty() ? "文档链接：" + url + "\n" : "";
    }

    static String tailLines(String log, int limit) {
        if (log == null || log.isEmpty() || limit <= 0) return "";
        String normalized = log.replace("\r\n", "\n").replace('\r', '\n');
        // 末尾换行是最后一行的终止符，不额外计一行。
        int end = normalized.endsWith("\n") ? normalized.length() - 1 : normalized.length();
        int start = end;
        for (int line = 0; line < limit; line++) {
            int previous = normalized.lastIndexOf('\n', start - 1);
            if (previous < 0) return normalized.substring(0, end);
            start = previous;
        }
        return normalized.substring(start + 1, end);
    }

    static List<String> splitMessage(String text) {
        List<String> parts = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(text.length(), start + MESSAGE_SIZE);
            if (end < text.length()) {
                int newline = text.lastIndexOf('\n', end - 1);
                if (newline >= start) end = newline + 1;
                else if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
            }
            parts.add(text.substring(start, end));
            start = end;
        }
        return parts;
    }

    private interface SentRecorder { void record(String key, Object sent); }

    private static void sendOnce(String route, String text, String marker,
                                 Map<String, Object> fields, SentRecorder recorder) {
        if (enabled(fields.get(marker))) return;
        List<String> parts = splitMessage(text);
        for (int i = 0; i < parts.size(); i++) {
            String partMarker = marker + "_part_" + i;
            if (enabled(fields.get(partMarker))) continue;
            String prefix = parts.size() > 1 ? "[" + (i + 1) + "/" + parts.size() + "]\n" : "";
            if (!send(route, prefix + parts.get(i))) return;
            recorder.record(partMarker, true);
        }
        recorder.record(marker, true);
    }

    private static boolean send(String route, String text) {
        Map<String, String> config = ConfigurationPrestrain.configurations;
        if (!Boolean.parseBoolean(config.get("idc.notify.task.notify.telegram.open"))) return false;
        String prefix = "dc.ebpay.notify." + route;
        Integer imId = TelegramImResolveUtil.parseConfigInt(config.get(prefix + ".im_id"));
        String imName = config.get(prefix + ".im_name");
        if (StringUtils.isBlank(imName)) {
            LOG.warn("DC-ebpay 告警未发送，缺少群名称配置：{}.im_name", prefix);
            return false;
        }
        Map<String, Object> payload = new HashMap<>();
        if (imId != null) payload.put("im_id", imId);
        payload.put("im_name", imName.trim());
        payload.put("source_name", "审批系统");
        payload.put("text", text);
        try {
            LOG.info("DC-ebpay 准备发送告警, route={}, im_name={}, im_id={}", route, imName, imId);
            Map response = ApplicationContextUtil.getObject(TelegramRobotClient.class).sendTelegram(
                    config.get("robot.system.url"), config.get("cmdb.fetch.token"), payload);
            if (response != null && (Boolean.TRUE.equals(response.get("success"))
                    || "0".equals(String.valueOf(response.get("code")))
                    || "200".equals(String.valueOf(response.get("code"))))) {
                LOG.info("DC-ebpay 告警网关确认成功, route={}, im_name={}", route, imName);
                return true;
            }
            LOG.warn("DC-ebpay 告警网关未确认成功, route={}, im_name={}, code={}",
                    route, imName, response == null ? null : response.get("code"));
        } catch (Exception e) {
            LOG.error("DC-ebpay 告警发送失败, route={}", route, e);
        }
        return false;
    }
}
