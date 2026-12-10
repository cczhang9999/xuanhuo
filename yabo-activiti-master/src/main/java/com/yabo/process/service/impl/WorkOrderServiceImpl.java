package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.WorkOrderEntity;
import com.yabo.process.repository.WorkOrderRepository;
import com.yabo.process.service.WorkOrderService;
import com.yabo.util.DateFormateUtil;
import com.yabo.vo.WorkOrderStatisticsBean;
import com.yabo.vo.WorkOrderTimeOutReq;
import com.yabo.vo.WorkOrderTimeOutVo;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.query.NativeQuery;
import org.hibernate.transform.Transformers;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TemporalType;
import java.math.BigInteger;
import java.util.*;

@Service
public class WorkOrderServiceImpl extends BaseServiceImpl<WorkOrderEntity> implements WorkOrderService {

    public static Logger log = LoggerFactory.getLogger(WorkOrderServiceImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private WorkOrderRepository workOrderRepository;

    @Override
    public PageImpl<WorkOrderTimeOutVo> findPageWorkOrderTimeOut(WorkOrderTimeOutReq workOrderTimeOutReq, Pageable pageable) {
        String sqlStr = this.getQuerySql(workOrderTimeOutReq);
        String count = "SELECT count(1) ";
        String substring = sqlStr.substring(0, sqlStr.indexOf("from"));
        String countSql = sqlStr.replace(substring, count);
        log.info("==========querySql==========={}", sqlStr);
        Query countQuery = this.getQueryParameter(workOrderTimeOutReq, countSql);
        long total = ((BigInteger)countQuery.getSingleResult()).longValue();
        Query querySql = this.getQueryParameter(workOrderTimeOutReq, sqlStr);
        querySql.setFirstResult((pageable.getPageNumber()) * pageable.getPageSize());
        querySql.setMaxResults(pageable.getPageSize());
        List<WorkOrderTimeOutVo> list = querySql.unwrap(NativeQuery.class).setResultTransformer(Transformers.aliasToBean(WorkOrderTimeOutVo.class)).getResultList();
        return new PageImpl<WorkOrderTimeOutVo>(list, pageable, total);
    }

    @Override
    public List<WorkOrderTimeOutVo> findAllWorkOrderTimeOut(WorkOrderTimeOutReq workOrderTimeOutReq) {
        String querySql = this.getQuerySql(workOrderTimeOutReq);
        Query query = this.getQueryParameter(workOrderTimeOutReq, querySql);
        return query.unwrap(NativeQuery.class).setResultTransformer(Transformers.aliasToBean(WorkOrderTimeOutVo.class)).getResultList();
    }

    /**
     * 封装查询参数
     * @param workOrderTimeOutReq
     * @param querySql
     * @return
     */
    private Query getQueryParameter(WorkOrderTimeOutReq workOrderTimeOutReq, String querySql){
        Query query = entityManager.createNativeQuery(querySql);
        if(StringUtils.isNotBlank(workOrderTimeOutReq.getStartTimeBegin()) && StringUtils.isNotBlank(workOrderTimeOutReq.getStartTimeEnd())) {
            query.setParameter("startTimeBegin", DateFormateUtil.parseStringToDate(workOrderTimeOutReq.getStartTimeBegin()), TemporalType.TIMESTAMP);
            query.setParameter("startTimeEnd", DateFormateUtil.parseStringToDate(workOrderTimeOutReq.getStartTimeEnd()), TemporalType.TIMESTAMP);
        }
        if(StringUtils.isNotBlank(workOrderTimeOutReq.getEndTimeBegin()) && StringUtils.isNotBlank(workOrderTimeOutReq.getEndTimeEnd())) {
            query.setParameter("endTimeBegin", DateFormateUtil.parseStringToDate(workOrderTimeOutReq.getEndTimeBegin()), TemporalType.TIMESTAMP);
            query.setParameter("endTimeEnd", DateFormateUtil.parseStringToDate(workOrderTimeOutReq.getEndTimeEnd()), TemporalType.TIMESTAMP);
        }
        if(StringUtils.isNotBlank(workOrderTimeOutReq.getProcessType())){
            query.setParameter("processType", workOrderTimeOutReq.getProcessType());
        }
        if(StringUtils.isNotBlank(workOrderTimeOutReq.getCurrentStatus())){
            if(workOrderTimeOutReq.getCurrentStatus().equals("1") || workOrderTimeOutReq.getCurrentStatus().equals("2")) {
                query.setParameter("currentStatus", workOrderTimeOutReq.getCurrentStatus());
            }
        }
        //响应人
        if(StringUtils.isNotBlank(workOrderTimeOutReq.getResponseUser())){
            query.setParameter("responseUser", workOrderTimeOutReq.getResponseUser());
        }
        //处理人
        if(StringUtils.isNotBlank(workOrderTimeOutReq.getProcessUser())){
            query.setParameter("processUser", workOrderTimeOutReq.getProcessUser());
        }
        return query;
    }

    /**
     * 拼接查询Sql
     * @param workOrderTimeOutReq
     * @return
     */
    private String getQuerySql(WorkOrderTimeOutReq workOrderTimeOutReq) {
        StringBuffer sql = new StringBuffer();
        sql.append("select a.PROC_INST_ID_ as procInstId, b.type, a.START_TIME_ as startTime, w.release_time as releaseTime, w.response_user as responseUser, " +
                "w.process_done_time as processDoneTime ,w.response_time as responseTime, w.process_user as processUser, w.plan_time as planTime, a.END_TIME_ as endTime, " +
                "b.end_type as endType from ACT_HI_PROCINST a, work_order w, process_apply b where a.PROC_INST_ID_ = b.process_instance_id and a.PROC_INST_ID_ = w.process_instance_id ");
        if (StringUtils.isNotBlank(workOrderTimeOutReq.getStartTimeBegin()) && StringUtils.isNotBlank(workOrderTimeOutReq.getStartTimeEnd())) {
            sql.append("and a.START_TIME_ between :startTimeBegin and :startTimeEnd");
        }
        if (StringUtils.isNotBlank(workOrderTimeOutReq.getEndTimeBegin()) && StringUtils.isNotBlank(workOrderTimeOutReq.getEndTimeEnd())) {
            sql.append("and a.END_TIME_ between :endTimeBegin and :endTimeEnd");
        }
        if (StringUtils.isNotBlank(workOrderTimeOutReq.getProcessType())) {
            sql.append(" and b.type = :processType");
        }
        if (StringUtils.isNotBlank(workOrderTimeOutReq.getCurrentStatus())) {
            //0：审批中；1：自动结束；2：强制结束；3：人工结束
            if(workOrderTimeOutReq.getCurrentStatus().equals("3")){
                sql.append(" and b.end_type = '0' and a.END_TIME_ is not null");
            }else if(workOrderTimeOutReq.getCurrentStatus().equals("0")){
                sql.append(" and b.end_type = '0' and a.END_TIME_ is null");
            }else {
                sql.append(" and b.end_type = :currentStatus");
            }
        }
        //1：正常； 2：超时"
        if (StringUtils.isNotBlank(workOrderTimeOutReq.getStatisticStatus())) {
            if(workOrderTimeOutReq.getStatisticStatus().equals("1")){
                sql.append(" and w.process_done_time <= w.plan_time");
            }else{
                sql.append(" and w.process_done_time > w.plan_time");
            }
        }
        //响应人
        if (StringUtils.isNotBlank(workOrderTimeOutReq.getResponseUser())) {
            sql.append(" and w.response_user = :responseUser");
        }
        //处理人
        if (StringUtils.isNotBlank(workOrderTimeOutReq.getProcessUser())) {
            sql.append(" and w.process_user = :processUser");
        }
        sql.append(" order by a.START_TIME_ DESC");
        return sql.toString();
    }

    @Override
    public WorkOrderEntity findByProcessInstanceId(String processInstanceId) {
        return workOrderRepository.findByProcessInstanceId(processInstanceId);
    }

    @Override
    public List<WorkOrderStatisticsBean> findWorkOrderList() {
        String startDate = DateFormateUtil.parseDateToStr("yyyy-MM-dd", DateTime.now().dayOfMonth().withMinimumValue().minusDays(15).toDate());
        String endDate = DateFormateUtil.parseDateToStr("yyyy-MM-dd",DateTime.now().plusDays(1).toDate());
        String querySql = "select \n" +
                "\tp.process_instance_id as procInstId,\n" +
                "\tahp.START_TIME_ as startTime,\n" +
                "\tahp.END_TIME_ as endTime,\n" +
                "\tart.CREATE_TIME_ as acceptTime,\n" +
                "\tp.end_type as endType,\n" +
                "\tart.NAME_ as currentTaskName\t\n" +
                "from\n" +
                "\tprocess_apply p \n" +
                "\tINNER JOIN act_hi_procinst ahp on ahp.PROC_INST_ID_ = p.process_instance_id\n" +
                "\tleft join ACT_RU_TASK art on p.process_instance_id = art.PROC_INST_ID_\n" +
                "where\n" +
                "\tp.type = 'yanFaGongDanShenPi'\n" +
                "\tand ahp.START_TIME_ BETWEEN :startDate and :endDate";
        Query query = entityManager.createNativeQuery(querySql).setParameter("startDate",startDate).setParameter("endDate",endDate);
        List<WorkOrderStatisticsBean> list = query.unwrap(NativeQuery.class).setResultTransformer(Transformers.aliasToBean(WorkOrderStatisticsBean.class)).getResultList();
        return list;
    }
}
