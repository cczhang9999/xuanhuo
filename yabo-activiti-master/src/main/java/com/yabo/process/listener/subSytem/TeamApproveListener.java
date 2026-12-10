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

/**
 * 组长审批监听
 */
public class TeamApproveListener implements ExecutionListener {

    private Logger logger = LoggerFactory.getLogger(this.getClass());
    private static final long serialVersionUID = 1L;
//    private Expression approveList;

    @Override
    public void notify(DelegateExecution execution) throws Exception {
        OperateTypeService operateTypeService = ApplicationContextUtil.getObject(OperateTypeService.class);
        SubSysOperateService subSysOperateService = ApplicationContextUtil.getObject(SubSysOperateService.class);
        VariableInstance variableInstance = execution.getVariableInstance("approveList");
        String approveContent = ((JSONArray)variableInstance.getCachedValue()).toString();
        List<OperateTypeLogEntity> approveList = JSON.parseArray(approveContent, OperateTypeLogEntity.class);
        boolean supervisorApprove = false;
        for (OperateTypeLogEntity approve : approveList) {
            String operateTypeLogId = approve.getOperateTypeLogId();
            if(StringUtils.isBlank(operateTypeLogId)){
                new ActivitiException("operateTypeLogId不能为空！");
            }
            OperateTypeLogEntity entity = subSysOperateService.findById(operateTypeLogId);
            if(null == entity){
                new ActivitiException("操作列表中的记录("+operateTypeLogId+")不存在！");
            }
            OperateTypeEntity operateType = operateTypeService.findById(entity.getOperateTypeId());
            if(null == operateType){
                new ActivitiException("基础配置表记录("+entity.getOperateTypeId()+")不存在！");
            }
            //检查此记录是否需要组长审批
            if(!ProcessStatusConstant.NEED_APPROVAL.equals(operateType.getZzApproval())){
                continue;//不需要组长审批 跳过
            }
            if(!ProcessStatusConstant.TEAM_APPROVE.equals(approve.getZzResult()) && ProcessStatusConstant.NO_NEED_APPROVAL.equals(approve.getZzResult())){
                new ActivitiException("组长审批操作信息不正确");
            }
            //组长审批通过
            if(ProcessStatusConstant.TEAM_APPROVE.equals(approve.getZzResult())){
                //需要主管长审批 设置审批条件
                if(ProcessStatusConstant.SUPERVISOR_APPROVE.equals(operateType.getZgApproval())){
                    supervisorApprove = true;
                }else{//不需要上级审批 同步数据
                    // 同步数据到目标系统
                    Map map = JSONUtil.toBean(entity.getOperContent(), HashMap.class);
                    String reqMethod = operateType.getReqMothed().toLowerCase();
                    //处理WS接口
                    if(reqMethod.equals(CommonConstants.WS_TYPE_WS) || reqMethod.equals(CommonConstants.WS_TYPE_WSS)){
                        //WS 同步数据
                        String host = ConfigurationPrestrain.configurations.get(operateType.getProjectCode()).split("://")[1];
                        URI path = new URIBuilder().setScheme(reqMethod).setHost(host).setPath(entity.getRealUrl()).build();
                        try {
                            Session session = new WsWebSocketContainer().connectToServer(new DomainSyncDataBean(entity), path);
                            session.getBasicRemote().sendText(JSON.toJSONString(map));
                        }catch (Exception e){
                            entity.setStatus(CommonConstants.SUB_SYS_STATUS_ERROR);
                            entity.setReturnMessage(e.getMessage());
                            subSysOperateService.update(entity);
                        }
                    }else{
                        Map<String, String> returnMap = CMDBUtil.syncDataToSubSys(operateType.getProjectCode(), entity.getRealUrl(), operateType.getReqMothed(), map);
                        entity.setStatus(returnMap.get("status"));
                        entity.setReturnMessage(UnicodeUtils.unicodeToStr(returnMap.get("message")));
                        entity.setReturnTime(LocalDateTime.now());
                    }
                }
            }
            entity.setZzResult(approve.getZzResult());//组长审批结果
            entity.setZzApprovalTime(LocalDateTime.now());
            entity.setZzRemark(approve.getZzRemark());
            //记录操作记录的日志
            subSysOperateService.update(entity);
        }
        //设置是否主管审批
        execution.setVariable("supervisorApprove", supervisorApprove);
    }

}
