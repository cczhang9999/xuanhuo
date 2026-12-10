package com.yabo.process.service;

import java.util.List;
import java.util.Map;

public interface AppPermissionService {

    List findApp(String userId);

    String ipAsync(String processInstanceId);

    Map getAppCountStatistics(String startTime, String endTime);

    Map getStatus(String processInstanceId);

    String checkMessage(String processInstanceId, String userId);
}
