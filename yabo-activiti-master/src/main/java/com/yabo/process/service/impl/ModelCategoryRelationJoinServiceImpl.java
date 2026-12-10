package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ModelCategoryRelationEntity;
import com.yabo.process.entity.ModelCategoryRelationJoinEntity;
import com.yabo.process.repository.ModelCategoryRelationJoinRepository;
import com.yabo.process.repository.ModelCategoryRelationRepository;
import com.yabo.process.service.ModelCategoryRelationJoinService;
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
public class ModelCategoryRelationJoinServiceImpl extends BaseServiceImpl<ModelCategoryRelationJoinEntity> implements ModelCategoryRelationJoinService {
    @Autowired
    private ModelCategoryRelationJoinRepository modelCategoryRelationJoinRepository;

    @Override
    public Page<ModelCategoryRelationJoinEntity> getAll(Pageable pageable, String modelName,String modelCategoryName) {
        return modelCategoryRelationJoinRepository.getAll(pageable,modelName,modelCategoryName);
    }

    @Override
    public  List<String> getWithRole(String modelKeyList) {
        return modelCategoryRelationJoinRepository.getWithRole(modelKeyList);
    }
  
}
