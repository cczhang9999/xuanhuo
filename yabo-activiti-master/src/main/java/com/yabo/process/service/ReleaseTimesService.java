package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.PublishHistoryEntity;

import java.util.Map;

public interface ReleaseTimesService {
    Map getReleaseTimes(String processGroup,String startTime, String endTime);

    Map getDomainOfflineCount(String startTime, String endTime);

    Map getDomainOnlineCount(String startTime, String endTime);

    Map getServerOnlineCount(String startTime, String endTime);

    Map getServerOfflineCount(String startTime, String endTime);
}
