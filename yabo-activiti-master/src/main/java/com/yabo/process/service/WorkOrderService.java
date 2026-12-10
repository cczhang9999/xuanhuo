package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.WorkOrderEntity;
import com.yabo.vo.WorkOrderStatisticsBean;
import com.yabo.vo.WorkOrderTimeOutReq;
import com.yabo.vo.WorkOrderTimeOutVo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WorkOrderService extends BaseService<WorkOrderEntity> {

    public WorkOrderEntity findByProcessInstanceId(String processInstanceId);

    public Page<WorkOrderTimeOutVo> findPageWorkOrderTimeOut(WorkOrderTimeOutReq workOrderTimeOutReq, Pageable pageable);

    public List<WorkOrderTimeOutVo> findAllWorkOrderTimeOut(WorkOrderTimeOutReq workOrderTimeOutReq);

    List<WorkOrderStatisticsBean> findWorkOrderList();
}
