package com.yabo.process.service.impl;

import com.yabo.process.service.ActHiActInstService;
import com.yabo.process.vo.ProcessNodeAssigeeHisVO;
import com.yabo.process.vo.ProcessOperatorStatisticReq;
import com.yabo.process.vo.StatisticProcessOperatorVO;
import org.hibernate.query.NativeQuery;
import org.hibernate.query.internal.NativeQueryImpl;
import org.hibernate.transform.Transformers;
import org.hibernate.type.LocalDateTimeType;
import org.hibernate.type.StandardBasicTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/6/13 15:28
 */
@Service
public class ActHiActInstServiceImpl implements ActHiActInstService {

	public static Logger log = LoggerFactory.getLogger(ActHiActInstServiceImpl.class);
	@PersistenceContext
	private EntityManager entityManager;


	@Override
	public Page<ProcessNodeAssigeeHisVO> statisticTaskAssigneeByModelKey(ProcessOperatorStatisticReq req,
			List<String> modelKeys, List<String> sIds, Pageable pageable) {
		String querySql =
				"select count(h.ID_) as approvalCount,h.ASSIGNEE_ as userId FROM  ACT_HI_ACTINST h where h.ACT_TYPE_='userTask' and  h.ASSIGNEE_ is not null  "
						+ "and SUBSTRING_INDEX(h.PROC_DEF_ID_,':',1) in (:modelKeys) and h.ACT_ID_ in (:sids) and h.END_TIME_ " +
						"between :startTime and :endTime GROUP BY h.ASSIGNEE_  ORDER BY approvalCount DESC";
		String countSql =
				"SELECT count(*) FROM (select count(h.ID_) as approvalCount,h.ASSIGNEE_ as userId FROM  ACT_HI_ACTINST h where h.ACT_TYPE_='userTask' and  h.ASSIGNEE_ is not null  "
						+ "and SUBSTRING_INDEX(h.PROC_DEF_ID_,':',1) in (:modelKeys) and h.ACT_ID_ in (:sids) and h.END_TIME_ " +
						"between :startTime and :endTime GROUP BY h.ASSIGNEE_ ) countTable";
		Object total = entityManager.createNativeQuery(countSql)
				.setParameter("startTime",req.getStartTime())
				.setParameter("modelKeys",modelKeys)
				.setParameter("sids",sIds)
				.setParameter("endTime",req.getEndTime()).getSingleResult();
		int totalCount = 0;
		if (total != null) {
			totalCount = Integer.parseInt(total.toString());
		}
		javax.persistence.Query query = entityManager.createNativeQuery(querySql)
				.setParameter("startTime",req.getStartTime())
				.setParameter("modelKeys",modelKeys)
				.setParameter("sids",sIds)
				.setParameter("endTime",req.getEndTime());
		// 忽略指定条数据，返回一页数据
		query.setFirstResult((pageable.getPageNumber()) * pageable.getPageSize()).setMaxResults(pageable.getPageSize());
		// 指定返回对象类型
		query.unwrap(NativeQuery.class).addScalar("approvalCount", StandardBasicTypes.INTEGER)
				.addScalar("userId", StandardBasicTypes.STRING)
				.setResultTransformer(Transformers.aliasToBean(ProcessNodeAssigeeHisVO.class));
		// 列表数据
		PageImpl<ProcessNodeAssigeeHisVO> page = new PageImpl<>(query.getResultList(), pageable, totalCount);
		return page;
	}

	@Override
	public Page<StatisticProcessOperatorVO> taskAssigneeDetailsByUserId(ProcessOperatorStatisticReq req,
			List<String> modelKeys, List<String> sIds, Pageable pageable) {
		String querySql =
				"select SUBSTRING_INDEX(h.PROC_DEF_ID_,':',1) as modelKey,h.ACT_NAME_ as taskName,h.PROC_INST_ID_ as processInstanceId,"
						+ "h.END_TIME_  as operateTime FROM  ACT_HI_ACTINST h where h.ACT_TYPE_='userTask' and  h.ASSIGNEE_ is not null  "
						+ "and SUBSTRING_INDEX(h.PROC_DEF_ID_,':',1) in (:modelKeys) and h.ACT_ID_ in (:sids) and h.END_TIME_ " +
						"between :startTime and :endTime and h.ASSIGNEE_ = :userId ORDER BY h.END_TIME_ DESC";
		String countSql =
				"SELECT count(1) FROM  ACT_HI_ACTINST h where h.ACT_TYPE_='userTask' and  h.ASSIGNEE_ is not null  "
						+ "and SUBSTRING_INDEX(h.PROC_DEF_ID_,':',1) in (:modelKeys)  and h.ACT_ID_ in (:sids) and h.END_TIME_" +
						" between :startTime and :endTime and h.ASSIGNEE_ = :userId";
		Object total = entityManager.createNativeQuery(countSql)
				.setParameter("startTime",req.getStartTime())
				.setParameter("modelKeys",modelKeys)
				.setParameter("sids",sIds)
				.setParameter("userId",req.getUserId())
				.setParameter("endTime",req.getEndTime()).getSingleResult();
		int totalCount = 0;
		if (total != null) {
			totalCount = Integer.parseInt(total.toString());
		}
		javax.persistence.Query query = entityManager.createNativeQuery(querySql)
				.setParameter("startTime",req.getStartTime())
				.setParameter("modelKeys",modelKeys)
				.setParameter("sids",sIds)
				.setParameter("userId",req.getUserId())
				.setParameter("endTime",req.getEndTime());
		// 忽略指定条数据，返回一页数据
		query.setFirstResult((pageable.getPageNumber()) * pageable.getPageSize()).setMaxResults(pageable.getPageSize());
		// 指定返回对象类型
		query.unwrap(NativeQueryImpl.class).addScalar("modelKey").addScalar("processInstanceId").addScalar("taskName")
				.addScalar("operateTime", LocalDateTimeType.INSTANCE)
				.setResultTransformer(Transformers.aliasToBean(StatisticProcessOperatorVO.class));
		// 列表数据
		PageImpl<StatisticProcessOperatorVO> page = new PageImpl<>(query.getResultList(), pageable, totalCount);
		return page;
	}
}
