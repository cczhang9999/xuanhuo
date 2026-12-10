package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ModelCategoryRelationEntity;
import com.yabo.process.repository.ModelCategoryRelationRepository;
import com.yabo.process.service.ModelCategoryRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author dennis
 */
@Service
public class ModelCategoryRelationServiceImpl extends BaseServiceImpl<ModelCategoryRelationEntity> implements ModelCategoryRelationService {
    @Autowired
    private ModelCategoryRelationRepository modelCategoryRelationRepository;

    @Override
    public void removeByModelId(String modelId) {
        modelCategoryRelationRepository.deleteByModelId(modelId);
    }

    @Override
    public Page<ModelCategoryRelationEntity> getAll(Pageable pageable) {
        return modelCategoryRelationRepository.findAll(pageable);
    }

    @Override
    public List<ModelCategoryRelationEntity> getByModelCategoryId(String modelCategoryId) {
        return modelCategoryRelationRepository.findByModelCategoryId(modelCategoryId);
    }

    @Override
    public ModelCategoryRelationEntity getByModelId(String modelId) {
        return modelCategoryRelationRepository.findByModelId(modelId);
    }

    @Override
    public int getMaxModelSerialNumber(String modelCategoryId) {
        Object object = modelCategoryRelationRepository.findMaxModelSerialNumberByModelCategoryId(modelCategoryId);
        if (null == object) {
            return 0;
        }else{
            int currentMaxSerialNumber = (int) object;
            return currentMaxSerialNumber;
        }
    }
    
    @Override
    public List<ModelCategoryRelationEntity> getByDisplay(int display) {
        return modelCategoryRelationRepository.findByDisplay(display);
    }
    @Override
    public Boolean getByTimedEndSwitch(String processType) {
        return modelCategoryRelationRepository.findByTimedEndSwitch(processType);
    }
  
}
