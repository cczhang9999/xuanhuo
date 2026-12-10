package com.yabo.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.activiti.bpmn.model.BpmnModel;
import org.activiti.editor.language.json.converter.BpmnJsonConverter;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.history.HistoricActivityInstance;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.impl.RepositoryServiceImpl;
import org.activiti.engine.impl.bpmn.behavior.ParallelGatewayActivityBehavior;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
import org.activiti.engine.repository.Model;
import org.activiti.engine.runtime.ProcessInstance;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class DiagramUtil {

    public static String generatePngByModelId(String id) {
        ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();
        Model modelData = processEngine.getRepositoryService().getModel(id);
        byte[] bytes;

        if (modelData.hasEditorSourceExtra()) {
            bytes = processEngine.getRepositoryService().getModelEditorSourceExtra(modelData.getId());
            return Base64.getEncoder().encodeToString(bytes).trim();
        } else {
            ObjectNode modelNode = null;
            try {
                bytes = processEngine.getRepositoryService().getModelEditorSource(modelData.getId());
                modelNode = (ObjectNode) new ObjectMapper().readTree(bytes);
            } catch (IOException e) {
                e.printStackTrace();
            }
            BpmnModel model = new BpmnJsonConverter().convertToBpmnModel(modelNode);
            CustomProcessDiagramGenerator processDiagramGenerator = new CustomProcessDiagramGenerator();
            InputStream inputStream = processDiagramGenerator.generateDiagram(model, "png", "宋体", "宋体", "宋体", null);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            byte[] dataBytes = null;
            try {
                while ((len = inputStream.read(buffer)) != -1) {
                    baos.write(buffer, 0, len);
                }
                baos.flush();
                dataBytes = baos.toByteArray();
            } catch (IOException e) {
                e.printStackTrace();
            }

            return Base64.getEncoder().encodeToString(dataBytes).trim();
        }
    }

    public static String generatePngByProcessInstanceId(String processInstId) {
        String processDefinitionId = null;
        List<String> highLightedActivities = new ArrayList<String>();
        // 获得历史活动记录实体（通过启动时间正序排序，不然有的线可以绘制不出来）
       // List<HistoricActivityInstance> historicActivityInstances = ProcessEngines.getDefaultProcessEngine().getHistoryService().createHistoricActivityInstanceQuery().processInstanceId(processInstId).orderByHistoricActivityInstanceStartTime().orderByHistoricActivityInstanceId().asc().list();
        List<HistoricActivityInstance> historicActivityInstances = ProcessEngines.getDefaultProcessEngine().getHistoryService().createHistoricActivityInstanceQuery().processInstanceId(processInstId).orderByHistoricActivityInstanceStartTime().asc().list();
        if (ProcessEngines.getDefaultProcessEngine().getHistoryService().createHistoricProcessInstanceQuery().finished().processInstanceId(processInstId).count() > 0) {
            HistoricProcessInstance hisprocess = ProcessEngines.getDefaultProcessEngine().getHistoryService().createHistoricProcessInstanceQuery().processInstanceId(processInstId).singleResult();
            processDefinitionId = hisprocess.getProcessDefinitionId();

            for (HistoricActivityInstance historicActivityInstance : historicActivityInstances) {
                highLightedActivities.add(historicActivityInstance.getActivityId());
            }
        } else {
            ProcessInstance process = ProcessEngines.getDefaultProcessEngine().getRuntimeService().createProcessInstanceQuery().processInstanceId(processInstId).singleResult();
            processDefinitionId = process.getProcessDefinitionId();
            //executionId与processInstId一直一致,所以下面getActiveActivityIds参数使用processInstId
//			Execution execution = ProcessEngines.getDefaultProcessEngine().getRuntimeService().createExecutionQuery().processInstanceId(processInstId).singleResult();

            highLightedActivities = ProcessEngines.getDefaultProcessEngine().getRuntimeService().getActiveActivityIds(processInstId);
        }

        BpmnModel bpmnmodel = ProcessEngines.getDefaultProcessEngine().getRepositoryService().getBpmnModel(processDefinitionId);

        // 计算活动线
        List<String> highLightedFlows = getHighLightedFlows((ProcessDefinitionEntity) ((RepositoryServiceImpl) ProcessEngines.getDefaultProcessEngine().getRepositoryService()).getDeployedProcessDefinition(processDefinitionId), historicActivityInstances);

        CustomProcessDiagramGenerator processDiagramGenerator = new CustomProcessDiagramGenerator();
        InputStream inputStream = processDiagramGenerator.generateDiagram(bpmnmodel, "png", highLightedActivities, highLightedFlows, "宋体", "宋体", "宋体", null, 1.0);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len;
        byte[] dataBytes = null;
        try {
            while ((len = inputStream.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            baos.flush();
            dataBytes = baos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return Base64.getEncoder().encodeToString(dataBytes).trim();
    }

    private static List<String> getHighLightedFlows(ProcessDefinitionEntity processDefinitionEntity, List<HistoricActivityInstance> historicActivityInstances) {
        List<String> highFlows = new ArrayList<String>();// 用以保存高亮的线flowId

        List<String> historyActivitis = new ArrayList<String>();
        historicActivityInstances.forEach(historyActiviti -> {
            historyActivitis.add(historyActiviti.getActivityId());
        });

        for (int i = 0; i < historicActivityInstances.size(); i++) {// 对历史流程节点进行遍历
            ActivityImpl activityImpl = processDefinitionEntity.findActivity(historicActivityInstances.get(i).getActivityId());// 得 到节点定义的详细信息
            List<ActivityImpl> sameStartTimeNodes = new ArrayList<ActivityImpl>();// 用以保存后需开始时间相同的节点

            if ((i + 1) >= historicActivityInstances.size()) {
                break;
            }

            //并行节点，将并行节点后两条流程线高亮
            if (activityImpl.getActivityBehavior() instanceof ParallelGatewayActivityBehavior) {
                List<PvmTransition> pts = activityImpl.getOutgoingTransitions();
                for (PvmTransition pt : pts) {
                    ActivityImpl pvmActivityImpl = (ActivityImpl) pt.getDestination();
                    sameStartTimeNodes.add(pvmActivityImpl);
                }
//	        	ActivityImpl sameActivityImpl2 = processDefinitionEntity.findActivity(historicActivityInstances.get(i + 2).getActivityId());// 将后面第一个节点放在时间相同节点的集合里
//	        	sameStartTimeNodes.add(sameActivityImpl2);
            } else {
                ActivityImpl sameActivityImpl1 = processDefinitionEntity.findActivity(historicActivityInstances.get(i + 1).getActivityId());// 将后面第一个节点放在时间相同节点的集合里
                sameStartTimeNodes.add(sameActivityImpl1);
            }

            //判断当前节点是否并行节点注入
            boolean flag = false;
            List<PvmTransition> incomeTransitions = activityImpl.getIncomingTransitions();
            for (PvmTransition transition : incomeTransitions) {
                ActivityImpl inActiviti = (ActivityImpl) transition.getSource();
                if (inActiviti.getActivityBehavior() instanceof ParallelGatewayActivityBehavior && historyActivitis.contains(inActiviti.getId()) && CollectionUtil.indexOf(historyActivitis, inActiviti.getId()) != -1 && CollectionUtil.indexOf(historyActivitis, activityImpl.getId()) != -1 && CollectionUtil.indexOf(historyActivitis, inActiviti.getId()) < CollectionUtil.indexOf(historyActivitis, activityImpl.getId())) {
                    flag = true;
                }
            }

            if (flag) {//父节点是并行节点
                List<PvmTransition> outTransitions = activityImpl.getOutgoingTransitions();//当前节点所有的出口节点
                outTransitions.forEach(transition -> {
                    ActivityImpl outActiviti = (ActivityImpl) transition.getDestination();
                    if (historyActivitis.contains(outActiviti.getId())) {
                        sameStartTimeNodes.add(outActiviti);
                    }
                });
            }

            for (int j = i + 1; j < historicActivityInstances.size() - 1; j++) {
                HistoricActivityInstance activityImpl1 = historicActivityInstances.get(j);// 后续第一个节点
                HistoricActivityInstance activityImpl2 = historicActivityInstances.get(j + 1);// 后续第二个节点
                if (activityImpl1.getStartTime().equals(activityImpl2.getStartTime())) {// 如果第一个节点和第二个节点开始时间相同保存
                    ActivityImpl sameActivityImpl2 = processDefinitionEntity.findActivity(activityImpl2.getActivityId());
                    sameStartTimeNodes.add(sameActivityImpl2);
                } else {// 有不相同跳出循环
                    break;
                }
            }
            List<PvmTransition> pvmTransitions = activityImpl.getOutgoingTransitions();// 取出节点的所有出去的线
            for (PvmTransition pvmTransition : pvmTransitions) {// 对所有的线进行遍历
                ActivityImpl pvmActivityImpl = (ActivityImpl) pvmTransition.getDestination();// 如果取出的线的目标节点存在时间相同的节点里，保存该线的id，进行高亮显示
                if (sameStartTimeNodes.contains(pvmActivityImpl)) {
                    highFlows.add(pvmTransition.getId());
                }
            }
        }
        return highFlows;
    }
}
