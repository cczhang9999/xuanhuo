package com.yabo.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import javax.script.SimpleBindings;

import org.activiti.engine.HistoryService;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.impl.bpmn.behavior.NoneEndEventActivityBehavior;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.persistence.entity.VariableInstanceEntity;
import org.activiti.engine.impl.pvm.PvmActivity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.delegate.ActivityBehavior;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
import org.activiti.engine.impl.variable.BooleanType;
import org.activiti.engine.impl.variable.StringType;
import org.apache.commons.lang3.RegExUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NotifyNodeUtil {

	private static Logger logger = LoggerFactory.getLogger(NotifyNodeUtil.class);
	
	/**
	 * 查找上级审批任务节点
	 * @param transitions
	 * @return
	 */
	public static List<PvmActivity> findSourceNodes(List<PvmTransition> transitions, Map<String, VariableInstance> exeMap, String processInstanceId) {
		HistoryService historyService = ProcessEngines.getDefaultProcessEngine().getHistoryService();
		List<PvmActivity> nodes = new ArrayList<PvmActivity>();
		for(PvmTransition transition: transitions) {
			if(transition.getProperty("conditionText")!=null) {//有条件的路径
				String condition = (String)transition.getProperty("conditionText");
				ScriptEngineManager manger = new ScriptEngineManager();
				ScriptEngine scriptEngine = manger.getEngineByName("Nashorn");
				String express = RegExUtils.removePattern(condition, "[${}]");
				SimpleBindings params = new SimpleBindings();
				
				exeMap.forEach((key, inst)->{
					VariableInstanceEntity instance = (VariableInstanceEntity)inst;
					params.put(key, instance.getType() instanceof StringType?instance.getTextValue():instance.getType() instanceof BooleanType?instance.getLongValue()==1L?Boolean.TRUE:Boolean.FALSE:"");
				});
				
				try {
					express = express.replaceAll("'true'", "true");
					express = express.replaceAll("'false'", "false");
					Boolean skip = (Boolean) scriptEngine.eval(express, params);
					if(!skip) continue;
				} catch (ScriptException e) {
					continue;
				}
			}
			
			PvmActivity source = transition.getSource();
			if("startEvent".equals(source.getProperty("type"))) {
				if("subProcess".equals(source.getParent().getProperty("type"))) {
					logger.info("子流程跳入");
					PvmActivity parentActiviti = (PvmActivity)source.getParent();
					nodes.addAll(findSourceNodes(parentActiviti.getIncomingTransitions(), exeMap, processInstanceId));
				}else {
					nodes.add(source);
				}
			}else if("userTask".equals(source.getProperty("type"))) {//看此用户任务有没有历史任务审批记录
				List<HistoricTaskInstance> historicTaskInstances = historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId).taskDefinitionKey(source.getId()).list();
				if(historicTaskInstances.size()>0) nodes.add(source);
			}else if("subProcess".equals(source.getProperty("type"))){
				List<PvmActivity> acts = source.getActivities().parallelStream().filter(inner->"endEvent".equals(inner.getProperty("type"))).filter(obj->{
					ActivityImpl acti = (ActivityImpl)obj;
					ActivityBehavior behavior = acti.getActivityBehavior();
					if(behavior instanceof NoneEndEventActivityBehavior) return true;
					return false;
				}).collect(Collectors.toList());
				nodes.addAll(findSourceNodes(acts.get(0).getIncomingTransitions(), exeMap, processInstanceId));
				logger.info("子流程跳出");
			}else {
				nodes.addAll(findSourceNodes(source.getIncomingTransitions(), exeMap, processInstanceId));
			}
		}
		return nodes;
	}
}
