package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.ModelCategoryEntity;
import com.yabo.process.repository.ModelCategoryRepository;
import com.yabo.process.service.ModelCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author dennis
 */
@Service
public class ModelCategoryServiceImpl extends BaseServiceImpl<ModelCategoryEntity> implements ModelCategoryService {

    @Autowired
    private ModelCategoryRepository modelCategoryRepository;

    @Override
    public void removeById(String id) {
        modelCategoryRepository.deleteById(id);
    }

    @Override
    public List<ModelCategoryEntity> findAll() {
        return modelCategoryRepository.findAll(new Sort(Sort.Direction.ASC,"rangId"));
        
    }


    @Override
    public ModelCategoryEntity getById(String Id) {
        return modelCategoryRepository.getOne(Id);
    }

    @Override
    public ModelCategoryEntity getByCategoryKey(String categoryKey) {
        return modelCategoryRepository.findByCategoryKey(categoryKey);
    }

    @Override
    public ModelCategoryEntity getByCategoryName(String categoryName) {
        return modelCategoryRepository.findByCategoryName(categoryName);
    }

    @Override
    public List<ModelCategoryEntity> getByKeyLike(String key) {
        return modelCategoryRepository.findByCategoryKeyLike(key);
    }

    @Override
    public boolean existsById(String id) {
        return modelCategoryRepository.existsById(id);
    }
}
