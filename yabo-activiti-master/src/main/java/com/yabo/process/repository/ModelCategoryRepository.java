package com.yabo.process.repository;

import com.yabo.process.entity.ModelCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author dennis
 */
@Repository
public interface ModelCategoryRepository extends JpaRepository<ModelCategoryEntity,String>, JpaSpecificationExecutor<ModelCategoryEntity> {

    void deleteById(String id);

    List<ModelCategoryEntity> findByCategoryKeyLike(String categoryKey);

    ModelCategoryEntity findByCategoryKey(String categoryKey);

    ModelCategoryEntity findByCategoryName(String categoryName);

    boolean existsById(String id);
}
