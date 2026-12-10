package com.yabo.process.listener.dcEbPayOnline;

import com.alibaba.fastjson.JSON;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ApplicationContextUtil;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** DC-ebpay 通知的统一纯文本排版，URL 及账号保留原文。 */
public final class DcEbpayAlertTemplate {
    private DcEbpayAlertTemplate() { }
    private static String text(Object value) {
        return value == null || "null".equals(value) ? "" : String.valueOf(value);
    }
    public static String render(String processId, Map<String, Object> fields, String taskContext) {
        String starter = text(fields.get("starterName"));
        if (starter.isEmpty()) try {
            ProcessApplyEntity apply = ApplicationContextUtil.getObject(ProcessApplyService.class)
                    .findByProcessInstanceId(processId);
            if (apply != null) starter = DcEbpayTaskContext.userName(apply.getUserId());
        } catch (Exception ignored) { /* 创建监听器执行时申请记录可能尚未关联流程编号。 */ }
        StringBuilder out = new StringBuilder("流程编号：").append(processId)
                .append("\n流程标题：").append(text(fields.get("processTitle")))
                .append("\n流程类型：DC-ebpay应用发布流程")
                .append("\n流程申请人：").append(starter.isEmpty() ? "暂无法获取" : starter)
                .append("\n").append(taskContext).append("\n");
        if (DcEbpayAlertSupport.enabled(fields.get("needDbaSupport"))) {
            out.append("──────── DBA 处理项 ────────\n文档链接地址：")
                    .append(text(fields.get("dbaDocumentUrl"))).append("\n@db_om_support\n\n");
        }
        if (DcEbpayAlertSupport.enabled(fields.get("hasMiddlewareChange"))) {
            String change = text(fields.get("middlewareChangeContent"));
            out.append("──────── 业务运维处理项 ────────\n变更 / 需求内容：\n").append(change).append("\n");
            Matcher links = Pattern.compile("https?://[^\\s<>\"，。；、]+").matcher(change);
            Set<String> urls = new LinkedHashSet<>();
            while (links.find()) urls.add(links.group());
            if (!urls.isEmpty()) out.append("文档链接地址：\n").append(String.join("\n", urls)).append("\n");
            out.append("@GsuFQET\n\n");
        }
        out.append("──────── 表单信息 ────────\n项目名称：").append(text(fields.get("projectName")))
                .append("\n上线环境：").append(text(fields.get("environment")))
                .append("\n发布类型：").append(text(fields.get("releaseType")))
                .append("\n备注：").append(text(fields.get("remark")))
                .append("\n");
        Object applications = fields.get("application");
        try {
            if (applications instanceof String && !text(applications).isEmpty()) applications = JSON.parse((String) applications);
            appendApplications(out, applications);
        } catch (Exception e) { out.append("应用明细解析失败，请查看发布单\n"); }
        return out.toString();
    }
    private static void appendApplications(StringBuilder out, Object applications) {
        if (applications instanceof Iterable) {
            for (Object app : (Iterable<?>) applications) appendApplications(out, app);
        } else if (applications instanceof Map) {
            Map<?, ?> app = (Map<?, ?>) applications;
            Map<?, ?> parameters = app.get("parameters") instanceof Map ? (Map<?, ?>) app.get("parameters") : Collections.emptyMap();
            out.append("━━━━━━━━━━━━━━━━━━━━\n应用名称：").append(text(app.get("name")))
                    .append("\ncheck_commitID：").append(text(parameters.get("check_commitID")))
                    .append("\ngit分支：").append(text(parameters.get("gitBranch")))
                    .append("\n备注：").append(text(parameters.get("remark")))
                    .append("\n━━━━━━━━━━━━━━━━━━━━\n");
        }
    }
}
