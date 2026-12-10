package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ModelCategoryRelationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * @author dennis
 */
public interface ModelCategoryRelationService extends BaseService<ModelCategoryRelationEntity> {

    void removeByModelId(String modelId);

    Page<ModelCategoryRelationEntity> getAll(Pageable pageable);

    List<ModelCategoryRelationEntity> getByModelCategoryId(String modelCategoryId);

    ModelCategoryRelationEntity getByModelId(String modelId);

    int getMaxModelSerialNumber(String modelCategoryId);
    
    List<ModelCategoryRelationEntity> getByDisplay(int display);

    Boolean getByTimedEndSwitch(String processType);
}
