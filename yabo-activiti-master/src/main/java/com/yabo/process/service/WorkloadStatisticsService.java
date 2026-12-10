package com.yabo.process.service;


import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface WorkloadStatisticsService{

    Map<String, Map<String, Map<String, Integer>>> findWordload(Map<String,Object> param);

    void exportExcel(HttpServletResponse response, Map<String,Object> param, String groupId);

    List<Map<String, Object>> getWorkloadMessage(String startDate,String endDate);
}
