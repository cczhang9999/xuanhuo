package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ModelCategoryEntity;

import java.util.List;

/**
 * @author dennis
 */
public interface ModelCategoryService extends BaseService<ModelCategoryEntity> {

    void removeById(String id);

    List<ModelCategoryEntity> findAll();

    ModelCategoryEntity getById(String Id);

    ModelCategoryEntity getByCategoryKey(String categoryKey);

    ModelCategoryEntity getByCategoryName(String categoryName);

    List<ModelCategoryEntity> getByKeyLike(String key);

    boolean existsById(String id);
}
