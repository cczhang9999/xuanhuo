package com.yabo.process.listener.subSytem;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.CommonConstants;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.DomainSyncDataBean;
import com.yabo.process.entity.OperateTypeEntity;
import com.yabo.process.entity.OperateTypeLogEntity;
import com.yabo.process.service.SubSysOperateService;
import com.yabo.system.service.OperateTypeService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.UnicodeUtils;
import org.activiti.engine.ActivitiException;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.utils.URIBuilder;
import org.apache.tomcat.websocket.WsWebSocketContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.websocket.Session;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TeamPrepareApproveListener implements ExecutionListener {

    private static final long serialVersionUID = 1L;
    private Logger logger = LoggerFactory.getLogger(this.getClass());
//    private Expression approveList;

    @Override
    public void notify(DelegateExecution execution) throws Exception {
        OperateTypeService operateTypeService = ApplicationContextUtil.getObject(OperateTypeService.class);
        SubSysOperateService subSysOperateService = ApplicationContextUtil.getObject(SubSysOperateService.class);
        VariableInstance variableInstance = execution.getVariableInstance("approveList");
//        String approveContent = variableInstance.getTextValue();
        String approveContent = ((JSONArray) variableInstance.getCachedValue()).toString();
        List<HashMap> approveList = JSON.parseArray(approveContent, HashMap.class);
        String projectCode = "";
        boolean teamApprove = false;
        for (Map approve : approveList) {
            String operateTypeId = (String) approve.get("operateTypeId");
            String paramMap = approve.get("paramMap").toString();
            String operDesc = approve.get("operDesc") != null ? approve.get("operDesc").toString() : "";
            String realUrl = (String) approve.get("url");
            String remark = (String) approve.get("remark");
            if (StringUtils.isBlank(operateTypeId) || StringUtils.isBlank(paramMap) || StringUtils.isBlank(realUrl)) {
                new ActivitiException("操作列表中参数不能为空！");
            }
            OperateTypeEntity operateType = operateTypeService.findById(operateTypeId);
            if (null == operateType) {
                new ActivitiException("基础配置表记录(" + operateTypeId + ")不存在！");
            }
            projectCode = operateType.getProjectCode();
            String zzApproval = operateType.getZzApproval();
            OperateTypeLogEntity entity = new OperateTypeLogEntity();
            //替换长期token
            String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
            paramMap = paramMap.replace("#{token}", userToken);
            //不需要审批 直接同步数据
            if (ProcessStatusConstant.NO_NEED_APPROVAL.equals(operateType.getIsApproval())) {
                // 同步数据到目标系统
                Map map = JSONUtil.toBean(paramMap, HashMap.class);
                String reqMethod = operateType.getReqMothed().toLowerCase();
                //处理WS接口
                if (reqMethod.equals(CommonConstants.WS_TYPE_WS) || reqMethod.equals(CommonConstants.WS_TYPE_WSS)) {
                    entity.setOperateTypeId(operateTypeId);
                    entity.setRealUrl(realUrl);
                    entity.setRemark(remark);
                    entity.setOperContent(paramMap);
                    entity.setOperDesc(operDesc);
                    entity.setProcessInstanceId(execution.getProcessInstanceId());
                    OperateTypeLogEntity save = subSysOperateService.saveAndFlush2(entity);
                    //WS 同步数据
                    String host = ConfigurationPrestrain.configurations.get(operateType.getProjectCode()).split("://")[1];
                    URI path = new URIBuilder().setScheme(reqMethod).setHost(host).setPath(realUrl).build();
                    try {
//                        Session session = ContainerProvider.getWebSocketContainer().connectToServer(new DomainSyncDataBean(save.getId()), path);
                        Session session = new WsWebSocketContainer().connectToServer(new DomainSyncDataBean(save), path);
                        session.getBasicRemote().sendText(JSON.toJSONString(map));
                    } catch (Exception e) {
                        save.setStatus(CommonConstants.SUB_SYS_STATUS_ERROR);
                        save.setReturnMessage(e.getMessage());
                        subSysOperateService.update2(save);
                    }
                } else {
                    //处理rest接口
                    Map<String, String> returnMap = CMDBUtil.syncDataToSubSys(operateType.getProjectCode(), realUrl, operateType.getReqMothed(), map);
                    entity.setStatus(returnMap.get("status"));
                    entity.setReturnMessage(UnicodeUtils.unicodeToStr(returnMap.get("message")));
                    entity.setReturnTime(LocalDateTime.now());
                    entity.setOperateTypeId(operateTypeId);
                    entity.setOperDesc(operDesc);
                    entity.setRealUrl(realUrl);
                    entity.setRemark(remark);
                    entity.setOperContent(paramMap);
                    entity.setProcessInstanceId(execution.getProcessInstanceId());
                    subSysOperateService.save(entity);
                }
            }
            //需要组长审批 设置审批条件
            if (ProcessStatusConstant.TEAM_APPROVE.equals(zzApproval)) {
                teamApprove = true;
                //记录操作记录的日志
                entity.setOperateTypeId(operateTypeId);
                entity.setRealUrl(realUrl);
                entity.setRemark(remark);
                entity.setStatus("0");
                entity.setOperContent(paramMap);
                entity.setOperDesc(operDesc);
                entity.setProcessInstanceId(execution.getProcessInstanceId());
                subSysOperateService.save(entity);
            }
        }
        //设置是否组长审批
        execution.setVariable("teamApprove", teamApprove);
        execution.setVariable("projectCode", projectCode);
    }

}
