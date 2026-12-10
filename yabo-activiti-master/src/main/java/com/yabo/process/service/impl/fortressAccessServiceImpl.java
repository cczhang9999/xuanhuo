package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.FortressAccessRecordEntity;
import com.yabo.process.repository.FortressAccessRecordRepository;
import com.yabo.process.service.FortressAccessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


/**
 * @author dennis
 */
@Service
public class fortressAccessServiceImpl extends BaseServiceImpl<FortressAccessRecordEntity> implements FortressAccessService {

    @Autowired
    private FortressAccessRecordRepository fortressAccessRecordRepository;

    @Override
    public Page<FortressAccessRecordEntity> getAll(Pageable pageable) {
        return fortressAccessRecordRepository.findAll(pageable);
    }

    @Override
    public FortressAccessRecordEntity getByProcessInstanceId(String processInstanceId) {
        return fortressAccessRecordRepository.findByProcessInstanceId(processInstanceId);
    }
}
