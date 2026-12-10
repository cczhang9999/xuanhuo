package com.yabo.process.listener.dcEbPayOnline;

import com.yabo.util.ApplicationContextUtil;
import com.yabo.system.service.UserService;
import com.yabo.system.entity.UserEntity;
import org.activiti.engine.task.IdentityLink;
import org.springframework.context.ApplicationContext;
import java.lang.reflect.Proxy;
import java.util.*;

public class DcEbpayTaskContextTest {
    @SuppressWarnings("unchecked")
    static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type}, handler);
    }
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        UserService users = proxy(UserService.class, (p, m, a) -> {
            UserEntity user = new UserEntity(); user.setName("审批人" + a[0]); return Optional.of(user);
        });
        new ApplicationContextUtil().setApplicationContext(proxy(ApplicationContext.class, (p,m,a)->users));
        IdentityLink candidate = proxy(IdentityLink.class, (p,m,a)-> {
            if (m.getName().equals("getType")) return "candidate";
            if (m.getName().equals("getUserId")) return "881110";
            return null;
        });
        String unclaimed = DcEbpayTaskContext.describe("确认", null, Arrays.asList(candidate, candidate));
        check(unclaimed.contains("当前任务受理人：未认领"));
        check(unclaimed.contains("当前任务候选人：@审批人881110\n"));
        check(unclaimed.indexOf("审批人881110") == unclaimed.lastIndexOf("审批人881110"));
        String assigned = DcEbpayTaskContext.describe("确认", "881110", Arrays.asList(candidate));
        check(assigned.contains("当前任务受理人：@审批人881110"));
        check(assigned.contains("当前任务候选人：无"));
        String rendered = DcEbpayTaskContext.appendMissing("自定义告警正文", assigned);
        check(rendered.contains("当前任务节点：确认"));
        check(DcEbpayTaskContext.appendMissing(rendered, assigned).equals(rendered));
        check(DcEbpayTaskContext.describe("自动发布", null, null).contains("当前任务审批组：无"));
        System.out.println("PASS: task context (assigned, unclaimed, candidate dedup, custom template fallback, repeated rendering)");
    }
}
