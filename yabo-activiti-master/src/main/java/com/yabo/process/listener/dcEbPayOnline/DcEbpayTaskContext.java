package com.yabo.process.listener.dcEbPayOnline;

import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.service.UserService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ApplicationContextUtil;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.task.IdentityLink;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;

/** 发送时的任务快照；候选审批人不代表已经认领或完成审批。 */
public final class DcEbpayTaskContext {
    private static final Logger LOG = LoggerFactory.getLogger(DcEbpayTaskContext.class);
    private DcEbpayTaskContext() { }

    public static String describe(DelegateTask task) {
        try {
            return describe(task.getName(), task.getAssignee(), task.getCandidates());
        } catch (Exception e) {
            LOG.warn("读取当前任务人员失败, taskId={}", task.getId(), e);
            return "当前任务受理人：暂无法获取\n";
        }
    }

    public static String describe(TaskService service, Task task) {
        try {
            return describe(task.getName(), task.getAssignee(), service.getIdentityLinksForTask(task.getId()));
        } catch (Exception e) {
            LOG.warn("读取当前任务人员失败, taskId={}", task.getId(), e);
            return "当前任务受理人：暂无法获取\n";
        }
    }

    public static String currentTasks(String processId) {
        try {
            TaskService service = ApplicationContextUtil.getObject(TaskService.class);
            List<Task> tasks = service.createTaskQuery().processInstanceId(processId).active().list();
            if (tasks == null || tasks.isEmpty()) return "当前任务节点：无活动任务\n当前任务受理人：无\n";
            StringBuilder text = new StringBuilder();
            for (Task task : tasks) text.append(describe(service, task));
            return text.toString();
        } catch (Exception e) {
            LOG.warn("读取当前任务失败, processInstanceId={}", processId, e);
            return "当前任务受理人：暂无法获取\n";
        }
    }

    static String describe(String taskName, String assignee, Collection<IdentityLink> links) {
        Set<String> groups = new TreeSet<>();
        Set<String> candidateIds = new TreeSet<>();
        if (links != null) for (IdentityLink link : links) {
            if (!"candidate".equals(link.getType())) continue;
            if (StringUtils.isNotBlank(link.getUserId())) candidateIds.add(link.getUserId());
            if (StringUtils.isNotBlank(link.getGroupId())) {
                String groupId = link.getGroupId();
                try {
                    GroupEntity group = ApplicationContextUtil.getObject(GroupService.class).findById(groupId);
                    groups.add(group == null || StringUtils.isBlank(group.getGroupName()) ? groupId : group.getGroupName());
                    Set<UserGroupRelationEntity> members = ApplicationContextUtil.getObject(UserGroupRelationService.class).findByGroupId(groupId);
                    if (members != null) for (UserGroupRelationEntity member : members) {
                        if (StringUtils.isNotBlank(member.getUserId())) candidateIds.add(member.getUserId());
                    }
                } catch (Exception e) {
                    groups.add(groupId);
                    LOG.warn("读取审批组成员失败, groupId={}", groupId, e);
                }
            }
        }
        if (assignee != null) candidateIds.remove(assignee);
        List<String> candidates = new ArrayList<>();
        for (String id : candidateIds) candidates.add("@" + userName(id));
        return "当前任务节点：" + StringUtils.defaultIfBlank(taskName, "未命名节点") + "\n"
                + "当前任务审批组：" + (groups.isEmpty() ? "无" : String.join("、", groups)) + "\n"
              //  + "当前任务受理人：" + (StringUtils.isBlank(assignee) ? "未认领" : "@" + userName(assignee)) + "\n"
                + "✍️ 当前任务候选人：" + (candidates.isEmpty() ? "无" : String.join("、", candidates)) + "\n";
    }

    static String userName(String id) {
        try {
            Optional<UserEntity> user = ApplicationContextUtil.getObject(UserService.class).findById(id);
            if (user.isPresent() && StringUtils.isNotBlank(user.get().getName())) return user.get().getName();
        } catch (Exception e) {
            LOG.warn("读取任务用户失败, userId={}", id, e);
        }
        return id;
    }

    public static String appendMissing(String content, String context) {
        StringBuilder result = new StringBuilder(StringUtils.defaultString(content));
        for (String line : context.split("\n")) {
            int separator = line.indexOf('：');
            if (separator >= 0 && result.indexOf(line.substring(0, separator + 1)) < 0) {
                result.append('\n').append(line);
            }
        }
        return result.toString();
    }
}
