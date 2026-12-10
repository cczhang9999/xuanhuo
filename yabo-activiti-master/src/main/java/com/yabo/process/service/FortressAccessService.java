package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.FortressAccessRecordEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * @author dennis
 */
public interface FortressAccessService extends BaseService<FortressAccessRecordEntity> {

    Page<FortressAccessRecordEntity> getAll(Pageable pageable);

    FortressAccessRecordEntity getByProcessInstanceId(String processInstanceId);
}
