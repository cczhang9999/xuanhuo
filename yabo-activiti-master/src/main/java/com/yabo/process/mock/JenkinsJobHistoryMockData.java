package com.yabo.process.mock;

import cn.hutool.core.date.DateUtil;
import com.yabo.vo.JenkinsJobGroupVO;
import com.yabo.vo.JenkinsJobHistoryVO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 发布历史接口前端联调假数据。
 * <p>
 * GET /task/publish/history/{procInstId}：
 * <ul>
 *   <li>{@value #PROC_INST_ID} — 发布中可取消 + 成功 + 失败</li>
 *   <li>{@value #PROC_INST_ID_NO_PERMISSION} — 发布中但无审批权限（不可取消）</li>
 *   <li>{@value #PROC_INST_ID_EMPTY} — 空列表</li>
 * </ul>
 */
public final class JenkinsJobHistoryMockData {

    public static final String PROC_INST_ID = "mock-publish-history";
    public static final String PROC_INST_ID_NO_PERMISSION = "mock-publish-history-no-permission";
    public static final String PROC_INST_ID_EMPTY = "mock-publish-history-empty";

    private JenkinsJobHistoryMockData() {
    }

    public static boolean isMockProcInstId(String procInstId) {
        return PROC_INST_ID.equals(procInstId)
                || PROC_INST_ID_NO_PERMISSION.equals(procInstId)
                || PROC_INST_ID_EMPTY.equals(procInstId);
    }

    /** 联调场景下是否模拟「当前用户有审批权限」。 */
    public static boolean mockUndertakeStatus(String procInstId) {
        return PROC_INST_ID.equals(procInstId);
    }

    public static List<JenkinsJobHistoryVO> build(String procInstId) {
        if (PROC_INST_ID_EMPTY.equals(procInstId)) {
            return Collections.emptyList();
        }
        if (PROC_INST_ID_NO_PERMISSION.equals(procInstId)) {
            return Collections.singletonList(buildPublishingNoPermission(procInstId));
        }
        return buildDefaultList(procInstId);
    }

    private static List<JenkinsJobHistoryVO> buildDefaultList(String procInstId) {
        List<JenkinsJobHistoryVO> list = new ArrayList<>(3);

        JenkinsJobHistoryVO building = new JenkinsJobHistoryVO();
        building.setId(10086);
        building.setProjectName("demo-project");
        building.setProjectId(101);
        building.setEnvironment("测试环境");
        building.setJobName("demo-api-service");
        building.setJobId(2001);
        building.setOperator("张三");
        building.setStartTime(DateUtil.parse("2026-06-02 17:10:00"));
        building.setBuildParam("{\"branch\":\"release/v1.2.0\",\"version\":\"1.2.0\"}");
        building.setRemark("UAT 发布");
        building.setBuildNumber(128);
        building.setUseTime(null);
        building.setPublishStatus("BUILDING");
        building.setProcInstId(procInstId);
        building.setGroupVO(Collections.singletonList(group("后端组", 2001, 1)));
        list.add(building);

        JenkinsJobHistoryVO success = new JenkinsJobHistoryVO();
        success.setId(10085);
        success.setProjectName("demo-project");
        success.setProjectId(101);
        success.setEnvironment("测试环境");
        success.setJobName("demo-web-service");
        success.setJobId(2002);
        success.setOperator("李四");
        success.setStartTime(DateUtil.parse("2026-06-02 16:30:00"));
        success.setBuildParam("{\"branch\":\"release/v1.1.9\"}");
        success.setRemark("UAT 发布");
        success.setBuildNumber(127);
        success.setUseTime(320);
        success.setPublishStatus("SUCCESS");
        success.setProcInstId(procInstId);
        success.setGroupVO(Collections.singletonList(group("前端组", 2002, 2)));
        list.add(success);

        JenkinsJobHistoryVO failure = new JenkinsJobHistoryVO();
        failure.setId(10084);
        failure.setProjectName("demo-project");
        failure.setProjectId(101);
        failure.setEnvironment("生产环境");
        failure.setJobName("demo-job-service");
        failure.setJobId(2003);
        failure.setOperator("王五");
        failure.setStartTime(DateUtil.parse("2026-06-02 15:00:00"));
        failure.setBuildParam("{\"branch\":\"hotfix/bug-001\"}");
        failure.setRemark("热修发布");
        failure.setBuildNumber(126);
        failure.setUseTime(180);
        failure.setPublishStatus("FAILURE");
        failure.setProcInstId(procInstId);
        failure.setGroupVO(Collections.emptyList());
        list.add(failure);

        return list;
    }

    private static JenkinsJobHistoryVO buildPublishingNoPermission(String procInstId) {
        JenkinsJobHistoryVO vo = new JenkinsJobHistoryVO();
        vo.setId(10087);
        vo.setProjectName("demo-project");
        vo.setProjectId(101);
        vo.setEnvironment("测试环境");
        vo.setJobName("demo-worker");
        vo.setJobId(2004);
        vo.setOperator("张三");
        vo.setStartTime(DateUtil.parse("2026-06-02 17:12:00"));
        vo.setBuildParam("{\"branch\":\"feature/mock\"}");
        vo.setRemark("无权限场景");
        vo.setBuildNumber(129);
        vo.setPublishStatus("RUNNING");
        vo.setProcInstId(procInstId);
        vo.setGroupVO(Collections.singletonList(group("后端组", 2004, 1)));
        return vo;
    }

    private static JenkinsJobGroupVO group(String groupName, int jobId, int groupId) {
        JenkinsJobGroupVO g = new JenkinsJobGroupVO();
        g.setGroupName(groupName);
        g.setJobId(jobId);
        g.setGroupId(groupId);
        return g;
    }
}
