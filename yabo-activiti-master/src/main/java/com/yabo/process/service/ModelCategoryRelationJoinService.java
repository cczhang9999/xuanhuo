package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ModelCategoryRelationEntity;
import com.yabo.process.entity.ModelCategoryRelationJoinEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

/**
 * @author dennis
 */
public interface ModelCategoryRelationJoinService extends BaseService<ModelCategoryRelationJoinEntity> {
    //查询模型都分配给了哪些角色
    Page<ModelCategoryRelationJoinEntity> getAll(Pageable pageable,  String modelName,String modelCategoryName);

    //查询模型都分配给了哪些角色
    List<String>  getWithRole(String modelKeyList);
}
