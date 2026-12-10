package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.DomainOfflineTagGroupEntity;
import com.yabo.process.entity.OperateTypeLogEntity;
import com.yabo.process.repository.SubSysOperateRepository;
import com.yabo.process.service.SubSysOperateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(propagation= Propagation.REQUIRES_NEW, isolation = Isolation.DEFAULT,timeout=60)
public class SubSysOperateServiceImpl extends BaseServiceImpl<OperateTypeLogEntity> implements SubSysOperateService {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private SubSysOperateRepository subSysOperateRepository;

    @Override
    @Transactional(propagation= Propagation.REQUIRES_NEW, isolation = Isolation.DEFAULT,timeout=60)
    public void update2(OperateTypeLogEntity entity) {
        super.save(entity);
    }

    @Override
    @Transactional(propagation= Propagation.REQUIRES_NEW, isolation = Isolation.DEFAULT,timeout=60)
    public OperateTypeLogEntity saveAndFlush2(OperateTypeLogEntity entity) {
        String sql = "INSERT INTO operate_type_log(id, operate_type_id, oper_content, real_url, remark, process_instance_id) VALUES (?, ?, ?, ?, ?, ?)";
        Query query = entityManager.createNativeQuery(sql);
        String uid= UUID.randomUUID().toString().replaceAll("-", "");
        int paramIndex = 1;
        query.setParameter(paramIndex++, uid);
        query.setParameter(paramIndex++, entity.getOperateTypeId());
        query.setParameter(paramIndex++, entity.getOperContent());
        query.setParameter(paramIndex++, entity.getRealUrl());
        query.setParameter(paramIndex++, entity.getRemark());
        query.setParameter(paramIndex++, entity.getProcessInstanceId());
        query.executeUpdate();
        entity.setId(uid);
        return entity;
    }

    @Override
    public void updateMessage(OperateTypeLogEntity entity) {
        subSysOperateRepository.updateMessage(entity.getOperateTypeId(),entity.getReturnMessage(),entity.getStatus());
    }

    @Override
    public List<OperateTypeLogEntity> findByProcessInstanceId(String processInstanceId) {
        return subSysOperateRepository.findByProcessInstanceId(processInstanceId);
    }
}
