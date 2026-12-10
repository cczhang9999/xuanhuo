package com.yabo.process.listener.dcEbPayOnline;

import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.process.forest.TelegramRobotClient;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.task.Task;
import org.springframework.context.ApplicationContext;

import java.lang.reflect.Proxy;
import java.util.*;

/** 无外部服务依赖的回归测试；通过 main 运行，不启动 Spring / 数据库 / 真实机器人。 */
public class DcEbpayAlertSupportTest {
    private static int checks;
    private static void check(boolean condition) {
        checks++;
        if (!condition) throw new AssertionError("Check " + checks + " failed");
    }
    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type}, handler);
    }
    public static void main(String[] args) {
        StringBuilder log = new StringBuilder();
        for (int i = 1; i <= 105; i++) log.append("line-").append(i).append("\r\n");
        String tail = DcEbpayAlertSupport.tailLines(log.toString(), 100);
        check(tail.split("\n", -1).length == 100);
        check(tail.startsWith("line-6\n") && tail.endsWith("line-105"));
        check("one\ntwo".equals(DcEbpayAlertSupport.tailLines("one\r\ntwo", 100)));
        check("one\ntwo".equals(DcEbpayAlertSupport.tailLines("one\ntwo\n", 100)));
        check("".equals(DcEbpayAlertSupport.tailLines(null, 100)));
        check("two".equals(DcEbpayAlertSupport.tailLines("one\ntwo", 1)));
        check("one\n".equals(DcEbpayAlertSupport.tailLines("one\n\n", 100)));
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 4000; i++) longText.append("中😀");
        List<String> parts = DcEbpayAlertSupport.splitMessage(longText.toString());
        check(String.join("", parts).equals(longText.toString()));
        for (String part : parts) {
            check(part.length() <= 3500);
            check(!Character.isHighSurrogate(part.charAt(part.length() - 1)));
        }

        List<Map<String, Object>> messages = new ArrayList<>();
        final boolean[] gatewayOk = {true};
        TelegramRobotClient robot = (url, token, payload) -> {
            messages.add(new HashMap<>(payload));
            return Collections.singletonMap("code", gatewayOk[0] ? 0 : 500);
        };
        new ApplicationContextUtil().setApplicationContext(proxy(ApplicationContext.class,
                (p, method, values) -> robot));
        Map<String, String> config = ConfigurationPrestrain.configurations;
        config.put("idc.notify.task.notify.telegram.open", "true");
        config.put("dc.ebpay.notify.alert.im_id", "101");
        config.put("dc.ebpay.notify.alert.im_name", "test-alert");
        config.put("dc.ebpay.notify.failure.im_id", "202");
        config.put("dc.ebpay.notify.failure.im_name", "test-uat");
        Map<String, Object> fields = new HashMap<>();
        final String[] model = {"dcEbpayReleaseProcess:1:42"};
        DelegateTask task = proxy(DelegateTask.class, (p, method, values) -> {
            switch (method.getName()) {
                case "getProcessDefinitionId": return model[0];
                case "getProcessInstanceId": return "process-1";
                case "getVariables": return new HashMap<>(fields);
                case "setVariable": fields.put((String) values[0], values[1]); return null;
                default: return null;
            }
        });
        DcEbpayAlertSupport.notifySupport(task);
        check(messages.isEmpty());
        fields.put("needDbaSupport", true);
        fields.put("dbaDocumentUrl", "https://example.com/db?release=1&env=uat");
        fields.put("hasMiddlewareChange", true);
        fields.put("middlewareChangeContent", "更新 nacos；https://example.com/change");
        DcEbpayAlertSupport.notifySupport(task);
        check(messages.size() == 1);
        check(messages.get(0).get("im_id").equals(101) && messages.get(0).get("im_id").equals(101));
        check(messages.get(0).get("text").toString().contains("@db_om_support"));
        check(messages.get(0).get("text").toString().contains("@GsuFQET"));
        check(messages.get(0).get("text").toString().contains("文档链接地址：https://example.com/db?release=1&env=uat"));
        check(messages.get(0).get("text").toString().contains("https://example.com/change"));
        DcEbpayAlertSupport.notifySupport(task);
        check(messages.size() == 1);

        Task jobTask = proxy(Task.class, (p, method, values) -> {
            switch (method.getName()) {
                case "getProcessDefinitionId": return model[0];
                case "getProcessInstanceId": return "process-1";
                case "getId": return "task-2";
                default: return null;
            }
        });
        TaskService taskService = proxy(TaskService.class, (p, method, values) -> {
            if (method.getName().equals("getVariables")) return new HashMap<>(fields);
            if (method.getName().equals("setVariable")) fields.put((String) values[1], values[2]);
            return null;
        });
        DcEbpayAlertSupport.notifyFailure(taskService, jobTask, "service-a", "1001", log.toString());
        check(messages.size() == 2 && messages.get(1).get("im_id").equals(202));
        check(messages.get(1).get("text").toString().contains(tail));
        check(messages.get(1).get("text").toString().contains("文档链接：https://example.com/db"));
        DcEbpayAlertSupport.notifyFailure(taskService, jobTask, "service-a", "1001", log.toString());
        check(messages.size() == 2);
        gatewayOk[0] = false;
        DcEbpayAlertSupport.notifyFailure(taskService, jobTask, "service-b", "1002", "failure");
        check(!fields.containsKey("dcEbpayFailureAlert_1002"));
        gatewayOk[0] = true;
        DcEbpayAlertSupport.notifyFailure(taskService, jobTask, "service-b", "1002", "failure");
        check(Boolean.TRUE.equals(fields.get("dcEbpayFailureAlert_1002")));
        int previous = messages.size();
        model[0] = "dcReleaseProcess:1:42";
        DcEbpayAlertSupport.notifyFailure(taskService, jobTask, "service-c", "1003", "failure");
        check(messages.size() == previous);
        model[0] = "dcEbpayReleaseProcess:1:42";
        config.remove("dc.ebpay.notify.failure.im_id");
        DcEbpayAlertSupport.notifyFailure(taskService, jobTask, "service-c", "1003", "failure");
        check(messages.size() == previous);
        check(!fields.containsKey("dcEbpayFailureAlert_1003"));
        System.out.println("PASS: " + checks + " checks (tail, chunks, shared routes, mentions, URLs, dedup, gateway failure, model isolation)");
    }
}
