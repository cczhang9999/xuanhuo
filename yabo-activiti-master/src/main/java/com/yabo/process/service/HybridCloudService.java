package com.yabo.process.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface HybridCloudService {


    List<Map<String, Object>> getDepartmentList();

    List<Map<String, Object>> getProgramList(String groupId);

    List<Map<String, Object>> getIpsList(String projectId);

    List<Map<String, Object>> getScriptList();

    List<Map<String, Object>> getTemplates();

    boolean check(String message);

    List<Integer> createVms(Map<String, Object> param);

    List<Map<String, Object>> getVMSByName(Map<String, Object> param);

    boolean updateVm(HashMap<String, Object> pm);

}
