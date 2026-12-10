package com.yabo.process.service.impl;


import com.yabo.process.entity.WorkloadGroupEntity;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.service.WorkloadGroupService;
import com.yabo.process.service.WorkloadStatisticsService;
import com.yabo.process.service.WorkloadUserService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.CMDBUtil;
import com.yabo.util.ExportExcelWrapper;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricProcessInstanceQuery;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricTaskInstanceQuery;
import org.activiti.engine.repository.Model;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class WorkloadStatisticsServiceImpl implements WorkloadStatisticsService {

    @Autowired
    private HistoryService historyService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private WorkloadUserService workloadUserService;

    @Autowired
    private WorkloadGroupService workloadGroupService;

    @Autowired
    private ProcessApplyService processApplyService;



    /**
     *  工作量统计
     */
    @Override
    public Map<String, Map<String, Map<String, Integer>>> findWordload(Map<String,Object> param) {

        Date startDate = null;
        Date endDate = null;
        List<String> groupIdList = null;
        if (param != null && param.size() > 0){
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String startDateString = param.get("startDate").toString();
            String endDateString = param.get("endDate").toString();
            try {
                startDate = formatter.parse(startDateString);
                endDate = formatter.parse(endDateString);
            } catch (Exception e) {
                e.printStackTrace();
            }
            groupIdList = (List<String>) param.get("groupIdList");
        }

        List<HistoricProcessInstance> list = null;
        List<HistoricTaskInstance> list1 = null;
        HistoricProcessInstanceQuery historicProcessInstanceQuery = historyService.createHistoricProcessInstanceQuery();
        HistoricTaskInstanceQuery historicTaskInstanceQuery = historyService.createHistoricTaskInstanceQuery();

        //  按照时间查询
        if (startDate != null && endDate != null){
            historicProcessInstanceQuery.startedAfter(startDate).startedBefore(endDate);
            historicTaskInstanceQuery.taskCompletedAfter(startDate).taskCompletedBefore(endDate);
        }

        // 流程申请次数
        list = historicProcessInstanceQuery.list();
        // 流程参与次数
        list1 = historicTaskInstanceQuery.list();


        //  根据组查询
        Map<String, Map<String, Map<String, Integer>>> data = new HashMap<>();
        Map<String, Map<String, Integer>> map = new HashMap<>();

        List<Model> modelList = repositoryService.createModelQuery().list();

        for (String groupId : groupIdList) {
//            List<WorkloadUserEntity> workloadUserEntityList = workloadUserService.findByGroupId(groupId);
            List<String> userIdList = workloadUserService.findUserIdByGroupId(groupId);
//            List<String> userIdList = workloadUserEntityList.stream().map(x -> x.getUserId()).collect(Collectors.toList());
            // 根据员工分类
            if (userIdList != null && userIdList.size() > 0){
                // 返回的数据集


                for (String userId : userIdList) {
//                    if (userId != null && userId.length() != 0){
//
//                        // 根据审批人查询
//                        historicProcessInstanceQuery.startedBy(userId);
//
//                        historicTaskInstanceQuery.taskAssignee(userId);
//                    }

//                    // 流程申请次数
//                    list = historicProcessInstanceQuery.list();
//                    // 流程参与次数
//                    list1 = historicTaskInstanceQuery.list();

                    List<HistoricProcessInstance> hisProInsList = list.stream().filter(x -> userId.equals(x.getStartUserId())).collect(Collectors.toList());

                    List<HistoricTaskInstance> hisTasInsList = list1.stream().filter(x -> userId.equals(x.getAssignee())).collect(Collectors.toList());



                    // 按照流程定义分类    类型-次数
                    Map<String, List<String>> defInsMap = new HashMap<>();
                    Map<String, Integer> newDefInsMap = new HashMap<>();

                    Map<String, List<HistoricProcessInstance>> proDefMap = hisProInsList.stream().collect(Collectors.groupingBy(x -> x.getProcessDefinitionId().split(":")[0]));
                    if (proDefMap != null && proDefMap.size() > 0){
                        for (Map.Entry<String, List<HistoricProcessInstance>> entry : proDefMap.entrySet()) {
                            String key = entry.getKey();
                            List<String> proInsIds = entry.getValue().stream().map(x -> x.getId()).collect(Collectors.toList());

                            //  将每个类型的流程实例id存入集合

                            defInsMap.put(key,proInsIds);
                        }
                    }


                    Map<String, List<HistoricTaskInstance>> proTaskMap = hisTasInsList.stream().collect(Collectors.groupingBy(x -> x.getProcessDefinitionId().split(":")[0]));
                    if (proTaskMap != null && proTaskMap.size() > 0){
                        for (Map.Entry<String, List<HistoricTaskInstance>> entry2 : proTaskMap.entrySet()) {
                            String key = entry2.getKey(); // ---流程类型
                            List<HistoricTaskInstance> hisTaskIns = entry2.getValue();
                            Map<String, List<HistoricTaskInstance>> instMap = hisTaskIns.stream().collect(Collectors.groupingBy(x -> x.getProcessInstanceId()));
                            Set<String> proIns = instMap.keySet(); // ---流程实例

                            if (defInsMap.keySet().contains(key)){
                                for (String proIn : proIns) {
                                    List<String> l = defInsMap.get(key);
                                    if (l.contains(proIn)){
                                        continue;
                                    }else {
                                        l.add(proIn);
                                    }
                                }
                            }else {
                                List<String> proInsList = proIns.stream().collect(Collectors.toList());
                                defInsMap.put(key,proInsList);
                            }
                        }

                    }



                    Map<String, String> modelMap = modelList.stream().collect(Collectors.toMap(Model::getKey, Model::getName));
                    for (Map.Entry<String, List<String>> entry : defInsMap.entrySet()) {
                        String key = entry.getKey();
                        String name = modelMap.get(key);
                        newDefInsMap.put(name,entry.getValue().size());
                    }



                    // 计算次数
                    //  sso系统可能存在当前用户不存在
                    try {
                        UserEntity userEntity = CMDBUtil.getUserById(userId).get();
                        String name = userEntity.getName();
                        map.put(name,newDefInsMap);

                    }catch (Exception e){
                        log.info("工作量-用户查询：" + e.getMessage());
                        map.put(userId,newDefInsMap);
                    }



                }

            }
            WorkloadGroupEntity workloadGroupEntity = workloadGroupService.findById(groupId);
            String groupName = workloadGroupEntity.getGroupName();
            data.put(groupName,map);
        }


        return data;
    }

    @Override
    public void exportExcel(HttpServletResponse response, Map<String,Object> param, String groupId) {

        WorkloadGroupEntity entity = workloadGroupService.findById(groupId);
        String groupName = entity.getGroupName();

        Map<String, Map<String, Map<String, Integer>>> data = findWordload(param);

        List<List<String>> result = new ArrayList<>();
        for (Map.Entry<String, Map<String, Map<String, Integer>>> m1 : data.entrySet()) {
            Map<String, Map<String, Integer>> m2 = m1.getValue();
            for (Map.Entry<String, Map<String, Integer>> mapEntry : m2.entrySet()) {
                String key = mapEntry.getKey();
                List<String> list = new ArrayList<>();
                list.add(key);

                Map<String, Integer> m3 = mapEntry.getValue();
                int sum = 0;
                for (Map.Entry<String, Integer> entry : m3.entrySet()) {
                    String k = entry.getKey();
                    Integer v = entry.getValue();
                    String p = k + " ( " + v + " ) ";

                    sum = sum + v;
                    list.add(p);
                }
                list.add(1,String.valueOf(sum));
                result.add(list);
            }
        }
        List<String> herads = new ArrayList<>();
        herads.add("姓名");
        herads.add("工作量总数");
        herads.add("工作量内容");
        ExportExcelWrapper<Map<String, Map<String, Integer>>> util = new ExportExcelWrapper<>();
        util.workloadExportExcel(groupName, groupName, herads, result, response);


    }


    @Override
    public List<Map<String, Object>> getWorkloadMessage(String startDate,String endDate) {


        //  查询规定时间内流程单的信息
        List<Map<String, Object>> entityList = processApplyService.findListByTime(startDate, endDate);
        List<Map<String, Object>> list = entityList.stream().sorted(Comparator.comparing(x -> x.get("time").toString())).collect(Collectors.toList());
        return list;

    }
}
