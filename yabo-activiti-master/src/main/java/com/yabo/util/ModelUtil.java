package com.yabo.util;

import java.io.IOException;

import lombok.extern.slf4j.Slf4j;
import org.activiti.bpmn.model.BpmnModel;
import org.activiti.bpmn.model.FlowElement;
import org.activiti.editor.language.json.converter.BpmnJsonConverter;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.Model;
import org.junit.platform.commons.util.StringUtils;
import org.springframework.util.ObjectUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Slf4j
public class ModelUtil {
	/**
     * 根据模型Key值和节点ID值获取节点信息
     * @param modelKey
     * @param nodeId
     * @return
     */
    public static FlowElement getNodeInfo(String modelKey, String nodeId) {
    	if(StringUtils.isBlank(modelKey) || StringUtils.isBlank(nodeId)) return null;

    	RepositoryService repositoryService = ProcessEngines.getDefaultProcessEngine().getRepositoryService();
    	
    	Model mode = repositoryService.createModelQuery().modelKey(modelKey).singleResult();

    	if(ObjectUtils.isEmpty(mode)){
    	    return null;
        }

        ObjectNode modelNode = null;
        try {
            byte[] modelEditorSource = repositoryService.getModelEditorSource(mode.getId());

            modelNode = (ObjectNode) new ObjectMapper().readTree(modelEditorSource);
//            modelNode = (ObjectNode) new ObjectMapper().readTree(repositoryService.getModelEditorSource(mode.getId()));
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        if(ObjectUtils.isEmpty(modelNode)) return null;
        if(null == modelNode) {
            return null;
        }
        BpmnModel bpmnModel = new BpmnJsonConverter().convertToBpmnModel(modelNode);
        FlowElement node = bpmnModel.getFlowElement(nodeId);
    	return node;
    }
}
