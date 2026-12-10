package com.yabo.process.listener.dcEbPayOnline;
import java.util.*;
public class DcEbpayAlertTemplateTest {
    public static void main(String[] args) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("starterName", "880810");
        fields.put("processTitle", "risk");
        fields.put("projectName", "EBPAY");
        fields.put("environment", "预发环境");
        fields.put("releaseType", "常规发布");
        fields.put("needDbaSupport", true);
        fields.put("hasMiddlewareChange", true);
        fields.put("dbaDocumentUrl", "https://example.com/db?a=1&b=2");
        fields.put("middlewareChangeContent", "更新 nacos\nhttps://example.com/change");
        fields.put("application", "[[{\"name\":\"uat/pre-risk-manager\",\"parameters\":{\"check_commitID\":\"abc123\",\"gitBranch\":\"origin/uat\",\"remark\":\"验证\"}}]]");
        String result = DcEbpayAlertTemplate.render("process-1", fields, "当前任务受理人：未认领\n");
        for (String expected : Arrays.asList("流程申请人：880810", "DBA 处理项", "业务运维处理项", "文档链接地址：\nhttps://example.com/change", "@db_om_support", "@GsuFQET", "应用名称：uat/pre-risk-manager", "check_commitID：abc123", "git分支：origin/uat", "备注：验证", "当前任务受理人：未认领")) {
            if (!result.contains(expected)) throw new AssertionError(expected);
        }
        fields.put("needDbaSupport", false); fields.put("hasMiddlewareChange", false);
        result = DcEbpayAlertTemplate.render("process-1", fields, "");
        if (result.contains("处理项") || result.contains("@GsuFQET") || result.contains("@db_om_support")) throw new AssertionError("hidden sections");
        System.out.println("PASS: unified template, applicant, optional sections, business URL, application details");
    }
}
